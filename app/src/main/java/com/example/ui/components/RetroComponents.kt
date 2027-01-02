package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitTouchSlopOrCancellation
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import kotlin.math.sin
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.GlassBlurLevel
import com.example.data.model.LyricsState
import com.example.data.model.PlaybackState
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
import com.example.ui.theme.MonoFontFamily
import java.io.File

@Composable
fun formatTimeMs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    return "%d:%02d".format(mins, secs)
}

@Composable
fun formatDurationSec(sec: Int): String = formatTimeMs(sec * 1000L)

fun formatFileSize(bytes: Long): String {
    return when {
        bytes <= 0L -> "0 KB"
        bytes < 1024L * 1024L -> "${(bytes / 1024L)} KB"
        else -> "%.1f MB".format(bytes.toFloat() / (1024f * 1024f))
    }
}

fun capitalizeFirstLetter(raw: String): String {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return ""
    val firstLetterIdx = trimmed.indexOfFirst { it.isLetter() }
    if (firstLetterIdx == -1) return trimmed
    val ch = trimmed[firstLetterIdx]
    return if (ch.isLowerCase()) {
        trimmed.substring(0, firstLetterIdx) + ch.uppercaseChar() + trimmed.substring(firstLetterIdx + 1)
    } else {
        trimmed
    }
}

fun activeLyricSnippet(
    lyricsState: LyricsState,
    positionMs: Long,
    showOriginal: Boolean = false
): Pair<String, String>? {
    return when (lyricsState) {
        is LyricsState.Synced -> {
            if (lyricsState.lines.isEmpty()) return null
            val idx = lyricsState.lines.indexOfLast { it.timeMs <= positionMs }.coerceAtLeast(0)
            val currentLine = lyricsState.lines[idx]
            val nextLine = lyricsState.lines.getOrNull(idx + 1)
            val current = capitalizeFirstLetter(if (showOriginal) currentLine.originalText else currentLine.text)
            val next = capitalizeFirstLetter(if (showOriginal) nextLine?.originalText.orEmpty() else nextLine?.text.orEmpty())
            current to next
        }
        is LyricsState.Plain -> {
            val source = if (showOriginal) lyricsState.originalText else lyricsState.text
            val lines = source.lineSequence().map { capitalizeFirstLetter(it) }.filter { it.isNotEmpty() }.toList()
            if (lines.isEmpty()) null else lines[0] to lines.getOrNull(1).orEmpty()
        }
        else -> null
    }
}

fun resolveArtworkModel(url: String): Any? {
    val clean = url.trim()
    if (clean.isBlank()) return null
    if (clean.startsWith("/")) {
        val f = File(clean)
        return if (f.exists()) f else null
    }
    if (clean.startsWith("file://")) {
        val f = File(clean.removePrefix("file://"))
        return if (f.exists()) f else null
    }
    return when {
        clean.startsWith("//") -> "https:$clean"
        clean.startsWith("http://", ignoreCase = true) -> "https://" + clean.removePrefix("http://").removePrefix("HTTP://")
        else -> clean
    }
        .replace("-50x50.", "-500x500.")
        .replace("-150x150.", "-500x500.")
        .replace("_50x50.", "_500x500.")
        .replace("_150x150.", "_500x500.")
}

/**
 * Square Minecraft inventory-slot framed artwork with crisp pixel bevel border.
 * Zero rounded corners — uses the custom pixel music disc fallback.
 */
