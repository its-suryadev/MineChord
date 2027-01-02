package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.Track
import com.example.ui.theme.LocalRetroPalette
import com.example.ui.theme.McBevelHighlight
import com.example.ui.theme.McBevelHighlightBright
import com.example.ui.theme.McBevelShadow
import com.example.ui.theme.McDeepslateSurface
import com.example.ui.theme.McDiamondCyan
import com.example.ui.theme.McEmerald
import com.example.ui.theme.McGoldYellow
import com.example.ui.theme.McGrassGreen
import com.example.ui.theme.McGrassHighlight
import com.example.ui.theme.McGrassShadow
import com.example.ui.theme.McObsidianInk
import com.example.ui.theme.McRedstoneRed
import com.example.ui.theme.McStoneElevated
import com.example.ui.theme.McStonePanel
import com.example.ui.theme.McStoneSlot
import com.example.ui.theme.McWoolWhite
import com.example.ui.theme.McXpLime
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Delegates directly to [MinecraftWorldBackground] so every screen renders the tiled
 * Overworld deepslate/stone pixel world with drifting XP & emerald particles.
 */
@Composable
fun AnimatedMeshBackground(
    modifier: Modifier = Modifier,
    isPlaying: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    MinecraftWorldBackground(
        modifier = modifier,
        isPlaying = isPlaying,
        content = content
    )
}

/**
 * Renders as a sharp rectangular Minecraft GUI panel with stepped pixelated outer borders
 * and authentic 3D top-left highlight / bottom-right shadow bevels.
 */
@Composable
fun BlurGlassSurface(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 0.dp,
    blurRadius: Dp = 0.dp,
    tintColor: Color = Color.Unspecified,
    tintAlpha: Float = 0.94f,
    saturationBoost: Float = 1f,
    grainAlpha: Float = 0f,
    borderTopAlpha: Float = 0.8f,
    borderBottomAlpha: Float = 0.8f,
    borderWidth: Dp = 2.dp,
    shadowElevation: Dp = 0.dp,
    backdropLayer: GraphicsLayer? = null,
    backdropOriginInRoot: Offset = Offset.Zero,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalRetroPalette.current
    val base = if (tintColor != Color.Unspecified) tintColor else palette.cardSurface
    val panelColor = if (tintAlpha < 0.7f) base.copy(alpha = 0.94f) else base.copy(alpha = tintAlpha.coerceIn(0.88f, 1f))
    val borderPx = borderWidth.coerceIn(2.dp, 3.dp)

    Box(
        modifier = modifier
            .pixelBevelBorder(
                fillColor = panelColor,
                outerColor = McObsidianInk,
                highlightColor = palette.bevelHighlight,
                shadowColor = palette.bevelShadow,
                pixelSize = borderPx,
                steppedCorners = true,
                accentCornerColor = if (palette.isExtracted) palette.accent else null,
                pixelNotches = true
            ),
        content = content
    )
}

/**
 * Sharp rectangular Minecraft stone inventory panel container tinted to the active cover.
 */
@Composable
fun FrostedGlassPanel(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 0.dp,
    fillAlpha: Float = 0.94f,
    borderAlpha: Float = 0.85f,
    borderWidth: Dp = 2.dp,
    backdropLayer: GraphicsLayer? = null,
    backdropOriginInRoot: Offset = Offset.Zero,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalRetroPalette.current
    Box(
        modifier = modifier
            .pixelBevelBorder(
                fillColor = palette.cardSurface.copy(alpha = if (fillAlpha < 0.5f) 0.94f else fillAlpha),
                outerColor = McObsidianInk,
                highlightColor = palette.bevelHighlight,
                shadowColor = palette.bevelShadow,
                pixelSize = borderWidth.coerceIn(2.dp, 3.dp),
                steppedCorners = true,
                accentCornerColor = if (palette.isExtracted) palette.secondaryAccent else null,
                pixelNotches = false
            ),
        content = content
    )
}

/**
 * Rectangular segmented Minecraft XP bar seekbar (legacy PillProgressBar entrypoint).
 */
