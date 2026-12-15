package com.example.audio

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.PlaybackParams
import com.example.model.QuranCatalog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

data class AudioPlaybackState(
    val isActive: Boolean = false,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val isPausingBetweenRepeats: Boolean = false,
    val surahNumber: Int = 1,
    val ayahNumber: Int = 1,
    val totalAyahsInSurah: Int = 7,
    val reciterId: String = "ar.alafasy",
    val playbackSpeed: Float = 1.0f,
    val repeatAyah: Boolean = false,
    val repeatCountTarget: Int = 1, // 1 = once, >1 = N times, 0 = infinite loop
    val currentRepeatIteration: Int = 1,
    val pauseBetweenRepeatsSec: Int = 0,
    val rangeLoopEnabled: Boolean = false,
    val rangeStartAyah: Int = 1,
    val rangeEndAyah: Int = 1,
    val positionMs: Int = 0,
    val durationMs: Int = 0,
    val errorMessage: String? = null
)

class AudioRecitationController(
    private val scope: CoroutineScope,
    private val localFileProvider: (reciterId: String, surahNumber: Int, ayahNumber: Int) -> File,
    private val onAyahAdvanced: (surahNumber: Int, ayahNumber: Int) -> Unit
) {
    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null
    private var pauseDelayJob: Job? = null

    fun playAyah(
        surahNumber: Int,
        ayahNumber: Int,
        reciterId: String,
        speed: Float,
        resetRepeatCounter: Boolean = true
    ) {
        pauseDelayJob?.cancel()
        val surah = QuranCatalog.getSurah(surahNumber)
        val clampedAyah = ayahNumber.coerceIn(1, surah.ayahCount)
        val localFile = localFileProvider(reciterId, surahNumber, clampedAyah)
        val source = if (localFile.exists() && localFile.length() > 0L) {
            localFile.absolutePath
        } else {
            QuranCatalog.audioUrlForAyah(reciterId, surahNumber, clampedAyah)
        }

        _state.update { current ->
            current.copy(
                isActive = true,
                isPlaying = false,
                isBuffering = true,
                isPausingBetweenRepeats = false,
                surahNumber = surahNumber,
                ayahNumber = clampedAyah,
                totalAyahsInSurah = surah.ayahCount,
                reciterId = reciterId,
                playbackSpeed = speed,
                currentRepeatIteration = if (resetRepeatCounter) 1 else current.currentRepeatIteration,
                positionMs = 0,
                durationMs = 0,
                errorMessage = null
            )
        }

        onAyahAdvanced(surahNumber, clampedAyah)
        startMediaPlayer(source, speed)
    }

    fun startHifzRangeLoop(
        surahNumber: Int,
        startAyah: Int,
        endAyah: Int,
        repeatPerAyah: Int,
        pauseSeconds: Int,
        reciterId: String,
        speed: Float
    ) {
        val surah = QuranCatalog.getSurah(surahNumber)
        val s = startAyah.coerceIn(1, surah.ayahCount)
        val e = endAyah.coerceIn(s, surah.ayahCount)
        _state.update {
            it.copy(
                rangeLoopEnabled = true,
                rangeStartAyah = s,
                rangeEndAyah = e,
                repeatCountTarget = repeatPerAyah,
                pauseBetweenRepeatsSec = pauseSeconds.coerceIn(0, 10),
                repeatAyah = repeatPerAyah == 0
            )
        }
        playAyah(surahNumber, s, reciterId, speed, resetRepeatCounter = true)
    }

    fun configureHifzRepeat(repeatPerAyah: Int, pauseSeconds: Int, rangeEnabled: Boolean, startAyah: Int, endAyah: Int) {
        val surah = QuranCatalog.getSurah(_state.value.surahNumber)
        val s = startAyah.coerceIn(1, surah.ayahCount)
        val e = endAyah.coerceIn(s, surah.ayahCount)
        _state.update {
            it.copy(
                repeatCountTarget = repeatPerAyah,
                pauseBetweenRepeatsSec = pauseSeconds.coerceIn(0, 10),
                rangeLoopEnabled = rangeEnabled,
                rangeStartAyah = s,
                rangeEndAyah = e,
                repeatAyah = repeatPerAyah == 0
            )
        }
    }

    fun togglePlayPause() {
        val current = _state.value
        val player = mediaPlayer
        if (player == null) {
            playAyah(current.surahNumber, current.ayahNumber, current.reciterId, current.playbackSpeed)
            return
        }
        if (current.isBuffering) return

        if (player.isPlaying) {
            player.pause()
            _state.update { it.copy(isPlaying = false) }
            stopProgressTicker()
        } else {
            runCatching {
                applySpeed(player, current.playbackSpeed)
                player.start()
                _state.update { it.copy(isPlaying = true, errorMessage = null) }
                startProgressTicker()
            }.onFailure {
                playAyah(current.surahNumber, current.ayahNumber, current.reciterId, current.playbackSpeed)
            }
        }
    }

    fun nextAyah() {
        pauseDelayJob?.cancel()
        val current = _state.value
        val next = current.ayahNumber + 1
        if (current.rangeLoopEnabled && next > current.rangeEndAyah) {
            playAyah(current.surahNumber, current.rangeStartAyah, current.reciterId, current.playbackSpeed)
        } else if (next <= current.totalAyahsInSurah) {
            playAyah(current.surahNumber, next, current.reciterId, current.playbackSpeed)
        } else if (current.surahNumber < 114) {
            playAyah(current.surahNumber + 1, 1, current.reciterId, current.playbackSpeed)
        } else {
            stop()
        }
    }

    fun previousAyah() {
        pauseDelayJob?.cancel()
        val current = _state.value
        val prev = (current.ayahNumber - 1).coerceAtLeast(1)
        playAyah(current.surahNumber, prev, current.reciterId, current.playbackSpeed)
    }

    fun toggleRepeatAyah() {
        _state.update {
            val nextRepeat = !it.repeatAyah
            it.copy(
                repeatAyah = nextRepeat,
                repeatCountTarget = if (nextRepeat) 0 else 1
            )
        }
    }

    fun setSpeed(speed: Float) {
        _state.update { it.copy(playbackSpeed = speed) }
        mediaPlayer?.let { player ->
            if (_state.value.isPlaying) {
                applySpeed(player, speed)
            }
        }
    }

    fun changeReciter(reciterId: String) {
        val current = _state.value
        _state.update { it.copy(reciterId = reciterId) }
        if (current.isActive) {
            playAyah(current.surahNumber, current.ayahNumber, reciterId, current.playbackSpeed)
        }
    }

    fun stop() {
        pauseDelayJob?.cancel()
        stopProgressTicker()
        releasePlayer()
        _state.update {
            it.copy(
                isActive = false,
                isPlaying = false,
                isBuffering = false,
                isPausingBetweenRepeats = false,
                rangeLoopEnabled = false,
                positionMs = 0,
                durationMs = 0,
                errorMessage = null
            )
        }
    }

    fun release() {
        pauseDelayJob?.cancel()
        stopProgressTicker()
        releasePlayer()
    }

    private fun startMediaPlayer(source: String, speed: Float) {
        stopProgressTicker()
        releasePlayer()

        val player = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            setOnPreparedListener { mp ->
                applySpeed(mp, speed)
                mp.start()
                _state.update {
                    it.copy(
                        isBuffering = false,
                        isPlaying = true,
                        durationMs = mp.duration.coerceAtLeast(0),
                        errorMessage = null
                    )
                }
                startProgressTicker()
            }
            setOnCompletionListener {
                handleAyahCompleted()
            }
            setOnErrorListener { _, _, _ ->
                _state.update {
                    it.copy(
                        isBuffering = false,
                        isPlaying = false,
                        errorMessage = "Audio unavailable offline"
                    )
                }
                stopProgressTicker()
                true
            }
        }
        mediaPlayer = player

        scope.launch(Dispatchers.IO) {
            runCatching {
                player.setDataSource(source)
                player.prepareAsync()
            }.onFailure {
                _state.update {
                    it.copy(
                        isBuffering = false,
                        isPlaying = false,
                        errorMessage = "Unable to play audio"
                    )
                }
            }
        }
    }

    private fun handleAyahCompleted() {
        stopProgressTicker()
        val st = _state.value
        val shouldRepeatCurrent = st.repeatAyah ||
            st.repeatCountTarget == 0 ||
            st.currentRepeatIteration < st.repeatCountTarget

        if (shouldRepeatCurrent) {
            val nextIter = st.currentRepeatIteration + 1
            val pauseSec = st.pauseBetweenRepeatsSec
            if (pauseSec > 0) {
                _state.update {
                    it.copy(
                        isPlaying = false,
                        isPausingBetweenRepeats = true,
                        currentRepeatIteration = nextIter
                    )
                }
                pauseDelayJob = scope.launch {
                    delay(pauseSec * 1000L)
                    playAyah(
                        surahNumber = st.surahNumber,
                        ayahNumber = st.ayahNumber,
                        reciterId = st.reciterId,
                        speed = st.playbackSpeed,
                        resetRepeatCounter = false
                    )
                }
            } else {
                _state.update { it.copy(currentRepeatIteration = nextIter) }
                playAyah(
                    surahNumber = st.surahNumber,
                    ayahNumber = st.ayahNumber,
                    reciterId = st.reciterId,
                    speed = st.playbackSpeed,
                    resetRepeatCounter = false
                )
            }
            return
        }

        // Advance to next ayah (within range or full surah)
        if (st.rangeLoopEnabled) {
            val nextInRange = if (st.ayahNumber < st.rangeEndAyah) st.ayahNumber + 1 else st.rangeStartAyah
            playAyah(st.surahNumber, nextInRange, st.reciterId, st.playbackSpeed, resetRepeatCounter = true)
        } else if (st.ayahNumber < st.totalAyahsInSurah) {
            playAyah(st.surahNumber, st.ayahNumber + 1, st.reciterId, st.playbackSpeed, resetRepeatCounter = true)
        } else {
            _state.update { it.copy(isPlaying = false, positionMs = it.durationMs) }
        }
    }

    private fun applySpeed(player: MediaPlayer, speed: Float) {
        runCatching {
            val params: PlaybackParams = player.playbackParams
            params.speed = speed
            player.playbackParams = params
        }
    }

    private fun startProgressTicker() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (true) {
                val mp = mediaPlayer
                if (mp != null && _state.value.isPlaying) {
                    val pos = runCatching { mp.currentPosition }.getOrDefault(0)
                    val dur = runCatching { mp.duration }.getOrDefault(0)
                    _state.update { it.copy(positionMs = pos, durationMs = dur.coerceAtLeast(0)) }
                }
                delay(250)
            }
        }
    }

    private fun stopProgressTicker() {
        progressJob?.cancel()
        progressJob = null
    }

    private fun releasePlayer() {
        runCatching { mediaPlayer?.stop() }
        runCatching { mediaPlayer?.release() }
        mediaPlayer = null
    }
}
