package com.example.soporte.core.notifications

import com.google.firebase.messaging.FirebaseMessaging
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

fun interface NotificationTokenSource {
    suspend fun getCurrentToken(): Result<String>
}

class FirebaseNotificationTokenSource : NotificationTokenSource {
    override suspend fun getCurrentToken(): Result<String> =
        suspendCoroutine { continuation ->
            FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
                val token = if (task.isSuccessful) {
                    task.result?.takeIf { it.isNotBlank() }
                } else {
                    null
                }
                continuation.resume(
                    if (token != null) {
                        Result.success(token)
                    } else {
                        Result.failure(task.exception ?: IllegalStateException("FCM no entregó un token"))
                    },
                )
            }
        }
}
