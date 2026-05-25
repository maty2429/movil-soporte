package com.example.soporte.features.transfers.data.remote

import com.example.soporte.core.network.NetworkConfig
import com.example.soporte.features.auth.data.OAuthTokenProvider
import com.example.soporte.features.transfers.data.dto.TransferSummaryDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.http.HttpHeaders

class TransfersApi(
    private val httpClient: HttpClient,
    private val tokenProvider: OAuthTokenProvider,
) {
    private val baseUrl = NetworkConfig.BASE_URL

    suspend fun getReceivedTransfers(technicianId: Int): List<TransferSummaryDto> =
        httpClient.get("$baseUrl/ticket-tecnico/traspasos") {
            authorize()
            parameter("cod_estado", PENDING_TRANSFER_STATUS)
            parameter("id_tecnico_destino", technicianId)
        }.body<List<TransferSummaryDto>?>().orEmpty()

    suspend fun getSentTransfers(technicianId: Int): List<TransferSummaryDto> =
        httpClient.get("$baseUrl/ticket-tecnico/traspasos") {
            authorize()
            parameter("cod_estado", PENDING_TRANSFER_STATUS)
            parameter("id_tecnico_origen", technicianId)
        }.body<List<TransferSummaryDto>?>().orEmpty()

    private suspend fun io.ktor.client.request.HttpRequestBuilder.authorize() {
        header(HttpHeaders.Authorization, tokenProvider.getAuthorizationHeader())
    }

    private companion object {
        const val PENDING_TRANSFER_STATUS = "SOL"
    }
}
