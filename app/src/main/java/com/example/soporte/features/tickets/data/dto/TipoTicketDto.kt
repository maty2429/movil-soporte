package com.example.soporte.features.tickets.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TipoTicketDto(
    val id: Int? = null,
    @SerialName("cod_tipo_ticket")
    val codTipoTicket: String? = null,
    val descripcion: String? = null,
)
