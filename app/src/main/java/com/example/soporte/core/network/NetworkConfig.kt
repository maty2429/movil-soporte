package com.example.soporte.core.network

import com.example.soporte.BuildConfig

object NetworkConfig {
    const val BASE_URL = "https://api.hcsba.cl/soporte/v1"
    const val AUTH_BASE_URL = "https://api.hcsba.cl/oauth2"
    const val MOBILE_BASE_URL = "https://api.hcsba.cl/mobile/1"
    val OAUTH_BASIC_AUTH: String = BuildConfig.OAUTH_BASIC_AUTH
}
