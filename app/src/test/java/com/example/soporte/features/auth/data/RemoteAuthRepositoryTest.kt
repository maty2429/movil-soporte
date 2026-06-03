package com.example.soporte.features.auth.data

import com.example.soporte.core.network.DataError
import com.example.soporte.core.network.DomainException
import com.example.soporte.core.storage.AuthTokenStore
import com.example.soporte.core.storage.StoredAuthToken
import com.example.soporte.features.auth.data.dto.MobileLoginResponseDto
import com.example.soporte.features.auth.data.dto.OAuthTokenResponseDto
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RemoteAuthRepositoryTest {
    @Test
    fun `login obtiene bearer y envia password md5`() = runTest {
        val remoteDataSource = RepositoryFakeAuthRemoteDataSource()
        val tokenProvider = OAuthTokenProvider(
            remoteDataSource = remoteDataSource,
            tokenStore = RepositoryInMemoryAuthTokenStore(),
            currentTimeMillis = { 0L },
        )
        val repository = RemoteAuthRepository(
            tokenProvider = tokenProvider,
            remoteDataSource = remoteDataSource,
        )

        val result = repository.login(" 1-9 ", "password")

        assertTrue(result.isSuccess)
        assertEquals(
            listOf(
                LoginRequest(
                    rut = "1-9",
                    passwordHash = "5f4dcc3b5aa765d61d8327deb882cf99",
                    authorizationHeader = "Bearer oauth-token",
                ),
            ),
            remoteDataSource.loginRequests,
        )
    }

    @Test
    fun `login renueva bearer rechazado y reintenta una vez`() = runTest {
        val remoteDataSource = RepositoryFakeAuthRemoteDataSource(
            oauthTokens = ArrayDeque(listOf("replacement-token")),
            rejectedLoginTokens = mutableSetOf("Bearer revoked-token"),
        )
        val tokenStore = RepositoryInMemoryAuthTokenStore(
            StoredAuthToken(
                accessToken = "revoked-token",
                tokenType = "Bearer",
                expiresAtMillis = 120_000L,
            ),
        )
        val tokenProvider = OAuthTokenProvider(
            remoteDataSource = remoteDataSource,
            tokenStore = tokenStore,
            currentTimeMillis = { 0L },
        )
        val repository = RemoteAuthRepository(
            tokenProvider = tokenProvider,
            remoteDataSource = remoteDataSource,
        )

        val result = repository.login("1-9", "password")

        assertTrue(result.isSuccess)
        assertEquals(
            listOf("Bearer revoked-token", "Bearer replacement-token"),
            remoteDataSource.loginRequests.map { it.authorizationHeader },
        )
        assertEquals("replacement-token", tokenStore.getToken()?.accessToken)
    }

    @Test
    fun `login no reintenta mas de una vez si bearer nuevo tambien es rechazado`() = runTest {
        val remoteDataSource = RepositoryFakeAuthRemoteDataSource(
            oauthTokens = ArrayDeque(listOf("replacement-token")),
            rejectedLoginTokens = mutableSetOf("Bearer revoked-token", "Bearer replacement-token"),
        )
        val tokenProvider = OAuthTokenProvider(
            remoteDataSource = remoteDataSource,
            tokenStore = RepositoryInMemoryAuthTokenStore(
                StoredAuthToken(
                    accessToken = "revoked-token",
                    tokenType = "Bearer",
                    expiresAtMillis = 120_000L,
                ),
            ),
            currentTimeMillis = { 0L },
        )
        val repository = RemoteAuthRepository(
            tokenProvider = tokenProvider,
            remoteDataSource = remoteDataSource,
        )

        val result = repository.login("1-9", "password")

        assertTrue(result.isFailure)
        assertEquals(
            DataError.Network.InvalidCredentials,
            (result.exceptionOrNull() as? DomainException)?.error,
        )
        assertEquals(
            listOf("Bearer revoked-token", "Bearer replacement-token"),
            remoteDataSource.loginRequests.map { it.authorizationHeader },
        )
    }
}

private data class LoginRequest(
    val rut: String,
    val passwordHash: String,
    val authorizationHeader: String,
)

private class RepositoryInMemoryAuthTokenStore(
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

private class RepositoryFakeAuthRemoteDataSource(
    private val oauthTokens: ArrayDeque<String> = ArrayDeque(listOf("oauth-token")),
    private val rejectedLoginTokens: MutableSet<String> = mutableSetOf(),
) : AuthRemoteDataSource {
    val loginRequests = mutableListOf<LoginRequest>()

    override suspend fun requestOAuthToken(): OAuthTokenResponseDto =
        OAuthTokenResponseDto(
            accessToken = oauthTokens.removeFirst(),
            tokenType = "Bearer",
            expiresIn = 3_600,
        )

    override suspend fun login(
        rut: String,
        passwordHash: String,
        authorizationHeader: String,
    ): MobileLoginResponseDto {
        loginRequests += LoginRequest(
            rut = rut,
            passwordHash = passwordHash,
            authorizationHeader = authorizationHeader,
        )
        if (rejectedLoginTokens.remove(authorizationHeader)) {
            throw DomainException(DataError.Network.Unauthorized)
        }
        return MobileLoginResponseDto()
    }
}
