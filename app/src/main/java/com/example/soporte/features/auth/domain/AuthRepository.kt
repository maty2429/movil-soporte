package com.example.soporte.features.auth.domain

interface AuthRepository {
    suspend fun login(rut: String, password: String): Result<Unit>
}
