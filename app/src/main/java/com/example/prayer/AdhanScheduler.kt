package com.example.prayer

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar

object AdhanScheduler {

    private data class PrayerSlot(val id: Int, val ar: String, val en: String, val hhmm: String)

    fun scheduleDailyAdhanAlerts(context: Context, result: PrayerTimesResult) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        AdhanReceiver.ensureChannel(manager)

        val slots = listOf(
            PrayerSlot(201, "الفجر", "Fajr", result.fajr),
            PrayerSlot(202, "الظهر", "Dhuhr", result.dhuhr),
            PrayerSlot(203, "العصر", "Asr", result.asr),
            PrayerSlot(204, "المغرب", "Maghrib", result.maghrib),
            PrayerSlot(205, "العشاء", "Isha", result.isha)
        )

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
                if (timeInMillis <= System.currentTimeMillis()) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            }
            arm(context, slot.id, slot.ar, slot.en, clean, target.timeInMillis)
        }
    }

    /** Called by the receiver when a prayer fires: same prayer, tomorrow. */
    fun rescheduleTomorrow(context: Context, fired: Intent) {
        val id = fired.getIntExtra(AdhanReceiver.EXTRA_NOTIF_ID, -1)
        val time = fired.getStringExtra(AdhanReceiver.EXTRA_PRAYER_TIME) ?: return
        if (id < 0) return
        val parts = time.split(":")
        if (parts.size < 2) return
        val hour = parts[0].toIntOrNull() ?: return
        val min = parts[1].toIntOrNull() ?: return
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, min)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_YEAR, 1)
        }
        arm(
            context,
            id,
            fired.getStringExtra(AdhanReceiver.EXTRA_PRAYER_AR) ?: "الصلاة",
            fired.getStringExtra(AdhanReceiver.EXTRA_PRAYER_EN) ?: "Prayer",
            time,
            target.timeInMillis
        )
    }

    private fun arm(context: Context, id: Int, ar: String, en: String, time: String, atMillis: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AdhanReceiver::class.java).apply {
            putExtra(AdhanReceiver.EXTRA_PRAYER_AR, ar)
            putExtra(AdhanReceiver.EXTRA_PRAYER_EN, en)
            putExtra(AdhanReceiver.EXTRA_PRAYER_TIME, time)
            putExtra(AdhanReceiver.EXTRA_NOTIF_ID, id)
        }
        val pending = PendingIntent.getBroadcast(
            context,
            id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        // Exact alarms also grant the foreground-service start exemption
        // Android 12+ requires for playing the adhan from the background.
        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            alarmManager.canScheduleExactAlarms()
        runCatching {
            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, pending)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, pending)
            }
        }.onFailure {
            runCatching {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, pending)
            }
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
