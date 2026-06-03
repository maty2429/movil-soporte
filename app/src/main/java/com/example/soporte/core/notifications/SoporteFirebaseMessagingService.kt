package com.example.soporte.core.notifications

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import org.koin.android.ext.android.inject

class SoporteFirebaseMessagingService : FirebaseMessagingService() {
    private val tokenSynchronizer: NotificationTokenSynchronizer by inject()
    private val notificationPresenter: NotificationPresenter by inject()

    override fun onNewToken(token: String) {
        tokenSynchronizer.onNewToken(token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val payload = NotificationPayload.from(message.data) ?: return
        notificationPresenter.showNotification(
            payload = payload,
            title = message.notification?.title,
            body = message.notification?.body,
        )
    }
}
