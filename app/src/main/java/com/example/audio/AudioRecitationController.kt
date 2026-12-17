package com.example.audio

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.PlaybackParams
import com.example.model.QuranCatalog
import com.example.model.ReciterAudioMode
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

data class AudioProgressState(
    val positionMs: Int = 0,
    val durationMs: Int = 0
)

data class AudioPlaybackState(
    val isActive: Boolean = false,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val isPausingBetweenRepeats: Boolean = false,
    val isFullSurahTrack: Boolean = false,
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
    val errorMessage: String? = null
)

private data class AudioSourceCandidate(
    val source: String,
    val isFullSurah: Boolean
)

class AudioRecitationController(
    private val scope: CoroutineScope,
    private val localFileProvider: (reciterId: String, surahNumber: Int, ayahNumber: Int) -> File,
    private val localFullSurahProvider: ((reciterId: String, surahNumber: Int) -> File)? = null,
    private val cachedStreamProvider: ((reciterId: String, surahNumber: Int, ayahNumber: Int) -> File)? = null,
    private val onPrefetchNext: ((reciterId: String, surahNumber: Int, ayahNumber: Int) -> Unit)? = null,
    private val onAyahAdvanced: (surahNumber: Int, ayahNumber: Int) -> Unit
) {
    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    private val _progressState = MutableStateFlow(AudioProgressState())
    val progressState: StateFlow<AudioProgressState> = _progressState.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null
    private var pauseDelayJob: Job? = null
    private var prepareTimeoutJob: Job? = null
    private var playbackGeneration = 0L
    private var pendingPrefetch: List<Triple<String, Int, Int>> = emptyList()

    fun playAyah(
        surahNumber: Int,
        ayahNumber: Int,
        reciterId: String,
        speed: Float,
        resetRepeatCounter: Boolean = true
    ) {
        pauseDelayJob?.cancel()
        val gen = ++playbackGeneration
        val surah = QuranCatalog.getSurah(surahNumber)
        val clampedAyah = ayahNumber.coerceIn(1, surah.ayahCount)
        val currentState = _state.value
        val reciter = QuranCatalog.getReciter(reciterId)

        val needsPerAyahControl = currentState.rangeLoopEnabled || currentState.repeatCountTarget != 1
        // Short surahs (Al-Fatiha in ruqyah/adhkar etc.): per-ayah light
        // files start instantly; a full-surah file spun for ages.
        val useFullSurah = !needsPerAyahControl &&
            reciter.audioMode == ReciterAudioMode.FULL_SURAH &&
            surah.ayahCount > 10

        val candidates = buildCandidateSources(
            reciterId = reciterId,
            surahNumber = surahNumber,
            ayahNumber = clampedAyah,
            preferFullSurah = useFullSurah
        )

        // If full surah stream is already playing for this same surah & reciter, just seek proportionally!
        val activePlayer = mediaPlayer
        if (useFullSurah &&
            activePlayer != null &&
            currentState.isActive &&
            currentState.isFullSurahTrack &&
            currentState.surahNumber == surahNumber &&
            currentState.reciterId == reciterId &&
            !currentState.isBuffering
        ) {
            val dur = runCatching { activePlayer.duration }.getOrDefault(0)
            if (dur > 0) {
                val targetMs = ((clampedAyah - 1).toFloat() / surah.ayahCount.toFloat() * dur).toInt()
                    .coerceIn(0, (dur - 500).coerceAtLeast(0))
                runCatching {
                    activePlayer.seekTo(targetMs)
                    if (!activePlayer.isPlaying) {
                        applySpeed(activePlayer, speed)
                        activePlayer.start()
                        startProgressTicker()
                    }
                    _state.update {
                        it.copy(
                            isPlaying = true,
                            ayahNumber = clampedAyah,
                            errorMessage = null
                        )
                    }
                    _progressState.value = AudioProgressState(positionMs = targetMs, durationMs = dur)
                    onAyahAdvanced(surahNumber, clampedAyah)
                    return
                }
            }
        }

        _state.update { current ->
            current.copy(
                isActive = true,
                isPlaying = false,
                isBuffering = true,
                isPausingBetweenRepeats = false,
                isFullSurahTrack = candidates.firstOrNull()?.isFullSurah ?: false,
                surahNumber = surahNumber,
                ayahNumber = clampedAyah,
                totalAyahsInSurah = surah.ayahCount,
                reciterId = reciterId,
                playbackSpeed = speed,
                currentRepeatIteration = if (resetRepeatCounter) 1 else current.currentRepeatIteration,
                errorMessage = null
            )
        }
        _progressState.value = AudioProgressState(0, 0)

        onAyahAdvanced(surahNumber, clampedAyah)

        if (!useFullSurah) {
            // Defer: prefetching now steals the weak connection from the
            // ayah the user is waiting for. Fired from onPrepared instead:
            // current ayah (instant replay) + next 3 (gapless advance).
            pendingPrefetch = buildList {
                add(Triple(reciterId, surahNumber, clampedAyah))
                var sNum = surahNumber; var aNum = clampedAyah
                repeat(3) {
                    val count = QuranCatalog.getSurah(sNum).ayahCount
                    if (aNum < count) aNum++ else { sNum = (sNum + 1).coerceAtMost(114); aNum = 1 }
                    add(Triple(reciterId, sNum, aNum))
                }
            }
        }

        val initialSeekFraction = if (useFullSurah && clampedAyah > 1) {
            (clampedAyah - 1).toFloat() / surah.ayahCount.toFloat()
        } else 0f

        startCandidateMediaPlayer(
            generation = gen,
            candidates = candidates,
            candidateIndex = 0,
            speed = speed,
            initialSeekFraction = initialSeekFraction
        )
    }

    private fun buildCandidateSources(
        reciterId: String,
        surahNumber: Int,
        ayahNumber: Int,
        preferFullSurah: Boolean
    ): List<AudioSourceCandidate> {
        val list = mutableListOf<AudioSourceCandidate>()
        if (preferFullSurah) {
            localFullSurahProvider?.invoke(reciterId, surahNumber)?.let { f ->
                if (f.exists() && f.length() > 8192L) {
                    list.add(AudioSourceCandidate(f.absolutePath, isFullSurah = true))
                }
            }
            QuranCatalog.fullSurahUrls(reciterId, surahNumber).forEach { url ->
                list.add(AudioSourceCandidate(url, isFullSurah = true))
            }
        }

        val localAyah = localFileProvider(reciterId, surahNumber, ayahNumber)
        if (localAyah.exists() && localAyah.length() > 8192L) {
            list.add(AudioSourceCandidate(localAyah.absolutePath, isFullSurah = false))
        }
        cachedStreamProvider?.invoke(reciterId, surahNumber, ayahNumber)?.let { cf ->
            if (cf.exists() && cf.length() > 8192L) {
                list.add(AudioSourceCandidate(cf.absolutePath, isFullSurah = false))
            }
        }
        QuranCatalog.candidateAudioUrlsForAyah(reciterId, surahNumber, ayahNumber).forEach { url ->
            list.add(AudioSourceCandidate(url, isFullSurah = false))
        }
        return list.distinctBy { it.source }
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

    fun seekTo(positionMs: Int) {
        val mp = mediaPlayer ?: return
        if (_state.value.isBuffering) return
        val dur = runCatching { mp.duration }.getOrDefault(0).coerceAtLeast(0)
        val target = positionMs.coerceIn(0, dur)
        runCatching {
            mp.seekTo(target)
            _progressState.value = AudioProgressState(positionMs = target, durationMs = dur)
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

        val playing = runCatching { player.isPlaying }.getOrDefault(false)
        if (playing) {
            // Guarded: MediaPlayer in error/idle state throws IllegalStateException.
            runCatching { player.pause() }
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
        if (current.isFullSurahTrack) {
            if (current.surahNumber < 114) {
                playAyah(current.surahNumber + 1, 1, current.reciterId, current.playbackSpeed)
            } else {
                stop()
            }
            return
        }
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
        if (current.isFullSurahTrack) {
            if (current.surahNumber > 1) {
                playAyah(current.surahNumber - 1, 1, current.reciterId, current.playbackSpeed)
            } else {
                seekTo(0)
            }
            return
        }
        val prev = (current.ayahNumber - 1).coerceAtLeast(1)
        playAyah(current.surahNumber, prev, current.reciterId, current.playbackSpeed)
    }

    fun toggleRepeatAyah() {
        val wasRepeat = _state.value.repeatAyah
        val st = _state.value
        _state.update {
            val nextRepeat = !it.repeatAyah
            it.copy(
                repeatAyah = nextRepeat,
                repeatCountTarget = if (nextRepeat) 0 else 1
            )
        }
        // If turning repeat on while streaming a full surah, restart cleanly at ayah level so loop works
        if (!wasRepeat && st.isActive && st.isFullSurahTrack) {
            playAyah(st.surahNumber, st.ayahNumber, st.reciterId, st.playbackSpeed)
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
        playbackGeneration++
        prepareTimeoutJob?.cancel()
        pauseDelayJob?.cancel()
        stopProgressTicker()
        releasePlayer()
        _state.update {
            it.copy(
                isActive = false,
                isPlaying = false,
                isBuffering = false,
                isPausingBetweenRepeats = false,
                isFullSurahTrack = false,
                rangeLoopEnabled = false,
                errorMessage = null
            )
        }
        _progressState.value = AudioProgressState(0, 0)
    }

    fun release() {
        playbackGeneration++
        prepareTimeoutJob?.cancel()
        pauseDelayJob?.cancel()
        stopProgressTicker()
        releasePlayer()
    }

    private fun startCandidateMediaPlayer(
        generation: Long,
        candidates: List<AudioSourceCandidate>,
        candidateIndex: Int,
        speed: Float,
        initialSeekFraction: Float
    ) {
        if (generation != playbackGeneration) return
        if (candidateIndex >= candidates.size) {
            stopProgressTicker()
            releasePlayer()
            _state.update {
                it.copy(
                    isBuffering = false,
                    isPlaying = false,
                    errorMessage = "Audio unavailable offline"
                )
            }
            return
        }

        val candidate = candidates[candidateIndex]
        stopProgressTicker()
        prepareTimeoutJob?.cancel()
        releasePlayer()

        var handledFailure = false
        fun tryFallback() {
            if (handledFailure || generation != playbackGeneration) return
            handledFailure = true
            // Corrupt/truncated local file: delete so it never blocks again
            if (!candidate.source.startsWith("http")) {
                runCatching { File(candidate.source).delete() }
            }
            startCandidateMediaPlayer(
                generation = generation,
                candidates = candidates,
                candidateIndex = candidateIndex + 1,
                speed = speed,
                initialSeekFraction = initialSeekFraction
            )
        }

        val player = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            setOnPreparedListener { mp ->
                prepareTimeoutJob?.cancel()
                if (generation != playbackGeneration) {
                    runCatching { mp.release() }
                    return@setOnPreparedListener
                }
                val dur = mp.duration.coerceAtLeast(0)
                if (candidate.isFullSurah && initialSeekFraction > 0f && dur > 0) {
                    val seekMs = (initialSeekFraction * dur).toInt().coerceIn(0, (dur - 500).coerceAtLeast(0))
                    runCatching { mp.seekTo(seekMs) }
                }
                applySpeed(mp, speed)
                mp.start()
                _state.update {
                    it.copy(
                        isBuffering = false,
                        isPlaying = true,
                        isFullSurahTrack = candidate.isFullSurah,
                        errorMessage = null
                    )
                }
                _progressState.value = AudioProgressState(
                    positionMs = runCatching { mp.currentPosition }.getOrDefault(0),
                    durationMs = dur
                )
                startProgressTicker()
                pendingPrefetch.forEach { (r, s, a) -> onPrefetchNext?.invoke(r, s, a) }
                pendingPrefetch = emptyList()
            }
            setOnCompletionListener {
                if (generation == playbackGeneration) {
                    handleTrackCompleted(candidate.isFullSurah)
                }
            }
            setOnErrorListener { _, _, _ ->
                tryFallback()
                true
            }
        }
        mediaPlayer = player

        runCatching {
            player.setDataSource(candidate.source)
            player.prepareAsync()
        }.onFailure {
            tryFallback()
        }
        // Remote source that does not start in time (weak connection,
        // huge full-surah file) -> fall back to the next, lighter source
        // instead of spinning forever.
        if (candidate.source.startsWith("http")) {
            prepareTimeoutJob = scope.launch {
                delay(if (candidate.isFullSurah) 10000 else 6000)
                if (generation == playbackGeneration && _state.value.isBuffering) {
                    tryFallback()
                }
            }
        }
    }

    private fun handleTrackCompleted(wasFullSurah: Boolean) {
        stopProgressTicker()
        val st = _state.value

        if (wasFullSurah) {
            if (st.repeatAyah || st.repeatCountTarget == 0) {
                playAyah(st.surahNumber, 1, st.reciterId, st.playbackSpeed, resetRepeatCounter = false)
            } else if (st.surahNumber < 114) {
                playAyah(st.surahNumber + 1, 1, st.reciterId, st.playbackSpeed, resetRepeatCounter = true)
            } else {
                val dur = _progressState.value.durationMs
                _state.update { it.copy(isPlaying = false) }
                _progressState.value = AudioProgressState(dur, dur)
            }
            return
        }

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

        // Advance continuously to next ayah / next surah
        if (st.rangeLoopEnabled) {
            val nextInRange = if (st.ayahNumber < st.rangeEndAyah) st.ayahNumber + 1 else st.rangeStartAyah
            playAyah(st.surahNumber, nextInRange, st.reciterId, st.playbackSpeed, resetRepeatCounter = true)
        } else if (st.ayahNumber < st.totalAyahsInSurah) {
            playAyah(st.surahNumber, st.ayahNumber + 1, st.reciterId, st.playbackSpeed, resetRepeatCounter = true)
        } else if (st.surahNumber < 114) {
            playAyah(st.surahNumber + 1, 1, st.reciterId, st.playbackSpeed, resetRepeatCounter = true)
        } else {
            val dur = _progressState.value.durationMs
            _state.update { it.copy(isPlaying = false) }
            _progressState.value = AudioProgressState(dur, dur)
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
                val st = _state.value
                if (mp != null && st.isPlaying) {
                    val pos = runCatching { mp.currentPosition }.getOrDefault(0)
                    val dur = runCatching { mp.duration }.getOrDefault(0).coerceAtLeast(0)
                    _progressState.value = AudioProgressState(positionMs = pos, durationMs = dur)

                    // Synchronize approximate highlighted ayah when streaming a full surah file
                    if (st.isFullSurahTrack && dur > 0 && st.totalAyahsInSurah > 1) {
                        val approxAyah = (((pos.toFloat() / dur.toFloat()) * st.totalAyahsInSurah).toInt() + 1)
                            .coerceIn(1, st.totalAyahsInSurah)
                        if (approxAyah != st.ayahNumber) {
                            _state.update { it.copy(ayahNumber = approxAyah) }
                            onAyahAdvanced(st.surahNumber, approxAyah)
                        }
                    }
                }
                // Poll fast only while playing; idle ticker costs nothing.
                delay(if (st.isPlaying) 400 else 1500)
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
