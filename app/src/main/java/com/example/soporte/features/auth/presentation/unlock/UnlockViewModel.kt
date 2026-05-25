package com.example.soporte.features.auth.presentation.unlock

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.soporte.R
import com.example.soporte.core.network.DataError
import com.example.soporte.core.network.DomainException
import com.example.soporte.core.network.UiText
import com.example.soporte.core.network.asUiText
import com.example.soporte.core.session.SessionManager
import com.example.soporte.core.session.SessionStatus
import com.example.soporte.features.auth.domain.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class UnlockViewModel(
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager,
) : ViewModel() {
    private val _state = MutableStateFlow(UnlockState())
    val state = _state.asStateFlow()

    init {
        observeSession()
    }

    private fun observeSession() {
        viewModelScope.launch {
            combine(
                sessionManager.technician,
                sessionManager.rut,
                sessionManager.biometricEnabled,
                sessionManager.sessionStatus,
            ) { technician, rut, biometricEnabled, sessionStatus ->
                UnlockState(
                    technician = technician,
                    rut = rut,
                    password = _state.value.password,
                    isLoading = _state.value.isLoading,
                    error = _state.value.error,
                    biometricEnabled = biometricEnabled,
                    isUnlocked = sessionStatus == SessionStatus.Unlocked,
                    hasUser = sessionStatus != SessionStatus.NoUser,
                )
            }.collect { nextState ->
                _state.update { current ->
                    nextState.copy(
                        password = current.password,
                        isLoading = current.isLoading,
                        error = current.error,
                    )
                }
            }
        }
    }

    fun onPasswordChange(password: String) {
        _state.update { it.copy(password = password, error = null) }
    }

    fun unlockWithPassword() {
        val rut = state.value.rut
        val password = state.value.password

        if (rut.isNullOrBlank()) {
            sessionManager.changeUser()
            _state.update { it.copy(hasUser = false) }
            return
        }
        if (password.isBlank()) {
            _state.update { it.copy(error = UiText.StringResource(R.string.error_empty_password)) }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            authRepository.login(rut, password)
                .onSuccess {
                    sessionManager.unlockSession()
                    _state.update {
                        it.copy(
                            password = "",
                            isLoading = false,
                            isUnlocked = true,
                        )
                    }
                }
                .onFailure { exception ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = exception.toUiText(),
                        )
                    }
                }
        }
    }

    fun unlockWithBiometricSuccess() {
        sessionManager.unlockSession()
        _state.update {
            it.copy(
                password = "",
                error = null,
                isUnlocked = true,
            )
        }
    }

    fun onBiometricFailed() {
        _state.update { it.copy(error = UiText.StringResource(R.string.error_invalid_biometric)) }
    }

    fun changeUser() {
        sessionManager.changeUser()
        _state.update { it.copy(hasUser = false) }
    }

    private fun Throwable.toUiText(): UiText {
        val error = (this as? DomainException)?.error
        return when {
            error != null -> error.asUiText()
            message != null -> UiText.DynamicString(message.orEmpty())
            else -> DataError.Network.Unknown.asUiText()
        }
    }
}
