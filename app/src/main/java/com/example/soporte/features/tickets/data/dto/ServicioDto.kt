package com.example.soporte.features.tickets.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ServicioDto(
    val id: Int? = null,
    @SerialName("id_nivel_prioridad_default")
    val idNivelPrioridadDefault: Int? = null,
    val edificio: String? = null,
    val piso: Int? = null,
    val ubicacion: String? = null,
    val servicios: String? = null,
    val unidades: String? = null,
)
