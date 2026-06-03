package com.example.soporte.core.notifications

import android.content.Intent

data class NotificationPayload(
    val type: String,
    val ticketNumber: String,
) {
    fun putInto(intent: Intent) {
        intent.putExtra(EXTRA_NOTIFICATION_TYPE, type)
        intent.putExtra(EXTRA_TICKET_NUMBER, ticketNumber)
    }

    companion object {
        const val EXTRA_NOTIFICATION_TYPE = "tipo_notificacion"
        const val EXTRA_TICKET_NUMBER = "nro_ticket"

        fun from(intent: Intent?): NotificationPayload? =
            from(intent?.extras?.keySet()?.associateWith { intent.extras?.getString(it).orEmpty() }.orEmpty())

        fun from(data: Map<String, String>): NotificationPayload? {
            val ticketNumber = data[EXTRA_TICKET_NUMBER]?.trim().orEmpty()
            if (ticketNumber.isBlank()) return null
            return NotificationPayload(
                type = data[EXTRA_NOTIFICATION_TYPE]?.trim().orEmpty(),
                ticketNumber = ticketNumber,
            )
        }
    }
}
