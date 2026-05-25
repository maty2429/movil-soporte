package com.example.soporte.features.tickets.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DepartamentoSoporteDto(
    val id: Int? = null,
    val descripcion: String? = null,
    @SerialName("cod_departamento")
    val codDepartamento: String? = null,
)
