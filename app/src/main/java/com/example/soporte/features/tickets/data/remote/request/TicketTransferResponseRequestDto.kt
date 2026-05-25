package com.example.soporte.features.tickets.data.remote.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TicketTransferResponseRequestDto(
    @SerialName("cod_estado")
    val statusCode: String,
    @SerialName("id_tecnico_destino")
    val destinationTechnicianId: Int,
)
