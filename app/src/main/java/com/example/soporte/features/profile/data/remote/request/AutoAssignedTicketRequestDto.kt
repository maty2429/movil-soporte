package com.example.soporte.features.profile.data.remote.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AutoAssignedTicketRequestDto(
    @SerialName("id_solicitante")
    val requesterId: Int,
    @SerialName("id_servicio")
    val serviceId: Int,
    @SerialName("id_tipo_ticket")
    val ticketTypeId: Int,
    @SerialName("id_nivel_prioridad")
    val priorityLevelId: Int,
    @SerialName("cod_departamento")
    val departmentCode: String,
    @SerialName("id_tecnico_asignado")
    val assignedTechnicianId: Int,
    @SerialName("id_catalogo_falla")
    val failureCatalogId: Int,
    @SerialName("critico")
    val isCritical: Boolean,
    @SerialName("detalle_falla_reportada")
    val reportedFailure: String,
    @SerialName("ubicacion_obs")
    val locationObservation: String,
)
