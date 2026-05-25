package com.example.soporte.features.auth.data

import android.util.Log
import com.example.soporte.core.network.DataError
import com.example.soporte.core.network.DomainException
import com.example.soporte.core.network.NetworkConfig
import com.example.soporte.features.auth.data.dto.MobileLoginRequestDto
import com.example.soporte.features.auth.data.dto.MobileLoginResponseDto
import com.example.soporte.features.auth.data.dto.OAuthTokenResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.forms.FormDataContent
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.Parameters
import io.ktor.http.contentType

interface AuthRemoteDataSource {
    suspend fun requestOAuthToken(): OAuthTokenResponseDto
    suspend fun login(
        rut: String,
        passwordHash: String,
        authorizationHeader: String,
    ): MobileLoginResponseDto
}

class KtorAuthRemoteDataSource(
    private val httpClient: HttpClient,
) : AuthRemoteDataSource {
    override suspend fun requestOAuthToken(): OAuthTokenResponseDto {
        val basicAuth = NetworkConfig.OAUTH_BASIC_AUTH
        if (basicAuth.isBlank()) {
            Log.e(TAG, "OAUTH_BASIC_AUTH esta vacio. Revisa oauth.basic.auth en local.properties")
            throw DomainException(DataError.Network.Unauthorized)
        }

        Log.d(TAG, "Solicitando token OAuth2")
        return httpClient.post("${NetworkConfig.AUTH_BASE_URL}/token") {
            contentType(ContentType.Application.FormUrlEncoded)
            header(HttpHeaders.Authorization, basicAuth)
            setBody(
                FormDataContent(
                    Parameters.build {
                        append("grant_type", "client_credentials")
                    },
                ),
            )
        }.body()
    }

    override suspend fun login(
        rut: String,
        passwordHash: String,
        authorizationHeader: String,
    ): MobileLoginResponseDto =
        httpClient.post("${NetworkConfig.MOBILE_BASE_URL}/login") {
            Log.d(TAG, "Solicitando login mobile para rut=$rut")
            contentType(ContentType.Application.Json)
            header(HttpHeaders.Authorization, authorizationHeader)
            setBody(
                MobileLoginRequestDto(
                    username = rut,
                    password = passwordHash,
                ),
            )
        }.body()

    private companion object {
        const val TAG = "SoporteAuth"
    }
}
