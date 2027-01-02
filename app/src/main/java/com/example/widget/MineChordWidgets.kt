package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.SargamApplication
import com.example.data.model.LyricsState
import com.example.data.model.PlaybackState
import com.example.ui.components.computeLiveLyricSync

object MineChordWidgetActions {
    const val ACTION_PLAY_PAUSE = "com.example.minechord.WIDGET_PLAY_PAUSE"
    const val ACTION_NEXT = "com.example.minechord.WIDGET_NEXT"
    const val ACTION_PREV = "com.example.minechord.WIDGET_PREV"
}

/**
 * Receives button taps from all 4 MineChord home screen widgets and dispatches
 * them directly to PlayerController safely on Android 9+.
 */
class MineChordWidgetReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as? SargamApplication ?: return
        val controller = app.playerController
        when (intent.action) {
            MineChordWidgetActions.ACTION_PLAY_PAUSE -> controller.togglePlayPause()
            MineChordWidgetActions.ACTION_NEXT -> controller.skipNext()
            MineChordWidgetActions.ACTION_PREV -> controller.skipPrevious()
        }
        MineChordWidgetUpdater.updateAll(
            context = context,
            playbackState = controller.state.value,
            lyricsState = controller.lyricsState.value,
            artwork = controller.artworkBitmap.value
        )
    }
}

open class BaseMineChordWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val app = context.applicationContext as? SargamApplication
        if (app != null) {
            MineChordWidgetUpdater.updateAll(
                context = context,
                playbackState = app.playerController.state.value,
                lyricsState = app.playerController.lyricsState.value,
                artwork = app.playerController.artworkBitmap.value
            )
        } else {
            MineChordWidgetUpdater.updateAll(
                context = context,
                playbackState = PlaybackState(),
                lyricsState = LyricsState.Idle,
                artwork = null
            )
        }
    }
}

class MiniPlayerWidgetProvider : BaseMineChordWidgetProvider()
class LiveLyricsWidgetProvider : BaseMineChordWidgetProvider()
class SongCardLyricsWidgetProvider : BaseMineChordWidgetProvider()
class CompactPillWidgetProvider : BaseMineChordWidgetProvider()

object MineChordWidgetUpdater {

    private const val MAX_ART_PX = 256

