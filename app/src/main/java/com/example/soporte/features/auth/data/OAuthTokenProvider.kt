package com.example.soporte.features.auth.data

import com.example.soporte.core.storage.AuthTokenStore
import com.example.soporte.core.storage.StoredAuthToken
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class OAuthTokenProvider(
    private val remoteDataSource: AuthRemoteDataSource,
    private val tokenStore: AuthTokenStore,
    private val currentTimeMillis: () -> Long = { System.currentTimeMillis() },
) {
    private val mutex = Mutex()

    suspend fun getAuthorizationHeader(): String = mutex.withLock {
        val nowMillis = currentTimeMillis()
        tokenStore.getToken()
            ?.takeIf { it.isValid(nowMillis) }
            ?.let { return@withLock it.authorizationHeader }

        requestAndSaveToken(nowMillis)
    }

    suspend fun refreshAuthorizationHeader(rejectedAuthorizationHeader: String): String = mutex.withLock {
        val nowMillis = currentTimeMillis()
        tokenStore.getToken()
            ?.takeIf { it.authorizationHeader != rejectedAuthorizationHeader && it.isValid(nowMillis) }
            ?.let { return@withLock it.authorizationHeader }

        tokenStore.clear()
        requestAndSaveToken(nowMillis)
    }

    /**
     * Descarta cualquier token OAuth almacenado. Se llama al cerrar/expirar la sesión del
     * usuario para que el próximo login mintee un client_credentials token limpio y no
     * reutilice uno rancio que el backend pueda rechazar con 401.
     */
    fun clearToken() {
        tokenStore.clear()
    }

    private suspend fun requestAndSaveToken(nowMillis: Long): String {
        val tokenResponse = remoteDataSource.requestOAuthToken()
        val token = StoredAuthToken(
            accessToken = tokenResponse.accessToken,
            tokenType = tokenResponse.tokenType.ifBlank { DEFAULT_TOKEN_TYPE },
            expiresAtMillis = nowMillis + tokenResponse.expiresIn * MILLIS_PER_SECOND,
        )
        tokenStore.saveToken(token)
        return token.authorizationHeader
    }

    private companion object {
        const val DEFAULT_TOKEN_TYPE = "Bearer"
        const val MILLIS_PER_SECOND = 1_000L
    }
}
