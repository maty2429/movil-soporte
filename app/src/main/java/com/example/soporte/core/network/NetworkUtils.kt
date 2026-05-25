package com.example.soporte.core.network

import android.util.Log
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.ServerResponseException
import kotlinx.serialization.SerializationException
import java.io.IOException
import javax.net.ssl.SSLException
import kotlin.coroutines.cancellation.CancellationException

suspend inline fun <reified T> safeApiCall(execute: () -> T): Result<T> {
    return try {
        Result.success(execute())
    } catch (e: DomainException) {
        Result.failure(e)
    } catch (e: ClientRequestException) {
        Log.w(API_LOG_TAG, "HTTP ${e.response.status.value} en llamada API", e)
        Result.failure(DomainException(DataError.Network.fromStatus(e.response.status.value)))
    } catch (e: ServerResponseException) {
        Log.e(API_LOG_TAG, "Error ${e.response.status.value} del servidor en llamada API", e)
        Result.failure(DomainException(DataError.Network.ServiceUnavailable))
    } catch (e: HttpRequestTimeoutException) {
        Log.e(API_LOG_TAG, "Timeout en llamada API", e)
        Result.failure(DomainException(DataError.Network.RequestTimeout))
    } catch (e: SerializationException) {
        Log.e(API_LOG_TAG, "Error serializando respuesta API", e)
        Result.failure(DomainException(DataError.Network.Serialization))
    } catch (e: CancellationException) {
        throw e
    } catch (e: SSLException) {
        Log.e(API_LOG_TAG, "Error SSL/TLS en llamada API", e)
        Result.failure(DomainException(DataError.Network.ServiceUnavailable))
    } catch (e: IOException) {
        Log.e(API_LOG_TAG, "Error de conectividad en llamada API", e)
        Result.failure(DomainException(DataError.Network.NoInternet))
    } catch (e: Exception) {
        Log.e(API_LOG_TAG, "Error inesperado en llamada API", e)
        Result.failure(DomainException(DataError.Network.Unknown))
    }
}

const val API_LOG_TAG = "SoporteApi"
