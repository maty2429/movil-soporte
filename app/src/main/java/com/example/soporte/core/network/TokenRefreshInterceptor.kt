package com.example.soporte.core.network

import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpSend
import io.ktor.client.plugins.plugin
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode

/**
 * Auto-reparación del token OAuth (client_credentials, token de máquina): si una llamada de datos
 * recibe 401 (token vencido o rechazado por el servidor), se refresca el token y se reintenta la
 * petición una sola vez, de forma transparente, para que la app no se rompa ni deje al usuario
 * atascado.
 *
 * Se excluyen los endpoints de autenticación:
 *  - `/token`: mintea el propio token (usa Basic auth).
 *  - `/login`: maneja su propio 401 (refresco + distinción de credenciales inválidas).
 *
 * @param refreshToken recibe el header `Authorization` rechazado y devuelve uno nuevo. Se invoca de
 *   forma diferida (en tiempo de request), lo que permite resolver el proveedor del token sin un
 *   ciclo de dependencias en la construcción del [HttpClient].
 */
fun HttpClient.installTokenRefreshOn401(
    refreshToken: suspend (rejectedHeader: String) -> String,
) {
    plugin(HttpSend).intercept { request ->
        val originalCall = execute(request)
        val path = request.url.build().encodedPath
        val isAuthEndpoint = path.endsWith("/token") || path.endsWith("/login")
        if (originalCall.response.status != HttpStatusCode.Unauthorized || isAuthEndpoint) {
            return@intercept originalCall
        }

        val rejectedHeader = request.headers[HttpHeaders.Authorization].orEmpty()
        val refreshedHeader = refreshToken(rejectedHeader)
        request.headers.remove(HttpHeaders.Authorization)
        request.headers.append(HttpHeaders.Authorization, refreshedHeader)
        execute(request)
    }
}