@Composable
fun PillProgressBar(
    fraction: Float,
    onSeekFractionFinished: (Float) -> Unit,
    modifier: Modifier = Modifier,
    onDragFractionChanged: ((Float?) -> Unit)? = null
) {
    MinecraftXpSeekbar(
        fraction = fraction,
        displayedTimeMs = 0L,
        durationMs = 0L,
        isPlaying = true,
        onSeekFractionFinished = onSeekFractionFinished,
        onDragFractionChanged = onDragFractionChanged,
        modifier = modifier
    )
}

/**
 * Segmented rectangular Minecraft XP / Emerald audio seekbar with square pixel thumb.
 */
@Composable
fun WaveformProgressBar(
    fraction: Float,
    isPlaying: Boolean,
    seedKey: String,
    onSeekFractionFinished: (Float) -> Unit,
    modifier: Modifier = Modifier,
    displayedTimeMs: Long = 0L,
    durationMs: Long = 0L,
    onDragFractionChanged: ((Float?) -> Unit)? = null
) {
    MinecraftXpSeekbar(
        fraction = fraction,
        displayedTimeMs = displayedTimeMs,
        durationMs = durationMs,
        isPlaying = isPlaying,
        onSeekFractionFinished = onSeekFractionFinished,
        onDragFractionChanged = onDragFractionChanged,
        modifier = modifier
    )
}

/**
 * Blocky square emerald Minecraft Play/Pause button with 3D pixel bevels that depress on tap.
 */
