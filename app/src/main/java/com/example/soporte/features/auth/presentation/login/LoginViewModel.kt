package com.example.soporte.features.auth.presentation.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.soporte.R
import com.example.soporte.core.network.DataError
import com.example.soporte.core.network.DomainException
import com.example.soporte.core.network.UiText
import com.example.soporte.core.network.asUiText
import com.example.soporte.core.session.SessionManager
import com.example.soporte.features.auth.domain.AuthRepository
import com.example.soporte.features.tickets.domain.usecase.GetTechnicianByRutUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(
    private val authRepository: AuthRepository,
    private val getTechnicianByRut: GetTechnicianByRutUseCase,
    private val sessionManager: SessionManager,
) : ViewModel() {

    private val _state = MutableStateFlow(LoginState())
    val state = _state.asStateFlow()

    fun onRutChange(rut: String) {
        _state.update { it.copy(rut = rut, error = null) }
    }

    fun onPasswordChange(password: String) {
        _state.update { it.copy(password = password, error = null) }
    }

    fun login() {
        val currentState = state.value
        val rut = currentState.rut.trim()
        val password = currentState.password
        if (rut.isBlank()) {
            _state.update { 
                it.copy(error = UiText.StringResource(R.string.error_empty_rut)) 
            }
            return
        }
        if (password.isBlank()) {
            _state.update {
                it.copy(error = UiText.StringResource(R.string.error_empty_password))
            }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            authRepository.login(rut, password)
                .onFailure { exception ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = exception.toUiText(),
                        )
                    }
                    return@launch
                }

            getTechnicianByRut(rut)
                .onSuccess { technician ->
                    sessionManager.setTechnician(technician)
                    _state.update {
                        it.copy(
                            isLoading = false,
                            isAuthenticated = true,
                        )
                    }
                }
                .onFailure { exception ->
                    val error = (exception as? DomainException)?.error ?: DataError.Network.Unknown
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = if (error == DataError.Network.NotFound) {
                                UiText.StringResource(R.string.error_no_technician)
                            } else {
                                error.asUiText()
                            },
                        )
                    }
                }
        }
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
