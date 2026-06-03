package com.example.soporte.core.network

import com.example.soporte.R

sealed interface DataError {
    sealed interface Network : DataError {
        object ServiceUnavailable : Network
        object Unauthorized : Network
        object InvalidCredentials : Network
        object Forbidden : Network
        object NotFound : Network
        object RequestTimeout : Network
        object NoInternet : Network
        object Unknown : Network
        object Serialization : Network

        companion object {
            fun fromStatus(code: Int): Network {
                return when (code) {
                    401 -> Unauthorized
                    403 -> Forbidden
                    404 -> NotFound
                    408 -> RequestTimeout
                    in 500..599 -> ServiceUnavailable
                    else -> Unknown
                }
            }
        }
    }
}

class DomainException(val error: DataError) : Exception()

fun DataError.asUiText(): UiText {
    return when (this) {
        DataError.Network.NoInternet -> UiText.StringResource(R.string.error_no_internet)
        DataError.Network.ServiceUnavailable -> UiText.StringResource(R.string.error_service_unavailable)
        DataError.Network.Unauthorized -> UiText.StringResource(R.string.error_unauthorized)
        DataError.Network.InvalidCredentials -> UiText.StringResource(R.string.error_invalid_credentials)
        DataError.Network.Forbidden -> UiText.StringResource(R.string.error_unknown)
        DataError.Network.NotFound -> UiText.StringResource(R.string.error_not_found)
        DataError.Network.RequestTimeout -> UiText.StringResource(R.string.error_request_timeout)
        DataError.Network.Serialization -> UiText.StringResource(R.string.error_serialization)
        else -> UiText.StringResource(R.string.error_unknown)
    }
}
