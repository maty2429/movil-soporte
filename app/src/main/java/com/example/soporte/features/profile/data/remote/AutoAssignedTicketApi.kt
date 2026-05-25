package com.example.soporte.features.profile.data.remote

import com.example.soporte.core.network.NetworkConfig
import com.example.soporte.features.profile.data.remote.request.AutoAssignedTicketRequestDto
import com.example.soporte.features.tickets.data.dto.CatalogoFallaDto
import com.example.soporte.features.tickets.data.dto.NivelPrioridadDto
import com.example.soporte.features.tickets.data.dto.ServicioDto
import com.example.soporte.features.tickets.data.dto.SolicitanteDto
import com.example.soporte.features.tickets.data.dto.TipoTicketDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class AutoAssignedTicketApi(
    private val httpClient: HttpClient,
) {
    private val baseUrl = NetworkConfig.BASE_URL

    suspend fun getSolicitanteByRut(rut: String): SolicitanteDto =
        httpClient.get("$baseUrl/solicitantes/rut/$rut").body()

    suspend fun getServices(): List<ServicioDto> =
        httpClient.get("$baseUrl/mantenedores/servicios").body<List<ServicioDto>?>().orEmpty()

    suspend fun getTicketTypes(): List<TipoTicketDto> =
        httpClient.get("$baseUrl/mantenedores/tipo-ticket").body<List<TipoTicketDto>?>().orEmpty()

    suspend fun getPriorityLevels(): List<NivelPrioridadDto> =
        httpClient.get("$baseUrl/mantenedores/niveles-prioridad").body<List<NivelPrioridadDto>?>().orEmpty()

    suspend fun getFailureCatalogs(): List<CatalogoFallaDto> =
        httpClient.get("$baseUrl/mantenedores/catalogo-fallas").body<List<CatalogoFallaDto>?>().orEmpty()

    suspend fun createAutoAssignedTicket(
        requesterId: Int,
        serviceId: Int,
        ticketTypeId: Int,
        priorityLevelId: Int,
        departmentCode: String,
        assignedTechnicianId: Int,
        failureCatalogId: Int,
        isCritical: Boolean,
        reportedFailure: String,
        locationObservation: String,
    ) {
        httpClient.post("$baseUrl/ticket/auto-asignado") {
            contentType(ContentType.Application.Json)
            setBody(
                AutoAssignedTicketRequestDto(
                    requesterId = requesterId,
                    serviceId = serviceId,
                    ticketTypeId = ticketTypeId,
                    priorityLevelId = priorityLevelId,
                    departmentCode = departmentCode,
                    assignedTechnicianId = assignedTechnicianId,
                    failureCatalogId = failureCatalogId,
                    isCritical = isCritical,
                    reportedFailure = reportedFailure,
                    locationObservation = locationObservation,
                ),
            )
        }
    }
}
