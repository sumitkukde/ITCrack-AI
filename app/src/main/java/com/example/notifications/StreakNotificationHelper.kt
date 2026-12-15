package com.example.notifications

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
import com.example.MainActivity
import com.example.R

object StreakNotificationHelper {

    private const val CHANNEL_ID = "streak_milestones"
    private const val NOTIFICATION_ID = 1042

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showDailyStreakNotification(
        context: Context,
        displayName: String,
        dayNumber: Int,
        isNewAccount: Boolean
    ): Boolean {
        if (!hasNotificationPermission(context)) return false

        ensureChannel(context)

        val firstName = displayName.trim().substringBefore(" ").ifBlank { "Builder" }
        val title = if (isNewAccount) {
            "Welcome $firstName — Day 1 Profile Live!"
        } else {
            "Day $dayNumber Streak in ITCrack AI!"
        }
        val body = when (dayNumber) {
            1 -> "Your cloud profile is ready. Complete 1 roadmap task or quiz today to ignite your streak!"
            2 -> "Day 2 unlocked, $firstName! Momentum builds interview confidence — tackle today's drill."
            3 -> "3 days strong! You are ahead of most candidates. Keep your streak burning!"
            else -> "Amazing $dayNumber-day streak, $firstName! Your prep progress is synced and growing."
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_streak_flame)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    private fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.streak_notif_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.streak_notif_channel_desc)
            }
            manager.createNotificationChannel(channel)
        }
    }
}
