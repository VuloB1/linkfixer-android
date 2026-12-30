package com.freebuff.linkfix

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent

/** Small heads-up notification that says the link was fixed. It clears itself after a few seconds. */
object Notifier {
    private const val CHANNEL_ID = "converted_links"

    fun ensureChannel(context: Context) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Enlaces arreglados",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Avisa cuando un link se arregló para Discord."
            enableVibration(true)
        }
        nm.createNotificationChannel(channel)
    }

    fun notifyResult(context: Context, ok: Boolean, platform: String?, text: String) {
        ensureChannel(context)
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val pi = PendingIntent.getActivity(
            context, 0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val title = if (ok) {
            if (platform != null) "Link arreglado ($platform)" else "Link arreglado"
        } else {
            "No se pudo arreglar"
        }
        val notification = Notification.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notify)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(Notification.BigTextStyle().bigText(text))
            .setPriority(Notification.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setTimeoutAfter(8000)
            .setContentIntent(pi)
            .build()
        try {
            nm.notify(1001, notification)
        } catch (e: SecurityException) {
            // The user did not give notification permission.
        }
    }
}
