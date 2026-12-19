package com.example.prayer

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar
import com.example.MainActivity

object AdhanScheduler {

    fun scheduleDailyAdhanAlerts(context: Context, result: PrayerTimesResult) {
        PrayerAlarmStore.saveTimes(context, result)
        // Today's fresh result wins over any older cached calendar
        // (e.g. after moving to another city).
        PrayerAlarmStore.saveCalendar(
            context,
            mapOf(
                PrayerAlarmStore.dateKey(Calendar.getInstance()) to listOf(
                    result.fajr, result.sunrise, result.dhuhr,
                    result.asr, result.maghrib, result.isha
                ).map { it.substringBefore(" ").trim() }
            )
        )
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        AdhanReceiver.ensureChannel(manager)

        // Arm from the date-aware store (today's API result was just
        // saved above; tomorrow uses tomorrow's real time, not today's).
        scheduleUpcoming(context)
        scheduleDailyRearm(context)
    }

    /**
     * Arm the next occurrence of each of the five prayers using THAT
     * day's real time (cached API calendar, else local calculation).
     * Previously tomorrow simply repeated today's HH:mm, so without
     * opening the app the adhan drifted minutes away from the real
     * time within days.
     */
    fun scheduleUpcoming(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        AdhanReceiver.ensureChannel(manager)
        val now = System.currentTimeMillis()
        val names = listOf(
            Triple(201, "الفجر", "Fajr"), Triple(202, "الظهر", "Dhuhr"),
            Triple(203, "العصر", "Asr"), Triple(204, "المغرب", "Maghrib"),
            Triple(205, "العشاء", "Isha")
        )
        val index = mapOf(201 to 0, 202 to 2, 203 to 3, 204 to 4, 205 to 5)
        for ((id, ar, en) in names) {
            var armed = false
            for (offset in 0..2) {
                val day = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, offset) }
                val times = PrayerAlarmStore.timesForDay(context, day)
                if (times.size < 6) continue
                val hhmm = times[index.getValue(id)]
                val at = PrayerAlarmStore.occurrenceOn(day, hhmm) ?: continue
                if (at > now) {
                    arm(context, id, ar, en, hhmm, at)
                    armed = true
                    break
                }
            }
            if (!armed) {
                // No coordinates/calendar yet: keep the old behaviour so
                // something is armed rather than nothing.
                PrayerAlarmStore.slots(context).firstOrNull { it.id == id }?.let { slot ->
                    PrayerAlarmStore.nextOccurrenceMs(slot.hhmm)?.let { at ->
                        arm(context, id, ar, en, slot.hhmm, at)
                    }
                }
            }
        }
    }

    /** Daily 00:05 watchdog: rebuild the new day's alarms + itself. */
    fun scheduleDailyRearm(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AdhanReceiver::class.java).apply {
            action = AdhanReceiver.ACTION_DAILY_REARM
        }
        val pending = PendingIntent.getBroadcast(
            context, 208, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 5)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
        }
        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            alarmManager.canScheduleExactAlarms()
        runCatching {
            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP, target.timeInMillis, pending
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP, target.timeInMillis, pending
                )
            }
        }.onFailure {
            runCatching {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP, target.timeInMillis, pending
                )
            }
        }
    }

    /** Called by the receiver when a prayer fires: re-arm everything. */
    fun rescheduleTomorrow(context: Context, fired: Intent) {
        scheduleUpcoming(context)
        scheduleDailyRearm(context)
    }

    fun arm(context: Context, id: Int, ar: String, en: String, time: String, atMillis: Long) {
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
        // setAlarmClock is the strongest scheduling class Android offers:
        // never deferred by Doze or OEM battery savers (Tecno/HiOS killed
        // the plain exact alarms), shows in the system alarm UI, and
        // grants the foreground-service start exemption Android 12+
        // requires for playing the adhan from the background.
        val showPending = PendingIntent.getActivity(
            context,
            id + 900,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        runCatching {
            alarmManager.setAlarmClock(AlarmManager.AlarmClockInfo(atMillis, showPending), pending)
        }.onFailure {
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
    }

    /**
     * Rollover alarm for the persistent countdown: fires just after the
     * target prayer so the notification switches to the following prayer
     * even when the app process is dead. Without it the system
     * chronometer kept counting past zero (-01:07, -02:00, ...).
     */
    fun scheduleCountdownRefresh(context: Context, targetEpochMs: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AdhanReceiver::class.java).apply {
            action = AdhanReceiver.ACTION_COUNTDOWN_REFRESH
        }
        val pending = PendingIntent.getBroadcast(
            context,
            206,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        // Wake at prayer rollover, and at least every 5 minutes as a
        // watchdog: if the user/OEM dismissed the ongoing notification,
        // the refresh re-posts it so it returns within 5 minutes.
        val at = minOf(targetEpochMs + 1_500L, System.currentTimeMillis() + 5 * 60 * 1000L)
        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            alarmManager.canScheduleExactAlarms()
        runCatching {
            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
            }
        }.onFailure {
            runCatching { alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending) }
        }
    }

    /** Notification was swiped away: bring it back after exactly 5 minutes. */
    fun scheduleCountdownRestore(context: Context) {
        if (!PrayerAlarmStore.countdownEnabled(context)) return
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AdhanReceiver::class.java).apply {
            action = AdhanReceiver.ACTION_COUNTDOWN_REFRESH
        }
        val pending = PendingIntent.getBroadcast(
            context, 207, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val at = System.currentTimeMillis() + 5 * 60 * 1000L
        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            alarmManager.canScheduleExactAlarms()
        runCatching {
            if (canExact) alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
            else alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
        }.onFailure {
            runCatching { alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending) }
        }
    }

    fun cancelCountdownRefresh(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AdhanReceiver::class.java).apply {
            action = AdhanReceiver.ACTION_COUNTDOWN_REFRESH
        }
        val pending = PendingIntent.getBroadcast(
            context, 206, intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pending != null) {
            alarmManager.cancel(pending)
            pending.cancel()
        }
        val restore = PendingIntent.getBroadcast(
            context, 207, intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (restore != null) {
            alarmManager.cancel(restore)
            restore.cancel()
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