    fun updateAll(
        context: Context,
        playbackState: PlaybackState,
        lyricsState: LyricsState,
        artwork: Bitmap?
    ) {
        val manager = AppWidgetManager.getInstance(context)
        val safeArt = scaleArtForRemoteViews(artwork)
        val track = playbackState.currentTrack
        val title = track?.title?.takeIf { it.isNotBlank() } ?: "MineChord"
        val artist = track?.displayArtist?.takeIf { it.isNotBlank() } ?: "Tap to play your music"
        val isPlaying = playbackState.isPlaying
        val progress = if (playbackState.durationMs > 0L) {
            ((playbackState.positionMs.toFloat() / playbackState.durationMs.toFloat()) * 1000f)
                .toInt().coerceIn(0, 1000)
        } else 0

        val lyricTriple = extractLyricLines(lyricsState, playbackState.positionMs, playbackState.durationMs)
        val prevLyric = lyricTriple.first
        val currentLyric = lyricTriple.second
        val nextLyric = lyricTriple.third
        val playIcon = if (isPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play

        val openAppPi = openAppPendingIntent(context)
        val prevPi = actionPendingIntent(context, 101, MineChordWidgetActions.ACTION_PREV)
        val playPi = actionPendingIntent(context, 102, MineChordWidgetActions.ACTION_PLAY_PAUSE)
        val nextPi = actionPendingIntent(context, 103, MineChordWidgetActions.ACTION_NEXT)

        // 1. Mini Strip (4x1)
        val miniIds = manager.getAppWidgetIds(ComponentName(context, MiniPlayerWidgetProvider::class.java))
        if (miniIds.isNotEmpty()) {
            val rv = RemoteViews(context.packageName, R.layout.widget_mini_player).apply {
                setOnClickPendingIntent(R.id.widget_root, openAppPi)
                setOnClickPendingIntent(R.id.widget_btn_prev, prevPi)
                setOnClickPendingIntent(R.id.widget_btn_play, playPi)
                setOnClickPendingIntent(R.id.widget_btn_next, nextPi)
                setTextViewText(R.id.widget_title, title)
                setTextViewText(R.id.widget_subtitle, currentLyric ?: artist)
                setImageViewResource(R.id.widget_btn_play, playIcon)
                setProgressBar(R.id.widget_progress, 1000, progress, false)
                applyArt(this, safeArt)
            }
            miniIds.forEach { manager.updateAppWidget(it, rv) }
        }

        // 2. Live Lyrics (4x2)
        val liveIds = manager.getAppWidgetIds(ComponentName(context, LiveLyricsWidgetProvider::class.java))
        if (liveIds.isNotEmpty()) {
            val rv = RemoteViews(context.packageName, R.layout.widget_live_lyrics).apply {
                setOnClickPendingIntent(R.id.widget_root, openAppPi)
                setOnClickPendingIntent(R.id.widget_btn_play, playPi)
                setTextViewText(R.id.widget_title, title)
                setTextViewText(R.id.widget_artist, artist)
                setTextViewText(
                    R.id.widget_lyric_current,
                    currentLyric ?: if (track == null) "LIVE LYRICS · READY" else "Playing · No synced lyrics"
                )
                setTextViewText(
                    R.id.widget_lyric_next,
                    nextLyric ?: if (track == null) "Open MineChord to start listening" else artist
                )
                setImageViewResource(R.id.widget_btn_play, playIcon)
                setProgressBar(R.id.widget_progress, 1000, progress, false)
                applyArt(this, safeArt)
            }
            liveIds.forEach { manager.updateAppWidget(it, rv) }
        }

        // 3. Song Card Lyrics (4x3)
        val cardIds = manager.getAppWidgetIds(ComponentName(context, SongCardLyricsWidgetProvider::class.java))
        if (cardIds.isNotEmpty()) {
            val rv = RemoteViews(context.packageName, R.layout.widget_song_card_lyrics).apply {
                setOnClickPendingIntent(R.id.widget_root, openAppPi)
                setOnClickPendingIntent(R.id.widget_btn_prev, prevPi)
                setOnClickPendingIntent(R.id.widget_btn_play, playPi)
                setOnClickPendingIntent(R.id.widget_btn_next, nextPi)
                setTextViewText(R.id.widget_title, if (track == null) "No Song Playing" else title)
                setTextViewText(R.id.widget_artist, artist)
                setTextViewText(R.id.widget_badge, if (isPlaying) "NOW PLAYING · LIVE LYRICS" else "MINECHORD · PAUSED")
                setTextViewText(R.id.widget_lyric_prev, prevLyric.orEmpty())
                setTextViewText(
                    R.id.widget_lyric_current,
                    currentLyric ?: if (track == null) "Synced lyrics appear here" else "Listening live…"
                )
                setTextViewText(
                    R.id.widget_lyric_next,
                    nextLyric ?: "48k low-MB offline ready"
                )
                setImageViewResource(R.id.widget_btn_play, playIcon)
                setProgressBar(R.id.widget_progress, 1000, progress, false)
                applyArt(this, safeArt)
            }
            cardIds.forEach { manager.updateAppWidget(it, rv) }
        }

        // 4. Compact Cube Pill (2x2)
        val pillIds = manager.getAppWidgetIds(ComponentName(context, CompactPillWidgetProvider::class.java))
        if (pillIds.isNotEmpty()) {
            val rv = RemoteViews(context.packageName, R.layout.widget_compact_pill).apply {
                setOnClickPendingIntent(R.id.widget_root, openAppPi)
                setOnClickPendingIntent(R.id.widget_btn_play, playPi)
                setTextViewText(R.id.widget_title, title)
                setTextViewText(R.id.widget_subtitle, currentLyric ?: if (isPlaying) "LIVE" else "Tap to play")
                setImageViewResource(R.id.widget_btn_play, playIcon)
                applyArt(this, safeArt)
            }
            pillIds.forEach { manager.updateAppWidget(it, rv) }
        }
    }

    private fun applyArt(rv: RemoteViews, safeArt: Bitmap?) {
        if (safeArt != null && !safeArt.isRecycled) {
            rv.setImageViewBitmap(R.id.widget_art, safeArt)
        } else {
            rv.setImageViewResource(R.id.widget_art, R.drawable.ic_minechord_badge)
        }
    }

    private fun scaleArtForRemoteViews(source: Bitmap?): Bitmap? {
        if (source == null || source.isRecycled) return null
        if (source.width <= MAX_ART_PX && source.height <= MAX_ART_PX) return source
        return runCatching {
            val ratio = minOf(
                MAX_ART_PX.toFloat() / source.width.toFloat(),
                MAX_ART_PX.toFloat() / source.height.toFloat()
            )
            val w = (source.width * ratio).toInt().coerceAtLeast(1)
            val h = (source.height * ratio).toInt().coerceAtLeast(1)
            Bitmap.createScaledBitmap(source, w, h, true)
        }.getOrNull()
    }

    private fun extractLyricLines(
        lyricsState: LyricsState,
        positionMs: Long,
        durationMs: Long
    ): Triple<String?, String?, String?> {
        if (lyricsState is LyricsState.Synced && lyricsState.lines.isNotEmpty()) {
            val sync = computeLiveLyricSync(lyricsState.lines, positionMs, durationMs)
            val idx = sync.activeIndex
            val prev = if (!sync.isBeforeFirstLine && idx > 0) {
                lyricsState.lines.getOrNull(idx - 1)?.let { it.text.ifBlank { it.originalText }.trim() }
            } else null
            val curr = if (sync.isBeforeFirstLine) {
                lyricsState.lines.firstOrNull()?.let { it.text.ifBlank { it.originalText }.trim() }
            } else {
                lyricsState.lines.getOrNull(idx)?.let { it.text.ifBlank { it.originalText }.trim() }
            }
            val next = if (sync.isBeforeFirstLine) {
                lyricsState.lines.getOrNull(1)?.let { it.text.ifBlank { it.originalText }.trim() }
            } else {
                lyricsState.lines.getOrNull(idx + 1)?.let { it.text.ifBlank { it.originalText }.trim() }
            }
            return Triple(
                prev?.takeIf { it.isNotBlank() },
                curr?.takeIf { it.isNotBlank() },
                next?.takeIf { it.isNotBlank() }
            )
        }
        if (lyricsState is LyricsState.Plain && lyricsState.text.isNotBlank()) {
            val lines = lyricsState.text.lines().map { it.trim() }.filter { it.isNotBlank() }
            return Triple(null, lines.getOrNull(0), lines.getOrNull(1))
        }
        return Triple(null, null, null)
    }

    private fun openAppPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_SINGLE_TOP or
                Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            200,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun actionPendingIntent(context: Context, requestCode: Int, action: String): PendingIntent {
        val intent = Intent(context, MineChordWidgetReceiver::class.java).apply {
            this.action = action
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
