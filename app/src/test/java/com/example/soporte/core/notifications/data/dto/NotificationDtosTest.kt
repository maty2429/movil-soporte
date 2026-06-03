package com.example.soporte.core.notifications.data.dto

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class NotificationDtosTest {
    @Test
    fun `registro serializa plataforma android`() {
        val body = Json.encodeToString(
            RegisterNotificationDeviceRequestDto(
                technicianId = 2,
                token = "fcm-token",
                plataforma = "android",
            ),
        )

        assertEquals(
            """{"id_tecnico":2,"token":"fcm-token","plataforma":"android"}""",
            body,
        )
    }
}
