package com.example.player

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaMetadata
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.PresetReverb
import android.media.session.MediaSession
import android.media.session.PlaybackState as PlatformPlaybackState
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.os.SystemClock
import androidx.core.content.ContextCompat
import coil.Coil
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.example.data.model.LyricsState
import com.example.data.model.PlaybackState
import com.example.data.model.RepeatMode
import com.example.data.model.RetroPalette
import com.example.data.model.Track
import com.example.data.repository.MusicRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import kotlin.random.Random

class PlayerController(
    private val context: Context,
    private val repository: MusicRepository
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    private val _state = MutableStateFlow(PlaybackState())
    val state: StateFlow<PlaybackState> = _state.asStateFlow()

    private val _lyricsState = MutableStateFlow<LyricsState>(LyricsState.Idle)
    val lyricsState: StateFlow<LyricsState> = _lyricsState.asStateFlow()

    private val _palette = MutableStateFlow(RetroPalette.Default)
    val palette: StateFlow<RetroPalette> = _palette.asStateFlow()

    private val _artworkBitmap = MutableStateFlow<Bitmap?>(null)
    val artworkBitmap: StateFlow<Bitmap?> = _artworkBitmap.asStateFlow()

    private val _isAppInForeground = MutableStateFlow(true)
    val isAppInForeground: StateFlow<Boolean> = _isAppInForeground.asStateFlow()

    private val _dynamicIslandEnabled = MutableStateFlow(true)
    val dynamicIslandEnabled: StateFlow<Boolean> = _dynamicIslandEnabled.asStateFlow()

    private val _sleepTimerRemainingSec = MutableStateFlow<Int?>(null)
    val sleepTimerRemainingSec: StateFlow<Int?> = _sleepTimerRemainingSec.asStateFlow()

    private val _sleepTimerEndOfTrack = MutableStateFlow(false)
    val sleepTimerEndOfTrack: StateFlow<Boolean> = _sleepTimerEndOfTrack.asStateFlow()

    var onSleepTimerTriggered: (() -> Unit)? = null

    val mediaSession: MediaSession = MediaSession(context, "MineChordMediaSession").apply {
        setCallback(object : MediaSession.Callback() {
            override fun onPlay() = resume()
            override fun onPause() = pause()
            override fun onSkipToNext() = skipNext()
            override fun onSkipToPrevious() = skipPrevious()
            override fun onSeekTo(pos: Long) = seekTo(pos)
            override fun onStop() = pause()
        })
        isActive = true
    }

    private var mediaPlayer: MediaPlayer? = null
    private var isPlayerPrepared = false
    private var isPlayerError = false
    private var playWhenPrepared = true
    private var pendingSeekMs: Long? = null
    private var prepareJob: Job? = null
    private var progressJob: Job? = null
    private var artworkJob: Job? = null
    private var lyricsJob: Job? = null
    private var sleepTimerJob: Job? = null
    private var currentArtworkBitmap: Bitmap? = null
    private var lastLyricsTrackId: String? = null
    private var focusRequest: AudioFocusRequest? = null
    private var resumeOnFocusGain = false
    private var voiceChangerEnabled = false
    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var presetReverb: PresetReverb? = null
    private var attachedAudioSessionId: Int = -1

    private val focusChangeListener = AudioManager.OnAudioFocusChangeListener { change ->
        when (change) {
            AudioManager.AUDIOFOCUS_LOSS -> {
                resumeOnFocusGain = false
                pause()
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                resumeOnFocusGain = _state.value.isPlaying
                pause()
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                mediaPlayer?.setVolume(0.25f, 0.25f)
            }
            AudioManager.AUDIOFOCUS_GAIN -> {
                mediaPlayer?.setVolume(1f, 1f)
                if (resumeOnFocusGain) {
                    resumeOnFocusGain = false
                    resume()
                }
            }
        }
    }

    fun getCurrentArtwork(): Bitmap? = currentArtworkBitmap

    fun setAppInForeground(inForeground: Boolean) {
        _isAppInForeground.value = inForeground
        if (_state.value.currentTrack != null) {
            notifyService()
        }
    }

    fun updateDynamicIslandEnabled(enabled: Boolean) {
        _dynamicIslandEnabled.value = enabled
        if (_state.value.currentTrack != null) {
            notifyService()
        }
    }

    fun updatePalette(palette: RetroPalette) {
        _palette.value = palette
    }

    fun refreshLyricsForTrack(trackId: String) {
        val current = _state.value.currentTrack ?: return
        if (current.id != trackId) return
        loadLyricsForTrack(current)
    }

    fun updateVoiceChanger(enabled: Boolean) {
        if (voiceChangerEnabled == enabled) return
        voiceChangerEnabled = enabled
        val player = mediaPlayer
        if (player != null && isPlayerPrepared && !isPlayerError) {
            applyVoiceEffectsIfReady(player)
            if (_state.value.isPlaying) {
                applyPlaybackParams(player)
            }
        } else if (!enabled) {
            releaseAudioEffects()
        }
        updateMediaSessionState()
    }

    fun playTrack(track: Track, newQueue: List<Track>? = null, skipDirection: Int? = null) {
        val prevIndex = _state.value.queueIndex
        val queue = when {
            !newQueue.isNullOrEmpty() -> newQueue
            _state.value.queue.any { it.id == track.id } -> _state.value.queue
            else -> listOf(track)
        }
        val index = queue.indexOfFirst { it.id == track.id }.coerceAtLeast(0)
        val resolvedDir = skipDirection ?: when {
            prevIndex >= 0 && index < prevIndex -> -1
            else -> 1
        }
        _state.update {
            it.copy(
                currentTrack = track,
                queue = queue,
                queueIndex = index,
                isBuffering = true,
                isPlaying = false,
                positionMs = 0L,
                positionAnchorElapsedMs = SystemClock.elapsedRealtime(),
                durationMs = track.durationSec * 1000L,
                lastSkipDirection = resolvedDir,
                errorMessage = null
            )
        }
        prepareJob?.cancel()
        prepareJob = scope.launch {
            val offlinePath = repository.resolveOfflinePathIfPresent(track.id)
            val resolvedTrack = if (offlinePath != null) {
                track.copy(localFilePath = offlinePath)
            } else {
                track
            }
            repository.recordRecentPlay(resolvedTrack)
            _state.update { it.copy(currentTrack = resolvedTrack) }
            prepareAndStart(resolvedTrack)
        }
        loadArtworkForSession(track)
        loadLyricsForTrack(track)
    }

    fun playFromQueueIndex(index: Int) {
        val queue = _state.value.queue
        if (index !in queue.indices) return
        val dir = if (index < _state.value.queueIndex) -1 else 1
        playTrack(queue[index], queue, skipDirection = dir)
    }

    fun addToQueue(track: Track) {
        _state.update { current ->
            if (current.queue.isEmpty()) {
                return@update current.copy(queue = listOf(track))
            }
            if (current.queue.any { it.id == track.id }) {
                current
            } else {
                current.copy(queue = current.queue + track)
            }
        }
    }

    fun removeFromQueue(index: Int) {
        val current = _state.value
        if (index !in current.queue.indices) return
        val mutable = current.queue.toMutableList()
        mutable.removeAt(index)
        val newIndex = when {
            mutable.isEmpty() -> -1
            index < current.queueIndex -> current.queueIndex - 1
            index == current.queueIndex -> current.queueIndex.coerceAtMost(mutable.lastIndex)
            else -> current.queueIndex
        }
        _state.update { it.copy(queue = mutable, queueIndex = newIndex) }
    }

    fun togglePlayPause() {
        val current = _state.value
        if (current.currentTrack == null) return
        if (current.isPlaying) pause() else resume()
    }

    fun resume() {
        val player = mediaPlayer
        val track = _state.value.currentTrack ?: return
        if (player == null || isPlayerError) {
            playWhenPrepared = true
            prepareAndStart(track)
            return
        }
        if (!isPlayerPrepared) {
            playWhenPrepared = true
            return
        }
        if (requestAudioFocus()) {
            runCatching {
                applyVoiceEffectsIfReady(player)
                player.start()
                applyPlaybackParams(player)
                val nowPos = runCatching { player.currentPosition.toLong() }.getOrDefault(_state.value.positionMs).coerceAtLeast(0L)
                _state.update {
                    it.copy(
                        isPlaying = true,
                        isBuffering = false,
                        positionMs = nowPos,
                        positionAnchorElapsedMs = SystemClock.elapsedRealtime(),
                        errorMessage = null
                    )
                }
                startProgressTicker()
                updateMediaSessionState()
                notifyService()
            }.onFailure {
                prepareAndStart(track)
            }
        }
    }

    fun pause() {
        playWhenPrepared = false
        if (isPlayerPrepared && !isPlayerError) {
            runCatching {
                if (mediaPlayer?.isPlaying == true) {
                    mediaPlayer?.pause()
                }
            }
        }
        val pausedPos = if (isPlayerPrepared && !isPlayerError) {
            runCatching { mediaPlayer?.currentPosition?.toLong() }.getOrNull()?.coerceAtLeast(0L)
        } else null
        progressJob?.cancel()
        _state.update {
            it.copy(
                isPlaying = false,
                isBuffering = false,
                positionMs = pausedPos ?: it.positionMs,
                positionAnchorElapsedMs = SystemClock.elapsedRealtime()
            )
        }
        updateMediaSessionState()
        notifyService()
    }

    fun seekTo(positionMs: Long) {
        val clamped = positionMs.coerceIn(0L, _state.value.durationMs.coerceAtLeast(1L))
        if (isPlayerPrepared && !isPlayerError) {
            runCatching {
                mediaPlayer?.seekTo(clamped.toInt())
            }
        } else {
            pendingSeekMs = clamped
        }
        _state.update {
            it.copy(
                positionMs = clamped,
                positionAnchorElapsedMs = SystemClock.elapsedRealtime()
            )
        }
        updateMediaSessionState()
    }

    fun toggleShuffle() {
        _state.update { it.copy(shuffleEnabled = !it.shuffleEnabled) }
    }

    fun cycleRepeatMode() {
        _state.update { current ->
            val next = when (current.repeatMode) {
                RepeatMode.OFF -> RepeatMode.ALL
                RepeatMode.ALL -> RepeatMode.ONE
                RepeatMode.ONE -> RepeatMode.OFF
            }
            current.copy(repeatMode = next)
        }
    }

    fun skipNext() {
        val current = _state.value
        val queue = current.queue
        if (queue.isEmpty()) return

        if (current.repeatMode == RepeatMode.ONE) {
            seekTo(0L)
            resume()
            return
        }

        val nextIndex = if (current.shuffleEnabled && queue.size > 1) {
            var candidate = Random.nextInt(queue.size)
            while (candidate == current.queueIndex) {
                candidate = Random.nextInt(queue.size)
            }
            candidate
        } else {
            val proposed = current.queueIndex + 1
            if (proposed < queue.size) proposed else 0
        }
        playTrack(queue[nextIndex], queue, skipDirection = 1)
    }

    fun skipPrevious() {
        val current = _state.value
        if (current.positionMs > 4_000L) {
            seekTo(0L)
            return
        }
        val queue = current.queue
        if (queue.isEmpty()) return
        val prevIndex = if (current.queueIndex > 0) current.queueIndex - 1 else queue.lastIndex
        playTrack(queue[prevIndex], queue, skipDirection = -1)
    }

    fun setSleepTimerMinutes(minutes: Int) {
        sleepTimerJob?.cancel()
        _sleepTimerEndOfTrack.value = false
        if (minutes <= 0) {
            _sleepTimerRemainingSec.value = null
            return
        }
        val totalSec = minutes * 60
        _sleepTimerRemainingSec.value = totalSec
        sleepTimerJob = scope.launch {
            var remaining = totalSec
            while (remaining > 0) {
                delay(1_000L)
                remaining -= 1
                _sleepTimerRemainingSec.value = remaining
            }
            _sleepTimerRemainingSec.value = null
            pause()
            onSleepTimerTriggered?.invoke()
        }
    }

    fun setSleepTimerEndOfTrack(enabled: Boolean) {
        sleepTimerJob?.cancel()
        _sleepTimerRemainingSec.value = null
        _sleepTimerEndOfTrack.value = enabled
    }

    fun cancelSleepTimer() {
        sleepTimerJob?.cancel()
        _sleepTimerRemainingSec.value = null
        _sleepTimerEndOfTrack.value = false
    }

    fun stopAndClose() {
        prepareJob?.cancel()
        prepareJob = null
        lyricsJob?.cancel()
        lyricsJob = null
        lastLyricsTrackId = null
        cancelSleepTimer()
        releasePlayer()
        currentArtworkBitmap = null
        _artworkBitmap.value = null
        _lyricsState.value = LyricsState.Idle
        _palette.value = RetroPalette.Default
        _state.value = PlaybackState()
        updateMediaSessionState()
        runCatching {
            val stopIntent = Intent(context, PlaybackService::class.java).apply {
                action = PlaybackService.ACTION_STOP
            }
            context.startService(stopIntent)
        }
    }

    fun dismissError() {
        _state.update { it.copy(errorMessage = null) }
    }

    private fun prepareAndStart(track: Track) {
        releasePlayer()
        val source = track.effectiveSource
        if (source.isBlank()) {
            _state.update {
                it.copy(
                    isBuffering = false,
                    isPlaying = false,
                    errorMessage = "No playable audio URL found for this track."
                )
            }
            return
        }

        if (!requestAudioFocus()) {
            _state.update {
                it.copy(
                    isBuffering = false,
                    isPlaying = false,
                    errorMessage = "Audio focus unavailable right now."
                )
            }
            return
        }

        val player = MediaPlayer()
        mediaPlayer = player
        isPlayerPrepared = false
        isPlayerError = false
        playWhenPrepared = true
        pendingSeekMs = null
        runCatching {
            player.setWakeMode(context, PowerManager.PARTIAL_WAKE_LOCK)
            player.setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            when {
                source.startsWith("http://") || source.startsWith("https://") -> {
                    player.setDataSource(source)
                }
                source.startsWith("content://") -> {
                    player.setDataSource(context, Uri.parse(source))
                }
                else -> {
                    val file = File(source)
                    if (!file.exists()) {
                        throw IllegalStateException("Local audio file not found.")
                    }
                    player.setDataSource(file.absolutePath)
                }
            }

            player.setOnPreparedListener { mp ->
                if (mediaPlayer !== mp) return@setOnPreparedListener
                isPlayerPrepared = true
                isPlayerError = false
                val dur = runCatching { mp.duration.toLong() }.getOrDefault(0L)
                    .takeIf { it > 0L } ?: (track.durationSec * 1000L)
                pendingSeekMs?.let { target ->
                    pendingSeekMs = null
                    runCatching { mp.seekTo(target.coerceIn(0L, dur.coerceAtLeast(1L)).toInt()) }
                }
                val shouldPlay = playWhenPrepared
                val startPos = runCatching { mp.currentPosition.toLong() }.getOrDefault(0L).coerceAtLeast(0L)
                _state.update {
                    it.copy(
                        isBuffering = false,
                        isPlaying = shouldPlay,
                        positionMs = startPos,
                        positionAnchorElapsedMs = SystemClock.elapsedRealtime(),
                        durationMs = dur,
                        errorMessage = null
                    )
                }
                applyVoiceEffectsIfReady(mp)
                if (shouldPlay) {
                    runCatching {
                        mp.start()
                        applyPlaybackParams(mp)
                    }
                    startProgressTicker()
                }
                updateMediaMetadata(track, dur)
                updateMediaSessionState()
                notifyService()
            }

            player.setOnCompletionListener { mp ->
                if (mediaPlayer !== mp) return@setOnCompletionListener
                if (_sleepTimerEndOfTrack.value) {
                    _sleepTimerEndOfTrack.value = false
                    progressJob?.cancel()
                    _state.update {
                        it.copy(
                            isPlaying = false,
                            positionMs = it.durationMs,
                            positionAnchorElapsedMs = SystemClock.elapsedRealtime()
                        )
                    }
                    updateMediaSessionState()
                    notifyService()
                    onSleepTimerTriggered?.invoke()
                    return@setOnCompletionListener
                }
                val snap = _state.value
                when (snap.repeatMode) {
                    RepeatMode.ONE -> {
                        seekTo(0L)
                        resume()
                    }
                    RepeatMode.ALL -> skipNext()
                    RepeatMode.OFF -> {
                        if (snap.queueIndex < snap.queue.lastIndex) {
                            skipNext()
                        } else {
                            progressJob?.cancel()
                            _state.update {
                                it.copy(
                                    isPlaying = false,
                                    positionMs = it.durationMs,
                                    positionAnchorElapsedMs = SystemClock.elapsedRealtime()
                                )
                            }
                            updateMediaSessionState()
                            notifyService()
                        }
                    }
                }
            }

            player.setOnErrorListener { mp, what, extra ->
                if (mediaPlayer !== mp) return@setOnErrorListener true
                isPlayerError = true
                isPlayerPrepared = false
                progressJob?.cancel()
                _state.update {
                    it.copy(
                        isBuffering = false,
                        isPlaying = false,
                        errorMessage = "Couldn't load stream ($what/$extra). Try another song."
                    )
                }
                updateMediaSessionState()
                notifyService()
                true
            }

            player.prepareAsync()
            updateMediaMetadata(track, track.durationSec * 1000L)
            updateMediaSessionState()
            notifyService()
        }.onFailure { err ->
            releasePlayer()
            _state.update {
                it.copy(
                    isBuffering = false,
                    isPlaying = false,
                    errorMessage = err.message ?: "Unable to start playback."
                )
            }
            updateMediaSessionState()
        }
    }

    private fun startProgressTicker() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (true) {
                val player = mediaPlayer
                if (player != null && isPlayerPrepared && !isPlayerError && _state.value.isPlaying) {
                    val pos = runCatching { player.currentPosition.toLong() }.getOrDefault(0L)
                    val dur = runCatching { player.duration.toLong() }.getOrDefault(0L)
                    _state.update {
                        it.copy(
                            positionMs = pos.coerceAtLeast(0L),
                            positionAnchorElapsedMs = SystemClock.elapsedRealtime(),
                            durationMs = if (dur > 0L) dur else it.durationMs
                        )
                    }
                }
                delay(350L)
            }
        }
    }

    private fun loadLyricsForTrack(track: Track) {
        lastLyricsTrackId = track.id
        lyricsJob?.cancel()
        _lyricsState.value = LyricsState.Loading
        lyricsJob = scope.launch {
            val loaded = repository.fetchLyrics(track)
            if (_state.value.currentTrack?.id == track.id) {
                _lyricsState.value = loaded
            }
        }
    }

    private fun loadArtworkForSession(track: Track) {
        artworkJob?.cancel()
        currentArtworkBitmap = null
        _artworkBitmap.value = null
        if (track.artworkUrl.isBlank()) return
        artworkJob = scope.launch(Dispatchers.IO) {
            val bitmap = runCatching {
                val loader = Coil.imageLoader(context)
                val req = ImageRequest.Builder(context)
                    .data(track.artworkUrl)
                    .size(256, 256)
                    .allowHardware(false)
                    .build()
                val res = loader.execute(req)
                (res as? SuccessResult)?.drawable?.let { (it as? BitmapDrawable)?.bitmap }
            }.getOrNull()
            if (_state.value.currentTrack?.id == track.id && bitmap != null) {
                currentArtworkBitmap = bitmap
                _artworkBitmap.value = bitmap
                updateMediaMetadata(track, _state.value.durationMs)
                notifyService()
            }
        }
    }

    private fun updateMediaMetadata(track: Track, durationMs: Long) {
        val builder = MediaMetadata.Builder()
            .putString(MediaMetadata.METADATA_KEY_MEDIA_ID, track.id)
            .putString(MediaMetadata.METADATA_KEY_TITLE, track.title)
            .putString(MediaMetadata.METADATA_KEY_ARTIST, track.displayArtist)
            .putString(MediaMetadata.METADATA_KEY_ALBUM, track.displayAlbum)
            .putLong(MediaMetadata.METADATA_KEY_DURATION, durationMs.coerceAtLeast(0L))
        currentArtworkBitmap?.let {
            builder.putBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART, it)
        }
        mediaSession.setMetadata(builder.build())
    }

    private fun updateMediaSessionState() {
        val snap = _state.value
        val stateCode = when {
            snap.isBuffering -> PlatformPlaybackState.STATE_BUFFERING
            snap.isPlaying -> PlatformPlaybackState.STATE_PLAYING
            snap.currentTrack != null -> PlatformPlaybackState.STATE_PAUSED
            else -> PlatformPlaybackState.STATE_NONE
        }
        val actions = PlatformPlaybackState.ACTION_PLAY or
            PlatformPlaybackState.ACTION_PAUSE or
            PlatformPlaybackState.ACTION_PLAY_PAUSE or
            PlatformPlaybackState.ACTION_SKIP_TO_NEXT or
            PlatformPlaybackState.ACTION_SKIP_TO_PREVIOUS or
            PlatformPlaybackState.ACTION_SEEK_TO or
            PlatformPlaybackState.ACTION_STOP

        val speed = if (snap.isPlaying) 1f else 0f
        mediaSession.setPlaybackState(
            PlatformPlaybackState.Builder()
                .setActions(actions)
                .setState(stateCode, snap.positionMs, speed)
                .build()
        )
    }

    private fun notifyService() {
        val track = _state.value.currentTrack ?: return
        val intent = Intent(context, PlaybackService::class.java).apply {
            action = PlaybackService.ACTION_UPDATE
        }
        runCatching {
            if (_state.value.isPlaying) {
                ContextCompat.startForegroundService(context, intent)
            } else {
                context.startService(intent)
            }
        }
    }

    private fun requestAudioFocus(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val req = focusRequest ?: AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setOnAudioFocusChangeListener(focusChangeListener)
                .build()
                .also { focusRequest = it }
            audioManager.requestAudioFocus(req) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        } else {
            @Suppress("DEPRECATION")
            audioManager.requestAudioFocus(
                focusChangeListener,
                AudioManager.STREAM_MUSIC,
                AudioManager.AUDIOFOCUS_GAIN
            ) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        }
    }

    private fun applyPlaybackParams(player: MediaPlayer) {
        if (!isPlayerPrepared || isPlayerError) return
        // Realistic pixel Minecraft voice keeps exact song tempo while lifting pitch cleanly
        val targetPitch = if (voiceChangerEnabled) PIXEL_VOICE_PITCH else 1.0f
        val targetSpeed = 1.0f
        runCatching {
            val params = runCatching { player.playbackParams }.getOrNull() ?: PlaybackParams()
            params.setAudioFallbackMode(PlaybackParams.AUDIO_FALLBACK_MODE_DEFAULT)
            params.setPitch(targetPitch)
            params.setSpeed(targetSpeed)
            player.playbackParams = params
        }
    }

    private fun applyVoiceEffectsIfReady(player: MediaPlayer) {
        if (!voiceChangerEnabled) {
            releaseAudioEffects()
            return
        }
        val sessionId = runCatching { player.audioSessionId }.getOrDefault(-1)
        if (sessionId <= 0) return

        if (attachedAudioSessionId != sessionId) {
            releaseAudioEffects()
            attachedAudioSessionId = sessionId
            equalizer = runCatching { Equalizer(0, sessionId) }.getOrNull()
            bassBoost = runCatching { BassBoost(0, sessionId) }.getOrNull()
            presetReverb = runCatching { PresetReverb(0, sessionId) }.getOrNull()
        }

        // Single tuned realistic pixel Minecraft DSP curve:
        // tight low cut + wooden blocky lower-mid + crisp voxel nasal presence + soft retro roll-off
        equalizer?.let { eq ->
            runCatching {
                val range = eq.bandLevelRange
                val minLevel = range.getOrElse(0) { (-1500).toShort() }.toInt()
                val maxLevel = range.getOrElse(1) { 1500.toShort() }.toInt()
                val bands = eq.numberOfBands.toInt()
                for (bandIdx in 0 until bands) {
                    val band = bandIdx.toShort()
                    val freqHz = eq.getCenterFreq(band) / 1000
                    val ratio = when {
                        freqHz < 220 -> -0.70f
                        freqHz in 220..500 -> -0.18f
                        freqHz in 501..1100 -> 0.45f
                        freqHz in 1101..2800 -> 0.78f
                        freqHz in 2801..5200 -> 0.50f
                        freqHz > 7500 -> -0.45f
                        else -> 0.12f
                    }
                    val target = if (ratio >= 0f) {
                        (maxLevel * ratio).toInt()
                    } else {
                        (minLevel * -ratio).toInt()
                    }.coerceIn(minLevel, maxLevel).toShort()
                    eq.setBandLevel(band, target)
                }
                eq.enabled = true
            }
        }

        bassBoost?.let { bb ->
            runCatching {
                bb.setStrength(0.toShort())
                bb.enabled = false
            }
        }

        presetReverb?.let { rv ->
            runCatching {
                rv.preset = PresetReverb.PRESET_SMALLROOM
                rv.enabled = true
            }
        }
    }

    private companion object {
        const val PIXEL_VOICE_PITCH = 1.20f
    }

    private fun releaseAudioEffects() {
        runCatching {
            equalizer?.enabled = false
            equalizer?.release()
        }
        runCatching {
            bassBoost?.enabled = false
            bassBoost?.release()
        }
        runCatching {
            presetReverb?.enabled = false
            presetReverb?.release()
        }
        equalizer = null
        bassBoost = null
        presetReverb = null
        attachedAudioSessionId = -1
    }

    private fun releasePlayer() {
        progressJob?.cancel()
        releaseAudioEffects()
        val old = mediaPlayer
        val wasPrepared = isPlayerPrepared
        val hadError = isPlayerError
        mediaPlayer = null
        isPlayerPrepared = false
        isPlayerError = false
        pendingSeekMs = null
        if (old != null) {
            runCatching {
                old.setOnPreparedListener(null)
                old.setOnCompletionListener(null)
                old.setOnErrorListener(null)
            }
            // Only call stop() when prepared & healthy; calling stop() while PREPARING logs error (-38, 0)
            if (wasPrepared && !hadError) {
                runCatching { old.stop() }
            }
            runCatching { old.release() }
        }
    }
}
