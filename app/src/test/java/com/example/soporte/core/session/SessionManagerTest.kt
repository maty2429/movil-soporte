package com.example.soporte.core.session

import com.example.soporte.features.tickets.domain.model.Technician
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionManagerTest {
    @Test
    fun `setTechnician recuerda usuario por un dia y desbloquea por veinte minutos`() {
        val store = InMemoryUserSessionStore()
        val sessionManager = SessionManager(
            userSessionStore = store,
            currentTimeMillis = { 1_000L },
        )

        sessionManager.setTechnician(technician())

        assertEquals(SessionStatus.Unlocked, sessionManager.sessionStatus.value)
        assertEquals("1-9", sessionManager.rut.value)
        assertEquals(86_401_000L, sessionManager.rememberedUntilMillis.value)
        assertEquals(1_201_000L, sessionManager.activeUntilMillis.value)
        assertEquals(86_401_000L, store.storedSession?.rememberedUntilMillis)
        assertEquals(1_201_000L, store.storedSession?.activeUntilMillis)
    }

    @Test
    fun `restaura sesion vigente desbloqueada`() {
        val store = InMemoryUserSessionStore(
            StoredUserSession(
                technician = technician(),
                rememberedUntilMillis = 30_000L,
                activeUntilMillis = 20_000L,
                biometricEnabled = true,
            ),
        )

        val sessionManager = SessionManager(
            userSessionStore = store,
            currentTimeMillis = { 10_000L },
        )

        assertEquals(SessionStatus.Unlocked, sessionManager.sessionStatus.value)
        assertEquals("Tecnico Test", sessionManager.technician.value?.fullName)
        assertEquals("1-9", sessionManager.rut.value)
        assertTrue(sessionManager.biometricEnabled.value)
    }

    @Test
    fun `restaura usuario recordado bloqueado si vencio sesion activa`() {
        val store = InMemoryUserSessionStore(
            StoredUserSession(
                technician = technician(),
                rememberedUntilMillis = 30_000L,
                activeUntilMillis = 5_000L,
                biometricEnabled = false,
            ),
        )

        val sessionManager = SessionManager(
            userSessionStore = store,
            currentTimeMillis = { 10_000L },
        )

        assertEquals(SessionStatus.Locked, sessionManager.sessionStatus.value)
        assertEquals("Tecnico Test", sessionManager.technician.value?.fullName)
        assertEquals("1-9", sessionManager.rut.value)
    }

    @Test
    fun `limpia usuario cuando vencen las veinticuatro horas`() {
        val store = InMemoryUserSessionStore(
            StoredUserSession(
                technician = technician(),
                rememberedUntilMillis = 10_000L,
                activeUntilMillis = 9_000L,
                biometricEnabled = true,
            ),
        )

        val sessionManager = SessionManager(
            userSessionStore = store,
            currentTimeMillis = { 20_000L },
        )

        assertEquals(SessionStatus.NoUser, sessionManager.sessionStatus.value)
        assertNull(sessionManager.technician.value)
        assertNull(sessionManager.rut.value)
        assertNull(store.storedSession)
    }

    @Test
    fun `lockSession bloquea sin borrar usuario`() {
        val store = InMemoryUserSessionStore()
        val sessionManager = SessionManager(
            userSessionStore = store,
            currentTimeMillis = { 1_000L },
        )
        sessionManager.setTechnician(technician())

        sessionManager.lockSession()

        assertEquals(SessionStatus.Locked, sessionManager.sessionStatus.value)
        assertEquals("Tecnico Test", sessionManager.technician.value?.fullName)
        assertEquals("1-9", sessionManager.rut.value)
        assertEquals(0L, store.storedSession?.activeUntilMillis)
    }

    @Test
    fun `unlockSession reactiva por veinte minutos`() {
        var now = 1_000L
        val store = InMemoryUserSessionStore()
        val sessionManager = SessionManager(
            userSessionStore = store,
            currentTimeMillis = { now },
        )
        sessionManager.setTechnician(technician())
        sessionManager.lockSession()

        now = 2_000L
        sessionManager.unlockSession()

        assertEquals(SessionStatus.Unlocked, sessionManager.sessionStatus.value)
        assertEquals(1_202_000L, sessionManager.activeUntilMillis.value)
        assertEquals(1_202_000L, store.storedSession?.activeUntilMillis)
    }

    @Test
    fun `markActivity renueva sesion activa cuando esta cerca de vencer`() {
        var now = 1_000L
        val store = InMemoryUserSessionStore()
        val sessionManager = SessionManager(
            userSessionStore = store,
            currentTimeMillis = { now },
        )
        sessionManager.setTechnician(technician())

        now = 70_000L
        sessionManager.markActivity()

        assertEquals(1_270_000L, sessionManager.activeUntilMillis.value)
    }

    @Test
    fun `expireIfNeeded bloquea por inactividad sin borrar usuario`() {
        var now = 1_000L
        val store = InMemoryUserSessionStore()
        val sessionManager = SessionManager(
            userSessionStore = store,
            currentTimeMillis = { now },
        )
        sessionManager.setTechnician(technician())

        now = 1_201_001L
        sessionManager.expireIfNeeded()

        assertEquals(SessionStatus.Locked, sessionManager.sessionStatus.value)
        assertEquals("Tecnico Test", sessionManager.technician.value?.fullName)
        assertEquals(0L, store.storedSession?.activeUntilMillis)
    }

    @Test
    fun `changeUser borra usuario y biometria`() {
        val store = InMemoryUserSessionStore()
        val sessionManager = SessionManager(
            userSessionStore = store,
            currentTimeMillis = { 1_000L },
        )
        sessionManager.setTechnician(technician())
        sessionManager.setBiometricEnabled(true)

        sessionManager.changeUser()

        assertEquals(SessionStatus.NoUser, sessionManager.sessionStatus.value)
        assertNull(sessionManager.technician.value)
        assertNull(sessionManager.rut.value)
        assertFalse(sessionManager.biometricEnabled.value)
        assertNull(store.storedSession)
    }
}

private class InMemoryUserSessionStore(
    var storedSession: StoredUserSession? = null,
) : UserSessionStore {
    override fun getSession(): StoredUserSession? = storedSession

    override fun saveSession(session: StoredUserSession) {
        this.storedSession = session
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
