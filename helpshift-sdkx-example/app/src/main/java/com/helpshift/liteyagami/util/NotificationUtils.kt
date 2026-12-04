package com.helpshift.liteyagami.util

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat

object NotificationUtils {

    const val SESSION_CLOSE_NOTIFICATION_ID: Int = 1001
    const val PROACTIVE_NOTIFICATION_ID: Int = 1002

    @JvmStatic
    fun showNotification(
        context: Context?, intent: Intent, channelId: String, notificationId: Int,
        title: String, message: String, icon: Int, isAutoCancellable: Boolean) {

        if (context == null) {
            return
        }

        val randomInt: Int = System.currentTimeMillis().toInt() % 1000
        val pendingIntentFlag = if (Build.VERSION.SDK_INT < 23) 0 else PendingIntent.FLAG_IMMUTABLE
        val pendingIntent = PendingIntent.getActivity(
            context, randomInt, intent, pendingIntentFlag
        )

        val builder: NotificationCompat.Builder = NotificationCompat.Builder(context, channelId)
            .setContentTitle(title)
            .setContentText(message)
            .setSmallIcon(icon)
            .setContentIntent(pendingIntent)
            .setAutoCancel(isAutoCancellable)


        val notification: Notification = builder.build()
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(notificationId, notification)

    }
}