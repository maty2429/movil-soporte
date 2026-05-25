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

        val tokenResponse = remoteDataSource.requestOAuthToken()
        val token = StoredAuthToken(
            accessToken = tokenResponse.accessToken,
            tokenType = tokenResponse.tokenType.ifBlank { DEFAULT_TOKEN_TYPE },
            expiresAtMillis = nowMillis + tokenResponse.expiresIn * MILLIS_PER_SECOND,
        )
        tokenStore.saveToken(token)
        token.authorizationHeader
    }

    private companion object {
        const val DEFAULT_TOKEN_TYPE = "Bearer"
        const val MILLIS_PER_SECOND = 1_000L
    }
}
