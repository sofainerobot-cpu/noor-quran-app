package com.example.prayer

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

/**
 * Updates the Android launcher app icon badge count with the user's memorization streak
 * using a silent notification channel (no heads-up alert or sound) when notifications are permitted.
 */
object AppBadgeHelper {
    private const val CHANNEL_ID = "hifz_streak_badge_channel"
    private const val BADGE_NOTIFICATION_ID = 9042

    fun updateMemorizationStreakBadge(context: Context, streakDays: Int, isArabicUi: Boolean) {
        runCatching {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            if (streakDays <= 0) {
                manager.cancel(BADGE_NOTIFICATION_ID)
                return
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val granted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
                if (!granted) return
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Memorization Streak Badge",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Shows your active memorization streak badge on the app icon"
                    setShowBadge(true)
                    setSound(null, null)
                    enableVibration(false)
                }
                manager.createNotificationChannel(channel)
            }

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pending = PendingIntent.getActivity(
                context,
                BADGE_NOTIFICATION_ID,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val title = if (isArabicUi) {
                "سلسلة الحفظ: $streakDays يوم"
            } else {
                "Hifz Streak: $streakDays days"
            }
            val body = if (isArabicUi) {
                "بارك الله في همتك، واصل وردك اليومي في نور القرآن"
            } else {
                "Keep up your daily Quran memorization streak"
            }

            val notif = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(body)
                .setNumber(streakDays)
                .setBadgeIconType(NotificationCompat.BADGE_ICON_SMALL)
                .setSilent(true)
                .setOnlyAlertOnce(true)
                .setAutoCancel(true)
                .setContentIntent(pending)
                .build()

            manager.notify(BADGE_NOTIFICATION_ID, notif)
        }
    }
}
