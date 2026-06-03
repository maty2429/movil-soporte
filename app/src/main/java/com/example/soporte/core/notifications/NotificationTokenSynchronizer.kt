package com.example.soporte.core.notifications

import com.example.soporte.core.logging.AppLog
import com.example.soporte.core.notifications.data.NotificationRepository
import com.example.soporte.core.session.SessionManager
import com.example.soporte.core.session.SessionStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class NotificationTokenSynchronizer(
    private val sessionManager: SessionManager,
    private val repository: NotificationRepository,
    private val tokenStore: NotificationTokenStore,
    private val tokenSource: NotificationTokenSource,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
) {
    private val requests = Channel<SyncReason>(capacity = Channel.CONFLATED)
    private var started = false

    @Synchronized
    fun start() {
        if (started) return
        started = true

        sessionManager.sessionStatus
            .onEach { enqueue(SyncReason.SessionChanged) }
            .launchIn(scope)
        sessionManager.technician
            .onEach { enqueue(SyncReason.SessionChanged) }
            .launchIn(scope)
        scope.launch {
            for (reason in requests) {
                synchronize(reason)
            }
        }
        enqueue(SyncReason.SessionChanged)
    }

    fun onNewToken(token: String) {
        if (token.isBlank()) return
        tokenStore.saveCurrentToken(token)
        enqueue(SyncReason.TokenChanged)
    }

    fun onAppForeground() {
        enqueue(SyncReason.Foreground)
    }

    private fun enqueue(reason: SyncReason) {
        requests.trySend(reason)
    }

    private suspend fun synchronize(reason: SyncReason) {
        val status = sessionManager.sessionStatus.value
        val technicianId = sessionManager.technician.value?.id
        val storedCurrentToken = tokenStore.getCurrentToken()
        val currentToken = when {
            storedCurrentToken != null -> storedCurrentToken
            status != SessionStatus.Unlocked || technicianId == null -> null
            else -> tokenSource.getCurrentToken()
                .onFailure { AppLog.w(LOG_TAG, "No se pudo obtener token FCM", it) }
                .getOrNull()
                ?.also(tokenStore::saveCurrentToken)
        }
        val registeredToken = tokenStore.getRegisteredToken()

        if (registeredToken != null && registeredToken != currentToken) {
            deactivateRegisteredToken(registeredToken)
        }

        if (status != SessionStatus.Unlocked || technicianId == null) {
            tokenStore.getRegisteredToken()?.let { deactivateRegisteredToken(it) }
            return
        }

        if (currentToken == null) return

        if (reason == SyncReason.Foreground || tokenStore.getRegisteredToken() != currentToken) {
            repository.registerDevice(technicianId, currentToken)
                .onSuccess { tokenStore.saveRegisteredToken(currentToken) }
                .onFailure { AppLog.w(LOG_TAG, "No se pudo registrar token FCM", it) }
        }

        if (reason == SyncReason.Foreground) {
            repository.updateActivity(currentToken)
                .onFailure { AppLog.w(LOG_TAG, "No se pudo actualizar actividad del token FCM", it) }
        }
    }

    private suspend fun deactivateRegisteredToken(token: String) {
        repository.deactivateDevice(token)
            .onSuccess { tokenStore.clearRegisteredToken() }
            .onFailure { AppLog.w(LOG_TAG, "No se pudo desactivar token FCM", it) }
    }

    private enum class SyncReason {
        SessionChanged,
        TokenChanged,
        Foreground,
    }

    private companion object {
        const val LOG_TAG = "SoporteNotifications"
    }
}
