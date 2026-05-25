package com.example.soporte.features.auth.data

import com.example.soporte.core.network.safeApiCall
import com.example.soporte.features.auth.domain.AuthRepository

class RemoteAuthRepository(
    private val tokenProvider: OAuthTokenProvider,
    private val remoteDataSource: AuthRemoteDataSource,
) : AuthRepository {
    override suspend fun login(rut: String, password: String): Result<Unit> {
        val trimmedRut = rut.trim()
        if (trimmedRut.isBlank()) {
            return Result.failure(IllegalArgumentException("Ingresa el RUT del técnico"))
        }
        if (password.isBlank()) {
            return Result.failure(IllegalArgumentException("Ingresa tu contraseña"))
        }

        return safeApiCall {
            val authorizationHeader = tokenProvider.getAuthorizationHeader()
            remoteDataSource.login(
                rut = trimmedRut,
                passwordHash = Md5PasswordHasher.hash(password),
                authorizationHeader = authorizationHeader,
            )
            Unit
        }
    }
}
