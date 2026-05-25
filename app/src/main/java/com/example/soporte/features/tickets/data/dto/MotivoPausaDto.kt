package com.example.soporte.features.tickets.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MotivoPausaDto(
    val id: Int? = null,
    @SerialName("motivo_pausa")
    val motivoPausa: String? = null,
    @SerialName("requiere_autorizacion")
    val requiereAutorizacion: Boolean? = null,
)
