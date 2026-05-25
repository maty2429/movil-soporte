package com.example.soporte.features.tickets.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class TipoTurnoDto(
    val id: Int? = null,
    val nombre: String? = null,
    val descripcion: String? = null,
    val estado: Boolean? = null,
)
