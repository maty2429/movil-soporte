package com.example.soporte.core.session

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.example.soporte.features.tickets.domain.model.Technician

data class StoredUserSession(
    val technician: Technician,
    val rememberedUntilMillis: Long,
    val activeUntilMillis: Long,
    val biometricEnabled: Boolean,
)

interface UserSessionStore {
    fun getSession(): StoredUserSession?
    fun saveSession(session: StoredUserSession)
    fun clear()
}

class SecureUserSessionStore(
    context: Context,
) : UserSessionStore {
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val preferences = EncryptedSharedPreferences.create(
        context,
        FILE_NAME,
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
    )

    override fun getSession(): StoredUserSession? {
        val technicianId = preferences.getInt(KEY_TECHNICIAN_ID, NO_TECHNICIAN_ID)
            .takeIf { it != NO_TECHNICIAN_ID }
        val rut = preferences.getString(KEY_RUT, null)
        val rememberedUntilMillis = preferences.getLong(KEY_REMEMBERED_UNTIL, 0L)
            .takeIf { it > 0L }
            ?: preferences.getLong(KEY_LEGACY_EXPIRES_AT, 0L)
        val activeUntilMillis = preferences.getLong(KEY_ACTIVE_UNTIL, 0L)

        if (technicianId == null || rut.isNullOrBlank() || rememberedUntilMillis <= 0L) {
            return null
        }

        return StoredUserSession(
            technician = Technician(
                id = technicianId,
                rut = rut,
                dv = preferences.getString(KEY_DV, null),
                fullName = preferences.getString(KEY_FULL_NAME, null),
                typeDescription = preferences.getString(KEY_TYPE_DESCRIPTION, null),
                supportDepartmentDescription = preferences.getString(KEY_SUPPORT_DEPARTMENT_DESCRIPTION, null),
                isActive = preferences.getBoolean(KEY_IS_ACTIVE, true),
                shiftName = preferences.getString(KEY_SHIFT_NAME, null),
            ),
            rememberedUntilMillis = rememberedUntilMillis,
            activeUntilMillis = activeUntilMillis,
            biometricEnabled = preferences.getBoolean(KEY_BIOMETRIC_ENABLED, false),
        )
    }

    override fun saveSession(session: StoredUserSession) {
        val technician = session.technician
        preferences.edit()
            .putInt(KEY_TECHNICIAN_ID, technician.id ?: NO_TECHNICIAN_ID)
            .putString(KEY_RUT, technician.rut.orEmpty())
            .putString(KEY_DV, technician.dv)
            .putString(KEY_FULL_NAME, technician.fullName)
            .putString(KEY_TYPE_DESCRIPTION, technician.typeDescription)
            .putString(KEY_SUPPORT_DEPARTMENT_DESCRIPTION, technician.supportDepartmentDescription)
            .putBoolean(KEY_IS_ACTIVE, technician.isActive ?: true)
            .putString(KEY_SHIFT_NAME, technician.shiftName)
            .putLong(KEY_REMEMBERED_UNTIL, session.rememberedUntilMillis)
            .putLong(KEY_ACTIVE_UNTIL, session.activeUntilMillis)
            .putBoolean(KEY_BIOMETRIC_ENABLED, session.biometricEnabled)
            .apply()
    }

    override fun clear() {
        preferences.edit().clear().apply()
    }

    private companion object {
        const val FILE_NAME = "user_session"
        const val NO_TECHNICIAN_ID = -1
        const val KEY_TECHNICIAN_ID = "technician_id"
        const val KEY_RUT = "rut"
        const val KEY_DV = "dv"
        const val KEY_FULL_NAME = "full_name"
        const val KEY_TYPE_DESCRIPTION = "type_description"
        const val KEY_SUPPORT_DEPARTMENT_DESCRIPTION = "support_department_description"
        const val KEY_IS_ACTIVE = "is_active"
        const val KEY_SHIFT_NAME = "shift_name"
        const val KEY_REMEMBERED_UNTIL = "remembered_until"
        const val KEY_ACTIVE_UNTIL = "active_until"
        const val KEY_BIOMETRIC_ENABLED = "biometric_enabled"
        const val KEY_LEGACY_EXPIRES_AT = "expires_at"
    }
}
