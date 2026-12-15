package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Lightweight zero-asset synthesizer for gentle tactile UI click, soft mushaf page turn,
 * and pleasant Adhan preview chime. Off by default except Adhan, respecting user settings.
 */
object AppSoundManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private const val SAMPLE_RATE = 22050

    private val clickSamples: ShortArray by lazy {
        val count = (SAMPLE_RATE * 0.022).toInt()
        ShortArray(count) { i ->
            val t = i.toDouble() / SAMPLE_RATE
            val env = exp(-t * 170.0)
            val wave = sin(2.0 * PI * (640.0 - t * 6000.0) * t)
            (wave * env * 6500).toInt().toShort()
        }
    }

    private val pageTurnSamples: ShortArray by lazy {
        val count = (SAMPLE_RATE * 0.135).toInt()
        val rng = Random(42)
        var lp = 0.0
        ShortArray(count) { i ->
            val norm = i.toDouble() / count
            val env = sin(PI * norm) * sin(PI * norm)
            val white = (rng.nextDouble() * 2.0 - 1.0)
            lp = lp * 0.72 + white * 0.28
            val swish = sin(2.0 * PI * (240.0 + norm * 320.0) * (i.toDouble() / SAMPLE_RATE)) * 0.18
            ((lp * 0.82 + swish) * env * 7200).toInt().toShort()
        }
    }

    private val chimeSamples: ShortArray by lazy {
        val count = (SAMPLE_RATE * 0.45).toInt()
        ShortArray(count) { i ->
            val t = i.toDouble() / SAMPLE_RATE
            val env = exp(-t * 5.2)
            val note1 = sin(2.0 * PI * 523.25 * t)
            val note2 = if (t > 0.14) sin(2.0 * PI * 659.25 * (t - 0.14)) else 0.0
            ((note1 * 0.5 + note2 * 0.5) * env * 8500).toInt().toShort()
        }
    }

    fun playButtonClick(enabled: Boolean) {
        if (!enabled) return
        playBuffer(clickSamples)
    }

    fun playPageTurn(enabled: Boolean) {
        if (!enabled) return
        playBuffer(pageTurnSamples)
    }

    fun playAdhanPreview(enabled: Boolean) {
        if (!enabled) return
        playBuffer(chimeSamples)
    }

    private fun playBuffer(samples: ShortArray) {
        scope.launch {
            runCatching {
                val byteSize = samples.size * 2
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(byteSize)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(samples, 0, samples.size)
                track.play()
                kotlinx.coroutines.delay((samples.size * 1000L / SAMPLE_RATE) + 40L)
                track.stop()
                track.release()
            }
        }
    }
}

val LocalButtonSoundEnabled = staticCompositionLocalOf { false }
