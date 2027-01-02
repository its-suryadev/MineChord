package com.example.player

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Build
import android.os.SystemClock
import android.provider.Settings
import android.text.TextPaint
import android.text.TextUtils
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import androidx.compose.ui.graphics.toArgb
import com.example.MainActivity
import com.example.data.model.LyricsState
import com.example.data.model.PlaybackState
import com.example.data.model.RetroPalette
import com.example.ui.components.computeLiveLyricSync
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

/**
 * Lightweight, 60fps broken-pixel Minecraft Dynamic Island overlay displayed
 * via WindowManager when the user leaves MineChord while music plays in the background.
 */
class PixelDynamicIslandOverlay(
    private val context: Context,
    private val onPrev: () -> Unit,
    private val onTogglePlayPause: () -> Unit,
    private val onNext: () -> Unit,
    private val onDismissOverlay: () -> Unit
) {
    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var islandView: IslandPixelView? = null
    private var layoutParams: WindowManager.LayoutParams? = null
    private var isAdded = false

    fun canDrawOverlay(): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.canDrawOverlays(context)
    }

    fun showOrUpdate(
        playbackState: PlaybackState,
        lyricsState: LyricsState,
        palette: RetroPalette,
        artwork: Bitmap?
    ) {
        if (!canDrawOverlay()) {
            hideImmediately()
            return
        }
        val track = playbackState.currentTrack
        if (track == null) {
            hideWithShatter()
            return
        }
        if (!isAdded) {
            val view = IslandPixelView(
                context = context,
                onOpenApp = { openMainApp() },
                onPrev = onPrev,
                onTogglePlayPause = onTogglePlayPause,
                onNext = onNext,
                onCloseShatterComplete = {
                    hideImmediately()
                },
                onUserDismiss = {
                    onDismissOverlay()
                }
            )
            val lp = createLayoutParams(view.desiredWindowWidthPx, view.desiredWindowHeightPx)
            val added = runCatching {
                windowManager.addView(view, lp)
                true
            }.getOrDefault(false)
            if (!added) return
            islandView = view
            layoutParams = lp
            isAdded = true
            view.triggerSpawnBurst()
        }
        islandView?.updateState(playbackState, lyricsState, palette, artwork)
    }

    fun hideWithShatter() {
        val view = islandView
        if (!isAdded || view == null) return
        view.triggerDismissShatter()
    }

    fun hideImmediately() {
        val view = islandView
        if (isAdded && view != null) {
            runCatching { windowManager.removeView(view) }
        }
        islandView = null
        layoutParams = null
        isAdded = false
    }

    private fun openMainApp() {
        runCatching {
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            context.startActivity(intent)
        }
    }

    private fun createLayoutParams(widthPx: Int, heightPx: Int): WindowManager.LayoutParams {
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }
        val statusBarTop = resolveStatusBarInsetPx()
        return WindowManager.LayoutParams(
            widthPx,
            heightPx,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = statusBarTop + dp(4f).toInt()
        }
    }

    private fun resolveStatusBarInsetPx(): Int {
        val resId = context.resources.getIdentifier("status_bar_height", "dimen", "android")
        return if (resId > 0) context.resources.getDimensionPixelSize(resId) else dp(28f).toInt()
    }

    private fun dp(value: Float): Float = value * context.resources.displayMetrics.density

    private class PixelParticle(
        var x: Float,
        var y: Float,
        var vx: Float,
        var vy: Float,
        var size: Float,
        var color: Int,
        var life: Float,
        val maxLife: Float
    )

    private inner class IslandPixelView(
        context: Context,
        private val onOpenApp: () -> Unit,
        private val onPrev: () -> Unit,
        private val onTogglePlayPause: () -> Unit,
        private val onNext: () -> Unit,
        private val onCloseShatterComplete: () -> Unit,
        private val onUserDismiss: () -> Unit
    ) : View(context) {

        private val density = context.resources.displayMetrics.density
        private fun d(v: Float): Float = v * density

        private val screenW = context.resources.displayMetrics.widthPixels
        private val maxCardW = min(d(336f), screenW - d(20f))
        private val compactW = min(d(252f), maxCardW)
        private val compactH = d(48f)
        private val expandedH = d(124f)
        private val burstPad = d(28f)

        val desiredWindowWidthPx: Int = (maxCardW + burstPad * 2f).toInt()
        val desiredWindowHeightPx: Int = (expandedH + burstPad * 2f).toInt()

        private var playbackState = PlaybackState()
        private var lyricsState: LyricsState = LyricsState.Idle
        private var palette = RetroPalette.Default
        private var artwork: Bitmap? = null

        private var expanded = false
        private var morph = 0f // 0 = compact, 1 = expanded
        private var spawnScale = 0.35f
        private var dismissing = false
        private var dismissProgress = 0f
        private var lastFrameMs = SystemClock.uptimeMillis()
        private var animTimeSec = 0f
        private val particles = mutableListOf<PixelParticle>()

        // Next/Previous left-right slide transition state
        private var lastTrackId: String? = null
        private var outgoingTitle: String = ""
        private var outgoingArtist: String = ""
        private var outgoingLyric: String? = null
        private var outgoingArtwork: Bitmap? = null
        private var slideDirection: Int = 1 // +1 = next (slides left), -1 = prev (slides right)
        private var slideProgress: Float = 1f // 0f -> 1f
        private var swipeDragX: Float = 0f

        // Touch tracking
        private var downX = 0f
        private var downY = 0f
        private var dragged = false

        // Hit rects updated each frame
        private val pillRect = RectF()
        private val artRect = RectF()
        private val headerTapRect = RectF()
        private val prevRect = RectF()
        private val playRect = RectF()
        private val nextRect = RectF()
        private val closeRect = RectF()
        private val tmpRect = Rect()
        private val dstRectF = RectF()

        private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { isAntiAlias = false }
        private val artPaint = Paint().apply { isFilterBitmap = false }
        private val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textSize = d(12f)
            color = Color.WHITE
        }
        private val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = d(10.5f)
            color = 0xFFEAFCEB.toInt()
        }
        private val artistPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            textSize = d(10f)
            color = 0xFFB5BEB7.toInt()
        }

        fun updateState(
            state: PlaybackState,
            lyrics: LyricsState,
            newPalette: RetroPalette,
            art: Bitmap?
        ) {
            val newTrack = state.currentTrack
            val newTrackId = newTrack?.id
            val previousTrack = playbackState.currentTrack
            val prevTrackId = lastTrackId

            if (newTrackId != null && prevTrackId != null && newTrackId != prevTrackId) {
                outgoingTitle = previousTrack?.title.orEmpty()
                outgoingArtist = previousTrack?.displayArtist.orEmpty()
                outgoingLyric = currentLyricLine(livePositionMs())?.first
                outgoingArtwork = artwork?.takeIf { !it.isRecycled }
                slideDirection = if (state.lastSkipDirection < 0) -1 else 1
                slideProgress = 0f
                emitDirectionalParticles(direction = slideDirection, count = 10)
            } else if (newTrackId == prevTrackId && slideProgress < 0.999f) {
                // Keep outgoing snapshot untouched while new artwork/metadata finishes updating
            }

            lastTrackId = newTrackId
            playbackState = state
            lyricsState = lyrics
            palette = newPalette
            artwork = art
            if (!dismissing) {
                postInvalidateOnAnimation()
            }
        }

        fun triggerSpawnBurst() {
            dismissing = false
            dismissProgress = 0f
            spawnScale = 0.25f
            emitParticles(count = 16, upwardBias = -30f, speedScale = 1.0f)
            postInvalidateOnAnimation()
        }

        fun triggerDismissShatter() {
            if (dismissing) return
            dismissing = true
            dismissProgress = 0f
            emitParticles(count = 28, upwardBias = 40f, speedScale = 1.45f)
            postInvalidateOnAnimation()
        }

        private fun emitParticles(count: Int, upwardBias: Float, speedScale: Float) {
            val cx = width.takeIf { it > 0 }?.div(2f) ?: (desiredWindowWidthPx / 2f)
            val cy = burstPad + (compactH + (expandedH - compactH) * morph) / 2f
            val curW = compactW + (maxCardW - compactW) * morph
            val colors = intArrayOf(
                palette.accent.toArgb(),
                palette.accentHighlight.toArgb(),
                palette.secondaryAccent.toArgb(),
                palette.cardSurface.toArgb(),
                0xFF0A0C0B.toInt()
            )
            repeat(count) { i ->
                val px = cx + (Random.nextFloat() - 0.5f) * curW * 0.92f
                val py = cy + (Random.nextFloat() - 0.5f) * compactH
                val vx = (Random.nextFloat() - 0.5f) * d(140f) * speedScale
                val vy = (Random.nextFloat() - 0.35f) * d(120f) * speedScale + d(upwardBias)
                val sz = d(if (i % 3 == 0) 6f else 4f)
                particles.add(
                    PixelParticle(
                        x = px,
                        y = py,
                        vx = vx,
                        vy = vy,
                        size = sz,
                        color = colors[i % colors.size],
                        life = 0f,
                        maxLife = 0.52f + Random.nextFloat() * 0.32f
                    )
                )
            }
        }

        private fun emitDirectionalParticles(direction: Int, count: Int) {
            val cx = width.takeIf { it > 0 }?.div(2f) ?: (desiredWindowWidthPx / 2f)
            val cy = burstPad * 0.45f + (compactH + (expandedH - compactH) * morph) / 2f
            val curW = compactW + (maxCardW - compactW) * morph
            val colors = intArrayOf(
                palette.accentHighlight.toArgb(),
                palette.secondaryAccent.toArgb(),
                palette.accent.toArgb()
            )
            // Next (+1) bursts from right sweeping left; Prev (-1) bursts from left sweeping right
            val edgeX = cx + direction * (curW * 0.46f)
            repeat(count) { i ->
                val py = cy + (Random.nextFloat() - 0.5f) * (compactH * 0.72f)
                val vx = -direction * d(115f + Random.nextFloat() * 95f)
                val vy = (Random.nextFloat() - 0.5f) * d(55f)
                particles.add(
                    PixelParticle(
                        x = edgeX,
                        y = py,
                        vx = vx,
                        vy = vy,
                        size = d(if (i % 2 == 0) 4.5f else 3f),
                        color = colors[i % colors.size],
                        life = 0f,
                        maxLife = 0.32f + Random.nextFloat() * 0.2f
                    )
                )
            }
        }

        private fun livePositionMs(): Long {
            val base = playbackState.positionMs.coerceAtLeast(0L)
            val dur = playbackState.durationMs.coerceAtLeast(0L)
            val raw = if (playbackState.isPlaying && !playbackState.isBuffering && playbackState.positionAnchorElapsedMs > 0L) {
                val delta = (SystemClock.elapsedRealtime() - playbackState.positionAnchorElapsedMs).coerceIn(0L, 350L)
                base + delta
            } else {
                base
            }
            return if (dur > 0L) raw.coerceIn(0L, dur) else raw
        }

        private fun currentLyricLine(posMs: Long): Pair<String, Float>? {
            val ls = lyricsState
            if (ls is LyricsState.Synced && ls.lines.isNotEmpty()) {
                val sync = computeLiveLyricSync(ls.lines, posMs, playbackState.durationMs)
                val line = ls.lines.getOrNull(sync.activeIndex) ?: return null
                val text = line.text.ifBlank { line.originalText }.trim()
                return if (text.isNotEmpty()) {
                    text to (if (sync.isBeforeFirstLine) 0f else sync.lineProgress)
                } else null
            }
            return null
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val now = SystemClock.uptimeMillis()
            val dt = ((now - lastFrameMs) / 1000f).coerceIn(0.001f, 0.05f)
            lastFrameMs = now
            animTimeSec += dt

            // Smooth morph between compact & expanded island
            val targetMorph = if (expanded && !dismissing) 1f else 0f
            morph += (targetMorph - morph) * min(1f, dt * 13f)
            if (abs(targetMorph - morph) < 0.005f) morph = targetMorph

            // Pop-in spring scale
            if (!dismissing) {
                spawnScale += (1f - spawnScale) * min(1f, dt * 12f)
                if (abs(1f - spawnScale) < 0.004f) spawnScale = 1f
            } else {
                dismissProgress = (dismissProgress + dt * 2.2f).coerceIn(0f, 1f)
            }

            // Smooth left/right track skip slide transition (~0.34s cubic ease-out)
            if (slideProgress < 1f) {
                slideProgress = (slideProgress + dt * 2.95f).coerceIn(0f, 1f)
                if (slideProgress >= 0.999f) {
                    slideProgress = 1f
                    outgoingArtwork = null
                }
            }
            val easedSlide = 1f - (1f - slideProgress).pow(3f)

            // Gently settle swipe drag back to center when not actively dragging
            if (!dragged && abs(swipeDragX) > 0.2f) {
                swipeDragX += (0f - swipeDragX) * min(1f, dt * 16f)
                if (abs(swipeDragX) < 0.3f) swipeDragX = 0f
            }

            // Subtle directional pill nudge on next (kick left) / previous (kick right)
            val cardKickX = if (slideProgress < 1f) {
                -slideDirection * sin(easedSlide * PI).toFloat() * d(7.5f)
            } else {
                0f
            }

            val curW = (compactW + (maxCardW - compactW) * morph) * (if (dismissing) (1f - dismissProgress * 0.45f) else spawnScale)
            val curH = (compactH + (expandedH - compactH) * morph) * (if (dismissing) (1f - dismissProgress * 0.45f) else spawnScale)
            val cx = width / 2f + cardKickX + swipeDragX * 0.45f
            val topY = burstPad * 0.45f + (if (dismissing) dismissProgress * d(26f) else 0f)
            val left = cx - curW / 2f
            pillRect.set(left, topY, left + curW, topY + curH)

            val islandAlpha = if (dismissing) (255 * (1f - dismissProgress)).toInt().coerceIn(0, 255) else 255

            if (islandAlpha > 8 && curW > d(24f) && curH > d(16f)) {
                drawBrokenPixelIslandFrame(canvas, pillRect, islandAlpha)
                val posMs = livePositionMs()
                val songProgress = if (playbackState.durationMs > 0L) {
                    (posMs.toFloat() / playbackState.durationMs.toFloat()).coerceIn(0f, 1f)
                } else 0f
                val lyricPair = currentLyricLine(posMs)

                canvas.save()
                canvas.clipRect(pillRect.left + d(3f), pillRect.top + d(3f), pillRect.right - d(3f), pillRect.bottom - d(3f))
                if (morph < 0.55f) {
                    val alpha = (islandAlpha * (1f - morph / 0.55f)).toInt().coerceIn(0, 255)
                    drawCompactContent(canvas, pillRect, lyricPair?.first, songProgress, alpha, easedSlide)
                } else {
                    val alpha = (islandAlpha * ((morph - 0.55f) / 0.45f)).toInt().coerceIn(0, 255)
                    drawExpandedContent(canvas, pillRect, lyricPair?.first, lyricPair?.second ?: songProgress, songProgress, alpha, easedSlide)
                }
                canvas.restore()
            }

            // Update & draw pixel burst/shatter particles
            val it = particles.iterator()
            while (it.hasNext()) {
                val p = it.next()
                p.life += dt
                if (p.life >= p.maxLife) {
                    it.remove()
                    continue
                }
                val t = p.life / p.maxLife
                p.vy += d(240f) * dt // gentle gravity
                p.x += p.vx * dt
                p.y += p.vy * dt
                val pAlpha = (255 * (1f - t)).toInt().coerceIn(0, 255)
                fillPaint.color = withAlpha(p.color, pAlpha)
                val half = p.size / 2f
                canvas.drawRect(p.x - half, p.y - half, p.x + half, p.y + half, fillPaint)
            }

            if (dismissing && dismissProgress >= 1f && particles.isEmpty()) {
                onCloseShatterComplete()
                return
            }

            if (playbackState.isPlaying || morph != targetMorph || spawnScale != 1f || slideProgress < 1f || abs(swipeDragX) > 0.2f || particles.isNotEmpty() || dismissing) {
                postInvalidateOnAnimation()
            }
        }

        private fun drawBrokenPixelIslandFrame(canvas: Canvas, r: RectF, alpha: Int) {
            val p = d(2.5f)
            val obsidian = withAlpha(0xFF0A0C0B.toInt(), alpha)
            val bg = withAlpha(0xF5111413.toInt(), alpha)
            val accent = withAlpha(palette.accent.toArgb(), alpha)
            val highlight = withAlpha(palette.accentHighlight.toArgb(), alpha)
            val shadow = withAlpha(palette.accentShadow.toArgb(), alpha)

            // Outer hard drop shadow block
            fillPaint.color = withAlpha(0x99000000.toInt(), alpha)
            canvas.drawRect(r.left + p, r.top + p * 1.4f, r.right + p, r.bottom + p * 1.4f, fillPaint)

            // Core obsidian body (stepped corners)
            fillPaint.color = bg
            canvas.drawRect(r.left + p, r.top, r.right - p, r.bottom, fillPaint)
            canvas.drawRect(r.left, r.top + p, r.right, r.bottom - p, fillPaint)

            // Broken-pixel top accent dashes & bottom shadow dashes
            var x = r.left + p * 2f
            var idx = 0
            while (x < r.right - p * 2f) {
                val seg = d(if (idx % 3 == 0) 8f else 5f).coerceAtMost(r.right - p * 2f - x)
                if (idx % 4 != 2) {
                    fillPaint.color = if (idx % 2 == 0) highlight else accent
                    canvas.drawRect(x, r.top, x + seg, r.top + p, fillPaint)
                }
                if (idx % 4 != 1) {
                    fillPaint.color = shadow
                    canvas.drawRect(x, r.bottom - p, x + seg, r.bottom, fillPaint)
                }
                x += seg + d(3f)
                idx++
            }

            // Broken-pixel vertical side dashes
            var y = r.top + p * 2f
            var sIdx = 0
            while (y < r.bottom - p * 2f) {
                val seg = d(6f).coerceAtMost(r.bottom - p * 2f - y)
                if (sIdx % 3 != 1) {
                    fillPaint.color = accent
                    canvas.drawRect(r.left, y, r.left + p, y + seg, fillPaint)
                    canvas.drawRect(r.right - p, y, r.right, y + seg, fillPaint)
                }
                y += seg + d(3f)
                sIdx++
            }

            // Glowing notch corner pixels
            fillPaint.color = highlight
            canvas.drawRect(r.left + p, r.top + p, r.left + p * 2f, r.top + p * 2f, fillPaint)
            canvas.drawRect(r.right - p * 2f, r.top + p, r.right - p, r.top + p * 2f, fillPaint)
            fillPaint.color = obsidian
            canvas.drawRect(r.left, r.top, r.left + p, r.top + p, fillPaint)
            canvas.drawRect(r.right - p, r.top, r.right, r.top + p, fillPaint)
            canvas.drawRect(r.left, r.bottom - p, r.left + p, r.bottom, fillPaint)
            canvas.drawRect(r.right - p, r.bottom - p, r.right, r.bottom, fillPaint)
        }

        private fun drawCompactContent(
            canvas: Canvas,
            r: RectF,
            liveLyric: String?,
            songProgress: Float,
            alpha: Int,
            easedSlide: Float
        ) {
            val padX = d(9f)
            val artSize = d(30f)
            val artTop = r.centerY() - artSize / 2f - d(1.5f)
            val eqTotalW = d(22f)
            val eqRight = r.right - padX
            val eqLeft = eqRight - eqTotalW
            val eqBottom = r.centerY() + d(6f)
            val barW = d(3.5f)
            val barGap = d(2.5f)
            val contentClipRight = eqLeft - d(6f)
            val slideSpan = max(d(84f), (contentClipRight - (r.left + padX)) * 0.72f)
            val isSliding = slideProgress < 0.999f && outgoingTitle.isNotEmpty()

            // Sliding artwork + title + live lyric clipped cleanly left of the equalizer
            canvas.save()
            canvas.clipRect(r.left + d(4f), r.top + d(3f), contentClipRight, r.bottom - d(6f))
            if (isSliding) {
                val outOffset = -slideDirection * easedSlide * slideSpan + swipeDragX * 0.35f
                val outAlpha = (alpha * (1f - easedSlide)).toInt().coerceIn(0, 255)
                drawCompactSlideSlot(
                    canvas = canvas,
                    r = r,
                    padX = padX,
                    artSize = artSize,
                    artTop = artTop,
                    eqLeft = eqLeft,
                    offsetX = outOffset,
                    slotAlpha = outAlpha,
                    bmp = outgoingArtwork,
                    title = outgoingTitle,
                    secondary = outgoingLyric?.takeIf { it.isNotBlank() } ?: outgoingArtist,
                    highlightSecondary = !outgoingLyric.isNullOrBlank()
                )
            }
            val inOffset = if (isSliding) {
                slideDirection * (1f - easedSlide) * slideSpan + swipeDragX * 0.35f
            } else {
                swipeDragX * 0.35f
            }
            val inAlpha = if (isSliding) (alpha * easedSlide).toInt().coerceIn(0, 255) else alpha
            val secondary = liveLyric?.takeIf { it.isNotBlank() }
                ?: playbackState.currentTrack?.displayArtist.orEmpty()
            drawCompactSlideSlot(
                canvas = canvas,
                r = r,
                padX = padX,
                artSize = artSize,
                artTop = artTop,
                eqLeft = eqLeft,
                offsetX = inOffset,
                slotAlpha = inAlpha,
                bmp = artwork,
                title = playbackState.currentTrack?.title.orEmpty(),
                secondary = secondary,
                highlightSecondary = !liveLyric.isNullOrBlank()
            )
            canvas.restore()

            // 4-bar pixel equalizer on the right (stays anchored)
            for (i in 0 until 4) {
                val activeWave = if (playbackState.isPlaying) {
                    0.35f + 0.65f * abs(sin(animTimeSec * (4.8f + i * 0.9f) + i * 1.1f))
                } else 0.22f
                val bh = d(16f) * activeWave
                val bx = eqLeft + i * (barW + barGap)
                fillPaint.color = withAlpha(
                    if (i % 2 == 0) palette.accentHighlight.toArgb() else palette.secondaryAccent.toArgb(),
                    alpha
                )
                canvas.drawRect(bx, eqBottom - bh, bx + barW, eqBottom, fillPaint)
            }

            // Bottom thin XP progress strip
            val barLeft = r.left + d(8f)
            val barRight = r.right - d(8f)
            val barTop = r.bottom - d(5.5f)
            val barBottom = r.bottom - d(3f)
            fillPaint.color = withAlpha(0x55FFFFFF, alpha)
            canvas.drawRect(barLeft, barTop, barRight, barBottom, fillPaint)
            fillPaint.color = withAlpha(palette.accentHighlight.toArgb(), alpha)
            canvas.drawRect(barLeft, barTop, barLeft + (barRight - barLeft) * songProgress, barBottom, fillPaint)

            // Clear expanded-only hit targets
            prevRect.setEmpty()
            playRect.setEmpty()
            nextRect.setEmpty()
            closeRect.setEmpty()
            headerTapRect.setEmpty()
        }

        private fun drawCompactSlideSlot(
            canvas: Canvas,
            r: RectF,
            padX: Float,
            artSize: Float,
            artTop: Float,
            eqLeft: Float,
            offsetX: Float,
            slotAlpha: Int,
            bmp: Bitmap?,
            title: String,
            secondary: String,
            highlightSecondary: Boolean
        ) {
            if (slotAlpha <= 4) return
            artRect.set(r.left + padX + offsetX, artTop, r.left + padX + artSize + offsetX, artTop + artSize)
            drawArtworkBox(canvas, artRect, slotAlpha, bmp)
            val textLeft = artRect.right + d(8f)
            val textRight = eqLeft - d(8f) + offsetX
            val textW = max(d(40f), textRight - textLeft)
            val ellipsizedTitle = TextUtils.ellipsize(title, titlePaint, textW, TextUtils.TruncateAt.END).toString()
            titlePaint.color = withAlpha(Color.WHITE, slotAlpha)
            canvas.drawText(ellipsizedTitle, textLeft, r.centerY() - d(2f), titlePaint)

            subPaint.color = withAlpha(
                if (highlightSecondary) palette.accentHighlight.toArgb() else palette.mutedInk.toArgb(),
                slotAlpha
            )
            val ellipsizedSub = TextUtils.ellipsize(secondary, subPaint, textW, TextUtils.TruncateAt.END).toString()
            canvas.drawText(ellipsizedSub, textLeft, r.centerY() + d(11f), subPaint)
        }

        private fun drawExpandedContent(
            canvas: Canvas,
            r: RectF,
            liveLyric: String?,
            lyricProgress: Float,
            songProgress: Float,
            alpha: Int,
            easedSlide: Float
        ) {
            val pad = d(12f)
            val artSize = d(48f)

            // Top-right close pixel button (stays anchored)
            val closeSz = d(28f)
            closeRect.set(r.right - pad - closeSz, r.top + pad - d(2f), r.right - pad, r.top + pad - d(2f) + closeSz)
            drawPixelIconButton(canvas, closeRect, alpha, accent = false) { cx, cy ->
                val arm = d(5f)
                fillPaint.color = withAlpha(Color.WHITE, alpha)
                fillPaint.strokeWidth = d(2.2f)
                canvas.drawLine(cx - arm, cy - arm, cx + arm, cy + arm, fillPaint)
                canvas.drawLine(cx + arm, cy - arm, cx - arm, cy + arm, fillPaint)
            }

            val headerClipRight = closeRect.left - d(6f)
            headerTapRect.set(r.left + pad, r.top + pad, closeRect.left - d(4f), r.top + pad + artSize)
            val textLeftBase = r.left + pad + artSize + d(10f)
            val textW = max(d(60f), headerClipRight - d(2f) - textLeftBase)
            val slideSpan = max(d(120f), (headerClipRight - (r.left + pad)) * 0.78f)
            val isSliding = slideProgress < 0.999f && outgoingTitle.isNotEmpty()

            // Sliding artwork + title + artist + live synced lyric inside clipped header region
            canvas.save()
            canvas.clipRect(r.left + d(4f), r.top + d(4f), headerClipRight, r.top + pad + artSize + d(8f))
            if (isSliding) {
                val outOffset = -slideDirection * easedSlide * slideSpan + swipeDragX * 0.42f
                val outAlpha = (alpha * (1f - easedSlide)).toInt().coerceIn(0, 255)
                drawExpandedSlideSlot(
                    canvas = canvas,
                    r = r,
                    pad = pad,
                    artSize = artSize,
                    textW = textW,
                    offsetX = outOffset,
                    slotAlpha = outAlpha,
                    bmp = outgoingArtwork,
                    title = outgoingTitle,
                    artist = outgoingArtist,
                    lyricText = outgoingLyric?.takeIf { it.isNotBlank() } ?: " "
                )
            }
            val inOffset = if (isSliding) {
                slideDirection * (1f - easedSlide) * slideSpan + swipeDragX * 0.42f
            } else {
                swipeDragX * 0.42f
            }
            val inAlpha = if (isSliding) (alpha * easedSlide).toInt().coerceIn(0, 255) else alpha
            val lyricText = liveLyric?.takeIf { it.isNotBlank() } ?: "Playing in background · Tap to open"
            drawExpandedSlideSlot(
                canvas = canvas,
                r = r,
                pad = pad,
                artSize = artSize,
                textW = textW,
                offsetX = inOffset,
                slotAlpha = inAlpha,
                bmp = artwork,
                title = playbackState.currentTrack?.title.orEmpty(),
                artist = playbackState.currentTrack?.displayArtist.orEmpty(),
                lyricText = lyricText
            )
            canvas.restore()

            val textLeft = textLeftBase
            artRect.set(r.left + pad, r.top + pad, r.left + pad + artSize, r.top + pad + artSize)

            // Bottom row: XP bar on left, Prev / Play-Pause / Next pixel buttons on right
            val ctrlTop = r.bottom - d(48f)
            val btnSz = d(34f)
            val gap = d(8f)
            val nextLeft = r.right - pad - btnSz
            val playLeft = nextLeft - gap - btnSz
            val prevLeft = playLeft - gap - btnSz
            prevRect.set(prevLeft, ctrlTop, prevLeft + btnSz, ctrlTop + btnSz)
            playRect.set(playLeft, ctrlTop, playLeft + btnSz, ctrlTop + btnSz)
            nextRect.set(nextLeft, ctrlTop, nextLeft + btnSz, ctrlTop + btnSz)

            drawPixelIconButton(canvas, prevRect, alpha, accent = false) { cx, cy ->
                fillPaint.color = withAlpha(Color.WHITE, alpha)
                canvas.drawRect(cx - d(6f), cy - d(5f), cx - d(3.5f), cy + d(5f), fillPaint)
                canvas.drawRect(cx - d(1f), cy - d(1.5f), cx + d(5f), cy + d(1.5f), fillPaint)
                canvas.drawRect(cx + d(1f), cy - d(3.5f), cx + d(5f), cy + d(3.5f), fillPaint)
                canvas.drawRect(cx + d(3f), cy - d(5.5f), cx + d(5f), cy + d(5.5f), fillPaint)
            }
            drawPixelIconButton(canvas, playRect, alpha, accent = true) { cx, cy ->
                fillPaint.color = withAlpha(palette.onAccent.toArgb(), alpha)
                if (playbackState.isPlaying) {
                    canvas.drawRect(cx - d(5f), cy - d(6f), cx - d(1.5f), cy + d(6f), fillPaint)
                    canvas.drawRect(cx + d(1.5f), cy - d(6f), cx + d(5f), cy + d(6f), fillPaint)
                } else {
                    canvas.drawRect(cx - d(4f), cy - d(6f), cx - d(1f), cy + d(6f), fillPaint)
                    canvas.drawRect(cx - d(1f), cy - d(4f), cx + d(2f), cy + d(4f), fillPaint)
                    canvas.drawRect(cx + d(2f), cy - d(2f), cx + d(5f), cy + d(2f), fillPaint)
                }
            }
            drawPixelIconButton(canvas, nextRect, alpha, accent = false) { cx, cy ->
                fillPaint.color = withAlpha(Color.WHITE, alpha)
                canvas.drawRect(cx + d(3.5f), cy - d(5f), cx + d(6f), cy + d(5f), fillPaint)
                canvas.drawRect(cx - d(5f), cy - d(1.5f), cx + d(1f), cy + d(1.5f), fillPaint)
                canvas.drawRect(cx - d(5f), cy - d(3.5f), cx - d(1f), cy + d(3.5f), fillPaint)
                canvas.drawRect(cx - d(5f), cy - d(5.5f), cx - d(3f), cy + d(5.5f), fillPaint)
            }

            // Segmented XP progress bar beside controls
            val barLeft = r.left + pad
            val barRight = prevRect.left - d(12f)
            val barCenterY = prevRect.centerY()
            val barH = d(8f)
            val barTop = barCenterY - barH / 2f
            val segments = 12
            val segGap = d(2f)
            val totalW = max(d(20f), barRight - barLeft)
            val segW = max(d(2f), (totalW - segGap * (segments - 1)) / segments)
            for (i in 0 until segments) {
                val sx = barLeft + i * (segW + segGap)
                val filled = i < songProgress * segments
                fillPaint.color = if (filled) {
                    withAlpha(
                        if (i % 2 == 0) palette.accentHighlight.toArgb() else palette.accent.toArgb(),
                        alpha
                    )
                } else {
                    withAlpha(0x40FFFFFF, alpha)
                }
                canvas.drawRect(sx, barTop, sx + segW, barTop + barH, fillPaint)
            }

            // Live lyric sweep bar right underneath lyric line
            val lpLeft = textLeft
            val lpTop = artRect.bottom + d(3f)
            val lpW = textW
            fillPaint.color = withAlpha(0x33FFFFFF, alpha)
            canvas.drawRect(lpLeft, lpTop, lpLeft + lpW, lpTop + d(2.5f), fillPaint)
            fillPaint.color = withAlpha(palette.accentHighlight.toArgb(), alpha)
            canvas.drawRect(lpLeft, lpTop, lpLeft + lpW * lyricProgress.coerceIn(0f, 1f), lpTop + d(2.5f), fillPaint)
        }

        private fun drawExpandedSlideSlot(
            canvas: Canvas,
            r: RectF,
            pad: Float,
            artSize: Float,
            textW: Float,
            offsetX: Float,
            slotAlpha: Int,
            bmp: Bitmap?,
            title: String,
            artist: String,
            lyricText: String
        ) {
            if (slotAlpha <= 4) return
            val slotArtLeft = r.left + pad + offsetX
            val slotArtTop = r.top + pad
            dstRectF.set(slotArtLeft, slotArtTop, slotArtLeft + artSize, slotArtTop + artSize)
            drawArtworkBox(canvas, dstRectF, slotAlpha, bmp)

            val slotTextLeft = slotArtLeft + artSize + d(10f)
            titlePaint.color = withAlpha(Color.WHITE, slotAlpha)
            canvas.drawText(
                TextUtils.ellipsize(title, titlePaint, textW, TextUtils.TruncateAt.END).toString(),
                slotTextLeft,
                slotArtTop + d(14f),
                titlePaint
            )
            artistPaint.color = withAlpha(palette.secondaryAccent.toArgb(), slotAlpha)
            canvas.drawText(
                TextUtils.ellipsize(artist, artistPaint, textW, TextUtils.TruncateAt.END).toString(),
                slotTextLeft,
                slotArtTop + d(28f),
                artistPaint
            )
            subPaint.color = withAlpha(palette.accentHighlight.toArgb(), slotAlpha)
            canvas.drawText(
                TextUtils.ellipsize(lyricText, subPaint, textW, TextUtils.TruncateAt.END).toString(),
                slotTextLeft,
                slotArtTop + d(44f),
                subPaint
            )
        }

        private fun drawArtworkBox(canvas: Canvas, rect: RectF, alpha: Int, bmp: Bitmap? = artwork) {
            val p = d(1.5f)
            fillPaint.color = withAlpha(0xFF0A0C0B.toInt(), alpha)
            canvas.drawRect(rect.left - p, rect.top - p, rect.right + p, rect.bottom + p, fillPaint)
            if (bmp != null && !bmp.isRecycled) {
                tmpRect.set(0, 0, bmp.width, bmp.height)
                dstRectF.set(rect)
                artPaint.alpha = alpha
                canvas.drawBitmap(bmp, tmpRect, dstRectF, artPaint)
            } else {
                fillPaint.color = withAlpha(palette.cardSurface.toArgb(), alpha)
                canvas.drawRect(rect, fillPaint)
                fillPaint.color = withAlpha(palette.accent.toArgb(), alpha)
                val inset = rect.width() * 0.28f
                canvas.drawRect(rect.left + inset, rect.top + inset, rect.right - inset, rect.bottom - inset, fillPaint)
            }
        }

        private fun drawPixelIconButton(
            canvas: Canvas,
            rect: RectF,
            alpha: Int,
            accent: Boolean,
            drawGlyph: (Float, Float) -> Unit
        ) {
            val p = d(1.5f)
            fillPaint.color = withAlpha(0xFF0A0C0B.toInt(), alpha)
            canvas.drawRect(rect, fillPaint)
            fillPaint.color = withAlpha(
                if (accent) palette.accent.toArgb() else palette.elevatedSurface.toArgb(),
                alpha
            )
            canvas.drawRect(rect.left + p, rect.top + p, rect.right - p, rect.bottom - p, fillPaint)
            fillPaint.color = withAlpha(
                if (accent) palette.accentHighlight.toArgb() else palette.bevelHighlight.toArgb(),
                alpha
            )
            canvas.drawRect(rect.left + p, rect.top + p, rect.right - p, rect.top + p * 2f, fillPaint)
            drawGlyph(rect.centerX(), rect.centerY())
        }

        override fun onTouchEvent(event: MotionEvent): Boolean {
            if (dismissing) return false
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    if (!pillRect.contains(event.x, event.y)) return false
                    downX = event.x
                    downY = event.y
                    dragged = false
                    return true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dy = event.y - downY
                    val dx = event.x - downX
                    if (abs(dy) > d(14f) || abs(dx) > d(16f)) {
                        dragged = true
                    }
                    if (dragged && abs(dx) > abs(dy)) {
                        swipeDragX = dx.coerceIn(-d(36f), d(36f))
                        postInvalidateOnAnimation()
                    }
                    return true
                }
                MotionEvent.ACTION_UP -> {
                    val dy = event.y - downY
                    val dx = event.x - downX
                    val wasDragged = dragged
                    dragged = false
                    if (wasDragged && dy < -d(28f) && abs(dy) > abs(dx)) {
                        // Swipe up to dismiss the pixel island with shatter animation
                        onUserDismiss()
                        triggerDismissShatter()
                        return true
                    }
                    if (wasDragged && abs(dx) > d(36f) && abs(dx) > abs(dy)) {
                        // Swipe left = Next song (slide left), Swipe right = Previous song (slide right)
                        if (dx < 0f) {
                            slideDirection = 1
                            onNext()
                        } else {
                            slideDirection = -1
                            onPrev()
                        }
                        postInvalidateOnAnimation()
                        return true
                    }
                    if (!expanded) {
                        expanded = true
                        emitParticles(count = 10, upwardBias = -12f, speedScale = 0.7f)
                        postInvalidateOnAnimation()
                    } else {
                        when {
                            closeRect.contains(event.x, event.y) -> {
                                onUserDismiss()
                                triggerDismissShatter()
                            }
                            prevRect.contains(event.x, event.y) -> {
                                slideDirection = -1
                                onPrev()
                            }
                            playRect.contains(event.x, event.y) -> {
                                onTogglePlayPause()
                                emitParticles(count = 8, upwardBias = -10f, speedScale = 0.55f)
                            }
                            nextRect.contains(event.x, event.y) -> {
                                slideDirection = 1
                                onNext()
                            }
                            headerTapRect.contains(event.x, event.y) -> {
                                expanded = false
                                onOpenApp()
                            }
                            else -> {
                                expanded = false
                                postInvalidateOnAnimation()
                            }
                        }
                    }
                    return true
                }
                MotionEvent.ACTION_CANCEL -> {
                    dragged = false
                    postInvalidateOnAnimation()
                    return false
                }
            }
            return super.onTouchEvent(event)
        }

        private fun withAlpha(color: Int, alpha: Int): Int {
            return Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))
        }
    }
}
