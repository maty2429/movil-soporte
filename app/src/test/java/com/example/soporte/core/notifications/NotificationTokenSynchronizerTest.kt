package com.example.soporte.core.notifications

import com.example.soporte.core.notifications.data.NotificationRepository
import com.example.soporte.core.session.SessionManager
import com.example.soporte.features.tickets.domain.model.Technician
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NotificationTokenSynchronizerTest {
    @Test
    fun `registra al iniciar sesion desactiva al bloquear y registra al desbloquear`() = runTest {
        val sessionManager = SessionManager(currentTimeMillis = { 1_000L })
        val repository = FakeNotificationRepository()
        val store = FakeNotificationTokenStore()
        val synchronizer = synchronizer(sessionManager, repository, store, backgroundScope)

        synchronizer.start()
        runCurrent()

        sessionManager.setTechnician(tokenTechnician())
        runCurrent()
        sessionManager.lockSession()
        runCurrent()
        sessionManager.unlockSession()
        runCurrent()

        assertEquals(
            listOf("register:2:token-1", "deactivate:token-1", "register:2:token-1"),
            repository.requests,
        )
        assertEquals("token-1", store.registeredValue)
    }

    @Test
    fun `rota token desactivando el anterior antes de registrar el nuevo`() = runTest {
        val sessionManager = SessionManager(currentTimeMillis = { 1_000L }).apply {
            setTechnician(tokenTechnician())
        }
        val repository = FakeNotificationRepository()
        val store = FakeNotificationTokenStore()
        val synchronizer = synchronizer(sessionManager, repository, store, backgroundScope)

        synchronizer.start()
        runCurrent()
        synchronizer.onNewToken("token-2")
        runCurrent()

        assertEquals(
            listOf("register:2:token-1", "deactivate:token-1", "register:2:token-2"),
            repository.requests,
        )
        assertEquals("token-2", store.registeredValue)
    }

    @Test
    fun `actualiza actividad al volver a primer plano`() = runTest {
        val sessionManager = SessionManager(currentTimeMillis = { 1_000L }).apply {
            setTechnician(tokenTechnician())
        }
        val repository = FakeNotificationRepository()
        val store = FakeNotificationTokenStore()
        val synchronizer = synchronizer(sessionManager, repository, store, backgroundScope)

        synchronizer.start()
        runCurrent()
        synchronizer.onAppForeground()
        runCurrent()

        assertEquals(
            listOf("register:2:token-1", "register:2:token-1", "activity:token-1"),
            repository.requests,
        )
    }

    private fun synchronizer(
        sessionManager: SessionManager,
        repository: FakeNotificationRepository,
        store: FakeNotificationTokenStore,
        scope: CoroutineScope,
    ) = NotificationTokenSynchronizer(
        sessionManager = sessionManager,
        repository = repository,
        tokenStore = store,
        tokenSource = NotificationTokenSource { Result.success("token-1") },
        scope = scope,
    )
}

private class FakeNotificationRepository : NotificationRepository {
    val requests = mutableListOf<String>()

    override suspend fun registerDevice(technicianId: Int, token: String): Result<Unit> {
        requests += "register:$technicianId:$token"
        return Result.success(Unit)
    }

    override suspend fun deactivateDevice(token: String): Result<Unit> {
        requests += "deactivate:$token"
        return Result.success(Unit)
    }

    override suspend fun updateActivity(token: String): Result<Unit> {
        requests += "activity:$token"
        return Result.success(Unit)
    }
}

private class FakeNotificationTokenStore : NotificationTokenStore {
    var currentValue: String? = null
    var registeredValue: String? = null

    override fun getCurrentToken(): String? = currentValue

    override fun saveCurrentToken(token: String) {
        currentValue = token
    }

    override fun getRegisteredToken(): String? = registeredValue

    override fun saveRegisteredToken(token: String) {
        registeredValue = token
    }

    override fun clearRegisteredToken() {
        registeredValue = null
    }
}

private fun tokenTechnician() = Technician(
    id = 2,
    rut = "1",
    dv = "9",
    fullName = "Tecnico Test",
    typeDescription = "Tecnico de campo",
    supportDepartmentDescription = "Informatica",
)
