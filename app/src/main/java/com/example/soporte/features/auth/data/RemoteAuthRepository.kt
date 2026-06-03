package com.example.soporte.features.auth.data

import com.example.soporte.core.network.DataError
import com.example.soporte.core.network.DomainException
import com.example.soporte.core.network.safeApiCall
import com.example.soporte.features.auth.domain.AuthRepository
import io.ktor.client.plugins.ClientRequestException
import io.ktor.http.HttpStatusCode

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
            val passwordHash = Md5PasswordHasher.hash(password)
            val authorizationHeader = tokenProvider.getAuthorizationHeader()
            try {
                login(trimmedRut, passwordHash, authorizationHeader)
            } catch (exception: Exception) {
                if (!exception.isUnauthorized()) throw exception

                // El token fue rechazado: lo refrescamos y reintentamos una vez. Si el
                // reintento con un token nuevo sigue dando 401, el problema ya no es el
                // token sino las credenciales del usuario, así que lo informamos como tal.
                try {
                    login(
                        rut = trimmedRut,
                        passwordHash = passwordHash,
                        authorizationHeader = tokenProvider.refreshAuthorizationHeader(authorizationHeader),
                    )
                } catch (retryException: Exception) {
                    if (retryException.isUnauthorized()) {
                        throw DomainException(DataError.Network.InvalidCredentials)
                    }
                    throw retryException
                }
            }
            Unit
        }
    }

    private suspend fun login(rut: String, passwordHash: String, authorizationHeader: String) {
        remoteDataSource.login(
            rut = rut,
            passwordHash = passwordHash,
            authorizationHeader = authorizationHeader,
        )
    }

    private fun Exception.isUnauthorized(): Boolean =
        (this is ClientRequestException && response.status == HttpStatusCode.Unauthorized) ||
            (this is DomainException && error == DataError.Network.Unauthorized)
}
