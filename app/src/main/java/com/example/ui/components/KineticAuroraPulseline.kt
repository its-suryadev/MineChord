package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MonoFontFamily
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

@Immutable
private data class SectionMarker(
    val fraction: Float,
    val label: String,
    val color: Color
)

@Immutable
private data class SparkleParticle(
    val baseT: Float,
    val yJitter: Float,
    val speed: Float,
    val radiusDp: Float,
    val phase: Float
)

private val DEFAULT_MARKERS = listOf(
    SectionMarker(0.30f, "Verse 2", Color(0xFF22D3EE)),
    SectionMarker(0.56f, "Chorus Peak", Color(0xFFEC4899)),
    SectionMarker(0.79f, "Bridge", Color(0xFFA78BFA))
)

/**
 * Custom living, audio-reactive seekbar ("Kinetic Aurora Pulseline"):
 * 1. Dark translucent pill capsule with faint dotted unplayed waveform & glowing section markers.
 * 2. Flowing liquid-plasma gradient wave (cyan, violet, neon magenta) with bloom & drifting sparkles.
 * 3. Quantum Pulse Core playhead orb with two tilted slowly orbiting elliptical rings & pulsing halo.
 * 4. Kinetic vertical frequency crest bars directly above the capsule mirroring song energy peaks.
 * 5. Bold elapsed time with mini-waveform icon & muted total / remaining time label.
 *
 * All frame-driven motion runs cleanly at 60fps via `withFrameNanos` and freezes smoothly when paused.
 */
