package com.example.ui.components

import android.content.Intent
import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.LyricLine
import com.example.data.model.PlaybackState
import com.example.data.model.Track
import com.example.ui.theme.LocalRetroPalette
import com.example.ui.theme.McBevelHighlight
import com.example.ui.theme.McBevelHighlightBright
import com.example.ui.theme.McBevelShadow
import com.example.ui.theme.McDiamondCyan
import com.example.ui.theme.McGoldYellow
import com.example.ui.theme.McGrassHighlight
import com.example.ui.theme.McGrassShadow
import com.example.ui.theme.McObsidianInk
import com.example.ui.theme.McStoneElevated
import com.example.ui.theme.McStonePanel
import com.example.ui.theme.McWoolWhite
import com.example.ui.theme.McXpLime
import com.example.ui.theme.MonoFontFamily

/**
 * Frame-accurate playback clock locked to PlaybackState's hardware anchor.
 * Extrapolates smoothly on every display frame while playing (capped at +350ms so
 * buffering never lets lyrics sprint ahead) and snaps immediately on pause/seek.
 */
@Composable
fun rememberLivePlaybackPositionMs(playbackState: PlaybackState): Long {
    val safeDuration = playbackState.durationMs.coerceAtLeast(0L)
    var livePosMs by remember(playbackState.currentTrack?.id) {
        mutableLongStateOf(playbackState.positionMs.coerceAtLeast(0L))
    }

    LaunchedEffect(
        playbackState.currentTrack?.id,
        playbackState.isPlaying,
        playbackState.isBuffering,
        playbackState.positionMs,
        playbackState.positionAnchorElapsedMs,
        safeDuration
    ) {
        val basePos = playbackState.positionMs.coerceAtLeast(0L)
        val clampedBase = if (safeDuration > 0L) basePos.coerceAtMost(safeDuration) else basePos
        livePosMs = clampedBase

        if (!playbackState.isPlaying || playbackState.isBuffering) {
            return@LaunchedEffect
        }

        val anchorElapsed = if (playbackState.positionAnchorElapsedMs > 0L) {
            playbackState.positionAnchorElapsedMs
        } else {
            SystemClock.elapsedRealtime()
        }

        while (true) {
            withFrameNanos {
                val delta = (SystemClock.elapsedRealtime() - anchorElapsed).coerceIn(0L, 650L)
                val extrapolated = basePos + delta
                livePosMs = if (safeDuration > 0L) extrapolated.coerceIn(0L, safeDuration) else extrapolated
            }
        }
    }

    return livePosMs
}

/**
 * Low-overhead playback clock for compact UI surfaces (e.g. MiniPlayerBar) that do not
 * need 60fps recomposition, keeping scrolling and navigation locked at 60fps+.
 */
@Composable
fun rememberThrottledPlaybackPositionMs(
    playbackState: PlaybackState,
    intervalMs: Long = 220L
): Long {
    val safeDuration = playbackState.durationMs.coerceAtLeast(0L)
    var tickPosMs by remember(playbackState.currentTrack?.id) {
        mutableLongStateOf(playbackState.positionMs.coerceAtLeast(0L))
    }

    LaunchedEffect(
        playbackState.currentTrack?.id,
        playbackState.isPlaying,
        playbackState.isBuffering,
        playbackState.positionMs,
        playbackState.positionAnchorElapsedMs,
        safeDuration,
        intervalMs
    ) {
        val basePos = playbackState.positionMs.coerceAtLeast(0L)
        tickPosMs = if (safeDuration > 0L) basePos.coerceAtMost(safeDuration) else basePos
        if (!playbackState.isPlaying || playbackState.isBuffering) {
            return@LaunchedEffect
        }
        val anchorElapsed = if (playbackState.positionAnchorElapsedMs > 0L) {
            playbackState.positionAnchorElapsedMs
        } else {
            SystemClock.elapsedRealtime()
        }
        while (true) {
            kotlinx.coroutines.delay(intervalMs)
            val delta = (SystemClock.elapsedRealtime() - anchorElapsed).coerceIn(0L, 650L)
            val extrapolated = basePos + delta
            tickPosMs = if (safeDuration > 0L) extrapolated.coerceIn(0L, safeDuration) else extrapolated
        }
    }

    return tickPosMs
}

