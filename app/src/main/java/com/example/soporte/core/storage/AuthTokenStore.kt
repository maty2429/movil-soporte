package com.example.soporte.core.storage

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

data class StoredAuthToken(
    val accessToken: String,
    val tokenType: String,
    val expiresAtMillis: Long,
) {
    val authorizationHeader: String
        get() = "$tokenType $accessToken"

    fun isValid(nowMillis: Long, refreshMarginMillis: Long = DEFAULT_REFRESH_MARGIN_MILLIS): Boolean =
        accessToken.isNotBlank() && tokenType.isNotBlank() && expiresAtMillis - refreshMarginMillis > nowMillis

    companion object {
        const val DEFAULT_REFRESH_MARGIN_MILLIS = 60_000L
    }
}

interface AuthTokenStore {
    fun getToken(): StoredAuthToken?
    fun saveToken(token: StoredAuthToken)
    fun clear()
}

class SecureAuthTokenStore(
    context: Context,
) : AuthTokenStore {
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

    override fun getToken(): StoredAuthToken? {
        val accessToken = preferences.getString(KEY_ACCESS_TOKEN, null).orEmpty()
        val tokenType = preferences.getString(KEY_TOKEN_TYPE, null).orEmpty()
        val expiresAtMillis = preferences.getLong(KEY_EXPIRES_AT, 0L)

        return StoredAuthToken(
            accessToken = accessToken,
            tokenType = tokenType,
            expiresAtMillis = expiresAtMillis,
        ).takeIf { it.accessToken.isNotBlank() && it.tokenType.isNotBlank() && it.expiresAtMillis > 0L }
    }

    override fun saveToken(token: StoredAuthToken) {
        preferences.edit()
            .putString(KEY_ACCESS_TOKEN, token.accessToken)
            .putString(KEY_TOKEN_TYPE, token.tokenType)
            .putLong(KEY_EXPIRES_AT, token.expiresAtMillis)
            .apply()
    }

    override fun clear() {
        preferences.edit().clear().apply()
    }

    private companion object {
        const val FILE_NAME = "auth_tokens"
        const val KEY_ACCESS_TOKEN = "access_token"
        const val KEY_TOKEN_TYPE = "token_type"
        const val KEY_EXPIRES_AT = "expires_at"
    }
}
