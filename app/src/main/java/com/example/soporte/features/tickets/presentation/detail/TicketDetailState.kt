package com.example.soporte.features.tickets.presentation.detail

import com.example.soporte.core.network.UiText
import com.example.soporte.features.tickets.domain.model.Ticket
import com.example.soporte.features.tickets.domain.model.PauseReason
import com.example.soporte.features.tickets.domain.model.TicketMilestone
import com.example.soporte.features.tickets.domain.model.Technician

data class TicketDetailState(
    val ticket: Ticket? = null,
    val isLoading: Boolean = false,
    val error: UiText? = null,

    val isStartingTicket: Boolean = false,
    val isFinishingTicket: Boolean = false,
    val finishTicketError: UiText? = null,

    val isMilestoneDialogVisible: Boolean = false,
    val milestoneObservation: String = "",
    val isCreatingMilestone: Boolean = false,
    val milestoneError: UiText? = null,

    val isMilestonesDialogVisible: Boolean = false,
    val milestones: List<TicketMilestone> = emptyList(),
    val isLoadingMilestones: Boolean = false,
    val milestonesError: UiText? = null,

    val isTransferDialogVisible: Boolean = false,
    val transferTechnicians: List<Technician> = emptyList(),
    val isLoadingTransferTechnicians: Boolean = false,
    val selectedTransferTechnicianId: Int? = null,
    val transferReason: String = "",
    val isCreatingTransfer: Boolean = false,
    val transferError: UiText? = null,

    val isPauseDialogVisible: Boolean = false,
    val pauseReasons: List<PauseReason> = emptyList(),
    val isLoadingPauseReasons: Boolean = false,
    val selectedPauseReasonId: Int? = null,
    val isCreatingPause: Boolean = false,
    val pauseError: UiText? = null,
    val isFinishingPause: Boolean = false,
    val finishPauseError: UiText? = null,

    val transferResponseId: Int? = null,
    val canRespondToTransfer: Boolean = false,
    val isRespondingTransfer: Boolean = false,
    val respondingTransferAction: TransferResponseAction? = null,
    val transferResponseError: UiText? = null,
)

enum class TransferResponseAction {
    Accept,
    Reject,
}
