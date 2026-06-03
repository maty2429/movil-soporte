package com.example.soporte.core.notifications.data

import com.example.soporte.core.network.safeApiCall

interface NotificationRepository {
    suspend fun registerDevice(technicianId: Int, token: String): Result<Unit>
    suspend fun deactivateDevice(token: String): Result<Unit>
    suspend fun updateActivity(token: String): Result<Unit>
}

class RemoteNotificationRepository(
    private val api: NotificationApi,
) : NotificationRepository {
    override suspend fun registerDevice(technicianId: Int, token: String): Result<Unit> =
        safeApiCall { api.registerDevice(technicianId, token) }

    override suspend fun deactivateDevice(token: String): Result<Unit> =
        safeApiCall { api.deactivateDevice(token) }

    override suspend fun updateActivity(token: String): Result<Unit> =
        safeApiCall { api.updateActivity(token) }
}
