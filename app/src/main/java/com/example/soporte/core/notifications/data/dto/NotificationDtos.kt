package com.example.soporte.core.notifications.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RegisterNotificationDeviceRequestDto(
    @SerialName("id_tecnico")
    val technicianId: Int,
    val token: String,
    val plataforma: String,
)

@Serializable
data class DeactivateNotificationDeviceRequestDto(
    val token: String,
)
