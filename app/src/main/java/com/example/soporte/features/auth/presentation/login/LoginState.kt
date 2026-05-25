package com.example.soporte.features.auth.presentation.login

import com.example.soporte.core.network.UiText

data class LoginState(
    val rut: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: UiText? = null,
    val isAuthenticated: Boolean = false,
)
