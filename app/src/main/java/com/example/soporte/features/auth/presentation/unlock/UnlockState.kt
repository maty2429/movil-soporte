package com.example.soporte.features.auth.presentation.unlock

import com.example.soporte.core.network.UiText
import com.example.soporte.features.tickets.domain.model.Technician

data class UnlockState(
    val technician: Technician? = null,
    val rut: String? = null,
    val password: String = "",
    val isLoading: Boolean = false,
    val error: UiText? = null,
    val biometricEnabled: Boolean = false,
    val isUnlocked: Boolean = false,
    val hasUser: Boolean = true,
)
