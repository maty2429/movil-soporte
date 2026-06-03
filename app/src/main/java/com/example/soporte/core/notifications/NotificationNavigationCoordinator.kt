package com.example.soporte.core.notifications

import com.example.soporte.core.logging.AppLog
import com.example.soporte.core.session.SessionManager
import com.example.soporte.core.session.SessionStatus
import com.example.soporte.features.tickets.domain.model.Ticket
import com.example.soporte.features.transfers.domain.model.TransferSummary
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

data class NotificationDestination(
    val ticketId: Int,
    val transferId: Int? = null,
    val isReceivedTransfer: Boolean = false,
)

class NotificationDestinationResolver(
    private val getTicketByNumber: suspend (String) -> Result<Ticket>,
    private val getReceivedTransfers: suspend (Int) -> Result<List<TransferSummary>>,
) {
    suspend fun resolve(payload: NotificationPayload, technicianId: Int): NotificationDestination? {
        if (payload.type == TRANSFER_REQUESTED_TYPE) {
            getReceivedTransfers(technicianId)
                .getOrNull()
                ?.firstOrNull { it.ticketNumber == payload.ticketNumber && it.ticketId > 0 && it.id > 0 }
                ?.let {
                    return NotificationDestination(
                        ticketId = it.ticketId,
                        transferId = it.id,
                        isReceivedTransfer = true,
                    )
                }
        }

        return getTicketByNumber(payload.ticketNumber)
            .getOrNull()
            ?.id
            ?.let(::NotificationDestination)
    }

    private companion object {
        const val TRANSFER_REQUESTED_TYPE = "TRASPASO_SOLICITADO"
    }
}

class NotificationNavigationCoordinator(
    private val sessionManager: SessionManager,
    private val resolver: NotificationDestinationResolver,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
) {
    private val _destination = MutableStateFlow<NotificationDestination?>(null)
    val destination = _destination.asStateFlow()

    private var pendingPayload: NotificationPayload? = null
    private var resolutionVersion = 0
    private var started = false

    @Synchronized
    fun start() {
        if (started) return
        started = true
        sessionManager.sessionStatus
            .onEach(::onSessionStatusChanged)
            .launchIn(scope)
    }

    @Synchronized
    fun submit(payload: NotificationPayload) {
        if (sessionManager.sessionStatus.value == SessionStatus.NoUser) {
            clearPending()
            return
        }
        pendingPayload = payload
        _destination.value = null
        resolveIfUnlocked()
    }

    @Synchronized
    fun acknowledge(destination: NotificationDestination) {
        if (_destination.value != destination) return
        clearPending()
    }

    @Synchronized
    private fun onSessionStatusChanged(status: SessionStatus) {
        when (status) {
            SessionStatus.NoUser -> clearPending()
            SessionStatus.Locked -> _destination.value = null
            SessionStatus.Unlocked -> resolveIfUnlocked()
        }
    }

    @Synchronized
    private fun resolveIfUnlocked() {
        if (sessionManager.sessionStatus.value != SessionStatus.Unlocked) return
        val payload = pendingPayload ?: return
        val technicianId = sessionManager.technician.value?.id ?: return
        val version = ++resolutionVersion

        scope.launch {
            val destination = resolver.resolve(payload, technicianId)
            synchronized(this@NotificationNavigationCoordinator) {
                if (
                    version == resolutionVersion &&
                    pendingPayload == payload &&
                    sessionManager.sessionStatus.value == SessionStatus.Unlocked
                ) {
                    if (destination == null) {
                        AppLog.w(LOG_TAG, "No se pudo resolver ticket ${payload.ticketNumber}")
                        clearPending()
                    } else {
                        _destination.value = destination
                    }
                }
            }
        }
    }

    @Synchronized
    private fun clearPending() {
        resolutionVersion++
        pendingPayload = null
        _destination.value = null
    }

    private companion object {
        const val LOG_TAG = "SoporteNotifications"
    }
}
