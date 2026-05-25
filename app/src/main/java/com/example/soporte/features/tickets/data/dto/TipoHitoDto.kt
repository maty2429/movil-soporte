package com.example.soporte.features.tickets.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TipoHitoDto(
    val id: Int? = null,
    val descripcion: String? = null,
    @SerialName("cod_tipo_hito")
    val codTipoHito: String? = null,
)
