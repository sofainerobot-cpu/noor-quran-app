package com.example.update

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class AppUpdateInfo(val versionCode: Long, val versionName: String, val channelUrl: String)

/**
 * Update check against version.json in the app's GitHub repo. When a newer
 * versionCode exists, the user is prompted in-app and by notification;
 * tapping opens the Telegram channel where the new APK is posted.
 * To ship an update: bump versionCode/versionName in app/build.gradle.kts
 * AND version.json, post the APK in the channel.
 */
object AppUpdateChecker {
    const val CHANNEL_URL = "https://t.me/sofaineroboot"
    private const val VERSION_URL =
        "https://raw.githubusercontent.com/sofainerobot-cpu/noor-quran-app/main/version.json"
    private const val PREFS = "app_update"
    private const val KEY_LAST_CHECK = "last_check_ms"
    private const val KEY_NOTIFIED_CODE = "notified_code"
    private const val NOTIFICATION_ID = 7701
    private const val NOTIF_CHANNEL = "app_updates"

    fun currentVersionCode(context: Context): Long = runCatching {
        val info = context.packageManager.getPackageInfo(context.packageName, 0)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) info.longVersionCode
        else @Suppress("DEPRECATION") info.versionCode.toLong()
    }.getOrDefault(1L)

    fun currentVersionName(context: Context): String = runCatching {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0"
    }.getOrDefault("1.0")

    /** Blocking network fetch; call from IO. Returns update info or null (also null on failure/no update). */
    fun fetchUpdate(context: Context): AppUpdateInfo? = runCatching {
        // Cache-buster: raw CDN can serve a stale version.json for minutes.
        val conn = (URL("$VERSION_URL?t=${System.currentTimeMillis()}").openConnection() as HttpURLConnection).apply {
            connectTimeout = 10_000
            readTimeout = 10_000
            setRequestProperty("User-Agent", "NoorQuran-Android")
            setRequestProperty("Cache-Control", "no-cache")
        }
        val body = conn.inputStream.bufferedReader().use { it.readText() }
        val json = JSONObject(body)
        val code = json.optLong("versionCode", 0L)
        if (code <= currentVersionCode(context)) return null
        AppUpdateInfo(
            versionCode = code,
            versionName = json.optString("versionName", code.toString()),
            channelUrl = json.optString("channel", CHANNEL_URL).ifBlank { CHANNEL_URL }
                // Old version.json pointed at the bot, not the channel.
                .replace("t.me/sofainerobot", "t.me/sofaineroboot")
        )
    }.getOrNull()

    suspend fun check(context: Context, force: Boolean = false): AppUpdateInfo? {
        // Always check on app open: the old 6h throttle hid a release
        // published after the previous check, so no prompt appeared.
        var update = withContext(Dispatchers.IO) { fetchUpdate(context) }
        if (update == null) {
            // One retry for a weak connection / transient failure.
            kotlinx.coroutines.delay(2_500)
            update = withContext(Dispatchers.IO) { fetchUpdate(context) }
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putLong(KEY_LAST_CHECK, System.currentTimeMillis()).apply()
        if (update != null) notifyIfNew(context, update)
        return update
    }

    fun notifyIfNew(context: Context, update: AppUpdateInfo) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (prefs.getLong(KEY_NOTIFIED_CODE, 0L) >= update.versionCode) return
        prefs.edit().putLong(KEY_NOTIFIED_CODE, update.versionCode).apply()
        showNotification(context, update)
    }

    fun showNotification(context: Context, update: AppUpdateInfo) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            nm.createNotificationChannel(
                NotificationChannel(NOTIF_CHANNEL, "تحديثات التطبيق", NotificationManager.IMPORTANCE_DEFAULT)
            )
        }
        val openIntent = Intent(Intent.ACTION_VIEW, Uri.parse(update.channelUrl))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val pending = PendingIntent.getActivity(
            context, NOTIFICATION_ID, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, NOTIF_CHANNEL)
            .setSmallIcon(com.example.R.mipmap.ic_launcher)
            .setContentTitle("تحديث جديد لنور القرآن 🌙")
            .setContentText("النسخة ${update.versionName} واجدة — اضغط لتحميلها من قناة تيليغرام")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("النسخة ${update.versionName} من تطبيق نور القرآن واجدة. اضغط هنا باش تروح لقناة تيليغرام وتحملها.")
            )
            .setContentIntent(pending)
            .setAutoCancel(true)
            .build()
        runCatching { NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification) }
    }

    /** Daily background check via inexact alarm (no extra dependency). */
    fun schedulePeriodicCheck(context: Context) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AppUpdateReceiver::class.java)
        val pending = PendingIntent.getBroadcast(
            context, 7702, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        runCatching {
            am.setInexactRepeating(
                AlarmManager.RTC,
                System.currentTimeMillis() + AlarmManager.INTERVAL_DAY,
                AlarmManager.INTERVAL_DAY,
                pending
            )
        }
    }

    fun openChannel(context: Context, url: String = CHANNEL_URL) {
        runCatching {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(url.replace("t.me/sofainerobot", "t.me/sofaineroboot"))).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }
}

class AppUpdateReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val pending = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            runCatching {
                AppUpdateChecker.fetchUpdate(context)?.let {
                    AppUpdateChecker.notifyIfNew(context, it)
                }
            }
            pending.finish()
        }
    }
}
