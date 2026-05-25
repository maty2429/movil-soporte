package com.example.soporte.features.auth.presentation.unlock

import com.example.soporte.core.session.SessionManager
import com.example.soporte.core.session.SessionStatus
import com.example.soporte.core.session.StoredUserSession
import com.example.soporte.core.session.UserSessionStore
import com.example.soporte.features.auth.domain.AuthRepository
import com.example.soporte.features.tickets.domain.model.Technician
import com.example.soporte.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class UnlockViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `password correcto desbloquea usando rut guardado`() = runTest(mainDispatcherRule.testDispatcher) {
        val authRepository = FakeAuthRepository()
        val sessionManager = lockedSessionManager()
        val viewModel = UnlockViewModel(authRepository, sessionManager)
        advanceUntilIdle()

        viewModel.onPasswordChange("clave")
        viewModel.unlockWithPassword()
        advanceUntilIdle()

        assertEquals(listOf("1-9" to "clave"), authRepository.requests)
        assertEquals(SessionStatus.Unlocked, sessionManager.sessionStatus.value)
        assertTrue(viewModel.state.value.isUnlocked)
    }

    @Test
    fun `password incorrecto mantiene bloqueo`() = runTest(mainDispatcherRule.testDispatcher) {
        val authRepository = FakeAuthRepository().apply {
            result = Result.failure(IllegalArgumentException("Credenciales inválidas"))
        }
        val sessionManager = lockedSessionManager()
        val viewModel = UnlockViewModel(authRepository, sessionManager)
        advanceUntilIdle()

        viewModel.onPasswordChange("mala")
        viewModel.unlockWithPassword()
        advanceUntilIdle()

        assertEquals(listOf("1-9" to "mala"), authRepository.requests)
        assertEquals(SessionStatus.Locked, sessionManager.sessionStatus.value)
        assertFalse(viewModel.state.value.isUnlocked)
    }

    @Test
    fun `sin rut guardado cambia a login completo`() = runTest(mainDispatcherRule.testDispatcher) {
        val sessionManager = SessionManager()
        val viewModel = UnlockViewModel(FakeAuthRepository(), sessionManager)
        advanceUntilIdle()

        viewModel.onPasswordChange("clave")
        viewModel.unlockWithPassword()
        advanceUntilIdle()

        assertFalse(viewModel.state.value.hasUser)
        assertEquals(SessionStatus.NoUser, sessionManager.sessionStatus.value)
    }

    @Test
    fun `biometria exitosa desbloquea localmente`() = runTest(mainDispatcherRule.testDispatcher) {
        val sessionManager = lockedSessionManager()
        val viewModel = UnlockViewModel(FakeAuthRepository(), sessionManager)
        advanceUntilIdle()

        viewModel.unlockWithBiometricSuccess()
        advanceUntilIdle()

        assertEquals(SessionStatus.Unlocked, sessionManager.sessionStatus.value)
        assertTrue(viewModel.state.value.isUnlocked)
    }
}

private class FakeAuthRepository : AuthRepository {
    var result: Result<Unit> = Result.success(Unit)
    val requests = mutableListOf<Pair<String, String>>()

    override suspend fun login(rut: String, password: String): Result<Unit> {
        requests += rut to password
        return result
    }
}

private fun lockedSessionManager(): SessionManager =
    SessionManager(
        userSessionStore = InMemoryUserSessionStore(
            StoredUserSession(
                technician = technician(),
                rememberedUntilMillis = 30_000L,
                activeUntilMillis = 0L,
                biometricEnabled = true,
            ),
        ),
        currentTimeMillis = { 10_000L },
    )

private class InMemoryUserSessionStore(
    var storedSession: StoredUserSession? = null,
) : UserSessionStore {
    override fun getSession(): StoredUserSession? = storedSession

    override fun saveSession(session: StoredUserSession) {
        storedSession = session
    }

    override fun clear() {
        storedSession = null
    }
}

private fun technician() = Technician(
    id = 2,
    rut = "1",
    dv = "9",
    fullName = "Tecnico Test",
    typeDescription = "Tecnico de campo",
    supportDepartmentDescription = "Informatica",
)