@Composable
fun KineticAuroraPulseline(
    fraction: Float,
    displayedTimeMs: Long,
    durationMs: Long,
    isPlaying: Boolean,
    seedKey: String,
    onSeekFractionFinished: (Float) -> Unit,
    modifier: Modifier = Modifier,
    onDragFractionChanged: ((Float?) -> Unit)? = null
) {
    val cyan = Color(0xFF22D3EE)
    val violet = Color(0xFF8B5CF6)
    val magenta = Color(0xFFEC4899)
    val brightCyan = Color(0xFF7CF3FF)

    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(fraction.coerceIn(0f, 1f)) }
    val targetFraction = if (isDragging) dragFraction else fraction.coerceIn(0f, 1f)

    // Spring-snapped Quantum Pulse Core playhead position
    val smoothFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = if (isDragging) {
            spring(dampingRatio = 0.78f, stiffness = 560f)
        } else {
            spring(dampingRatio = 0.85f, stiffness = 220f)
        },
        label = "auroraCoreFraction"
    )

    // Smooth energy flattening when paused
    val playEnergy by animateFloatAsState(
        targetValue = if (isPlaying) 1.0f else 0.0f,
        animationSpec = spring(dampingRatio = 0.84f, stiffness = 130f),
        label = "auroraPlayEnergy"
    )

    // Slightly scale up core & smoothly dampen trailing wave while scrubbing
    val coreScale by animateFloatAsState(
        targetValue = if (isDragging) 1.34f else 1.0f,
        animationSpec = spring(dampingRatio = 0.56f, stiffness = 360f),
        label = "auroraCoreScale"
    )
    val waveDampen by animateFloatAsState(
        targetValue = if (isDragging) 0.36f else 1.0f,
        animationSpec = spring(dampingRatio = 0.80f, stiffness = 190f),
        label = "auroraWaveDampen"
    )

    // Seeded song energy contour (extra tall around Chorus Peak 0.56f)
    val crestHeights = remember(seedKey) {
        val rng = Random(seedKey.hashCode())
        List(36) { idx ->
            val t = idx.toFloat() / 35f
            val chorusBump = exp(-((t - 0.56f) * (t - 0.56f)) / 0.020f) * 0.52f
            val verseBump = exp(-((t - 0.30f) * (t - 0.30f)) / 0.018f) * 0.24f
            val bridgeBump = exp(-((t - 0.79f) * (t - 0.79f)) / 0.018f) * 0.28f
            val env = sin(t * PI).toFloat()
            val base = 0.16f + 0.30f * rng.nextFloat() * (0.45f + 0.55f * env)
            (base + chorusBump + verseBump + bridgeBump).coerceIn(0.14f, 1.0f)
        }
    }

    val particles = remember(seedKey) {
        val rng = Random(seedKey.hashCode() xor 0x5A17)
        List(14) {
            SparkleParticle(
                baseT = rng.nextFloat(),
                yJitter = (rng.nextFloat() - 0.5f) * 2f,
                speed = 0.06f + rng.nextFloat() * 0.09f,
                radiusDp = 1.0f + rng.nextFloat() * 1.4f,
                phase = rng.nextFloat() * (2f * PI.toFloat())
            )
        }
    }

    // Continuous 60fps clock that strictly freezes when paused
    var phase by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(isPlaying) {
        if (!isPlaying) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dt = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    phase += dt
                }
                lastNanos = frameNanos
            }
        }
    }

    // Determine closest highlighted section marker when scrubbing
    val activeTooltipMarker = remember(isDragging, dragFraction, smoothFraction) {
        if (!isDragging) {
            null
        } else {
            DEFAULT_MARKERS.minByOrNull { abs(it.fraction - dragFraction) }
                ?.takeIf { abs(it.fraction - dragFraction) < 0.11f }
        }
    }

    val safeDurationMs = durationMs.coerceAtLeast(1L)
    val clampedElapsedMs = displayedTimeMs.coerceIn(0L, safeDurationMs)
    val remainingMs = (safeDurationMs - clampedElapsedMs).coerceAtLeast(0L)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp)
                .pointerInput(seedKey) {
                    detectTapGestures { offset ->
                        val frac = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                        dragFraction = frac
                        onSeekFractionFinished(frac)
                    }
                }
                .pointerInput(seedKey) {
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            isDragging = true
                            val frac = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                            dragFraction = frac
                            onDragFractionChanged?.invoke(frac)
                        },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            val frac = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                            dragFraction = frac
                            onDragFractionChanged?.invoke(frac)
                        },
                        onDragEnd = {
                            onSeekFractionFinished(dragFraction)
                            isDragging = false
                            onDragFractionChanged?.invoke(null)
                        },
                        onDragCancel = {
                            isDragging = false
                            onDragFractionChanged?.invoke(null)
                        }
                    )
                }
                .testTag("np_scrub_slider")
        ) {
            val density = LocalDensity.current
            val widthPx = with(density) { maxWidth.toPx() }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(62.dp)
            ) {
                val w = size.width
                val capsuleH = 22.dp.toPx()
                val capsuleTop = size.height - capsuleH - 10.dp.toPx()
                val capsuleCenterY = capsuleTop + capsuleH / 2f
                val cornerR = capsuleH / 2f
                val corePadX = 12.dp.toPx()
                val usableW = (w - corePadX * 2f).coerceAtLeast(1f)
                val playheadX = corePadX + usableW * smoothFraction.coerceIn(0f, 1f)

                // 4. Kinetic Frequency Crests directly above the pill capsule
                val crestBottomY = capsuleTop - 4.dp.toPx()
                val maxCrestH = 19.dp.toPx()
                val barCount = crestHeights.size
                val slot = w / barCount.toFloat()
                val barW = (slot * 0.42f).coerceAtLeast(1.6.dp.toPx())

                for (i in 0 until barCount) {
                    val bx = i * slot + (slot - barW) / 2f
                    val t = (bx + barW / 2f) / w
                    val isPlayedBar = (bx + barW / 2f) <= playheadX
                    val ripple = 0.62f + 0.38f * sin(phase * 4.4f + i * 0.52f) *
                        (0.75f + 0.25f * cos(phase * 2.1f - i * 0.27f))
                    val targetAmp = crestHeights[i] * ripple
                    val amp = 0.12f + (targetAmp - 0.12f) * playEnergy * waveDampen
                    val bh = (amp * maxCrestH).coerceIn(2.dp.toPx(), maxCrestH)

                    val barColor = if (isPlayedBar) {
                        when {
                            t < 0.38f -> cyan.copy(alpha = 0.55f + 0.30f * playEnergy)
                            t < 0.72f -> violet.copy(alpha = 0.55f + 0.30f * playEnergy)
                            else -> magenta.copy(alpha = 0.60f + 0.30f * playEnergy)
                        }
                    } else {
                        Color.White.copy(alpha = 0.14f + 0.08f * playEnergy)
                    }

                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset(bx, crestBottomY - bh),
                        size = Size(barW, bh),
                        cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                    )
                }

                // 1. Track Capsule (dark translucent pill, subtle 1px border rgba(255,255,255,0.08))
                val capsuleRect = RoundRect(
                    rect = Rect(0f, capsuleTop, w, capsuleTop + capsuleH),
                    cornerRadius = CornerRadius(cornerR, cornerR)
                )
                val capsulePath = Path().apply { addRoundRect(capsuleRect) }

                drawRoundRect(
                    color = Color(0xFF0A0A14).copy(alpha = 0.64f),
                    topLeft = Offset(0f, capsuleTop),
                    size = Size(w, capsuleH),
                    cornerRadius = CornerRadius(cornerR, cornerR)
                )

                clipPath(capsulePath) {
                    // Unplayed dotted waveform line + section peak markers
                    val dotCount = 44
                    for (d in 0 until dotCount) {
                        val dt = d.toFloat() / (dotCount - 1).toFloat()
                        val dx = corePadX + usableW * dt
                        if (dx > playheadX) {
                            val peakEnv = crestHeights[(dt * (barCount - 1)).roundToInt().coerceIn(0, barCount - 1)]
                            val waveY = capsuleCenterY + sin(dt * 26.0 + 0.7).toFloat() * (capsuleH * 0.24f * peakEnv)
                            drawCircle(
                                color = Color.White.copy(alpha = 0.20f),
                                radius = 1.25.dp.toPx(),
                                center = Offset(dx, waveY)
                            )
                        }
                    }

                    // 2. Fluid Aurora Trail (Played Progress: electric cyan -> violet -> neon magenta)
                    if (playheadX > 0f) {
                        val auroraBrush = Brush.horizontalGradient(
                            colors = listOf(cyan, violet, magenta, brightCyan),
                            startX = 0f,
                            endX = w.coerceAtLeast(1f)
                        )

                        // Soft glowing ambient bloom fill behind plasma wave
                        clipRect(left = 0f, top = capsuleTop, right = playheadX, bottom = capsuleTop + capsuleH) {
                            drawRoundRect(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        cyan.copy(alpha = 0.30f + 0.16f * playEnergy),
                                        violet.copy(alpha = 0.36f + 0.16f * playEnergy),
                                        magenta.copy(alpha = 0.34f + 0.18f * playEnergy)
                                    ),
                                    startX = 0f,
                                    endX = w.coerceAtLeast(1f)
                                ),
                                topLeft = Offset(0f, capsuleTop),
                                size = Size(w, capsuleH),
                                cornerRadius = CornerRadius(cornerR, cornerR)
                            )

                            // Liquid-plasma wave path filling bottom half
                            val waveAmp = (capsuleH * 0.26f) * (0.35f + 0.65f * playEnergy) * waveDampen
                            val stepPx = 4.dp.toPx()
                            val wavePath = Path().apply {
                                moveTo(0f, capsuleTop + capsuleH)
                                var x = 0f
                                while (x <= playheadX + stepPx) {
                                    val cx = x.coerceAtMost(playheadX)
                                    val ny = capsuleCenterY +
                                        sin(cx * 0.042f - phase * 4.8f) * waveAmp +
                                        cos(cx * 0.021f + phase * 2.6f) * (waveAmp * 0.42f)
                                    lineTo(cx, ny)
                                    x += stepPx
                                }
                                lineTo(playheadX, capsuleTop + capsuleH)
                                close()
                            }
                            drawPath(path = wavePath, brush = auroraBrush, alpha = 0.68f)

                            // Glowing luminous crest stroke
                            val crestPath = Path().apply {
                                var x = 0f
                                while (x <= playheadX + stepPx) {
                                    val cx = x.coerceAtMost(playheadX)
                                    val ny = capsuleCenterY +
                                        sin(cx * 0.042f - phase * 4.8f) * waveAmp +
                                        cos(cx * 0.021f + phase * 2.6f) * (waveAmp * 0.42f)
                                    if (x == 0f) moveTo(cx, ny) else lineTo(cx, ny)
                                    x += stepPx
                                }
                            }
                            // Soft wide bloom stroke
                            drawPath(
                                path = crestPath,
                                brush = auroraBrush,
                                alpha = 0.42f,
                                style = Stroke(width = 4.5.dp.toPx(), cap = StrokeCap.Round)
                            )
                            // Crisp inner light thread
                            drawPath(
                                path = crestPath,
                                brush = Brush.horizontalGradient(
                                    colors = listOf(Color.White.copy(alpha = 0.85f), brightCyan, Color.White),
                                    startX = 0f,
                                    endX = playheadX.coerceAtLeast(1f)
                                ),
                                style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
                            )

                            // Tiny drifting sparkle/light particles riding the active aurora wave
                            particles.forEach { p ->
                                val pt = (p.baseT + phase * p.speed) % 1f
                                val px = pt * playheadX
                                if (px > 2f && px < playheadX - 2f) {
                                    val baseY = capsuleCenterY +
                                        sin(px * 0.042f - phase * 4.8f) * waveAmp
                                    val py = baseY + p.yJitter * (capsuleH * 0.22f) +
                                        sin(phase * 3.1f + p.phase) * 2.2.dp.toPx()
                                    val twinkle = (0.45f + 0.55f * sin(phase * 5.2f + p.phase)) *
                                        (0.4f + 0.6f * playEnergy)
                                    drawCircle(
                                        color = Color.White.copy(alpha = twinkle.coerceIn(0f, 1f)),
                                        radius = p.radiusDp.dp.toPx(),
                                        center = Offset(px, py)
                                    )
                                }
                            }
                        }
                    }

                    // Glowing circular section markers
                    DEFAULT_MARKERS.forEach { marker ->
                        val mx = corePadX + usableW * marker.fraction
                        val isPassed = mx <= playheadX
                        val isHighlighted = activeTooltipMarker?.label == marker.label
                        val markerR = if (isHighlighted) 4.2.dp.toPx() else 2.8.dp.toPx()
                        val glowR = if (isHighlighted) 11.dp.toPx() else 6.5.dp.toPx()
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    marker.color.copy(alpha = if (isHighlighted) 0.90f else if (isPassed) 0.55f else 0.36f),
                                    Color.Transparent
                                ),
                                center = Offset(mx, capsuleCenterY),
                                radius = glowR
                            ),
                            radius = glowR,
                            center = Offset(mx, capsuleCenterY)
                        )
                        drawCircle(
                            color = if (isPassed || isHighlighted) Color.White else marker.color.copy(alpha = 0.85f),
                            radius = markerR,
                            center = Offset(mx, capsuleCenterY)
                        )
                    }
                }

                // Crisp 1px pill border rgba(255,255,255,0.08)
                drawRoundRect(
                    color = Color.White.copy(alpha = if (isDragging) 0.22f else 0.08f),
                    topLeft = Offset(0f, capsuleTop),
                    size = Size(w, capsuleH),
                    cornerRadius = CornerRadius(cornerR, cornerR),
                    style = Stroke(width = 1.dp.toPx())
                )

                // 3. Quantum Pulse Core (Playhead Orb + 2 tilted slowly orbiting elliptical rings)
                val coreCenter = Offset(playheadX, capsuleCenterY)
                val haloPulse = 1f + 0.24f * sin(phase * 3.8f) * playEnergy
                val haloRadius = 18.dp.toPx() * haloPulse * coreScale

                // Soft pulsing ambient radial halo
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            brightCyan.copy(alpha = 0.55f * (0.45f + 0.55f * playEnergy)),
                            violet.copy(alpha = 0.28f * (0.45f + 0.55f * playEnergy)),
                            Color.Transparent
                        ),
                        center = coreCenter,
                        radius = haloRadius
                    ),
                    radius = haloRadius,
                    center = coreCenter
                )

                val orbitAngle1 = phase * 62f // degrees (freezes when paused)
                val orbitAngle2 = -phase * 48f

                // Ring 1 (+26 deg tilt)
                withTransform({
                    rotate(degrees = 26f, pivot = coreCenter)
                }) {
                    val rx = 12.5.dp.toPx() * coreScale
                    val ry = 4.6.dp.toPx() * coreScale
                    drawOval(
                        color = brightCyan.copy(alpha = 0.72f),
                        topLeft = Offset(coreCenter.x - rx, coreCenter.y - ry),
                        size = Size(rx * 2f, ry * 2f),
                        style = Stroke(width = 1.1.dp.toPx())
                    )
                    val satRad = orbitAngle1 * (PI / 180.0)
                    val satX = coreCenter.x + cos(satRad).toFloat() * rx
                    val satY = coreCenter.y + sin(satRad).toFloat() * ry
                    drawCircle(
                        color = Color.White,
                        radius = 1.6.dp.toPx() * coreScale,
                        center = Offset(satX, satY)
                    )
                }

                // Ring 2 (-32 deg tilt)
                withTransform({
                    rotate(degrees = -32f, pivot = coreCenter)
                }) {
                    val rx = 11.2.dp.toPx() * coreScale
                    val ry = 4.1.dp.toPx() * coreScale
                    drawOval(
                        color = magenta.copy(alpha = 0.68f),
                        topLeft = Offset(coreCenter.x - rx, coreCenter.y - ry),
                        size = Size(rx * 2f, ry * 2f),
                        style = Stroke(width = 1.0.dp.toPx())
                    )
                    val satRad = orbitAngle2 * (PI / 180.0)
                    val satX = coreCenter.x + cos(satRad).toFloat() * rx
                    val satY = coreCenter.y + sin(satRad).toFloat() * ry
                    drawCircle(
                        color = brightCyan,
                        radius = 1.4.dp.toPx() * coreScale,
                        center = Offset(satX, satY)
                    )
                }

                // Central glowing energy orb
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White, brightCyan, violet),
                        center = coreCenter,
                        radius = 6.2.dp.toPx() * coreScale
                    ),
                    radius = 5.6.dp.toPx() * coreScale,
                    center = coreCenter
                )
            }

            // Floating marker tooltip chip shown when scrubbing over Verse 2 / Chorus Peak / Bridge
            val shownMarker = activeTooltipMarker
            androidx.compose.animation.AnimatedVisibility(
                visible = shownMarker != null,
                enter = fadeIn(tween(160, easing = FastOutSlowInEasing)) + scaleIn(initialScale = 0.85f),
                exit = fadeOut(tween(130)) + scaleOut(targetScale = 0.85f),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset {
                        val targetX = ((shownMarker?.fraction ?: 0.5f) * widthPx - with(density) { 42.dp.toPx() })
                            .coerceIn(0f, (widthPx - with(density) { 88.dp.toPx() }).coerceAtLeast(0f))
                        IntOffset(targetX.roundToInt(), (-8).dp.roundToPx())
                    }
            ) {
                shownMarker?.let { marker ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(99.dp))
                            .background(Color(0xFF0E0E1A).copy(alpha = 0.88f))
                            .border(0.75.dp, marker.color.copy(alpha = 0.72f), RoundedCornerShape(99.dp))
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = marker.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // 5. Time labels row: mini-waveform + bold elapsed on left; total / remaining on right
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MiniPulseWaveIcon(isPlaying = isPlaying, phase = phase, playEnergy = playEnergy)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = formatTimeMs(clampedElapsedMs),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    ),
                    color = Color.White
                )
            }

            Text(
                text = "${formatTimeMs(safeDurationMs)} / -${formatTimeMs(remainingMs)}",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = MonoFontFamily,
                    fontSize = 11.5.sp
                ),
                color = Color.White.copy(alpha = 0.56f)
            )
        }
    }
}

@Composable
private fun MiniPulseWaveIcon(
    isPlaying: Boolean,
    phase: Float,
    playEnergy: Float
) {
    val cyan = Color(0xFF22D3EE)
    val magenta = Color(0xFFEC4899)
    Canvas(modifier = Modifier.size(width = 14.dp, height = 11.dp)) {
        val barCount = 4
        val slot = size.width / barCount
        val bw = (slot * 0.52f).coerceAtLeast(1.4.dp.toPx())
        for (i in 0 until barCount) {
            val wave = if (isPlaying) 0.45f + 0.55f * abs(sin(phase * 5.0f + i * 0.9f)) else 0.30f
            val h = (size.height * (0.28f + 0.72f * wave * (0.3f + 0.7f * playEnergy)))
                .coerceIn(2.dp.toPx(), size.height)
            val color = if (i < 2) cyan else magenta
            drawRoundRect(
                color = color.copy(alpha = if (isPlaying) 0.95f else 0.55f),
                topLeft = Offset(i * slot + (slot - bw) / 2f, (size.height - h) / 2f),
                size = Size(bw, h),
                cornerRadius = CornerRadius(bw / 2f, bw / 2f)
            )
        }
    }
}
