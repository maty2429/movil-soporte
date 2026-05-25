package com.example.soporte.features.tickets.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TecnicoDto(
    val id: Int? = null,
    val rut: String? = null,
    val dv: String? = null,
    @SerialName("nombre_completo")
    val nombreCompleto: String? = null,
    @SerialName("id_tipo_tecnico")
    val idTipoTecnico: Int? = null,
    val activo: Boolean? = null,
    @SerialName("id_departamento")
    val idDepartamento: Int? = null,
    @SerialName("tickets_asignados_count")
    val ticketsAsignadosCount: Int? = null,
    @SerialName("tipo_tecnico")
    val tipoTecnico: TipoTecnicoDto? = null,
    @SerialName("departamento_soporte")
    val departamentoSoporte: DepartamentoSoporteDto? = null,
    @SerialName("tecnico_turno")
    val tecnicoTurno: TecnicoTurnoDto? = null,
)
