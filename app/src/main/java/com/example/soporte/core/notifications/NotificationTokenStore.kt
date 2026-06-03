package com.example.soporte.core.notifications

import android.content.Context

interface NotificationTokenStore {
    fun getCurrentToken(): String?
    fun saveCurrentToken(token: String)
    fun getRegisteredToken(): String?
    fun saveRegisteredToken(token: String)
    fun clearRegisteredToken()
}

class SharedPreferencesNotificationTokenStore(
    context: Context,
) : NotificationTokenStore {
    private val preferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    override fun getCurrentToken(): String? =
        preferences.getString(KEY_CURRENT_TOKEN, null)?.takeIf { it.isNotBlank() }

    override fun saveCurrentToken(token: String) {
        preferences.edit().putString(KEY_CURRENT_TOKEN, token).apply()
    }

    override fun getRegisteredToken(): String? =
        preferences.getString(KEY_REGISTERED_TOKEN, null)?.takeIf { it.isNotBlank() }

    override fun saveRegisteredToken(token: String) {
        preferences.edit().putString(KEY_REGISTERED_TOKEN, token).apply()
    }

    override fun clearRegisteredToken() {
        preferences.edit().remove(KEY_REGISTERED_TOKEN).apply()
    }

    private companion object {
        const val FILE_NAME = "notification_tokens"
        const val KEY_CURRENT_TOKEN = "current_token"
        const val KEY_REGISTERED_TOKEN = "registered_token"
    }
}
