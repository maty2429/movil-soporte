package com.example.soporte.core.notifications.data

import com.example.soporte.core.network.NetworkConfig
import com.example.soporte.core.notifications.data.dto.DeactivateNotificationDeviceRequestDto
import com.example.soporte.core.notifications.data.dto.RegisterNotificationDeviceRequestDto
import com.example.soporte.features.auth.data.OAuthTokenProvider
import io.ktor.client.HttpClient
import io.ktor.client.request.header
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.encodeURLPathPart

class NotificationApi(
    private val httpClient: HttpClient,
    private val tokenProvider: OAuthTokenProvider,
) {
    private val baseUrl = NetworkConfig.BASE_URL

    suspend fun registerDevice(technicianId: Int, token: String) {
        httpClient.post("$baseUrl/notification/register-device") {
            authorize()
            contentType(ContentType.Application.Json)
            setBody(
                RegisterNotificationDeviceRequestDto(
                    technicianId = technicianId,
                    token = token,
                    plataforma = ANDROID_PLATFORM,
                ),
            )
        }
    }

    suspend fun deactivateDevice(token: String) {
        httpClient.patch("$baseUrl/notification/deactivate-device") {
            authorize()
            contentType(ContentType.Application.Json)
            setBody(DeactivateNotificationDeviceRequestDto(token))
        }
    }

    suspend fun updateActivity(token: String) {
        httpClient.patch("$baseUrl/notification/update-activity/${token.encodeURLPathPart()}") {
            authorize()
        }
    }

    private suspend fun io.ktor.client.request.HttpRequestBuilder.authorize() {
        header(HttpHeaders.Authorization, tokenProvider.getAuthorizationHeader())
    }

    private companion object {
        const val ANDROID_PLATFORM = "android"
    }
}
