package com.example.player

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import com.example.MainActivity
import com.example.R
import com.example.SargamApplication
import com.example.data.model.LyricsState
import com.example.ui.components.computeLiveLyricSync
import com.example.widget.MineChordWidgetUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class PlaybackService : Service() {

    private val controller by lazy {
        (application as SargamApplication).playerController
    }
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var dynamicIsland: PixelDynamicIslandOverlay
    private var dismissedThisBackgroundSession = false
    private var lastNotificationLyric: String? = null
    private var lastNotificationTrackId: String? = null
    private var lastNotificationIsPlaying: Boolean? = null
    private var lastWidgetUpdateMs: Long = 0L
    private var lastWidgetLyric: String? = null
    private var lastWidgetTrackId: String? = null
    private var lastWidgetIsPlaying: Boolean? = null

    override fun onCreate() {
        super.onCreate()
        createChannelIfNeeded()
        dynamicIsland = PixelDynamicIslandOverlay(
            context = this,
            onPrev = { controller.skipPrevious() },
            onTogglePlayPause = { controller.togglePlayPause() },
            onNext = { controller.skipNext() },
            onDismissOverlay = { dismissedThisBackgroundSession = true }
        )
        observePlaybackForOverlayAndNotification()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PREV -> controller.skipPrevious()
            ACTION_TOGGLE -> controller.togglePlayPause()
            ACTION_NEXT -> controller.skipNext()
            ACTION_STOP -> {
                controller.pause()
                dynamicIsland.hideWithShatter()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }
        }
        updateNotification(force = true)
        syncDynamicIsland()
        return START_STICKY
    }

    override fun onDestroy() {
        dynamicIsland.hideImmediately()
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun observePlaybackForOverlayAndNotification() {
        serviceScope.launch {
            controller.isAppInForeground.collect { inFg ->
                if (inFg) {
                    dismissedThisBackgroundSession = false
                }
                syncDynamicIsland()
            }
        }
        serviceScope.launch {
            combine(
                controller.state,
                controller.lyricsState,
                controller.palette,
                controller.artworkBitmap,
                controller.dynamicIslandEnabled
            ) { state, lyrics, palette, artwork, enabled ->
                OverlaySnapshot(state, lyrics, palette, artwork, enabled)
            }.collect { snap ->
                if (!controller.isAppInForeground.value &&
                    snap.enabled &&
                    snap.state.currentTrack != null &&
                    !dismissedThisBackgroundSession
                ) {
                    dynamicIsland.showOrUpdate(
                        playbackState = snap.state,
                        lyricsState = snap.lyrics,
                        palette = snap.palette,
                        artwork = snap.artwork
                    )
                } else {
                    dynamicIsland.hideWithShatter()
                }

                // Update notification only when track, play state, or live active lyric line changes
                val activeLyric = resolveActiveLyricLine(snap.lyrics, snap.state.positionMs, snap.state.durationMs)
                val trackId = snap.state.currentTrack?.id
                if (trackId != lastNotificationTrackId ||
                    snap.state.isPlaying != lastNotificationIsPlaying ||
                    activeLyric != lastNotificationLyric
                ) {
                    updateNotification(force = false, liveLyric = activeLyric)
                }

                // Update pinned home screen widgets on track/state/lyric change or every ~1s for progress bar
                val nowMs = android.os.SystemClock.elapsedRealtime()
                val shouldUpdateWidgets = trackId != lastWidgetTrackId ||
                    snap.state.isPlaying != lastWidgetIsPlaying ||
                    activeLyric != lastWidgetLyric ||
                    (snap.state.isPlaying && nowMs - lastWidgetUpdateMs >= 1000L)
                if (shouldUpdateWidgets) {
                    lastWidgetUpdateMs = nowMs
                    lastWidgetTrackId = trackId
                    lastWidgetIsPlaying = snap.state.isPlaying
                    lastWidgetLyric = activeLyric
                    runCatching {
                        MineChordWidgetUpdater.updateAll(
                            context = this@PlaybackService,
                            playbackState = snap.state,
                            lyricsState = snap.lyrics,
                            artwork = snap.artwork
                        )
                    }
                }
            }
        }
    }

    private fun syncDynamicIsland() {
        val state = controller.state.value
        val enabled = controller.dynamicIslandEnabled.value
        val inFg = controller.isAppInForeground.value
        if (!inFg && enabled && state.currentTrack != null && !dismissedThisBackgroundSession) {
            dynamicIsland.showOrUpdate(
                playbackState = state,
                lyricsState = controller.lyricsState.value,
                palette = controller.palette.value,
                artwork = controller.artworkBitmap.value
            )
        } else {
            dynamicIsland.hideWithShatter()
        }
    }

    private fun resolveActiveLyricLine(
        lyrics: LyricsState,
        positionMs: Long,
        durationMs: Long
    ): String? {
        if (lyrics is LyricsState.Synced && lyrics.lines.isNotEmpty()) {
            val sync = computeLiveLyricSync(lyrics.lines, positionMs, durationMs)
            if (sync.isBeforeFirstLine) return null
            val line = lyrics.lines.getOrNull(sync.activeIndex) ?: return null
            return line.text.ifBlank { line.originalText }.trim().takeIf { it.isNotEmpty() }
        }
        return null
    }

    private fun updateNotification(force: Boolean = false, liveLyric: String? = null) {
        val snap = controller.state.value
        val track = snap.currentTrack ?: run {
            lastNotificationTrackId = null
            lastNotificationLyric = null
            lastNotificationIsPlaying = null
            stopForeground(STOP_FOREGROUND_REMOVE)
            return
        }

        val resolvedLyric = liveLyric ?: resolveActiveLyricLine(
            controller.lyricsState.value,
            snap.positionMs,
            snap.durationMs
        )
        if (!force &&
            track.id == lastNotificationTrackId &&
            snap.isPlaying == lastNotificationIsPlaying &&
            resolvedLyric == lastNotificationLyric
        ) {
            return
        }
        lastNotificationTrackId = track.id
        lastNotificationIsPlaying = snap.isPlaying
        lastNotificationLyric = resolvedLyric

        val contentIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val prevIntent = servicePendingIntent(1, ACTION_PREV)
        val toggleIntent = servicePendingIntent(2, ACTION_TOGGLE)
        val nextIntent = servicePendingIntent(3, ACTION_NEXT)

        val toggleIcon = if (snap.isPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play
        val toggleLabel = if (snap.isPlaying) "Pause" else "Play"

        val notificationBuilder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }

        val contentText = if (snap.isPlaying && !resolvedLyric.isNullOrBlank()) {
            resolvedLyric
        } else {
            track.displayArtist
        }

        val notification = notificationBuilder
            .setSmallIcon(R.drawable.ic_stat_dorian)
            .setContentTitle(track.title)
            .setContentText(contentText)
            .setSubText(track.displayArtist)
            .setLargeIcon(controller.getCurrentArtwork())
            .setContentIntent(contentIntent)
            .setOngoing(snap.isPlaying)
            .setOnlyAlertOnce(true)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .addAction(
                Notification.Action.Builder(
                    android.R.drawable.ic_media_previous,
                    "Previous",
                    prevIntent
                ).build()
            )
            .addAction(
                Notification.Action.Builder(
                    toggleIcon,
                    toggleLabel,
                    toggleIntent
                ).build()
            )
            .addAction(
                Notification.Action.Builder(
                    android.R.drawable.ic_media_next,
                    "Next",
                    nextIntent
                ).build()
            )
            .setStyle(
                Notification.MediaStyle()
                    .setMediaSession(controller.mediaSession.sessionToken)
                    .setShowActionsInCompactView(0, 1, 2)
            )
            .build()

        if (snap.isPlaying) {
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    startForeground(
                        NOTIFICATION_ID,
                        notification,
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
                    )
                } else {
                    startForeground(NOTIFICATION_ID, notification)
                }
            }
        } else {
            val manager = getSystemService(NotificationManager::class.java)
            manager.notify(NOTIFICATION_ID, notification)
        }
    }

    private fun servicePendingIntent(requestCode: Int, action: String): PendingIntent {
        val intent = Intent(this, PlaybackService::class.java).apply { this.action = action }
        return PendingIntent.getService(
            this,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun createChannelIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.playback_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.playback_channel_desc)
                setShowBadge(false)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private data class OverlaySnapshot(
        val state: com.example.data.model.PlaybackState,
        val lyrics: LyricsState,
        val palette: com.example.data.model.RetroPalette,
        val artwork: android.graphics.Bitmap?,
        val enabled: Boolean
    )

    companion object {
        const val CHANNEL_ID = "dorian_media_playback"
        const val NOTIFICATION_ID = 4041
        const val ACTION_UPDATE = "com.example.dorian.ACTION_UPDATE"
        const val ACTION_PREV = "com.example.dorian.ACTION_PREV"
        const val ACTION_TOGGLE = "com.example.dorian.ACTION_TOGGLE"
        const val ACTION_NEXT = "com.example.dorian.ACTION_NEXT"
        const val ACTION_STOP = "com.example.dorian.ACTION_STOP"
    }
}
