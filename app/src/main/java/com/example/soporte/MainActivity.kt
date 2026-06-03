package com.example.soporte

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.soporte.core.designsystem.theme.SoporteTheme
import com.example.soporte.core.navigation.AppNavHost
import com.example.soporte.core.notifications.NotificationNavigationCoordinator
import com.example.soporte.core.notifications.NotificationPayload
import com.example.soporte.core.notifications.NotificationPermissionManager
import com.example.soporte.core.notifications.NotificationTokenSynchronizer
import com.example.soporte.core.session.SessionManager
import com.example.soporte.core.session.SessionStatus
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

class MainActivity : FragmentActivity() {
    private val sessionManager: SessionManager by inject()
    private val notificationNavigationCoordinator: NotificationNavigationCoordinator by inject()
    private val notificationPermissionManager: NotificationPermissionManager by inject()
    private val notificationTokenSynchronizer: NotificationTokenSynchronizer by inject()
    private val biometricAuthenticators =
        BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL
    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {
            notificationPermissionManager.markPermissionRequested()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        consumeNotificationIntent(intent)
        observeUnlockedSession()
        enableEdgeToEdge()
        setContent {
            SoporteTheme {
                AppNavHost(
                    sessionManager = sessionManager,
                    notificationNavigationCoordinator = notificationNavigationCoordinator,
                    biometricAvailable = isBiometricAvailable(),
                    onAuthenticateBiometric = ::authenticateBiometric,
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        consumeNotificationIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        notificationTokenSynchronizer.onAppForeground()
    }

    override fun dispatchTouchEvent(ev: MotionEvent?): Boolean {
        if (ev?.action == MotionEvent.ACTION_DOWN) {
            sessionManager.markActivity()
        }
        return super.dispatchTouchEvent(ev)
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN) {
            sessionManager.markActivity()
        }
        return super.dispatchKeyEvent(event)
    }

    private fun isBiometricAvailable(): Boolean =
        BiometricManager.from(this).canAuthenticate(biometricAuthenticators) == BiometricManager.BIOMETRIC_SUCCESS

    private fun observeUnlockedSession() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                sessionManager.sessionStatus.collect { status ->
                    if (status == SessionStatus.Unlocked) {
                        requestNotificationPermissionIfNeeded()
                    }
                }
            }
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            notificationPermissionManager.shouldRequestPermission()
        ) {
            notificationPermissionManager.markPermissionRequested()
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun consumeNotificationIntent(intent: Intent?) {
        NotificationPayload.from(intent)?.let(notificationNavigationCoordinator::submit)
    }

    private fun authenticateBiometric(
        title: String,
        subtitle: String,
        onResult: (Boolean) -> Unit,
    ) {
        val prompt = BiometricPrompt(
            this,
            ContextCompat.getMainExecutor(this),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    onResult(true)
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    onResult(false)
                }

                override fun onAuthenticationFailed() {
                    // Biometric not recognized but user can retry — do not close the flow.
                }
            },
        )
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setAllowedAuthenticators(biometricAuthenticators)
            .build()

        prompt.authenticate(promptInfo)
    }
}
