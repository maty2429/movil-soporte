package com.example.soporte.features.auth.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class OAuthTokenResponseDto(
    @SerialName("access_token")
    val accessToken: String,
    @SerialName("token_type")
    val tokenType: String = "Bearer",
    @SerialName("expires_in")
    val expiresIn: Long,
    val scope: String? = null,
)

@Serializable
data class MobileLoginRequestDto(
    val username: String,
    val password: String,
)

@Serializable
data class MobileLoginResponseDto(
    val mensaje: String? = null,
    val rut: String? = null,
    val token: String? = null,
)
