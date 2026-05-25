package com.example.soporte.features.tickets.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class EstadoTicketDto(
    val id: Int? = null,
    val descripcion: String? = null,
    @SerialName("cod_estado_ticket")
    val codEstadoTicket: String? = null,
)
