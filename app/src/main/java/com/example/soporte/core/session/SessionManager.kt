package com.example.soporte.core.session

import com.example.soporte.features.tickets.domain.model.Technician
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class SessionStatus {
    NoUser,
    Locked,
    Unlocked,
}

class SessionManager(
    private val userSessionStore: UserSessionStore? = null,
    private val currentTimeMillis: () -> Long = { System.currentTimeMillis() },
    private val onSessionCleared: () -> Unit = {},
) {
    private val restoredSession = restoreValidSession()

    private val _technician = MutableStateFlow(restoredSession?.technician)
    val technician = _technician.asStateFlow()

    private val _rut = MutableStateFlow(restoredSession?.technician?.rutWithDv())
    val rut = _rut.asStateFlow()

    private val _rememberedUntilMillis = MutableStateFlow(restoredSession?.rememberedUntilMillis)
    val rememberedUntilMillis = _rememberedUntilMillis.asStateFlow()

    private val _activeUntilMillis = MutableStateFlow(restoredSession?.activeUntilMillis)
    val activeUntilMillis = _activeUntilMillis.asStateFlow()

    private val _biometricEnabled = MutableStateFlow(restoredSession?.biometricEnabled ?: false)
    val biometricEnabled = _biometricEnabled.asStateFlow()

    private val _sessionStatus = MutableStateFlow(statusFor(restoredSession))
    val sessionStatus = _sessionStatus.asStateFlow()

    private fun restoreValidSession(): StoredUserSession? {
        val now = currentTimeMillis()
        val session = userSessionStore?.getSession() ?: return null
        return if (session.rememberedUntilMillis > now) {
            session
        } else {
            userSessionStore.clear()
            null
        }
    }

    fun setTechnician(technician: Technician) {
        val now = currentTimeMillis()
        val rememberedUntil = now + REMEMBERED_DURATION_MILLIS
        val activeUntil = now + ACTIVE_DURATION_MILLIS
        val previousRut = _rut.value
        val newRut = technician.rutWithDv()
        val biometricEnabled = _biometricEnabled.value && previousRut == newRut

        _technician.value = technician
        _rut.value = newRut
        _rememberedUntilMillis.value = rememberedUntil
        _activeUntilMillis.value = activeUntil
        _biometricEnabled.value = biometricEnabled
        _sessionStatus.value = SessionStatus.Unlocked
        persistSession(
            technician = technician,
            rememberedUntilMillis = rememberedUntil,
            activeUntilMillis = activeUntil,
            biometricEnabled = biometricEnabled,
        )
    }

    fun clearSession() {
        changeUser()
    }

    fun changeUser() {
        _technician.value = null
        _rut.value = null
        _rememberedUntilMillis.value = null
        _activeUntilMillis.value = null
        _biometricEnabled.value = false
        _sessionStatus.value = SessionStatus.NoUser
        userSessionStore?.clear()
        onSessionCleared()
    }

    fun lockSession() {
        expireIfNeeded()
        if (_sessionStatus.value == SessionStatus.NoUser) return

        _activeUntilMillis.value = 0L
        _sessionStatus.value = SessionStatus.Locked
        persistCurrentSession(activeUntilMillis = 0L)
    }

    fun unlockSession() {
        expireIfNeeded()
        if (_sessionStatus.value == SessionStatus.NoUser) return

        val activeUntil = currentTimeMillis() + ACTIVE_DURATION_MILLIS
        _activeUntilMillis.value = activeUntil
        _sessionStatus.value = SessionStatus.Unlocked
        persistCurrentSession(activeUntilMillis = activeUntil)
    }

    fun markActivity() {
        if (_sessionStatus.value != SessionStatus.Unlocked) return
        expireIfNeeded()
        if (_sessionStatus.value != SessionStatus.Unlocked) return

        val now = currentTimeMillis()
        val currentActiveUntil = _activeUntilMillis.value ?: 0L
        if (currentActiveUntil - now > ACTIVITY_REFRESH_THRESHOLD_MILLIS) return

        val activeUntil = now + ACTIVE_DURATION_MILLIS
        _activeUntilMillis.value = activeUntil
        persistCurrentSession(activeUntilMillis = activeUntil)
    }

    fun setBiometricEnabled(enabled: Boolean) {
        if (_sessionStatus.value == SessionStatus.NoUser) return
        _biometricEnabled.value = enabled
        persistCurrentSession(biometricEnabled = enabled)
    }

    fun expireSessionIfNeeded() {
        expireIfNeeded()
    }

    fun expireIfNeeded() {
        val rememberedUntil = _rememberedUntilMillis.value ?: run {
            changeUser()
            return
        }
        val now = currentTimeMillis()
        when {
            rememberedUntil <= now -> changeUser()
            (_activeUntilMillis.value ?: 0L) <= now -> {
                _activeUntilMillis.value = 0L
                _sessionStatus.value = SessionStatus.Locked
                persistCurrentSession(activeUntilMillis = 0L)
            }
            else -> _sessionStatus.value = SessionStatus.Unlocked
        }
    }

    private fun statusFor(session: StoredUserSession?): SessionStatus {
        val now = currentTimeMillis()
        return when {
            session == null -> SessionStatus.NoUser
            session.rememberedUntilMillis <= now -> SessionStatus.NoUser
            session.activeUntilMillis > now -> SessionStatus.Unlocked
            else -> SessionStatus.Locked
        }
    }

    private fun persistCurrentSession(
        activeUntilMillis: Long = _activeUntilMillis.value ?: 0L,
        biometricEnabled: Boolean = _biometricEnabled.value,
    ) {
        val technician = _technician.value ?: return
        val rememberedUntil = _rememberedUntilMillis.value ?: return
        persistSession(
            technician = technician,
            rememberedUntilMillis = rememberedUntil,
            activeUntilMillis = activeUntilMillis,
            biometricEnabled = biometricEnabled,
        )
    }

    private fun persistSession(
        technician: Technician,
        rememberedUntilMillis: Long,
        activeUntilMillis: Long,
        biometricEnabled: Boolean,
    ) {
        userSessionStore?.saveSession(
            StoredUserSession(
                technician = technician,
                rememberedUntilMillis = rememberedUntilMillis,
                activeUntilMillis = activeUntilMillis,
                biometricEnabled = biometricEnabled,
            ),
        )
    }

    private fun Technician.rutWithDv(): String? {
        val rutValue = rut?.trim().orEmpty()
        val dvValue = dv?.trim().orEmpty()
        return when {
            rutValue.isBlank() -> null
            dvValue.isBlank() -> rutValue
            rutValue.endsWith("-$dvValue", ignoreCase = true) -> rutValue
            else -> "$rutValue-$dvValue"
        }
    }

    private companion object {
        const val REMEMBERED_DURATION_MILLIS = 24L * 60L * 60L * 1_000L
        const val ACTIVE_DURATION_MILLIS = 20L * 60L * 1_000L
        const val ACTIVITY_REFRESH_THRESHOLD_MILLIS = 19L * 60L * 1_000L
    }
}
