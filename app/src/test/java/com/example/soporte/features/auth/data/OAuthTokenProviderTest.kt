package com.example.soporte.features.auth.data

import com.example.soporte.core.storage.AuthTokenStore
import com.example.soporte.core.storage.StoredAuthToken
import com.example.soporte.features.auth.data.dto.MobileLoginResponseDto
import com.example.soporte.features.auth.data.dto.OAuthTokenResponseDto
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class OAuthTokenProviderTest {
    @Test
    fun `reutiliza token vigente`() = runTest {
        val remoteDataSource = FakeAuthRemoteDataSource()
        val tokenStore = InMemoryAuthTokenStore(
            StoredAuthToken(
                accessToken = "cached-token",
                tokenType = "Bearer",
                expiresAtMillis = 120_000L,
            ),
        )
        val provider = OAuthTokenProvider(
            remoteDataSource = remoteDataSource,
            tokenStore = tokenStore,
            currentTimeMillis = { 0L },
        )

        val header = provider.getAuthorizationHeader()

        assertEquals("Bearer cached-token", header)
        assertEquals(0, remoteDataSource.oauthRequests)
    }

    @Test
    fun `renueva token expirado y lo guarda`() = runTest {
        val remoteDataSource = FakeAuthRemoteDataSource(
            tokenResponse = OAuthTokenResponseDto(
                accessToken = "new-token",
                tokenType = "Bearer",
                expiresIn = 3_600,
            ),
        )
        val tokenStore = InMemoryAuthTokenStore(
            StoredAuthToken(
                accessToken = "expired-token",
                tokenType = "Bearer",
                expiresAtMillis = 10_000L,
            ),
        )
        val provider = OAuthTokenProvider(
            remoteDataSource = remoteDataSource,
            tokenStore = tokenStore,
            currentTimeMillis = { 20_000L },
        )

        val header = provider.getAuthorizationHeader()

        assertEquals("Bearer new-token", header)
        assertEquals(1, remoteDataSource.oauthRequests)
        assertEquals("new-token", tokenStore.getToken()?.accessToken)
        assertEquals(3_620_000L, tokenStore.getToken()?.expiresAtMillis)
    }
}

private class InMemoryAuthTokenStore(
    private var token: StoredAuthToken? = null,
) : AuthTokenStore {
    override fun getToken(): StoredAuthToken? = token

    override fun saveToken(token: StoredAuthToken) {
        this.token = token
    }

    override fun clear() {
        token = null
    }
}

private class FakeAuthRemoteDataSource(
    private val tokenResponse: OAuthTokenResponseDto = OAuthTokenResponseDto(
        accessToken = "remote-token",
        tokenType = "Bearer",
        expiresIn = 3_600,
    ),
) : AuthRemoteDataSource {
    var oauthRequests = 0

    override suspend fun requestOAuthToken(): OAuthTokenResponseDto {
        oauthRequests += 1
        return tokenResponse
    }

    override suspend fun login(
        rut: String,
        passwordHash: String,
        authorizationHeader: String,
    ): MobileLoginResponseDto = MobileLoginResponseDto()
}
