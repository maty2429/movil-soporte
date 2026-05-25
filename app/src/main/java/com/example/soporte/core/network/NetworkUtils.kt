package com.example.soporte.core.network

import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.ServerResponseException
import kotlinx.serialization.SerializationException
import kotlin.coroutines.cancellation.CancellationException

suspend inline fun <reified T> safeApiCall(execute: () -> T): Result<T> {
    return try {
        Result.success(execute())
    } catch (e: ClientRequestException) {
        Result.failure(DomainException(DataError.Network.fromStatus(e.response.status.value)))
    } catch (e: ServerResponseException) {
        Result.failure(DomainException(DataError.Network.ServiceUnavailable))
    } catch (e: SerializationException) {
        Result.failure(DomainException(DataError.Network.Serialization))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        // En Ktor 3, IOException se movió, pero podemos capturar Exception genérica 
        // y tratarla como error de red/desconocido si no es una de las anteriores.
        Result.failure(DomainException(DataError.Network.NoInternet))
    }
}
