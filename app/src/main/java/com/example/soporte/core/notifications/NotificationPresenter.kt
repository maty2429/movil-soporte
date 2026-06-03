package com.example.soporte.core.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.soporte.MainActivity
import com.example.soporte.R

class NotificationPresenter(
    context: Context,
    private val permissionManager: NotificationPermissionManager,
) {
    private val applicationContext = context.applicationContext

    fun createChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val channel = NotificationChannel(
            applicationContext.getString(R.string.notification_channel_id),
            applicationContext.getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = applicationContext.getString(R.string.notification_channel_description)
        }

        applicationContext
            .getSystemService(NotificationManager::class.java)
            .createNotificationChannel(channel)
    }

    fun showNotification(
        payload: NotificationPayload,
        title: String?,
        body: String?,
    ) {
        if (!permissionManager.canPostNotifications()) return

        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            payload.putInto(this)
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            payload.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(
            applicationContext,
            applicationContext.getString(R.string.notification_channel_id),
        )
            .setSmallIcon(R.drawable.ic_stat_notification)
            .setContentTitle(title ?: applicationContext.getString(R.string.notification_fallback_title))
            .setContentText(body ?: applicationContext.getString(R.string.notification_fallback_body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(applicationContext)
            .notify(payload.hashCode(), notification)
    }
}
