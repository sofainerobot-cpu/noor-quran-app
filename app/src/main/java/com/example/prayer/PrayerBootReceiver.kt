package com.example.prayer

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Alarms do not survive reboot, app update, or clock/timezone changes.
 * Without this receiver the adhan silently never fired again after any
 * of those until the user reopened the app.
 */
class PrayerBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        PrayerAlarmStore.restoreAll(context)
    }
}
