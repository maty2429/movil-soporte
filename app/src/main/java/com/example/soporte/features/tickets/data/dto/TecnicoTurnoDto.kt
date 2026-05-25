package com.example.soporte.features.tickets.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TecnicoTurnoDto(
    val id: Int? = null,
    @SerialName("id_tecnico")
    val idTecnico: Int? = null,
    @SerialName("id_tipo_turno")
    val idTipoTurno: Int? = null,
    @SerialName("created_at")
    val createdAt: String? = null,
    @SerialName("tipo_turno")
    val tipoTurno: TipoTurnoDto? = null,
)
