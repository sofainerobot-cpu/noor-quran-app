package com.example.prayer

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.SystemClock
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

/**
 * Persistent (ongoing) notification with a live system chronometer counting
 * down to the next prayer. The chronometer is rendered by Android itself,
 * so it keeps ticking even when the app is closed; the app only re-posts
 * it when the next prayer changes. Toggled from the Prayer screen.
 */
object PrayerCountdownNotification {
    private const val CHANNEL_ID = "prayer_countdown_channel"
    const val NOTIFICATION_ID = 9043
    private const val NEAR_PRAYER_MS = 30 * 60 * 1000L

    fun show(context: Context, prayerNameAr: String, prayerNameEn: String, targetEpochMs: Long, isArabicUi: Boolean, prayerTime: String = "") {
        // Never post a target in the past: the chronometer would count
        // into negative time. Recompute the real next prayer instead.
        if (targetEpochMs <= System.currentTimeMillis()) {
            PrayerAlarmStore.refreshCountdown(context)
            return
        }
        AdhanScheduler.scheduleCountdownRefresh(context, targetEpochMs)
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val granted = ContextCompat.checkSelfPermission(
                    context, Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
                if (!granted) return
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Next Prayer Countdown",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Persistent countdown to the next prayer"
                    setSound(null, null)
                    enableVibration(false)
                    setShowBadge(false)
                }
                manager.createNotificationChannel(channel)
            }
            val pending = PendingIntent.getActivity(
                context,
                NOTIFICATION_ID,
                Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val deletePending = PendingIntent.getBroadcast(
                context,
                NOTIFICATION_ID + 1,
                Intent(context, AdhanReceiver::class.java).apply {
                    action = AdhanReceiver.ACTION_COUNTDOWN_DISMISSED
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val timeSuffix = if (prayerTime.isNotBlank()) " • $prayerTime" else ""
            val title = if (isArabicUi) {
                "الصلاة القادمة: $prayerNameAr$timeSuffix"
            } else {
                "Next prayer: $prayerNameEn$timeSuffix"
            }
            // Salatuk-style meta line: Hijri date | city.
            val rawCity = PrayerAlarmStore.cityLabel(context)
            val city = if (isArabicUi) rawCity.substringBefore(" /").trim()
                else rawCity.substringAfter(" /", rawCity).trim()
            val hijri = PrayerAlarmStore.hijriLabel(context, isArabicUi)
            val meta = listOf(hijri, city).filter { it.isNotBlank() }.joinToString("  |  ")
            val last = PrayerAlarmStore.lastSlot(context)
            val elapsedLabel = when {
                last == null -> ""
                isArabicUi -> "الوقت المنقضي منذ ${last.first.ar} ${last.first.hhmm}"
                else -> "Elapsed since ${last.first.en} ${last.first.hhmm}"
            }
            val remainingMs = (targetEpochMs - System.currentTimeMillis()).coerceAtLeast(0L)
            val label = if (isArabicUi) "الوقت المتبقي" else "Time remaining"
            // Custom layout: label first, live remaining time below it.
            // The system chronometer in the header sat above the label.
            fun makeViews(layout: Int, big: Boolean = false) = RemoteViews(context.packageName, layout).apply {
                setTextViewText(R.id.prayer_countdown_title, title)
                setTextViewText(R.id.prayer_countdown_meta, meta)
                setTextViewText(R.id.prayer_countdown_label, label)
                if (last != null) {
                    val elapsedMs = (System.currentTimeMillis() - last.second).coerceAtLeast(0L)
                    setChronometer(
                        R.id.prayer_countdown_elapsed,
                        SystemClock.elapsedRealtime() - elapsedMs,
                        "+%s",
                        true
                    )
                    setChronometerCountDown(R.id.prayer_countdown_elapsed, false)
                }
                setTextViewText(
                    R.id.prayer_countdown_elapsed_label,
                    if (big) elapsedLabel
                    else if (isArabicUi) "المنقضي" else "Elapsed"
                )
                setChronometer(
                    R.id.prayer_countdown_time,
                    SystemClock.elapsedRealtime() + remainingMs,
                    null,
                    true
                )
                setChronometerCountDown(R.id.prayer_countdown_time, true)
                // Explicit colors: theme attrs resolved dark-on-dark in the
                // notification shade. The layout has its own dark background,
                // so these stay readable in light and dark system themes.
                setTextColor(R.id.prayer_countdown_title, Color.WHITE)
                setTextColor(R.id.prayer_countdown_label, Color.rgb(215, 232, 223))
                setTextColor(
                    R.id.prayer_countdown_time,
                    if (remainingMs <= NEAR_PRAYER_MS) Color.rgb(255, 82, 82)
                    else Color.rgb(255, 213, 79)
                )
            }
            // Collapsed view height is capped by Android: use the compact
            // layout there so «الوقت المتبقي» + countdown are never cut off.
            val views = makeViews(R.layout.notification_prayer_countdown_collapsed)
            val bigViews = makeViews(R.layout.notification_prayer_countdown, big = true)
            val notif = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(if (meta.isNotBlank()) meta else label)
                .setCustomContentView(views)
                .setCustomBigContentView(bigViews)
                .setStyle(NotificationCompat.DecoratedCustomViewStyle())
                .setShowWhen(false)
                .setOngoing(true)
                .setSilent(true)
                .setOnlyAlertOnce(true)
                .setContentIntent(pending)
                .setDeleteIntent(deletePending)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .build()
            manager.notify(NOTIFICATION_ID, notif)
        }
    }

    fun cancel(context: Context) {
        AdhanScheduler.cancelCountdownRefresh(context)
        runCatching {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.cancel(NOTIFICATION_ID)
        }
    }
}
