package com.example.prayer

import android.content.Context
import org.json.JSONObject
import java.util.Calendar
import java.util.Locale

/**
 * Persists the last known prayer times + toggles in SharedPreferences so
 * alarms and the countdown notification can be rebuilt by broadcast
 * receivers (boot, app update, prayer firing) without the app process
 * or ViewModel being alive. Previously everything depended on the
 * ViewModel ticker: once Android killed the process, the chronometer
 * ran past zero into negative time and nothing re-armed the adhan.
 */
object PrayerAlarmStore {
    private const val PREFS = "adhan_prefs"

    data class Slot(val id: Int, val ar: String, val en: String, val hhmm: String, val isAdhan: Boolean)

    fun saveTimes(context: Context, result: PrayerTimesResult) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("time_fajr", result.fajr)
            .putString("time_sunrise", result.sunrise)
            .putString("time_dhuhr", result.dhuhr)
            .putString("time_asr", result.asr)
            .putString("time_maghrib", result.maghrib)
            .putString("time_isha", result.isha)
            .putString("city_label", result.cityLabel)
            .putString("hijri_ar", result.hijriDateAr)
            .putString("hijri_en", result.hijriDateEn)
            .apply()
    }

    /** Coordinates + label, so receivers can compute any future day locally. */
    fun saveLocation(context: Context, lat: Double, lon: Double, cityLabel: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("prayer_lat", lat.toString())
            .putString("prayer_lon", lon.toString())
            .putString("city_label", cityLabel)
            .apply()
    }

    fun savedLatLon(context: Context): Pair<Double, Double>? {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val lat = p.getString("prayer_lat", null)?.toDoubleOrNull() ?: return null
        val lon = p.getString("prayer_lon", null)?.toDoubleOrNull() ?: return null
        if (lat == 0.0 && lon == 0.0) return null
        return lat to lon
    }

    /**
     * Cache a month (or two) of API timings: {"dd-MM-yyyy": ["05:12",...x6]}.
     * Background alarms then use the real time of each future day instead of
     * repeating today's time forever when the app is never opened.
     */
    fun saveCalendar(context: Context, days: Map<String, List<String>>) {
        if (days.isEmpty()) return
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val merged = runCatching { JSONObject(p.getString("calendar_json", "{}") ?: "{}") }
            .getOrDefault(JSONObject())
        // Drop stale days so the cache stays small.
        val cutoff = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -2) }
        val stale = merged.keys().asSequence().filter { key ->
            parseDateKey(key)?.before(cutoff) == true
        }.toList()
        stale.forEach { merged.remove(it) }
        days.forEach { (date, times) ->
            if (times.size >= 6) merged.put(date, org.json.JSONArray(times))
        }
        p.edit().putString("calendar_json", merged.toString()).apply()
    }

    fun parseDateKey(key: String): Calendar? {
        val parts = key.split("-")
        if (parts.size != 3) return null
        val d = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        val y = parts[2].toIntOrNull() ?: return null
        return Calendar.getInstance().apply {
            clear(); set(y, m - 1, d)
        }
    }

    fun dateKey(cal: Calendar): String = String.format(
        Locale.US, "%02d-%02d-%04d",
        cal.get(Calendar.DAY_OF_MONTH), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.YEAR)
    )

    /**
     * The six times (Fajr, Sunrise, Dhuhr, Asr, Maghrib, Isha) for one day:
     * cached API calendar first, local astronomical calculation second,
     * last stored day only as a final fallback.
     */
    fun timesForDay(context: Context, day: Calendar): List<String> {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val cached = runCatching {
            val json = JSONObject(p.getString("calendar_json", "{}") ?: "{}")
            val arr = json.optJSONArray(dateKey(day)) ?: return@runCatching null
            (0 until arr.length()).map { arr.optString(it).substringBefore(" ").trim() }
        }.getOrNull()
        if (cached != null && cached.size >= 6 && cached.all { it.contains(":") }) return cached
        savedLatLon(context)?.let { (lat, lon) ->
            val r = PrayerLocationsCatalog.computeOfflineFallback(
                lat, lon, cityLabel(context), day.timeInMillis
            )
            return listOf(r.fajr, r.sunrise, r.dhuhr, r.asr, r.maghrib, r.isha)
        }
        val stored = listOf("time_fajr", "time_sunrise", "time_dhuhr", "time_asr", "time_maghrib", "time_isha")
            .map { p.getString(it, null)?.substringBefore(" ")?.trim().orEmpty() }
        return if (stored.all { it.contains(":") }) stored else emptyList()
    }

    fun saveToggles(context: Context, adhanEnabled: Boolean?, countdownEnabled: Boolean?, isArabicUi: Boolean?) {
        val e = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
        if (adhanEnabled != null) e.putBoolean("adhan_notifications_enabled", adhanEnabled)
        if (countdownEnabled != null) e.putBoolean("countdown_notification_enabled", countdownEnabled)
        if (isArabicUi != null) e.putBoolean("is_arabic_ui", isArabicUi)
        e.apply()
    }

    fun adhanEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean("adhan_notifications_enabled", false)

    fun countdownEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean("countdown_notification_enabled", false)

    fun cityLabel(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("city_label", "").orEmpty()

    fun hijriLabel(context: Context, arabic: Boolean): String {
        val stored = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(if (arabic) "hijri_ar" else "hijri_en", "").orEmpty()
        if (stored.isNotBlank()) return stored
            .replace("الاربعاء", "الأربعاء")
            .replace("الاثنين", "الإثنين")
        val cal = Calendar.getInstance()
        val h = HijriCalendarHelper.gregorianToHijri(
            cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH)
        )
        return if (arabic) "%02d %s %d".format(h.day, HijriCalendarHelper.monthNameAr(h.month), h.year)
        else "%02d %s %d".format(h.day, HijriCalendarHelper.monthNameEn(h.month), h.year)
    }

    /** Most recent slot that already entered (for the +elapsed timer). */
    fun lastSlot(context: Context, nowMs: Long = System.currentTimeMillis()): Pair<Slot, Long>? =
        slots(context).mapNotNull { slot ->
            val next = nextOccurrenceMs(slot.hhmm, nowMs) ?: return@mapNotNull null
            slot to (next - 24L * 60 * 60 * 1000)
        }.filter { it.second <= nowMs }.maxByOrNull { it.second }

    fun isArabicUi(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean("is_arabic_ui", true)

    fun slots(context: Context): List<Slot> {
        val times = timesForDay(context, Calendar.getInstance())
        if (times.size < 6) {
            val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            fun t(key: String) = p.getString(key, null)?.substringBefore(" ")?.trim().orEmpty()
            return listOf(
                Slot(201, "الفجر", "Fajr", t("time_fajr"), true),
                Slot(200, "الشروق", "Sunrise", t("time_sunrise"), false),
                Slot(202, "الظهر", "Dhuhr", t("time_dhuhr"), true),
                Slot(203, "العصر", "Asr", t("time_asr"), true),
                Slot(204, "المغرب", "Maghrib", t("time_maghrib"), true),
                Slot(205, "العشاء", "Isha", t("time_isha"), true)
            ).filter { it.hhmm.contains(":") }
        }
        return listOf(
            Slot(201, "الفجر", "Fajr", times[0], true),
            Slot(200, "الشروق", "Sunrise", times[1], false),
            Slot(202, "الظهر", "Dhuhr", times[2], true),
            Slot(203, "العصر", "Asr", times[3], true),
            Slot(204, "المغرب", "Maghrib", times[4], true),
            Slot(205, "العشاء", "Isha", times[5], true)
        ).filter { it.hhmm.contains(":") }
    }

    /** Epoch ms of this slot's next occurrence (today if still ahead, else tomorrow). */
    fun nextOccurrenceMs(hhmm: String, nowMs: Long = System.currentTimeMillis()): Long? {
        val parts = hhmm.substringBefore(" ").trim().split(":")
        if (parts.size < 2) return null
        val hour = parts[0].toIntOrNull() ?: return null
        val min = parts[1].toIntOrNull() ?: return null
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMs
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, min)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= nowMs) add(Calendar.DAY_OF_YEAR, 1)
        }
        return cal.timeInMillis
    }

    /** The genuinely next slot (countdown includes Sunrise, like the UI). */
    fun nextSlot(context: Context, nowMs: Long = System.currentTimeMillis()): Pair<Slot, Long>? {
        val today = Calendar.getInstance().apply { timeInMillis = nowMs }
        val candidates = mutableListOf<Pair<Slot, Long>>()
        for (offset in 0..1) {
            val day = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, offset) }
            val times = timesForDay(context, day)
            if (times.size < 6) continue
            val names = listOf(
                Triple(201, "الفجر" to "Fajr", true), Triple(200, "الشروق" to "Sunrise", false),
                Triple(202, "الظهر" to "Dhuhr", true), Triple(203, "العصر" to "Asr", true),
                Triple(204, "المغرب" to "Maghrib", true), Triple(205, "العشاء" to "Isha", true)
            )
            names.forEachIndexed { i, (id, name, isAdhan) ->
                val at = occurrenceOn(day, times[i]) ?: return@forEachIndexed
                if (at > nowMs) candidates += Slot(id, name.first, name.second, times[i], isAdhan) to at
            }
        }
        return candidates.minByOrNull { it.second }
            ?: slots(context)
                .mapNotNull { slot -> nextOccurrenceMs(slot.hhmm, nowMs)?.let { slot to it } }
                .minByOrNull { it.second }
    }

    /** Epoch ms of an "HH:mm" time on a specific calendar day. */
    fun occurrenceOn(day: Calendar, hhmm: String): Long? {
        val parts = hhmm.substringBefore(" ").trim().split(":")
        if (parts.size < 2) return null
        val hour = parts[0].toIntOrNull() ?: return null
        val min = parts[1].toIntOrNull() ?: return null
        return (day.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, min)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    /** Rebuild everything from stored state: adhan alarms + countdown. */
    fun restoreAll(context: Context) {
        if (slots(context).isEmpty() && savedLatLon(context) == null) return
        if (adhanEnabled(context)) {
            AdhanScheduler.scheduleUpcoming(context)
        }
        // Daily watchdog (00:05): re-arms the new day's real times even if
        // the app is never opened and a prayer alarm was somehow lost.
        AdhanScheduler.scheduleDailyRearm(context)
        refreshCountdown(context)
    }

    /** Re-post the countdown for the next prayer and arm its rollover alarm. */
    fun refreshCountdown(context: Context) {
        if (!countdownEnabled(context)) return
        val (slot, at) = nextSlot(context) ?: return
        PrayerCountdownNotification.show(context, slot.ar, slot.en, at, isArabicUi(context), slot.hhmm)
    }
}
