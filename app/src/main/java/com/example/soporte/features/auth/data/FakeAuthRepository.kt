package com.example.soporte.features.auth.data

import com.example.soporte.features.auth.domain.AuthRepository
import kotlinx.coroutines.delay

class FakeAuthRepository : AuthRepository {
    override suspend fun login(rut: String, password: String): Result<Unit> {
        delay(350)

        return when {
            rut.isBlank() -> Result.failure(IllegalArgumentException("Ingresa el RUT del técnico"))
            password.isBlank() -> Result.failure(IllegalArgumentException("Ingresa tu contraseña"))
            else -> Result.success(Unit)
        }
    }
}
