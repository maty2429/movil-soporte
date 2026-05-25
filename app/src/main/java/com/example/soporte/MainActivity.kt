package com.example.soporte

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import com.example.soporte.core.session.SessionManager
import com.example.soporte.core.designsystem.theme.SoporteTheme
import com.example.soporte.core.navigation.AppNavHost
import androidx.fragment.app.FragmentActivity
import org.koin.android.ext.android.inject

class MainActivity : FragmentActivity() {
    private val sessionManager: SessionManager by inject()
    private val biometricAuthenticators =
        BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SoporteTheme {
                AppNavHost(
                    sessionManager = sessionManager,
                    biometricAvailable = isBiometricAvailable(),
                    onAuthenticateBiometric = ::authenticateBiometric,
                )
            }
        }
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
