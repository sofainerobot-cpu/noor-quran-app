package com.example.prayer

import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R

/**
 * Plays the full selected adhan at prayer time. A foreground service keeps
 * playback alive for the whole recording; the notification carries a stop
 * button. Uses the downloaded copy when present, streams otherwise, and
 * falls back to the system notification tone if both fail.
 */
class AdhanPlaybackService : Service() {

    private var player: MediaPlayer? = null
    private val handler = android.os.Handler(android.os.Looper.getMainLooper())
    private var prepareTimeout: Runnable? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopPlayback()
            stopSelf()
            return START_NOT_STICKY
        }

        val prayerAr = intent?.getStringExtra(AdhanReceiver.EXTRA_PRAYER_AR) ?: "الصلاة"
        val prayerEn = intent?.getStringExtra(AdhanReceiver.EXTRA_PRAYER_EN) ?: "Prayer"
        val prayerTime = intent?.getStringExtra(AdhanReceiver.EXTRA_PRAYER_TIME) ?: ""
        val notifId = intent?.getIntExtra(AdhanReceiver.EXTRA_NOTIF_ID, 1001) ?: 1001

        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        AdhanReceiver.ensureChannel(manager)

        val launchPending = PendingIntent.getActivity(
            this,
            notifId,
            Intent(this, MainActivity::class.java).apply {
                this.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val stopPending = PendingIntent.getService(
            this,
            notifId + 500,
            Intent(this, AdhanPlaybackService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, AdhanReceiver.CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(if (PrayerAlarmStore.isArabicUi(this)) "حان وقت صلاة $prayerAr" else "Time for $prayerEn prayer")
            .setContentText(if (PrayerAlarmStore.isArabicUi(this)) "حيّ على الصلاة — $prayerTime" else "Come to prayer — $prayerTime")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setContentIntent(launchPending)
            // Heads-up banner from the top with a stop button: high
            // priority + vibration + full-screen intent (not silent).
            .setVibrate(longArrayOf(0, 400, 200, 400))
            .setFullScreenIntent(launchPending, true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .addAction(0, if (PrayerAlarmStore.isArabicUi(this)) "إيقاف الأذان" else "Stop adhan", stopPending)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                notifId,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            )
        } else {
            startForeground(notifId, notification)
        }

        playSelectedAdhan()
        return START_NOT_STICKY
    }

    private fun playSelectedAdhan() {
        stopPlayback()
        val prefs = getSharedPreferences("adhan_prefs", Context.MODE_PRIVATE)
        val voice = AdhanVoices.byId(prefs.getString("adhan_voice_id", null))
        val local = AdhanAudioStore.localFile(this, voice)
        val source = if (AdhanAudioStore.isDownloaded(this, voice)) local.absolutePath else voice.url

        val mp = MediaPlayer()
        player = mp
        runCatching {
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            mp.setWakeMode(applicationContext, PowerManager.PARTIAL_WAKE_LOCK)
            mp.setDataSource(source)
            mp.setOnPreparedListener {
                prepareTimeout?.let { r -> handler.removeCallbacks(r) }
                it.start()
            }
            mp.setOnCompletionListener {
                stopPlayback()
                stopSelf()
            }
            mp.setOnErrorListener { _, _, _ ->
                playFallbackTone()
                true
            }
            // Streaming on a weak connection can hang in prepare forever
            // with no sound at all: fall back to the bundled recording.
            val timeout = Runnable { playFallbackTone() }
            prepareTimeout = timeout
            handler.postDelayed(timeout, 8_000L)
            mp.prepareAsync()
        }.onFailure { playFallbackTone() }
    }

    private fun playFallbackTone() {
        runCatching {
            stopPlayback()
            // Bundled adhan preview first (real adhan, works offline);
            // system tone only if even that fails.
            val bundled = runCatching {
                val voice = AdhanVoices.byId(
                    getSharedPreferences("adhan_prefs", Context.MODE_PRIVATE)
                        .getString("adhan_voice_id", null)
                )
                val resName = "adhan_preview_" + voice.id
                val resId = resources.getIdentifier(resName, "raw", packageName)
                if (resId != 0) android.net.Uri.parse("android.resource://$packageName/$resId") else null
            }.getOrNull()
            val uri = bundled ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val mp = MediaPlayer()
            player = mp
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            mp.setDataSource(this, uri)
            mp.setOnPreparedListener { it.start() }
            mp.setOnCompletionListener {
                stopPlayback()
                stopSelf()
            }
            mp.prepareAsync()
        }.onFailure {
            stopSelf()
        }
    }

    private fun stopPlayback() {
        prepareTimeout?.let { handler.removeCallbacks(it) }
        prepareTimeout = null
        runCatching { player?.stop() }
        runCatching { player?.release() }
        player = null
    }

    override fun onDestroy() {
        stopPlayback()
        super.onDestroy()
    }

    companion object {
        const val ACTION_STOP = "com.example.prayer.STOP_ADHAN"

        fun start(context: Context, source: Intent) {
            val intent = Intent(context, AdhanPlaybackService::class.java).apply {
                putExtra(AdhanReceiver.EXTRA_PRAYER_AR, source.getStringExtra(AdhanReceiver.EXTRA_PRAYER_AR))
                putExtra(AdhanReceiver.EXTRA_PRAYER_EN, source.getStringExtra(AdhanReceiver.EXTRA_PRAYER_EN))
                putExtra(AdhanReceiver.EXTRA_PRAYER_TIME, source.getStringExtra(AdhanReceiver.EXTRA_PRAYER_TIME))
                putExtra(AdhanReceiver.EXTRA_NOTIF_ID, source.getIntExtra(AdhanReceiver.EXTRA_NOTIF_ID, 1001))
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
    }
}
