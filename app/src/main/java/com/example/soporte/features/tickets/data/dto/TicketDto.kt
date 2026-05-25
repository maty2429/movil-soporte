package com.example.soporte.features.tickets.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TicketDto(
    val id: Int? = null,
    @SerialName("nro_ticket")
    val nroTicket: String? = null,
    @SerialName("id_solicitante")
    val idSolicitante: Int? = null,
    @SerialName("id_departamento_soporte")
    val idDepartamentoSoporte: Int? = null,
    @SerialName("id_tecnico_asignado")
    val idTecnicoAsignado: Int? = null,
    @SerialName("id_tipo_ticket")
    val idTipoTicket: Int? = null,
    @SerialName("id_estado_ticket")
    val idEstadoTicket: Int? = null,
    @SerialName("id_servicio")
    val idServicio: Int? = null,
    @SerialName("id_nivel_prioridad")
    val idNivelPrioridad: Int? = null,
    @SerialName("id_catalogo_falla")
    val idCatalogoFalla: Int? = null,
    @SerialName("detalle_falla_reportada")
    val detalleFallaReportada: String? = null,
    val critico: Boolean? = null,
    @SerialName("ubicacion_obs")
    val ubicacionObs: String? = null,
    @SerialName("created_at")
    val createdAt: String? = null,
    @SerialName("updated_at")
    val updatedAt: String? = null,
    @SerialName("fecha_inicio_trabajo")
    val fechaInicioTrabajo: String? = null,
    @SerialName("fecha_fin_trabajo")
    val fechaFinTrabajo: String? = null,
    val servicio: ServicioDto? = null,
    val solicitante: SolicitanteDto? = null,
    @SerialName("tecnico_asignado")
    val tecnicoAsignado: TecnicoDto? = null,
    @SerialName("tipo_ticket")
    val tipoTicket: TipoTicketDto? = null,
    @SerialName("estado_ticket")
    val estadoTicket: EstadoTicketDto? = null,
    @SerialName("nivel_prioridad")
    val nivelPrioridad: NivelPrioridadDto? = null,
    @SerialName("catalogo_falla")
    val catalogoFalla: CatalogoFallaDto? = null,
    @SerialName("departamento_soporte")
    val departamentoSoporte: DepartamentoSoporteDto? = null,
)
