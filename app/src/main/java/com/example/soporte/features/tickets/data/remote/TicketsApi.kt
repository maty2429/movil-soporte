package com.example.soporte.features.tickets.data.remote

import com.example.soporte.core.network.NetworkConfig
import com.example.soporte.features.tickets.data.dto.HitoTicketDto
import com.example.soporte.features.tickets.data.dto.MotivoPausaDto
import com.example.soporte.features.tickets.data.dto.TecnicoDto
import com.example.soporte.features.tickets.data.dto.TicketDto
import com.example.soporte.features.tickets.data.remote.request.TicketActionRequestDto
import com.example.soporte.features.tickets.data.remote.request.TicketMilestoneRequestDto
import com.example.soporte.features.tickets.data.remote.request.TicketPauseRequestDto
import com.example.soporte.features.tickets.data.remote.request.TicketTransferRequestDto
import com.example.soporte.features.tickets.data.remote.request.TicketTransferResponseRequestDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class TicketsApi(
    private val httpClient: HttpClient,
) {
    private val baseUrl = NetworkConfig.BASE_URL

    suspend fun getTecnicoByRut(rut: String): TecnicoDto =
        httpClient.get("$baseUrl/tecnicos/rut/$rut").body()

    suspend fun getAllTecnicos(): List<TecnicoDto> =
        httpClient.get("$baseUrl/tecnicos/").body()

    suspend fun getPauseReasons(): List<MotivoPausaDto> =
        httpClient.get("$baseUrl/mantenedores/motivos-pausa").body<List<MotivoPausaDto>?>().orEmpty()

    suspend fun getTicketsByTechnicianAndStatus(
        technicianId: Int,
        statusCode: String,
    ): List<TicketDto> =
        httpClient.get("$baseUrl/ticket/") {
            parameter("id_tecnico_asignado", technicianId)
            parameter("cod_estado_ticket", statusCode)
        }.body()

    suspend fun getTicketById(ticketId: Int): TicketDto =
        httpClient.get("$baseUrl/ticket/$ticketId").body()

    suspend fun getTicketMilestones(ticketId: Int): List<HitoTicketDto> =
        httpClient.get("$baseUrl/hito/ticket/$ticketId").body()

    suspend fun markTicketAsSeen(ticketId: Int, technicianId: Int) {
        httpClient.patch("$baseUrl/ticket-tecnico/visto/$ticketId") {
            contentType(ContentType.Application.Json)
            setBody(TicketActionRequestDto(technicianId = technicianId, statusCode = "VITEC"))
        }
    }

    suspend fun startTicket(ticketId: Int, technicianId: Int) {
        httpClient.patch("$baseUrl/ticket-tecnico/iniciar/$ticketId") {
            contentType(ContentType.Application.Json)
            setBody(TicketActionRequestDto(technicianId = technicianId, statusCode = "PRO"))
        }
    }

    suspend fun createTicketMilestone(
        ticketId: Int,
        technicianId: Int,
        milestoneCode: String,
        observation: String,
    ) {
        httpClient.post("$baseUrl/hito/") {
            contentType(ContentType.Application.Json)
            setBody(
                TicketMilestoneRequestDto(
                    ticketId = ticketId,
                    technicianId = technicianId,
                    milestoneCode = milestoneCode,
                    observation = observation,
                ),
            )
        }
    }

    suspend fun createTicketTransfer(
        ticketId: Int,
        originTechnicianId: Int,
        destinationTechnicianId: Int,
        statusDescription: String,
        milestoneCode: String,
        reason: String,
    ) {
        httpClient.post("$baseUrl/ticket-tecnico/traspaso") {
            contentType(ContentType.Application.Json)
            setBody(
                TicketTransferRequestDto(
                    ticketId = ticketId,
                    destinationTechnicianId = destinationTechnicianId,
                    originTechnicianId = originTechnicianId,
                    statusDescription = statusDescription,
                    milestoneCode = milestoneCode,
                    reason = reason,
                ),
            )
        }
    }

    suspend fun respondTicketTransfer(
        transferId: Int,
        statusCode: String,
        destinationTechnicianId: Int,
    ) {
        httpClient.patch("$baseUrl/ticket-tecnico/respuesta/$transferId") {
            contentType(ContentType.Application.Json)
            setBody(
                TicketTransferResponseRequestDto(
                    statusCode = statusCode,
                    destinationTechnicianId = destinationTechnicianId,
                ),
            )
        }
    }

    suspend fun createTicketPause(ticketId: Int, technicianId: Int, pauseReasonId: Int) {
        httpClient.post("$baseUrl/pausas-ticket/") {
            contentType(ContentType.Application.Json)
            setBody(
                TicketPauseRequestDto(
                    ticketId = ticketId,
                    technicianId = technicianId,
                    pauseReasonId = pauseReasonId,
                ),
            )
        }
    }

    suspend fun finishTicketPause(ticketId: Int) {
        httpClient.patch("$baseUrl/pausas-ticket/finalizar/$ticketId")
    }
}
