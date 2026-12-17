package com.example.prayer

import android.content.Context
import java.util.Calendar

/**
 * Exactly one adhan playback per prayer per day. Alarm re-arming (app
 * open, boot, update, watchdog, tomorrow-reschedule) must never make the
 * same prayer play twice, and a duplicate trigger while the adhan is
 * playing must not restart or stop it.
 */
object AdhanIdempotency {

    /** Duplicate window: a second trigger for the same prayer+date inside
     *  this window is the same event, not a new adhan. */
    const val DUPLICATE_WINDOW_MS = 15 * 60 * 1000L

    fun keyFor(prayerId: Int, epochMs: Long): String {
        val c = Calendar.getInstance().apply { timeInMillis = epochMs }
        return "%d-%04d-%02d-%02d".format(
            prayerId,
            c.get(Calendar.YEAR),
            c.get(Calendar.MONTH) + 1,
            c.get(Calendar.DAY_OF_MONTH)
        )
    }

    /** Pure decision, unit-tested. */
    fun shouldPlay(
        lastKey: String?,
        lastStartedMs: Long,
        newKey: String,
        nowMs: Long
    ): Boolean {
        if (lastKey != newKey) return true
        // Same prayer+date: only play again if the previous start is
        // far outside the duplicate window (e.g. clock moved a day).
        return nowMs - lastStartedMs > DUPLICATE_WINDOW_MS && nowMs < lastStartedMs
    }

    /** Atomically claim this prayer+date; true if caller should play. */
    @Synchronized
    fun claim(context: Context, prayerId: Int, nowMs: Long = System.currentTimeMillis()): Boolean {
        val prefs = context.getSharedPreferences("adhan_prefs", Context.MODE_PRIVATE)
        val key = keyFor(prayerId, nowMs)
        val lastKey = prefs.getString("adhan_last_key", null)
        val lastMs = prefs.getLong("adhan_last_started_ms", 0L)
        if (!shouldPlay(lastKey, lastMs, key, nowMs)) return false
        prefs.edit()
            .putString("adhan_last_key", key)
            .putLong("adhan_last_started_ms", nowMs)
            .apply()
        return true
    }
}
