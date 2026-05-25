package com.example.soporte.features.tickets.data.remote.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TicketMilestoneRequestDto(
    @SerialName("id_ticket")
    val ticketId: Int,
    @SerialName("id_tecnico")
    val technicianId: Int,
    @SerialName("codigo_hito")
    val milestoneCode: String,
    @SerialName("hito_obs")
    val observation: String,
)
