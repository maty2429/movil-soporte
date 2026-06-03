package com.example.soporte.di

import com.example.soporte.core.session.SessionManager
import com.example.soporte.core.session.SecureUserSessionStore
import com.example.soporte.core.session.UserSessionStore
import com.example.soporte.features.auth.data.OAuthTokenProvider
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val appModule = module {
    single<UserSessionStore> { SecureUserSessionStore(context = androidContext()) }
    single {
        SessionManager(
            userSessionStore = get(),
            onSessionCleared = { get<OAuthTokenProvider>().clearToken() },
        )
    }
}
