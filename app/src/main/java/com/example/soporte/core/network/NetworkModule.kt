package com.example.soporte.core.network

import com.example.soporte.features.auth.data.OAuthTokenProvider
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.dsl.module

val networkModule = module {
    single {
        Json {
            ignoreUnknownKeys = true
            isLenient = true
        }
    }

    single {
        val client = HttpClient(Android) {
            expectSuccess = true

            install(ContentNegotiation) {
                json(get())
            }
            install(HttpTimeout) {
                requestTimeoutMillis = 15_000
                connectTimeoutMillis = 10_000
                socketTimeoutMillis = 15_000
            }
        }

        // Auto-reparación del token OAuth ante 401 en llamadas de datos. El proveedor del token se
        // resuelve de forma diferida (en tiempo de request) para evitar un ciclo de dependencias,
        // ya que OAuthTokenProvider depende a su vez de este HttpClient.
        client.installTokenRefreshOn401 { rejectedHeader ->
            get<OAuthTokenProvider>().refreshAuthorizationHeader(rejectedHeader)
        }

        client
    }
}