@Composable
fun AlbumArtwork(
    url: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 0.dp
) {
    val context = LocalContext.current
    val fallbackPainter = painterResource(R.drawable.img_mc_disc_placeholder_1798694900993)
    val resolvedModel = remember(url) { resolveArtworkModel(url) }

    Box(
        modifier = modifier
            .pixelInsetSlot(fillColor = McStoneSlot, pixelSize = 2.dp)
            .padding(2.dp)
    ) {
        if (resolvedModel != null && !LocalInspectionMode.current) {
            AsyncImage(
                model = remember(resolvedModel) {
                    ImageRequest.Builder(context)
                        .data(resolvedModel)
                        .crossfade(true)
                        .build()
                },
                contentDescription = contentDescription,
                placeholder = fallbackPainter,
                error = fallbackPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            AsyncImage(
                model = R.drawable.img_mc_disc_placeholder_1798694900993,
                contentDescription = contentDescription,
                placeholder = fallbackPainter,
                error = fallbackPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

/**
 * Blocky stacked Minecraft pixel LED equalizer bars (Emerald -> Gold -> Redstone).
 */
@Composable
fun EqualizerBars(
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    val levels = if (isPlaying) {
        val transition = rememberInfiniteTransition(label = "eq")
        val bar1 by transition.animateFloat(
            initialValue = 0.25f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(420, easing = LinearEasing), RepeatMode.Reverse),
            label = "b1"
        )
        val bar2 by transition.animateFloat(
            initialValue = 0.85f,
            targetValue = 0.25f,
            animationSpec = infiniteRepeatable(tween(340, easing = LinearEasing), RepeatMode.Reverse),
            label = "b2"
        )
        val bar3 by transition.animateFloat(
            initialValue = 0.45f,
            targetValue = 0.95f,
            animationSpec = infiniteRepeatable(tween(500, easing = LinearEasing), RepeatMode.Reverse),
            label = "b3"
        )
        listOf(bar1, bar2, bar3)
    } else {
        listOf(0.4f, 0.6f, 0.4f)
    }

    val palette = LocalRetroPalette.current
    Row(
        modifier = modifier.height(16.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        levels.forEach { frac ->
            val litBlocks = (frac * 4).toInt().coerceIn(1, 4)
            Column(
                verticalArrangement = Arrangement.spacedBy(1.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                for (row in 4 downTo 1) {
                    val lit = row <= litBlocks
                    val color = when {
                        !lit -> palette.slotSurface
                        row == 4 -> palette.tertiaryAccent
                        row == 3 -> palette.secondaryAccent
                        else -> palette.accentHighlight
                    }
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(3.dp)
                            .background(color, RectangleShape)
                    )
                }
            }
        }
    }
}

@Composable
fun RetroBadge(
    label: String,
    modifier: Modifier = Modifier,
    useSecondary: Boolean = false
) {
    val palette = LocalRetroPalette.current
    val border = if (useSecondary) palette.secondaryAccent else palette.accent
    val bg = border.copy(alpha = 0.20f)
    Box(
        modifier = modifier
            .pixelBevelBorder(
                fillColor = bg,
                outerColor = McObsidianInk,
                highlightColor = border,
                shadowColor = McObsidianInk,
                pixelSize = 1.5.dp,
                steppedCorners = false
            )
            .padding(horizontal = 6.dp, vertical = 3.dp)
    ) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = border,
            maxLines = 1
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    eyebrow: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val palette = LocalRetroPalette.current
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            if (!eyebrow.isNullOrBlank()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PixelHeaderMarker(color = palette.accent, highlight = palette.accentHighlight)
                    Text(
                        text = eyebrow.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.secondaryAccent,
                        maxLines = 1
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = palette.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (!actionLabel.isNullOrBlank() && onActionClick != null) {
            Text(
                text = actionLabel.uppercase(),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = palette.accentHighlight,
                modifier = Modifier
                    .pixelBevelBorder(
                        fillColor = palette.cardSurface,
                        outerColor = McObsidianInk,
                        highlightColor = palette.bevelHighlight,
                        shadowColor = palette.bevelShadow,
                        pixelSize = 1.5.dp,
                        steppedCorners = false
                    )
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 10.dp, vertical = 10.dp)
            )
        }
    }
}

@Composable
fun ShelfTrackCard(
    track: Track,
    isCurrent: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRetroPalette.current
    Box(
        modifier = modifier
            .width(156.dp)
            .pixelBevelBorder(
                fillColor = if (isCurrent) palette.elevatedSurface else palette.cardSurface,
                outerColor = McObsidianInk,
                highlightColor = if (isCurrent) palette.accentHighlight else palette.bevelHighlight,
                shadowColor = if (isCurrent) palette.accentShadow else palette.bevelShadow,
                pixelSize = 2.dp,
                steppedCorners = true,
                accentCornerColor = if (isCurrent) palette.accent else null
            )
            .clickable(onClick = onClick)
            .testTag("shelf_card_${track.id}")
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
            ) {
                AlbumArtwork(
                    url = track.artworkUrl,
                    contentDescription = "${track.title} album art",
                    cornerRadius = 0.dp,
                    modifier = Modifier.fillMaxSize()
                )
                if (isCurrent) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(4.dp)
                            .pixelBevelBorder(
                                fillColor = McObsidianInk.copy(alpha = 0.90f),
                                outerColor = McObsidianInk,
                                highlightColor = palette.accent,
                                shadowColor = McObsidianInk,
                                pixelSize = 1.5.dp,
                                steppedCorners = false
                            )
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    ) {
                        EqualizerBars(isPlaying = isPlaying)
                    }
                } else if (track.year.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(4.dp)
                    ) {
                        RetroBadge(label = track.year, useSecondary = true)
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = track.title,
                style = MaterialTheme.typography.titleMedium,
                color = if (isCurrent) palette.accentHighlight else palette.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = track.displayArtist,
                style = MaterialTheme.typography.bodySmall,
                color = palette.mutedInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun TrackListRow(
    track: Track,
    isCurrent: Boolean,
    isPlaying: Boolean,
    isLiked: Boolean,
    isOfflineSaved: Boolean,
    onPlay: () -> Unit,
    onToggleLike: () -> Unit,
    onAddToQueue: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onToggleOffline: () -> Unit,
    onRemove: (() -> Unit)? = null,
    removeLabel: String = "Remove",
    modifier: Modifier = Modifier
) {
    val palette = LocalRetroPalette.current
    var menuExpanded by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .pixelBevelBorder(
                fillColor = if (isCurrent) palette.elevatedSurface else palette.cardSurface,
                outerColor = McObsidianInk,
                highlightColor = if (isCurrent) palette.accentHighlight else palette.bevelHighlight,
                shadowColor = if (isCurrent) palette.accentShadow else palette.bevelShadow,
                pixelSize = 2.dp,
                steppedCorners = true,
                accentCornerColor = if (isCurrent) palette.accent else null
            )
            .clickable(onClick = onPlay)
            .testTag("track_row_${track.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(52.dp)) {
                AlbumArtwork(
                    url = track.artworkUrl,
                    contentDescription = "${track.title} cover",
                    cornerRadius = 0.dp,
                    modifier = Modifier.fillMaxSize()
                )
                if (isCurrent) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(McObsidianInk.copy(alpha = 0.60f)),
                        contentAlignment = Alignment.Center
                    ) {
                        EqualizerBars(isPlaying = isPlaying)
                    }
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isCurrent) palette.accentHighlight else palette.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (isOfflineSaved) {
                        Icon(
                            imageVector = Icons.Rounded.DownloadDone,
                            contentDescription = "Saved offline",
                            tint = palette.secondaryAccent,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = track.displayArtist,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.mutedInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (track.durationSec > 0) {
                        Text(
                            text = formatDurationSec(track.durationSec),
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.tertiaryAccent.copy(alpha = 0.88f)
                        )
                    }
                }
            }

            IconButton(
                onClick = onToggleLike,
                modifier = Modifier.testTag("like_btn_${track.id}")
            ) {
                Icon(
                    imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = if (isLiked) "Unlike song" else "Like song",
                    tint = if (isLiked) McRedstoneRed else palette.mutedInk,
                    modifier = Modifier.size(20.dp)
                )
            }

            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.testTag("more_btn_${track.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = "Track options",
                        tint = palette.mutedInk,
                        modifier = Modifier.size(20.dp)
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    containerColor = McStonePanel,
                    shape = RectangleShape
                ) {
                    DropdownMenuItem(
                        text = { Text("Add to Queue", color = palette.onSurface) },
                        leadingIcon = { Icon(Icons.Rounded.QueueMusic, null, tint = McGrassGreen) },
                        onClick = {
                            menuExpanded = false
                            onAddToQueue()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Add to Playlist", color = palette.onSurface) },
                        leadingIcon = { Icon(Icons.AutoMirrored.Rounded.PlaylistAdd, null, tint = McGrassGreen) },
                        onClick = {
                            menuExpanded = false
                            onAddToPlaylist()
                        }
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                if (isOfflineSaved) "Remove Offline Copy" else "Save Offline",
                                color = palette.onSurface
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = if (isOfflineSaved) Icons.Rounded.DeleteOutline else Icons.Rounded.DownloadDone,
                                contentDescription = null,
                                tint = McDiamondCyan
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onToggleOffline()
                        }
                    )
                    if (onRemove != null) {
                        DropdownMenuItem(
                            text = { Text(removeLabel, color = McRedstoneRed) },
                            leadingIcon = { Icon(Icons.Rounded.Close, null, tint = McRedstoneRed) },
                            onClick = {
                                menuExpanded = false
                                onRemove()
                            }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Showstopper rectangular Minecraft pixel Song Bar (MiniPlayerBar) featuring:
 * - Zero rounded corners with stepped pixelated 3D beveled borders & brick notches
 * - Square recessed inventory-slot album artwork frame
 * - Crisp pixel typography with live lyric ticker
 * - Blocky beveled emerald Play/Pause button & square iron Next button
 * - Authentic segmented emerald XP progress bar along the bottom edge
 * Preserves all swipe-up (expand), swipe-down (close), and swipe-left/right (skip) gestures.
 */
@Composable
fun MiniPlayerBar(
    playbackState: PlaybackState,
    onOpenNowPlaying: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit = {},
    onCloseMusic: () -> Unit = {},
    onCloseWithBreak: ((Offset, Float, Float) -> Unit)? = null,
    onBarBoundsChanged: ((Offset, IntSize) -> Unit)? = null,
    onExpandDragFraction: ((Float) -> Unit)? = null,
    onExpandDragCancel: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    artworkModifier: Modifier = Modifier,
    titleModifier: Modifier = Modifier,
    playButtonModifier: Modifier = Modifier,
    backdropLayer: GraphicsLayer? = null,
    backdropOriginInRoot: Offset = Offset.Zero,
    glassBlurLevel: GlassBlurLevel = GlassBlurLevel.BALANCED,
    lyricsState: LyricsState = LyricsState.Idle
) {
    val track = playbackState.currentTrack ?: return
    val palette = LocalRetroPalette.current

    val density = LocalDensity.current
    val slideUpThresholdPx = with(density) { 44.dp.toPx() }
    val expandDragDistancePx = with(density) { 300.dp.toPx() }
    val slideDownCloseThresholdPx = with(density) { 42.dp.toPx() }
    val swipeTrackThresholdPx = with(density) { 64.dp.toPx() }
    var rawDragY by remember { mutableFloatStateOf(0f) }
    var rawDragX by remember { mutableFloatStateOf(0f) }
    var skipDirection by remember { mutableIntStateOf(1) }

    var barRootPos by remember { mutableStateOf(Offset.Zero) }
    var barSize by remember { mutableStateOf(IntSize.Zero) }

    val animatedDragY by animateFloatAsState(
        targetValue = rawDragY,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMedium),
        label = "miniSlideY"
    )
    val animatedDragX by animateFloatAsState(
        targetValue = rawDragX,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMedium),
        label = "miniSlideX"
    )
    val closeRangePx = with(density) { 120.dp.toPx() }
    val pullDownRatio = (animatedDragY / closeRangePx).coerceIn(0f, 1f)
    val breakProgress = (animatedDragY / slideDownCloseThresholdPx).coerceIn(0f, 1.35f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .onGloballyPositioned { coords ->
                val pos = coords.positionInRoot()
                barRootPos = pos
                barSize = coords.size
                if (coords.size.width > 0 && coords.size.height > 0) {
                    onBarBoundsChanged?.invoke(pos, coords.size)
                }
            }
            .graphicsLayer {
                // Subtle tremble/scale-down crack telegraph as user slides down to break & close
                val shakeX = if (breakProgress > 0.35f) {
                    sin(animatedDragY * 0.42f) * (breakProgress - 0.35f).coerceAtMost(1f) * 3.5f
                } else 0f
                val squeeze = 1f - pullDownRatio * 0.045f
                translationY = animatedDragY
                translationX = animatedDragX * 0.42f + shakeX
                scaleX = squeeze
                scaleY = squeeze
                alpha = (1f - pullDownRatio * 0.32f).coerceIn(0.62f, 1f)
            }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    var totalX = 0f
                    var totalY = 0f
                    var axisLocked = 0
                    val change = awaitTouchSlopOrCancellation(down.id) { ch, over ->
                        totalX = over.x
                        totalY = over.y
                        if (kotlin.math.abs(totalX) > kotlin.math.abs(totalY)) {
                            axisLocked = 1
                            ch.consume()
                        } else {
                            axisLocked = 2
                            ch.consume()
                        }
                    }
                    if (change != null && axisLocked != 0) {
                        drag(change.id) { ptr ->
                            val delta = ptr.positionChange()
                            if (axisLocked == 1) {
                                ptr.consume()
                                totalX += delta.x
                                rawDragX = totalX.coerceIn(-260f, 260f)
                            } else if (axisLocked == 2) {
                                ptr.consume()
                                totalY += delta.y
                                if (totalY < 0f && onExpandDragFraction != null) {
                                    // Anchor mini bar while pulling the full song card straight up out of it
                                    rawDragY = 0f
                                    val frac = (-totalY / expandDragDistancePx).coerceIn(0f, 1f)
                                    onExpandDragFraction(frac)
                                } else {
                                    onExpandDragFraction?.invoke(0f)
                                    rawDragY = totalY.coerceIn(-160f, 180f)
                                }
                            }
                        }
                        if (axisLocked == 1) {
                            when {
                                rawDragX <= -swipeTrackThresholdPx -> {
                                    skipDirection = 1
                                    rawDragX = 0f
                                    onSkipNext()
                                }
                                rawDragX >= swipeTrackThresholdPx -> {
                                    skipDirection = -1
                                    rawDragX = 0f
                                    onSkipPrevious()
                                }
                                else -> rawDragX = 0f
                            }
                        } else if (axisLocked == 2) {
                            when {
                                totalY <= -slideUpThresholdPx -> {
                                    rawDragY = 0f
                                    onOpenNowPlaying()
                                }
                                rawDragY >= slideDownCloseThresholdPx -> {
                                    val spawnPos = Offset(barRootPos.x, barRootPos.y + animatedDragY)
                                    val bw = barSize.width.toFloat()
                                    val bh = barSize.height.toFloat()
                                    rawDragY = 0f
                                    if (onCloseWithBreak != null && bw > 20f && bh > 20f) {
                                        onCloseWithBreak(spawnPos, bw, bh)
                                    } else {
                                        onCloseMusic()
                                    }
                                }
                                else -> {
                                    rawDragY = 0f
                                    onExpandDragCancel?.invoke()
                                }
                            }
                        }
                    } else {
                        rawDragX = 0f
                        rawDragY = 0f
                        onExpandDragCancel?.invoke()
                    }
                }
            }
            .pixelBevelBorder(
                fillColor = palette.cardSurface,
                outerColor = McObsidianInk,
                highlightColor = if (playbackState.isPlaying) palette.accentHighlight else palette.bevelHighlight,
                shadowColor = palette.bevelShadow,
                pixelSize = 3.dp,
                steppedCorners = true,
                accentCornerColor = if (playbackState.isPlaying) palette.accent else palette.tertiaryAccent,
                pixelNotches = true
            )
            .drawWithContent {
                drawContent()
                // Live pixel-crack overlay when pulling down toward shatter-close threshold
                if (breakProgress > 0.16f) {
                    val crackAlpha = ((breakProgress - 0.16f) / 0.84f).coerceIn(0f, 0.92f)
                    val p = 4.dp.toPx()
                    val step = size.width / 8f
                    var i = 1
                    while (i < 8) {
                        val cx = i * step
                        val crackDrop = (if (i % 2 == 0) p * 1.4f else p * 2.2f) * crackAlpha
                        drawRect(
                            color = McObsidianInk.copy(alpha = crackAlpha * 0.85f),
                            topLeft = Offset(cx, crackDrop * 0.3f),
                            size = Size(p, p * (1.2f + crackAlpha * 1.5f))
                        )
                        drawRect(
                            color = (if (i % 3 == 0) palette.accentHighlight else palette.secondaryAccent).copy(alpha = crackAlpha * 0.78f),
                            topLeft = Offset(cx + p, size.height - p * 1.6f + crackDrop * 0.45f),
                            size = Size(p, p)
                        )
                        i++
                    }
                }
            }
            .clickable(onClick = onOpenNowPlaying)
            .testTag("mini_player_bar")
    ) {
        Column(modifier = Modifier.padding(3.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 7.dp, end = 7.dp, top = 7.dp, bottom = 7.dp)
            ) {
                AnimatedContent(
                    targetState = track,
                    transitionSpec = {
                        val dir = playbackState.lastSkipDirection.let { if (it < 0) -1 else 1 }
                        (slideInHorizontally(
                            initialOffsetX = { w -> dir * (w * 0.85f).toInt() },
                            animationSpec = spring(dampingRatio = 0.84f, stiffness = Spring.StiffnessMediumLow)
                        ) + fadeIn(tween(180))) togetherWith
                            (slideOutHorizontally(
                                targetOffsetX = { w -> -dir * (w * 0.85f).toInt() },
                                animationSpec = tween(190)
                            ) + fadeOut(tween(150)))
                    },
                    modifier = Modifier.weight(1f),
                    label = "miniTrackSlide"
                ) { shownTrack ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(McStoneSlot, RectangleShape)
                        ) {
                            AlbumArtwork(
                                url = shownTrack.artworkUrl,
                                contentDescription = "${shownTrack.title} artwork",
                                cornerRadius = 0.dp,
                                modifier = artworkModifier.fillMaxSize()
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = shownTrack.title,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = palette.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = titleModifier
                            )
                            if (shownTrack.id == track.id && playbackState.isPlaying) {
                                MiniPlayerLiveSubtitle(
                                    playbackState = playbackState,
                                    lyricsState = lyricsState,
                                    fallbackArtist = shownTrack.displayArtist
                                )
                            } else {
                                Text(
                                    text = shownTrack.displayArtist,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.secondaryAccent,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Blocky cover-themed pixel Play/Pause button (48dp touch target)
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("mini_play_pause_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    MinecraftBevelButton(
                        onClick = onTogglePlayPause,
                        isAccent = true,
                        pixelSize = 2.dp,
                        modifier = playButtonModifier.size(40.dp)
                    ) {
                        if (playbackState.isBuffering) {
                            CircularProgressIndicator(
                                color = palette.onAccent,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Icon(
                                imageVector = if (playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (playbackState.isPlaying) "Pause" else "Play",
                                tint = palette.onAccent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                // Blocky cover-tinted pixel Next button (48dp touch target)
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("mini_next_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    MinecraftBevelButton(
                        onClick = onSkipNext,
                        isAccent = false,
                        pixelSize = 2.dp,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = "Next track",
                            tint = palette.onSurface,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // Isolated segmented cover-colored XP progress bar (never recomposes parent MiniPlayerBar)
            MiniPlayerXpProgress(
                playbackState = playbackState,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
                    .padding(bottom = 3.dp)
                    .height(8.dp)
            )
        }
    }
}

@Composable
private fun MiniPlayerLiveSubtitle(
    playbackState: PlaybackState,
    lyricsState: LyricsState,
    fallbackArtist: String
) {
    val palette = LocalRetroPalette.current
    val tickPosMs = rememberThrottledPlaybackPositionMs(playbackState, intervalMs = 240L)
    val liveLine = remember(lyricsState, tickPosMs) {
        activeLyricSnippet(lyricsState, tickPosMs)?.first
    }
    val hasLyric = !liveLine.isNullOrBlank()
    Text(
        text = if (hasLyric) liveLine!! else fallbackArtist,
        style = MaterialTheme.typography.bodySmall.copy(
            fontWeight = if (hasLyric) FontWeight.Bold else FontWeight.Normal
        ),
        color = if (hasLyric) palette.accentHighlight else palette.secondaryAccent,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun MiniPlayerXpProgress(
    playbackState: PlaybackState,
    modifier: Modifier = Modifier
) {
    val tickPosMs = rememberThrottledPlaybackPositionMs(playbackState, intervalMs = 250L)
    val progress = if (playbackState.durationMs > 0L) {
        (tickPosMs.toFloat() / playbackState.durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f
    MinecraftXpBarIndicator(
        fraction = progress,
        segments = 26,
        modifier = modifier
    )
}

@Composable
fun RetroEmptyState(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null
) {
    val palette = LocalRetroPalette.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AlbumArtwork(
            url = "",
            contentDescription = title,
            cornerRadius = 0.dp,
            modifier = Modifier.size(104.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = palette.onSurface
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.mutedInk
        )
        if (action != null) {
            Spacer(modifier = Modifier.height(16.dp))
            action()
        }
    }
}
