package com.example.soporte.core.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TokenRefreshInterceptorTest {

    @Test
    fun `ante 401 en datos refresca el token y reintenta una vez`() = runTest {
        var refreshCalls = 0
        val seenAuthHeaders = mutableListOf<String?>()
        val engine = MockEngine { request ->
            seenAuthHeaders += request.headers[HttpHeaders.Authorization]
            if (request.headers[HttpHeaders.Authorization] == "Bearer fresh") {
                respond("ok", HttpStatusCode.OK)
            } else {
                respond("", HttpStatusCode.Unauthorized)
            }
        }
        val client = HttpClient(engine) { expectSuccess = true }
        client.installTokenRefreshOn401 { rejected ->
            refreshCalls++
            assertEquals("Bearer stale", rejected)
            "Bearer fresh"
        }

        val response = client.get("https://api.example.com/tickets/") {
            header(HttpHeaders.Authorization, "Bearer stale")
        }

        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals(1, refreshCalls)
        assertEquals(listOf("Bearer stale", "Bearer fresh"), seenAuthHeaders)
    }

    @Test
    fun `no refresca ni reintenta en el endpoint de login`() = runTest {
        var refreshCalls = 0
        var attempts = 0
        val engine = MockEngine {
            attempts++
            respond("", HttpStatusCode.Unauthorized)
        }
        val client = HttpClient(engine) { expectSuccess = true }
        client.installTokenRefreshOn401 {
            refreshCalls++
            "Bearer fresh"
        }

        var caught: ClientRequestException? = null
        try {
            client.post("https://api.example.com/login") {
                header(HttpHeaders.Authorization, "Bearer x")
            }
        } catch (exception: ClientRequestException) {
            caught = exception
        }

        assertTrue(caught != null)
        assertEquals(HttpStatusCode.Unauthorized, caught!!.response.status)
        assertEquals(0, refreshCalls)
        assertEquals(1, attempts)
    }

    @Test
    fun `si el 401 persiste tras refrescar reintenta solo una vez`() = runTest {
        var attempts = 0
        var refreshCalls = 0
        val engine = MockEngine {
            attempts++
            respond("", HttpStatusCode.Unauthorized)
        }
        val client = HttpClient(engine) { expectSuccess = true }
        client.installTokenRefreshOn401 {
            refreshCalls++
            "Bearer fresh"
        }

        var caught: ClientRequestException? = null
        try {
            client.get("https://api.example.com/tickets/") {
                header(HttpHeaders.Authorization, "Bearer stale")
            }
        } catch (exception: ClientRequestException) {
            caught = exception
        }

        assertTrue(caught != null)
        assertEquals(2, attempts)
        assertEquals(1, refreshCalls)
    }
}
