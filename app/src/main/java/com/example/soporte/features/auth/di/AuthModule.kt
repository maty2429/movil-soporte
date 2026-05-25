package com.example.soporte.features.auth.di

import com.example.soporte.features.auth.data.AuthRemoteDataSource
import com.example.soporte.features.auth.data.KtorAuthRemoteDataSource
import com.example.soporte.features.auth.data.OAuthTokenProvider
import com.example.soporte.features.auth.data.RemoteAuthRepository
import com.example.soporte.features.auth.domain.AuthRepository
import com.example.soporte.features.auth.presentation.login.LoginViewModel
import com.example.soporte.features.auth.presentation.unlock.UnlockViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val authModule = module {
    single<AuthRemoteDataSource> { KtorAuthRemoteDataSource(httpClient = get()) }
    single { OAuthTokenProvider(remoteDataSource = get(), tokenStore = get()) }
    single<AuthRepository> {
        RemoteAuthRepository(
            tokenProvider = get(),
            remoteDataSource = get(),
        )
    }
    viewModel {
        LoginViewModel(
            authRepository = get(),
            getTechnicianByRut = get(),
            sessionManager = get(),
        )
    }
    viewModel {
        UnlockViewModel(
            authRepository = get(),
            sessionManager = get(),
        )
    }
}
