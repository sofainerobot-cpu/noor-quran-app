package com.example.prayer

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.util.Calendar

object AdhanScheduler {

    private data class PrayerSlot(val id: Int, val ar: String, val en: String, val hhmm: String)

    fun scheduleDailyAdhanAlerts(context: Context, result: PrayerTimesResult) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        AdhanReceiver.ensureChannel(manager)

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val slots = listOf(
            PrayerSlot(201, "الفجر", "Fajr", result.fajr),
            PrayerSlot(202, "الظهر", "Dhuhr", result.dhuhr),
            PrayerSlot(203, "العصر", "Asr", result.asr),
            PrayerSlot(204, "المغرب", "Maghrib", result.maghrib),
            PrayerSlot(205, "العشاء", "Isha", result.isha)
        )

        val now = Calendar.getInstance()
        for (slot in slots) {
            val clean = slot.hhmm.substringBefore(" ").trim()
            val parts = clean.split(":")
            if (parts.size < 2) continue
            val hour = parts[0].toIntOrNull() ?: continue
            val min = parts[1].toIntOrNull() ?: continue

            val target = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, min)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (timeInMillis <= now.timeInMillis) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            }

            val intent = Intent(context, AdhanReceiver::class.java).apply {
                putExtra(AdhanReceiver.EXTRA_PRAYER_AR, slot.ar)
                putExtra(AdhanReceiver.EXTRA_PRAYER_EN, slot.en)
                putExtra(AdhanReceiver.EXTRA_PRAYER_TIME, clean)
                putExtra(AdhanReceiver.EXTRA_NOTIF_ID, slot.id)
            }
            val pending = PendingIntent.getBroadcast(
                context,
                slot.id,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            alarmManager.setRepeating(
                AlarmManager.RTC_WAKEUP,
                target.timeInMillis,
                AlarmManager.INTERVAL_DAY,
                pending
            )
        }
    }

    fun cancelAllAdhanAlerts(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        for (id in 201..205) {
            val intent = Intent(context, AdhanReceiver::class.java)
            val pending = PendingIntent.getBroadcast(
                context,
                id,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pending != null) {
                alarmManager.cancel(pending)
                pending.cancel()
            }
        }
    }
}
