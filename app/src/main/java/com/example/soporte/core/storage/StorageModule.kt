package com.example.soporte.core.storage

import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val storageModule = module {
    single<AuthTokenStore> { SecureAuthTokenStore(context = androidContext()) }
}