data class LiveLyricSyncState(
    val activeIndex: Int,
    val isBeforeFirstLine: Boolean,
    val lineStartMs: Long,
    val lineEndMs: Long,
    val lineProgress: Float
)

fun computeLiveLyricSync(
    lines: List<LyricLine>,
    positionMs: Long,
    durationMs: Long = 0L
): LiveLyricSyncState {
    if (lines.isEmpty()) {
        return LiveLyricSyncState(
            activeIndex = 0,
            isBeforeFirstLine = true,
            lineStartMs = 0L,
            lineEndMs = 0L,
            lineProgress = 0f
        )
    }
    val rawIdx = lines.indexOfLast { it.timeMs <= positionMs }
    if (rawIdx < 0) {
        val first = lines.first()
        return LiveLyricSyncState(
            activeIndex = 0,
            isBeforeFirstLine = true,
            lineStartMs = first.timeMs,
            lineEndMs = lines.getOrNull(1)?.timeMs ?: (first.timeMs + 3800L),
            lineProgress = 0f
        )
    }
    val current = lines[rawIdx]
    val next = lines.getOrNull(rawIdx + 1)
    val startMs = current.timeMs
    val fallbackEnd = if (durationMs > startMs) {
        minOf(durationMs, startMs + 4800L)
    } else {
        startMs + 3800L
    }
    val endMs = (next?.timeMs ?: fallbackEnd).coerceAtLeast(startMs + 700L)
    val lineDuration = (endMs - startMs).coerceAtLeast(700L)
    val progress = ((positionMs - startMs).toFloat() / lineDuration.toFloat()).coerceIn(0f, 1f)
    return LiveLyricSyncState(
        activeIndex = rawIdx,
        isBeforeFirstLine = false,
        lineStartMs = startMs,
        lineEndMs = endMs,
        lineProgress = progress
    )
}

/**
 * Character-weighted word-by-word karaoke highlight sweeping smoothly left-to-right
 * in exact lockstep with playback time.
 */
fun buildWordByWordKaraokeText(
    text: String,
    smoothProgress: Float,
    glowColor: Color = McXpLime,
    unfilledAlpha: Float = 0.40f,
    filledColor: Color = McWoolWhite,
    leadColor: Color = McXpLime
): AnnotatedString {
    if (text.isBlank()) return AnnotatedString("")
    val words = text.split(Regex("\\s+")).filter { it.isNotEmpty() }
    if (words.isEmpty()) return AnnotatedString(text)
    val clamped = smoothProgress.coerceIn(0f, 1f)
    val weights = FloatArray(words.size) { idx ->
        (words[idx].length.coerceAtLeast(1) + 1.4f)
    }
    val totalWeight = weights.sum().coerceAtLeast(1f)
    return buildAnnotatedString {
        var acc = 0f
        words.forEachIndexed { idx, word ->
            val startFrac = acc / totalWeight
            val span = weights[idx] / totalWeight
            val endFrac = (acc + weights[idx]) / totalWeight
            acc += weights[idx]

            val wordFill = if (span > 0f) {
                ((clamped - startFrac) / span).coerceIn(0f, 1f)
            } else 1f
            val isActiveWord = clamped >= startFrac && clamped < endFrac && clamped > 0f && clamped < 1f
            val isLeadingEdge = isActiveWord || (clamped >= endFrac && idx == words.lastIndex && clamped < 1f)

            val color = when {
                isActiveWord -> lerp(lerp(leadColor, filledColor, 0.25f), filledColor, wordFill * 0.65f)
                wordFill >= 1f -> filledColor
                wordFill > 0f -> lerp(filledColor.copy(alpha = unfilledAlpha), leadColor, wordFill)
                else -> filledColor.copy(alpha = unfilledAlpha)
            }
            pushStyle(
                SpanStyle(
                    color = color,
                    shadow = if (isLeadingEdge) {
                        Shadow(color = glowColor.copy(alpha = 0.62f), blurRadius = 10f)
                    } else null
                )
            )
            append(word)
            pop()
            if (idx < words.lastIndex) {
                append(" ")
            }
        }
    }
}

