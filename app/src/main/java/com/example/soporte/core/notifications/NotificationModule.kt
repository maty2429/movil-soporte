package com.example.soporte.core.notifications

import com.example.soporte.core.notifications.data.NotificationApi
import com.example.soporte.core.notifications.data.NotificationRepository
import com.example.soporte.core.notifications.data.RemoteNotificationRepository
import com.example.soporte.features.tickets.domain.repository.TicketsRepository
import com.example.soporte.features.transfers.domain.repository.TransfersRepository
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val notificationModule = module {
    single { NotificationPermissionManager(context = androidContext()) }
    single { NotificationPresenter(context = androidContext(), permissionManager = get()) }
    single<NotificationTokenStore> { SharedPreferencesNotificationTokenStore(context = androidContext()) }
    single<NotificationTokenSource> { FirebaseNotificationTokenSource() }
    single { NotificationApi(httpClient = get(), tokenProvider = get()) }
    single<NotificationRepository> { RemoteNotificationRepository(api = get()) }
    single {
        NotificationTokenSynchronizer(
            sessionManager = get(),
            repository = get(),
            tokenStore = get(),
            tokenSource = get(),
        )
    }
    single {
        NotificationDestinationResolver(
            getTicketByNumber = get<TicketsRepository>()::getTicketByNumber,
            getReceivedTransfers = get<TransfersRepository>()::getReceivedTransfers,
        )
    }
    single {
        NotificationNavigationCoordinator(
            sessionManager = get(),
            resolver = get(),
        )
    }
}
