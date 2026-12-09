package com.example.collectiontracker.work

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.collectiontracker.MainActivity
import com.example.collectiontracker.R
import com.example.collectiontracker.ui.util.formatValue

/** Weekly summary notification. */
object SummaryNotification {

    const val CHANNEL_ID = "weekly_summary"
    private const val NOTIFICATION_ID = 1001

    /** Users can turn channels on/off separately in system settings */
    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Weekly summary",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "A weekly overview of your collection's size and value"
            }
            context.getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }
    }

    /** Below Android 13 no runtime permission is needed, from 13 it must be granted */
    fun canPost(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED

    /** The notification's title and text. A pure function */
    fun summaryText(itemCount: Int, totalValue: Double): Pair<String, String> = when (itemCount) {
        0 -> "Your collection is empty" to
                "Add your first item and start tracking its value."
        1 -> "1 item in your collection" to
                "Total value: ${formatValue(totalValue)}. Open the app to add more!"
        else -> "$itemCount items in your collection" to
                "Total value: ${formatValue(totalValue)}. Open the app and shake for a random pick!"
    }

    /** Builds and posts the notification. Does nothing if permission is missing. */
    fun show(context: Context, itemCount: Int, totalValue: Double) {
        // Explicit check right before notify
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) return

        val (title, text) = summaryText(itemCount, totalValue)// destructure the Pair

        // Tapping the notification opens the app
        val openAppIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        // Lock Screen shows no values
        val publicVersion = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Weekly collection summary")
            .setContentText("Unlock to see your collection's value")
            .build()

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))// long text isn't cut off
            .setContentIntent(openAppIntent)
            .setAutoCancel(true)// disappears when tapped
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setPublicVersion(publicVersion)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
    }
}