/**
 * Crisp pixel-sharp synced lyric row driven directly by the live frame-accurate song clock,
 * with a dynamic cover-colored sweep bar and live timestamp tag.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WordByWordLyricLineRow(
    text: String,
    isActive: Boolean,
    lineProgress: Float,
    distance: Int,
    glowColor: Color,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
    timeMs: Long? = null,
    isWaiting: Boolean = false
) {
    val palette = LocalRetroPalette.current
    val resolvedAccent = if (glowColor != Color.Unspecified) glowColor else palette.accent
    val resolvedHighlight = palette.accentHighlight
    val progress = if (isActive && !isWaiting) lineProgress.coerceIn(0f, 1f) else 0f

    val targetAlpha = when {
        isActive && isWaiting -> 0.72f
        isActive -> 1.0f
        distance == 1 -> 0.56f
        else -> 0.34f
    }
    val lineAlpha by animateFloatAsState(
        targetValue = targetAlpha,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = 260f),
        label = "lyricAlpha"
    )
    val targetScale = when {
        isActive && !isWaiting -> 1.035f
        isActive -> 1.0f
        distance == 1 -> 0.97f
        else -> 0.94f
    }
    val lineScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(dampingRatio = 0.74f, stiffness = 260f),
        label = "lyricScale"
    )

    val displayText = remember(text) { capitalizeFirstLetter(text) }

    val annotatedText = remember(displayText, isActive, isWaiting, progress, resolvedAccent, resolvedHighlight) {
        if (!isActive || isWaiting || displayText.isBlank()) {
            AnnotatedString(displayText)
        } else {
            buildWordByWordKaraokeText(
                text = displayText,
                smoothProgress = progress,
                glowColor = resolvedAccent,
                unfilledAlpha = 0.40f,
                filledColor = McWoolWhite,
                leadColor = resolvedHighlight
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = lineAlpha
                scaleX = lineScale
                scaleY = lineScale
                transformOrigin = TransformOrigin(0f, 0.5f)
            }
            .then(
                if (isActive) {
                    Modifier.pixelBevelBorder(
                        fillColor = palette.primarySurface.copy(alpha = if (isWaiting) 0.55f else 0.78f),
                        outerColor = McObsidianInk,
                        highlightColor = if (isWaiting) palette.bevelHighlight else resolvedAccent,
                        shadowColor = McObsidianInk,
                        pixelSize = 1.5.dp,
                        steppedCorners = false
                    )
                } else Modifier
            )
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(
                top = 9.dp,
                bottom = if (isActive && !isWaiting) 7.dp else 9.dp,
                start = 10.dp,
                end = 10.dp
            ),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = annotatedText,
                textAlign = TextAlign.Start,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = com.example.ui.theme.BodyFontFamily,
                    fontSize = if (isActive) 25.sp else if (distance == 1) 20.sp else 18.sp,
                    lineHeight = if (isActive) 32.sp else if (distance == 1) 26.sp else 24.sp,
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                    shadow = if (isActive) {
                        Shadow(
                            color = McObsidianInk,
                            offset = androidx.compose.ui.geometry.Offset(2f, 2f),
                            blurRadius = 0f
                        )
                    } else null
                ),
                color = if (isActive) McWoolWhite else McWoolWhite.copy(alpha = 0.85f),
                modifier = Modifier.weight(1f)
            )
            if (isActive && timeMs != null) {
                Text(
                    text = formatTimeMs(timeMs),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    ),
                    color = if (isWaiting) palette.mutedInk else resolvedHighlight,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }

        if (isActive && !isWaiting) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(palette.slotSurface.copy(alpha = 0.85f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction = progress.coerceIn(0f, 1f))
                        .height(3.dp)
                        .background(resolvedHighlight)
                )
            }
        }
    }
}

/**
 * Floating rectangular Minecraft beveled SYNC button.
 */
