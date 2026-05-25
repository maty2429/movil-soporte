package com.example.soporte.features.tickets.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CatalogoFallaDto(
    val id: Int? = null,
    @SerialName("id_departamento")
    val idDepartamento: Int? = null,
    @SerialName("descripcion_falla")
    val descripcionFalla: String? = null,
    val categoria: String? = null,
    val subcategoria: String? = null,
    val complejidad: Int? = null,
    @SerialName("tiempo_resolucion_estimado")
    val tiempoResolucionEstimado: String? = null,
    @SerialName("requiere_visita_fisica")
    val requiereVisitaFisica: Boolean? = null,
    @SerialName("departamento_soporte")
    val departamentoSoporte: DepartamentoSoporteDto? = null,
)
