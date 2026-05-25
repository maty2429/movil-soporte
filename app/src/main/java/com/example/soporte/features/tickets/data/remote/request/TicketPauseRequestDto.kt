package com.example.soporte.features.tickets.data.remote.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TicketPauseRequestDto(
    @SerialName("id_ticket")
    val ticketId: Int,
    @SerialName("id_tecnico_pausa")
    val technicianId: Int,
    @SerialName("id_motivo_pausa")
    val pauseReasonId: Int,
)