@Composable
fun FloatingSyncPill(
    visible: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.9f),
        exit = fadeOut(tween(150)) + scaleOut(targetScale = 0.9f),
        modifier = modifier
    ) {
        MinecraftBevelButton(
            onClick = onClick,
            isAccent = true,
            modifier = Modifier
                .height(48.dp)
                .testTag("lyrics_sync_floating_btn")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Sync,
                    contentDescription = "Re-sync lyrics",
                    tint = McObsidianInk,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "SYNC",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = McObsidianInk
                )
            }
        }
    }
}

/**
 * In-window animated Share Lyric Card modal styled as a Minecraft Sign / Enchanted Plaque.
 */
@Composable
fun ShareLyricCardOverlay(
    track: Track,
    lyricText: String?,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var copied by remember(lyricText) { mutableStateOf(false) }

    if (lyricText != null) {
        BackHandler(onBack = onDismiss)
    }

    AnimatedVisibility(
        visible = lyricText != null,
        enter = fadeIn(tween(200)),
        exit = fadeOut(tween(160)),
        modifier = Modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(McObsidianInk.copy(alpha = 0.88f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            if (lyricText != null) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .widthIn(max = 380.dp)
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "SHARE LYRIC",
                            style = MaterialTheme.typography.titleLarge,
                            color = McXpLime
                        )
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("share_lyric_close_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close preview",
                                tint = McWoolWhite
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .pixelBevelBorder(
                                fillColor = McStonePanel,
                                outerColor = McObsidianInk,
                                highlightColor = McGrassHighlight,
                                shadowColor = McGrassShadow,
                                pixelSize = 3.dp,
                                steppedCorners = true,
                                accentCornerColor = McGoldYellow,
                                pixelNotches = true
                            )
                            .padding(20.dp)
                            .testTag("share_lyric_card_preview")
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AlbumArtwork(
                                    url = track.artworkUrl,
                                    contentDescription = track.title,
                                    cornerRadius = 0.dp,
                                    modifier = Modifier.size(56.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = track.title,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = McWoolWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = track.displayArtist,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = McDiamondCyan,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Text(
                                text = "“${capitalizeFirstLetter(lyricText)}”",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = com.example.ui.theme.BodyFontFamily,
                                    fontSize = 22.sp,
                                    lineHeight = 30.sp,
                                    fontWeight = FontWeight.Bold,
                                    shadow = Shadow(
                                        color = McObsidianInk,
                                        offset = androidx.compose.ui.geometry.Offset(2f, 2f),
                                        blurRadius = 0f
                                    )
                                ),
                                color = McXpLime
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.ic_minechord_badge),
                                    contentDescription = "MineChord block logo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(26.dp)
                                        .pixelInsetSlot(pixelSize = 1.dp)
                                )
                                Text(
                                    text = "MINECHORD · JUKEBOX",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = McGoldYellow
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MinecraftBevelButton(
                            onClick = {
                                clipboard.setText(
                                    AnnotatedString("“$lyricText” — ${track.title} by ${track.displayArtist}")
                                )
                                copied = true
                            },
                            isAccent = false,
                            fillColor = McStoneElevated,
                            highlightColor = McBevelHighlightBright,
                            shadowColor = McBevelShadow,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("share_lyric_copy_btn")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.ContentCopy, "Copy lyric", tint = McWoolWhite, modifier = Modifier.size(16.dp))
                                Text(
                                    text = if (copied) "COPIED" else "COPY",
                                    color = McWoolWhite,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }

                        MinecraftBevelButton(
                            onClick = {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "“$lyricText”\n— ${track.title} · ${track.displayArtist}\nvia MineChord"
                                    )
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share lyric"))
                            },
                            isAccent = true,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("share_lyric_send_btn")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.Share, "Share lyric", tint = McObsidianInk, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "SHARE",
                                    color = McObsidianInk,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
