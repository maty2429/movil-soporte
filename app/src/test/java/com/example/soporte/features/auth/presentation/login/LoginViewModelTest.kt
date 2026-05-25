package com.example.soporte.features.auth.presentation.login

import com.example.soporte.core.network.UiText
import com.example.soporte.R
import com.example.soporte.core.session.SessionManager
import com.example.soporte.features.auth.domain.AuthRepository
import com.example.soporte.features.tickets.FakeTicketsRepository
import com.example.soporte.features.tickets.domain.usecase.GetTechnicianByRutUseCase
import com.example.soporte.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `rut vacio muestra error sin llamar auth`() = runTest(mainDispatcherRule.testDispatcher) {
        val authRepository = FakeAuthRepository()
        val viewModel = viewModel(authRepository = authRepository)

        viewModel.onPasswordChange("clave")
        viewModel.login()
        advanceUntilIdle()

        assertEquals(R.string.error_empty_rut, viewModel.state.value.error.stringResourceId())
        assertEquals(emptyList<Pair<String, String>>(), authRepository.loginRequests)
    }

    @Test
    fun `password vacia muestra error sin llamar auth`() = runTest(mainDispatcherRule.testDispatcher) {
        val authRepository = FakeAuthRepository()
        val viewModel = viewModel(authRepository = authRepository)

        viewModel.onRutChange("1-9")
        viewModel.login()
        advanceUntilIdle()

        assertEquals(R.string.error_empty_password, viewModel.state.value.error.stringResourceId())
        assertEquals(emptyList<Pair<String, String>>(), authRepository.loginRequests)
    }

    @Test
    fun `login correcto autentica y guarda tecnico global`() = runTest(mainDispatcherRule.testDispatcher) {
        val authRepository = FakeAuthRepository()
        val ticketsRepository = FakeTicketsRepository()
        val sessionManager = SessionManager()
        val viewModel = viewModel(
            authRepository = authRepository,
            ticketsRepository = ticketsRepository,
            sessionManager = sessionManager,
        )

        viewModel.onRutChange("1-9")
        viewModel.onPasswordChange("clave")
        viewModel.login()
        advanceUntilIdle()

        assertEquals(listOf("1-9" to "clave"), authRepository.loginRequests)
        assertEquals(listOf("1-9"), ticketsRepository.requestedRut)
        assertTrue(viewModel.state.value.isAuthenticated)
        assertFalse(viewModel.state.value.isLoading)
        assertEquals("Tecnico Test", sessionManager.technician.value?.fullName)
        assertNull(viewModel.state.value.error)
    }

    @Test
    fun `fallo de auth no consulta tecnico`() = runTest(mainDispatcherRule.testDispatcher) {
        val authRepository = FakeAuthRepository().apply {
            result = Result.failure(IllegalArgumentException("Credenciales inválidas"))
        }
        val ticketsRepository = FakeTicketsRepository()
        val viewModel = viewModel(
            authRepository = authRepository,
            ticketsRepository = ticketsRepository,
        )

        viewModel.onRutChange("1-9")
        viewModel.onPasswordChange("clave")
        viewModel.login()
        advanceUntilIdle()

        assertEquals(listOf("1-9" to "clave"), authRepository.loginRequests)
        assertEquals(emptyList<String>(), ticketsRepository.requestedRut)
        assertEquals("Credenciales inválidas", viewModel.state.value.error.dynamicValue())
        assertFalse(viewModel.state.value.isAuthenticated)
    }

    @Test
    fun `fallo al cargar tecnico no autentica`() = runTest(mainDispatcherRule.testDispatcher) {
        val ticketsRepository = FakeTicketsRepository().apply {
            technicianResult = Result.failure(IllegalStateException("tecnico no existe"))
        }
        val viewModel = viewModel(ticketsRepository = ticketsRepository)

        viewModel.onRutChange("1-9")
        viewModel.onPasswordChange("clave")
        viewModel.login()
        advanceUntilIdle()

        assertEquals(listOf("1-9"), ticketsRepository.requestedRut)
        assertFalse(viewModel.state.value.isAuthenticated)
        assertFalse(viewModel.state.value.isLoading)
    }

    private fun viewModel(
        authRepository: FakeAuthRepository = FakeAuthRepository(),
        ticketsRepository: FakeTicketsRepository = FakeTicketsRepository(),
        sessionManager: SessionManager = SessionManager(),
    ) = LoginViewModel(
        authRepository = authRepository,
        getTechnicianByRut = GetTechnicianByRutUseCase(ticketsRepository),
        sessionManager = sessionManager,
    )
}

private class FakeAuthRepository : AuthRepository {
    var result: Result<Unit> = Result.success(Unit)
    val loginRequests = mutableListOf<Pair<String, String>>()

    override suspend fun login(rut: String, password: String): Result<Unit> {
        loginRequests += rut to password
        return result
    }
}

private fun UiText?.dynamicValue(): String? = (this as? UiText.DynamicString)?.value

private fun UiText?.stringResourceId(): Int? = (this as? UiText.StringResource)?.resId
