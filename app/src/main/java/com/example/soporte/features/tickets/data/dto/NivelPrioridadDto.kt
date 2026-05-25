package com.example.soporte.features.tickets.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class NivelPrioridadDto(
    val id: Int? = null,
    val descripcion: String? = null,
)
