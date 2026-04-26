package com.vastausf.capture

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CaptureNotifications @Inject constructor(
    @param:ApplicationContext
    private val context: Context,
    private val notificationManager: NotificationManager,
) {
    fun ensureChannel() {
        val notificationChannel = NotificationChannel(
            CHANNEL_ID,
            "Screen capture",
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = "Kust is capturing the screen"

            setShowBadge(false)
        }

        notificationManager.createNotificationChannel(notificationChannel)
    }

    fun buildNotification() = NotificationCompat.Builder(context, CHANNEL_ID)
        .setContentTitle("Kust")
        .setContentText("Capturing screen")
        .setSmallIcon(android.R.drawable.ic_menu_view)
        .setOngoing(true)
        .setCategory(NotificationCompat.CATEGORY_SERVICE)
        .setVisibility(NotificationCompat.VISIBILITY_SECRET)
        .build()

    companion object {
        const val NOTIFICATION_ID = 1
        private const val CHANNEL_ID = "capture"
    }
}
