package com.example.soporte.core.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.soporte.core.session.SessionManager
import com.example.soporte.core.session.SessionStatus
import com.example.soporte.core.notifications.NotificationNavigationCoordinator
import com.example.soporte.features.auth.presentation.login.LoginScreen
import com.example.soporte.features.auth.presentation.unlock.UnlockScreen
import com.example.soporte.features.main.presentation.MainScreen
import com.example.soporte.features.profile.presentation.autoassigned.AutoAssignedTicketScreen
import com.example.soporte.features.tickets.presentation.detail.TicketDetailScreen
import kotlinx.coroutines.delay

@Composable
fun AppNavHost(
    sessionManager: SessionManager,
    notificationNavigationCoordinator: NotificationNavigationCoordinator,
    biometricAvailable: Boolean,
    onAuthenticateBiometric: (
        title: String,
        subtitle: String,
        onResult: (Boolean) -> Unit,
    ) -> Unit,
) {
    val navController = rememberNavController()
    val sessionStatus = sessionManager.sessionStatus.collectAsStateWithLifecycle().value
    val activeUntilMillis = sessionManager.activeUntilMillis.collectAsStateWithLifecycle().value
    val rememberedUntilMillis = sessionManager.rememberedUntilMillis.collectAsStateWithLifecycle().value
    val notificationDestination =
        notificationNavigationCoordinator.destination.collectAsStateWithLifecycle().value
    val startDestination = when (sessionStatus) {
        SessionStatus.NoUser -> LoginRoute
        SessionStatus.Locked -> UnlockRoute
        SessionStatus.Unlocked -> MainRoute
    }

    LaunchedEffect(sessionStatus, activeUntilMillis, rememberedUntilMillis) {
        val nextExpiration = listOfNotNull(
            rememberedUntilMillis,
            activeUntilMillis?.takeIf { sessionStatus == SessionStatus.Unlocked },
        ).minOrNull() ?: return@LaunchedEffect
        val delayMillis = nextExpiration - System.currentTimeMillis()
        if (delayMillis > 0L) {
            delay(delayMillis)
        }
        sessionManager.expireIfNeeded()
    }


    // Single source of truth for session-driven navigation.
    // All session state changes (login, logout, lock, unlock, changeUser) go through
    // SessionManager, which emits a new sessionStatus. This LaunchedEffect reacts to
    // that change and navigates with a full back-stack clear, so pressing back after
    // any session transition exits the app rather than returning to a previous screen.
    LaunchedEffect(sessionStatus) {
        val route = when (sessionStatus) {
            SessionStatus.NoUser -> LoginRoute
            SessionStatus.Locked -> UnlockRoute
            SessionStatus.Unlocked -> MainRoute
        }
        navController.navigate(route) {
            popUpTo(navController.graph.id) {
                inclusive = true
            }
            launchSingleTop = true
        }
    }

    LaunchedEffect(notificationDestination, sessionStatus) {
        val destination = notificationDestination ?: return@LaunchedEffect
        if (sessionStatus != SessionStatus.Unlocked) return@LaunchedEffect
        navController.navigate(
            TicketDetailRoute(
                idTicket = destination.ticketId,
                idTraspaso = destination.transferId,
                isReceivedTransfer = destination.isReceivedTransfer,
            ),
        )
        notificationNavigationCoordinator.acknowledge(destination)
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None },
    ) {
        composable<LoginRoute> {
            LoginScreen(
                onLoginSuccess = {},
            )
        }

        composable<UnlockRoute> {
            UnlockScreen(
                biometricAvailable = biometricAvailable,
                onBiometricClick = { onResult ->
                    onAuthenticateBiometric(
                        "Ingresar con biometría",
                        "Valida tu identidad para desbloquear la sesión.",
                        onResult,
                    )
                },
                onUnlocked = {},
                onChangeUser = {},
            )
        }

        composable<MainRoute> {
            MainScreen(
                onTicketClick = { ticketId ->
                    navController.navigate(TicketDetailRoute(ticketId))
                },
                onTransferTicketClick = { ticketId, transferId, isReceivedTransfer ->
                    navController.navigate(
                        TicketDetailRoute(
                            idTicket = ticketId,
                            idTraspaso = transferId,
                            isReceivedTransfer = isReceivedTransfer,
                        ),
                    )
                },
                onCreateAutoAssignedTicketClick = {
                    navController.navigate(AutoAssignedTicketRoute)
                },
                biometricAvailable = biometricAvailable,
                onAuthenticateBiometric = { onResult ->
                    onAuthenticateBiometric(
                        "Activar ingreso biométrico",
                        "Valida tu identidad para usar biometría en próximos ingresos.",
                        onResult,
                    )
                },
                onLogout = {},
            )
        }

        composable<AutoAssignedTicketRoute> {
            AutoAssignedTicketScreen(
                onBackClick = {
                    navController.popBackStack()
                },
            )
        }

        composable<TicketDetailRoute> {
            val route = it.toRoute<TicketDetailRoute>()
            TicketDetailScreen(
                ticketId = route.idTicket,
                transferId = route.idTraspaso,
                isReceivedTransfer = route.isReceivedTransfer,
                onBackClick = {
                    navController.popBackStack()
                },
            )
        }
    }
}
