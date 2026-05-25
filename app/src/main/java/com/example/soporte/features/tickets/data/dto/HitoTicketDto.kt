package com.example.soporte.features.tickets.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class HitoTicketDto(
    val id: Int? = null,
    @SerialName("id_ticket")
    val idTicket: Int? = null,
    @SerialName("id_tecnico")
    val idTecnico: Int? = null,
    @SerialName("id_tipo_hito")
    val idTipoHito: Int? = null,
    @SerialName("fecha_hito")
    val fechaHito: String? = null,
    @SerialName("hito_obs")
    val hitoObs: String? = null,
    val tecnico: TecnicoDto? = null,
    @SerialName("tipo_hito")
    val tipoHito: TipoHitoDto? = null,
)
