package com.helpshift.liteyagami.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.annotation.RequiresApi

fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText("label", text);
    clipboard.setPrimaryClip(clip)
    Toast.makeText(context, "Copied to Clipboard", Toast.LENGTH_SHORT).show()
}

@RequiresApi(api = Build.VERSION_CODES.O)
fun createChannel(context: Context, channelId: String, soundResId: Int, description: String) {
    val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    if (notificationManager.getNotificationChannel(channelId) != null) return

    val channel = NotificationChannel(channelId, channelId, NotificationManager.IMPORTANCE_DEFAULT).apply {
            this.description = description
            val soundUri: Uri? = getNotificationSoundUri(context, soundResId)
            soundUri?.let {
                setSound(soundUri, AudioAttributes.Builder().build())
            }
        }
    notificationManager.createNotificationChannel(channel)
}

fun getNotificationSoundUri(context: Context, notificationSoundId: Int): Uri? {
    if (notificationSoundId == 0) return null
    return Uri.parse("android.resource://" + context.packageName + "/" + notificationSoundId)
}