@Composable
fun TactilePlayPauseButton(
    isPlaying: Boolean,
    isBuffering: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 62.dp
) {
    val palette = LocalRetroPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressY by animateFloatAsState(
        targetValue = if (pressed) 2f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "mcPlayOffset"
    )

    Box(
        modifier = modifier
            .size(size)
            .pixelBevelBorder(
                fillColor = if (pressed) palette.accentShadow else palette.accent,
                outerColor = McObsidianInk,
                highlightColor = if (pressed) palette.accentShadow else palette.accentHighlight,
                shadowColor = if (pressed) palette.accentHighlight else palette.accentShadow,
                pixelSize = 3.dp,
                steppedCorners = true,
                accentCornerColor = palette.accentHighlight
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .testTag("np_play_pause_btn"),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier.graphicsLayer {
                translationY = pressY * density
            },
            contentAlignment = Alignment.Center
        ) {
            if (isBuffering) {
                CircularProgressIndicator(
                    color = palette.onAccent,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(24.dp)
                )
            } else {
                AnimatedContent(
                    targetState = isPlaying,
                    transitionSpec = {
                        (scaleIn(initialScale = 0.72f, animationSpec = spring(dampingRatio = 0.65f)) + fadeIn(tween(120))) togetherWith
                            (scaleOut(targetScale = 0.72f, animationSpec = tween(100)) + fadeOut(tween(100)))
                    },
                    label = "playIconMorph"
                ) { playing ->
                    Icon(
                        imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (playing) "Pause" else "Play",
                        tint = palette.onAccent,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
        }
    }
}

/**
 * Blocky square Minecraft inventory-slot control button for Skip, Shuffle, Repeat, and Queue.
 */
@Composable
fun TactileControlIconButton(
    onClick: () -> Unit,
    isActive: Boolean = false,
    activeColor: Color = Color.Unspecified,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val palette = LocalRetroPalette.current
    val resolvedActive = if (activeColor != Color.Unspecified) activeColor else palette.secondaryAccent
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressY by animateFloatAsState(
        targetValue = if (pressed) 1.5f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "mcCtrlOffset"
    )
    val bg = when {
        pressed -> palette.slotSurface
        isActive -> resolvedActive.copy(alpha = 0.28f)
        else -> palette.elevatedSurface
    }
    val topHighlight = when {
        pressed -> palette.bevelShadow
        isActive -> resolvedActive
        else -> palette.bevelHighlight
    }

    Box(
        modifier = modifier
            .size(48.dp)
            .pixelBevelBorder(
                fillColor = bg,
                outerColor = McObsidianInk,
                highlightColor = topHighlight,
                shadowColor = palette.bevelShadow,
                pixelSize = 2.dp,
                steppedCorners = true
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier.graphicsLayer {
                translationY = pressY * density
            },
            contentAlignment = Alignment.Center
        ) {
            content()
        }
    }
}

/**
 * Redstone/Minecraft heart button with blocky square pixel burst particles on toggle!
 */
@Composable
fun BurstHeartButton(
    isLiked: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    var burstProgress by remember { mutableFloatStateOf(1f) }
    val animatedBurst by animateFloatAsState(
        targetValue = burstProgress,
        animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        label = "heartBurst"
    )
    var prevLiked by remember { mutableStateOf(isLiked) }

    LaunchedEffect(isLiked) {
        if (isLiked && !prevLiked) {
            burstProgress = 0f
            kotlinx.coroutines.delay(16)
            burstProgress = 1f
        }
        prevLiked = isLiked
    }

    Box(
        modifier = modifier
            .size(48.dp)
            .pixelBevelBorder(
                fillColor = if (isLiked) McRedstoneRed.copy(alpha = 0.22f) else McStoneElevated,
                outerColor = McObsidianInk,
                highlightColor = if (isLiked) McRedstoneRed else McBevelHighlight,
                shadowColor = McBevelShadow,
                pixelSize = 2.dp,
                steppedCorners = true
            )
            .clickable(onClick = onToggle)
            .testTag("np_like_btn"),
        contentAlignment = Alignment.Center
    ) {
        // Square Pixel Particle Burst
        if (animatedBurst < 0.98f) {
            Canvas(modifier = Modifier.size(48.dp)) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val maxR = size.minDimension * 0.48f
                val alpha = (1f - animatedBurst).coerceIn(0f, 1f)
                val count = 8
                for (i in 0 until count) {
                    val angle = (i * (2.0 * PI / count)).toFloat()
                    val dist = maxR * (0.30f + 0.70f * animatedBurst)
                    val sz = (6.dp.toPx() * (1f - animatedBurst * 0.55f)).coerceAtLeast(2f)
                    val dot = Offset(
                        x = center.x + cos(angle) * dist - sz / 2f,
                        y = center.y + sin(angle) * dist - sz / 2f
                    )
                    drawRect(
                        color = if (i % 2 == 0) McRedstoneRed.copy(alpha = alpha) else McGoldYellow.copy(alpha = alpha),
                        topLeft = dot,
                        size = Size(sz, sz)
                    )
                }
            }
        }

        Icon(
            imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
            contentDescription = if (isLiked) "Unlike song" else "Like song",
            tint = if (isLiked) McRedstoneRed else McWoolWhite,
            modifier = Modifier.size(24.dp)
        )
    }
}

/**
 * Blocky rectangular inventory-slot track switcher strip at the bottom of Now Playing (wide screens).
 */
@Composable
fun FloatingTrackSwitcherStrip(
    queue: List<Track>,
    currentIndex: Int,
    onSelectTrackIndex: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (queue.size <= 1) return

    val palette = LocalRetroPalette.current
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        itemsIndexed(queue, key = { idx, t -> "switcher_${idx}_${t.id}" }) { idx, track ->
            val isActive = idx == currentIndex
            val bgColor by animateColorAsState(
                targetValue = if (isActive) palette.elevatedSurface else palette.cardSurface,
                animationSpec = tween(220),
                label = "switcherBg_$idx"
            )

            Box(
                modifier = Modifier
                    .width(178.dp)
                    .pixelBevelBorder(
                        fillColor = bgColor,
                        outerColor = McObsidianInk,
                        highlightColor = if (isActive) palette.accentHighlight else palette.bevelHighlight,
                        shadowColor = if (isActive) palette.accentShadow else palette.bevelShadow,
                        pixelSize = 2.dp,
                        steppedCorners = true,
                        accentCornerColor = if (isActive) palette.accent else null
                    )
                    .clickable { onSelectTrackIndex(idx) }
            ) {
                Row(
                    modifier = Modifier.padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AlbumArtwork(
                        url = track.artworkUrl,
                        contentDescription = track.title,
                        cornerRadius = 0.dp,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = track.title,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal
                            ),
                            color = if (isActive) palette.accentHighlight else palette.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = track.displayArtist,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isActive) palette.secondaryAccent else palette.mutedInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
