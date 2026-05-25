package com.example.soporte.features.tickets.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SolicitanteDto(
    val id: Int? = null,
    @SerialName("id_servicio")
    val idServicio: Int? = null,
    val correo: String? = null,
    val rut: String? = null,
    val dv: String? = null,
    @SerialName("nombre_completo")
    val nombreCompleto: String? = null,
    val anexo: Int? = null,
    val estado: Boolean? = null,
)
