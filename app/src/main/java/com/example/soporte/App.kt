package com.example.soporte

import android.app.Application
import com.example.soporte.core.network.networkModule
import com.example.soporte.core.notifications.NotificationNavigationCoordinator
import com.example.soporte.core.notifications.NotificationPresenter
import com.example.soporte.core.notifications.NotificationTokenSynchronizer
import com.example.soporte.core.notifications.notificationModule
import com.example.soporte.core.storage.storageModule
import com.example.soporte.di.appModule
import com.example.soporte.features.auth.di.authModule
import com.example.soporte.features.profile.di.profileModule
import com.example.soporte.features.tickets.di.ticketsModule
import com.example.soporte.features.transfers.di.transfersModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class
App : Application() {
    override fun onCreate() {
        super.onCreate()

        val koinApplication = startKoin {
            androidContext(this@App)
            modules(
                appModule,
                networkModule,
                storageModule,
                notificationModule,
                authModule,
                profileModule,
                ticketsModule,
                transfersModule,
            )
        }
        koinApplication.koin.get<NotificationPresenter>().createChannel()
        koinApplication.koin.get<NotificationTokenSynchronizer>().start()
        koinApplication.koin.get<NotificationNavigationCoordinator>().start()
    }
}
