package com.example.prayer

import android.content.Context
import java.util.Calendar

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

    private fun todayKey(cal: Calendar = Calendar.getInstance()): String =
        "%04d-%02d-%02d".format(
            cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH)
        )

    /** Persist where/how times are calculated so receivers can recompute
     *  fresh times for a new day without the app being opened. */
    fun saveCalculation(
        context: Context,
        latitude: Double,
        longitude: Double,
        method: PrayerCalculationMethod,
        madhab: AsrMadhab
    ) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putFloat("calc_lat", latitude.toFloat())
            .putFloat("calc_lon", longitude.toFloat())
            .putString("calc_method", method.name)
            .putString("calc_madhab", madhab.name)
            .apply()
    }

    private fun storedCalculation(context: Context): Triple<Double, Double, Pair<PrayerCalculationMethod, AsrMadhab>>? {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!p.contains("calc_lat") || !p.contains("calc_lon")) return null
        val lat = p.getFloat("calc_lat", 0f).toDouble()
        val lon = p.getFloat("calc_lon", 0f).toDouble()
        if (lat == 0.0 && lon == 0.0) return null
        return Triple(
            lat, lon,
            PrayerCalculationMethod.fromName(p.getString("calc_method", null)) to
                AsrMadhab.fromName(p.getString("calc_madhab", null))
        )
    }

    /** Offline times for [calendar]'s date from stored calculation inputs, or null. */
    fun computeForDate(context: Context, calendar: Calendar): PrayerTimesResult? {
        val (lat, lon, convention) = storedCalculation(context) ?: return null
        return PrayerLocationsCatalog.computeOfflineFallback(
            lat, lon, cityLabel(context), convention.first, convention.second, calendar
        )
    }

    /**
     * If stored times belong to a previous day, recompute today's offline
     * and store them. Without this, alarms/countdown re-armed yesterday's
     * clock times forever when the app was not opened (drift, DST, travel).
     */
    fun recomputeIfStale(context: Context) {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (p.getString("times_date", "") == todayKey()) return
        computeForDate(context, Calendar.getInstance())?.let { saveTimes(context, it) }
    }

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
            .putString("times_date", todayKey())
            .apply()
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
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val stored = prefs.getString(if (arabic) "hijri_ar" else "hijri_en", "").orEmpty()
        // Stored Hijri label is only valid for the day it was saved.
        if (stored.isNotBlank() && prefs.getString("times_date", "") == todayKey()) return stored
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
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        fun t(key: String) = p.getString(key, null)?.substringBefore(" ")?.trim().orEmpty()
        val all = listOf(
            Slot(201, "الفجر", "Fajr", t("time_fajr"), true),
            Slot(200, "الشروق", "Sunrise", t("time_sunrise"), false),
            Slot(202, "الظهر", "Dhuhr", t("time_dhuhr"), true),
            Slot(203, "العصر", "Asr", t("time_asr"), true),
            Slot(204, "المغرب", "Maghrib", t("time_maghrib"), true),
            Slot(205, "العشاء", "Isha", t("time_isha"), true)
        )
        return all.filter { it.hhmm.contains(":") }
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
    fun nextSlot(context: Context, nowMs: Long = System.currentTimeMillis()): Pair<Slot, Long>? =
        slots(context)
            .mapNotNull { slot -> nextOccurrenceMs(slot.hhmm, nowMs)?.let { slot to it } }
            .minByOrNull { it.second }

    /** Rebuild everything from stored state: adhan alarms + countdown. */
    fun restoreAll(context: Context) {
        recomputeIfStale(context)
        val all = slots(context)
        if (all.isEmpty()) return
        if (adhanEnabled(context)) {
            all.filter { it.isAdhan }.forEach { slot ->
                nextOccurrenceMs(slot.hhmm)?.let { at ->
                    AdhanScheduler.arm(context, slot.id, slot.ar, slot.en, slot.hhmm, at)
                }
            }
        }
        refreshCountdown(context)
    }

    /** Re-post the countdown for the next prayer and arm its rollover alarm. */
    fun refreshCountdown(context: Context) {
        if (!countdownEnabled(context)) return
        val (slot, at) = nextSlot(context) ?: return
        PrayerCountdownNotification.show(context, slot.ar, slot.en, at, isArabicUi(context), slot.hhmm)
    }
}
