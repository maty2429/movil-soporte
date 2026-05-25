package com.example.soporte.features.tickets.data.remote.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TicketTransferRequestDto(
    @SerialName("id_ticket")
    val ticketId: Int,
    @SerialName("id_tecnico_destino")
    val destinationTechnicianId: Int,
    @SerialName("id_tecnico_origen")
    val originTechnicianId: Int,
    @SerialName("descripcion_estado")
    val statusDescription: String,
    @SerialName("cod_hito")
    val milestoneCode: String,
    @SerialName("motivo")
    val reason: String,
)
