package com.example.soporte.features.tickets.data.remote.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TicketActionRequestDto(
    @SerialName("id_tecnico_asignado")
    val technicianId: Int,
    @SerialName("cod_estado_ticket")
    val statusCode: String,
)
