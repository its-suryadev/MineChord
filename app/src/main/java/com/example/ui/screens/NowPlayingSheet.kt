package com.example.ui.screens

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.DragInteraction
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloseFullscreen
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DownloadStatus
import com.example.data.model.GlassBlurLevel
import com.example.data.model.LyricsState
import com.example.data.model.PlaybackState
import com.example.data.model.RepeatMode as PlayerRepeatMode
import com.example.data.model.Track
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import coil.compose.AsyncImage
import com.example.ui.components.BlurGlassSurface
import com.example.ui.components.AlbumArtwork
import com.example.ui.components.AnimatedMeshBackground
import com.example.ui.components.BurstHeartButton
import com.example.ui.components.EqualizerBars
import com.example.ui.components.FloatingSyncPill
import com.example.ui.components.FloatingTrackSwitcherStrip
import com.example.ui.components.FrostedGlassPanel
import com.example.ui.components.PillProgressBar
import com.example.ui.components.ShareLyricCardOverlay
import androidx.compose.material.icons.rounded.ChevronRight
import com.example.ui.components.WaveformProgressBar
import com.example.ui.components.TactileControlIconButton
import com.example.ui.components.TactilePlayPauseButton
import com.example.ui.components.WordByWordLyricLineRow
import com.example.ui.components.activeLyricSnippet
import com.example.ui.components.buildWordByWordKaraokeText
import com.example.ui.components.brokenPixelOutline
import com.example.ui.components.capitalizeFirstLetter
import com.example.ui.components.computeLiveLyricSync
import com.example.ui.components.formatTimeMs
import com.example.ui.components.rememberLivePlaybackPositionMs
import com.example.ui.components.pixelBevelBorder
import com.example.ui.components.pixelInsetSlot
import com.example.ui.components.resolveArtworkModel
import com.example.ui.theme.LocalRetroPalette
import com.example.ui.theme.McBedrockBg
import com.example.ui.theme.McBevelHighlight
import com.example.ui.theme.McBevelShadow
import com.example.ui.theme.McDiamondCyan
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
import kotlin.math.abs
import kotlin.math.roundToInt

private enum class PlayerOverlayMode {
    MAIN, FULL_LYRICS, QUEUE
}

@Composable
fun NowPlayingScreen(
    playbackState: PlaybackState,
    lyricsState: LyricsState,
    isLiked: Boolean,
    isOfflineSaved: Boolean,
    downloadStatus: DownloadStatus,
    downloadQuality: String = "96kbps",
    glassBlurLevel: GlassBlurLevel = GlassBlurLevel.BALANCED,
    sleepTimerRemainingSec: Int? = null,
    sleepTimerEndOfTrack: Boolean = false,
    onSetSleepTimerMinutes: (Int) -> Unit = {},
    onToggleSleepTimerEndOfTrack: () -> Unit = {},
    onAddToQueue: (Track) -> Unit = {},
    onDismiss: () -> Unit,
    onOpenArtist: (String) -> Unit = {},
    onTogglePlayPause: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onSkipPrevious: () -> Unit,
    onSkipNext: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleLike: (Track) -> Unit,
    onAddToPlaylist: (Track) -> Unit,
    onToggleOffline: (Track) -> Unit,
    onPlayQueueIndex: (Int) -> Unit,
    onRemoveQueueIndex: (Int) -> Unit,
    onCollapseDragFraction: ((Float) -> Unit)? = null,
    onCollapseDragEnd: ((Boolean) -> Unit)? = null,
    modifier: Modifier = Modifier,
    artworkModifier: Modifier = Modifier,
    titleModifier: Modifier = Modifier,
    playButtonModifier: Modifier = Modifier
) {
    val track = playbackState.currentTrack ?: return
    val palette = LocalRetroPalette.current
    val density = LocalDensity.current

    var overlayMode by remember { mutableStateOf(PlayerOverlayMode.MAIN) }
    var showOriginalLyrics by remember { mutableStateOf(false) }
    var shareLyricText by remember { mutableStateOf<String?>(null) }
    var showOptionsMenu by remember { mutableStateOf(false) }
    var dragPreviewFraction by remember { mutableStateOf<Float?>(null) }

    // Track slide direction synced globally from PlayerController (+1 Next slides left, -1 Prev slides right)
    val slideDirection = if (playbackState.lastSkipDirection < 0) -1 else 1

    // Horizontal swipe drag feedback on hero album art
    var rawCoverDragX by remember { mutableFloatStateOf(0f) }
    val animatedCoverDragX by animateFloatAsState(
        targetValue = rawCoverDragX,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
        label = "coverSwipeX"
    )
    val swipeTrackThresholdPx = with(density) { 82.dp.toPx() }

    // Vertical drag-to-collapse straight back into the song bar
    var rawPanelDragY by remember { mutableFloatStateOf(0f) }
    val animatedPanelDragY by animateFloatAsState(
        targetValue = if (onCollapseDragFraction != null) 0f else rawPanelDragY,
        animationSpec = spring(dampingRatio = 0.90f, stiffness = Spring.StiffnessMediumLow),
        label = "panelDragY"
    )
    val dismissThresholdPx = with(density) { 82.dp.toPx() }
    val collapseDragDistancePx = with(density) { 360.dp.toPx() }

    val triggerNext: () -> Unit = { onSkipNext() }
    val triggerPrev: () -> Unit = { onSkipPrevious() }
    val triggerQueueIndex: (Int) -> Unit = { idx -> onPlayQueueIndex(idx) }

    BackHandler {
        when {
            showOptionsMenu -> showOptionsMenu = false
            overlayMode != PlayerOverlayMode.MAIN -> overlayMode = PlayerOverlayMode.MAIN
            else -> onDismiss()
        }
    }

    LaunchedEffect(track.id) {
        showOriginalLyrics = false
        rawCoverDragX = 0f
    }

    val hasOriginalHindi = when (lyricsState) {
        is LyricsState.Synced -> lyricsState.hasDevanagariOriginal
        is LyricsState.Plain -> lyricsState.hasDevanagariOriginal
        else -> false
    }

    val livePositionMs = rememberLivePlaybackPositionMs(playbackState)
    val durationMs = playbackState.durationMs.coerceAtLeast(1L)
    val fraction = dragPreviewFraction
        ?: (livePositionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
    val displayedTimeMs = dragPreviewFraction?.let { (it * durationMs).toLong() } ?: livePositionMs
    val snippet = remember(lyricsState, displayedTimeMs, showOriginalLyrics) {
        activeLyricSnippet(lyricsState, displayedTimeMs, showOriginal = showOriginalLyrics)
    }
    val coverSync = remember(lyricsState, displayedTimeMs, durationMs) {
        if (lyricsState is LyricsState.Synced && lyricsState.lines.isNotEmpty()) {
            computeLiveLyricSync(lyricsState.lines, displayedTimeMs, durationMs)
        } else {
            null
        }
    }
    val coverLineProgress = coverSync?.lineProgress ?: 1f
    val coverWaitingForIntro = coverSync?.isBeforeFirstLine == true
    val nextSnippetLine = remember(lyricsState, coverSync?.activeIndex, showOriginalLyrics) {
        if (lyricsState is LyricsState.Synced && lyricsState.lines.isNotEmpty() && coverSync != null) {
            val next = lyricsState.lines.getOrNull(coverSync.activeIndex + 1)
            next?.let { if (showOriginalLyrics) it.originalText else it.text }
        } else {
            null
        }
    }

    val npBackdropLayer: GraphicsLayer? = null
    var npOriginInRoot by remember { mutableStateOf(Offset.Zero) }

    // 100% opaque full-screen Now Playing song card (slides cleanly back down to song bar)
    Box(
        modifier = modifier
            .fillMaxSize()
            .offset { IntOffset(0, animatedPanelDragY.roundToInt().coerceAtLeast(0)) }
            .graphicsLayer {
                val dragRatio = (animatedPanelDragY / with(density) { 420.dp.toPx() }).coerceIn(0f, 0.30f)
                val shrink = 1f - dragRatio * 0.045f
                scaleX = shrink
                scaleY = shrink
                alpha = 1f
                if (animatedPanelDragY > 2f) {
                    clip = true
                    shape = RectangleShape
                }
            }
            .background(McBedrockBg)
    ) {
        // Direct GPU-composited backdrop layer (no redundant offscreen pass for Android 9+ performance)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onGloballyPositioned { coords -> npOriginInRoot = coords.positionInRoot() }
        ) {
            AnimatedMeshBackground(
                isPlaying = playbackState.isPlaying,
                modifier = Modifier.fillMaxSize()
            ) {
                val resolvedBackdropModel = remember(track.artworkUrl) { resolveArtworkModel(track.artworkUrl) }
                if (resolvedBackdropModel != null) {
                    AsyncImage(
                        model = resolvedBackdropModel,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                alpha = 0.36f
                                scaleX = 1.18f
                                scaleY = 1.18f
                            }
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.00f to palette.accent.copy(alpha = if (palette.isExtracted) 0.28f else 0.14f),
                                0.42f to palette.primarySurface.copy(alpha = 0.56f),
                                0.78f to palette.secondaryAccent.copy(alpha = if (palette.isExtracted) 0.20f else 0.08f),
                                1.00f to McObsidianInk.copy(alpha = 0.86f)
                            )
                        )
                )
            }
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            val isWideScreen = maxWidth >= 680.dp

            AnimatedContent(
                targetState = overlayMode,
                transitionSpec = {
                    (fadeIn(tween(260, easing = FastOutSlowInEasing)) +
                        scaleIn(initialScale = 0.96f, animationSpec = tween(260, easing = FastOutSlowInEasing))) togetherWith
                        (fadeOut(tween(190)) + scaleOut(targetScale = 0.96f, animationSpec = tween(190)))
                },
                label = "playerOverlayMode"
            ) { mode ->
                when (mode) {
                    PlayerOverlayMode.FULL_LYRICS -> {
                        AppleMusicFullLyricsGlassView(
                            track = track,
                            lyricsState = lyricsState,
                            playbackState = playbackState,
                            fraction = fraction,
                            displayedTimeMs = displayedTimeMs,
                            durationMs = durationMs,
                            hasOriginalHindi = hasOriginalHindi,
                            showOriginalLyrics = showOriginalLyrics,
                            onToggleLanguage = { showOriginalLyrics = !showOriginalLyrics },
                            onSeekTo = onSeekTo,
                            onDragFractionChanged = { dragPreviewFraction = it },
                            onLongPressLyric = { shareLyricText = it },
                            onTogglePlayPause = onTogglePlayPause,
                            onPrev = triggerPrev,
                            onNext = triggerNext,
                            onToggleShuffle = onToggleShuffle,
                            onCycleRepeat = onCycleRepeat,
                            onOpenQueue = { overlayMode = PlayerOverlayMode.QUEUE },
                            onClose = { overlayMode = PlayerOverlayMode.MAIN },
                            onOpenArtist = onOpenArtist,
                            backdropLayer = npBackdropLayer,
                            backdropOriginInRoot = npOriginInRoot
                        )
                    }

                    PlayerOverlayMode.QUEUE -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 20.dp, vertical = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                IconButton(onClick = { overlayMode = PlayerOverlayMode.MAIN }) {
                                    Icon(
                                        imageVector = Icons.Rounded.KeyboardArrowDown,
                                        contentDescription = "Back to player",
                                        tint = Color.White,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                                Text(
                                    text = "Up Next (${playbackState.queue.size})",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.size(48.dp))
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            QueueGlassPanel(
                                queue = playbackState.queue,
                                currentIndex = playbackState.queueIndex,
                                isPlaying = playbackState.isPlaying,
                                onPlayIndex = { idx ->
                                    triggerQueueIndex(idx)
                                    overlayMode = PlayerOverlayMode.MAIN
                                },
                                onRemoveIndex = onRemoveQueueIndex
                            )
                        }
                    }

                    PlayerOverlayMode.MAIN -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 20.dp, vertical = 6.dp)
                        ) {
                            // Top Drag-to-Dismiss Header
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .pointerInput(onCollapseDragFraction != null) {
                                        detectVerticalDragGestures(
                                            onDragEnd = {
                                                val shouldDismiss = rawPanelDragY > dismissThresholdPx
                                                rawPanelDragY = 0f
                                                if (onCollapseDragEnd != null) {
                                                    onCollapseDragEnd(shouldDismiss)
                                                } else if (shouldDismiss) {
                                                    onDismiss()
                                                }
                                            },
                                            onDragCancel = {
                                                rawPanelDragY = 0f
                                                onCollapseDragEnd?.invoke(false)
                                            },
                                            onVerticalDrag = { _, dragAmount ->
                                                rawPanelDragY = (rawPanelDragY + dragAmount).coerceAtLeast(0f)
                                                onCollapseDragFraction?.invoke(
                                                    (rawPanelDragY / collapseDragDistancePx).coerceIn(0f, 1f)
                                                )
                                            }
                                        )
                                    },
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 4.dp, bottom = 6.dp)
                                        .width(48.dp)
                                        .height(6.dp)
                                        .background(McBevelHighlight, RectangleShape)
                                        .brokenPixelOutline(McObsidianInk, pixelSize = 1.5.dp, seed = 19)
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    IconButton(
                                        onClick = onDismiss,
                                        modifier = Modifier
                                            .offset(x = (-10).dp)
                                            .testTag("np_dismiss_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.KeyboardArrowDown,
                                            contentDescription = "Collapse player",
                                            tint = Color.White,
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }

                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = "NOW PLAYING",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                letterSpacing = 1.6.sp,
                                                color = Color.White.copy(alpha = 0.62f)
                                            )
                                        )
                                        Text(
                                            text = track.displayAlbum,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    IconButton(
                                        onClick = { showOptionsMenu = true },
                                        modifier = Modifier
                                            .offset(x = 10.dp)
                                            .testTag("np_more_options_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.MoreVert,
                                            contentDescription = "Song options",
                                            tint = Color.White,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }

                            if (isWideScreen) {
                                // Wide/Tablet Side-by-Side Layout: Hero Card Left + Synced Lyrics Right
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                        .padding(top = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .weight(0.48f)
                                            .verticalScroll(rememberScrollState()),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        CinematicHeroArtCard(
                                            track = track,
                                            isPlaying = playbackState.isPlaying,
                                            slideDirection = slideDirection,
                                            animatedDragX = animatedCoverDragX,
                                            snippetLine = snippet?.first,
                                            nextSnippetLine = nextSnippetLine,
                                            snippetProgress = coverLineProgress,
                                            snippetWaiting = coverWaitingForIntro,
                                            artworkModifier = artworkModifier,
                                            onSwipeNext = triggerNext,
                                            onSwipePrev = triggerPrev,
                                            onRawDragChange = { rawCoverDragX = it },
                                            onOpenLyrics = { overlayMode = PlayerOverlayMode.FULL_LYRICS }
                                        )
                                        Spacer(modifier = Modifier.height(18.dp))
                                        ControlsGlassCard(
                                            track = track,
                                            playbackState = playbackState,
                                            isLiked = isLiked,
                                            isOfflineSaved = isOfflineSaved,
                                            downloadStatus = downloadStatus,
                                            slideDirection = slideDirection,
                                            fraction = fraction,
                                            displayedTimeMs = displayedTimeMs,
                                            durationMs = durationMs,
                                            titleModifier = titleModifier,
                                            playButtonModifier = playButtonModifier,
                                            onSeekTo = onSeekTo,
                                            onDragFractionChanged = { dragPreviewFraction = it },
                                            onTogglePlayPause = onTogglePlayPause,
                                            onPrev = triggerPrev,
                                            onNext = triggerNext,
                                            onToggleShuffle = onToggleShuffle,
                                            onCycleRepeat = onCycleRepeat,
                                            onToggleLike = { onToggleLike(track) },
                                            onToggleOffline = { onToggleOffline(track) },
                                            onAddToPlaylist = { onAddToPlaylist(track) },
                                            onOpenQueue = { overlayMode = PlayerOverlayMode.QUEUE },
                                            onOpenOptions = { showOptionsMenu = true },
                                            sleepTimerRemainingSec = sleepTimerRemainingSec,
                                            sleepTimerEndOfTrack = sleepTimerEndOfTrack,
                                            onOpenArtist = onOpenArtist,
                                            backdropLayer = npBackdropLayer,
                                            backdropOriginInRoot = npOriginInRoot
                                        )
                                    }

                                    FrostedGlassPanel(
                                        cornerRadius = 0.dp,
                                        fillAlpha = 0.94f,
                                        borderAlpha = 1f,
                                        borderWidth = 2.dp,
                                        backdropLayer = npBackdropLayer,
                                        backdropOriginInRoot = npOriginInRoot,
                                        modifier = Modifier
                                            .weight(0.52f)
                                            .fillMaxHeight()
                                    ) {
                                        InlineSyncedLyricsColumn(
                                            lyricsState = lyricsState,
                                            positionMs = displayedTimeMs,
                                            durationMs = durationMs,
                                            hasOriginalHindi = hasOriginalHindi,
                                            showOriginalLyrics = showOriginalLyrics,
                                            onToggleLanguage = { showOriginalLyrics = !showOriginalLyrics },
                                            onSeekTo = onSeekTo,
                                            onLongPressLyric = { shareLyricText = it },
                                            onExpand = { overlayMode = PlayerOverlayMode.FULL_LYRICS },
                                            showFullList = true
                                        )
                                    }
                                }
                            } else {
                                // Mobile Portrait In-Frame Layout: dynamically scales artwork so cover + lyrics + controls align perfectly in frame
                                BoxWithConstraints(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                ) {
                                    val availableHeight = maxHeight
                                    val availableWidth = maxWidth
                                    val controlsReserve = 248.dp
                                    val fitsInFrame = availableHeight >= 470.dp
                                    val heroArtSize = minOf(
                                        availableWidth,
                                        (availableHeight - controlsReserve).coerceAtLeast(180.dp)
                                    )

                                    if (fitsInFrame) {
                                        Column(
                                            modifier = Modifier.fillMaxSize(),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Spacer(modifier = Modifier.weight(1f))

                                            CinematicHeroArtCard(
                                                track = track,
                                                isPlaying = playbackState.isPlaying,
                                                slideDirection = slideDirection,
                                                animatedDragX = animatedCoverDragX,
                                                snippetLine = snippet?.first,
                                                nextSnippetLine = nextSnippetLine,
                                                snippetProgress = coverLineProgress,
                                                snippetWaiting = coverWaitingForIntro,
                                                cardModifier = Modifier.size(heroArtSize),
                                                artworkModifier = artworkModifier,
                                                onSwipeNext = triggerNext,
                                                onSwipePrev = triggerPrev,
                                                onRawDragChange = { rawCoverDragX = it },
                                                onOpenLyrics = { overlayMode = PlayerOverlayMode.FULL_LYRICS }
                                            )

                                            Spacer(modifier = Modifier.weight(1f))

                                            ControlsGlassCard(
                                                track = track,
                                                playbackState = playbackState,
                                                isLiked = isLiked,
                                                isOfflineSaved = isOfflineSaved,
                                                downloadStatus = downloadStatus,
                                                slideDirection = slideDirection,
                                                fraction = fraction,
                                                displayedTimeMs = displayedTimeMs,
                                                durationMs = durationMs,
                                                titleModifier = titleModifier,
                                                playButtonModifier = playButtonModifier,
                                                onSeekTo = onSeekTo,
                                                onDragFractionChanged = { dragPreviewFraction = it },
                                                onTogglePlayPause = onTogglePlayPause,
                                                onPrev = triggerPrev,
                                                onNext = triggerNext,
                                                onToggleShuffle = onToggleShuffle,
                                                onCycleRepeat = onCycleRepeat,
                                                onToggleLike = { onToggleLike(track) },
                                                onToggleOffline = { onToggleOffline(track) },
                                                onAddToPlaylist = { onAddToPlaylist(track) },
                                                onOpenQueue = { overlayMode = PlayerOverlayMode.QUEUE },
                                                onOpenOptions = { showOptionsMenu = true },
                                                sleepTimerRemainingSec = sleepTimerRemainingSec,
                                                sleepTimerEndOfTrack = sleepTimerEndOfTrack,
                                                onOpenArtist = onOpenArtist,
                                                backdropLayer = npBackdropLayer,
                                                backdropOriginInRoot = npOriginInRoot
                                            )

                                            Spacer(modifier = Modifier.height(10.dp))
                                        }
                                    } else {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .verticalScroll(rememberScrollState()),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            CinematicHeroArtCard(
                                                track = track,
                                                isPlaying = playbackState.isPlaying,
                                                slideDirection = slideDirection,
                                                animatedDragX = animatedCoverDragX,
                                                snippetLine = snippet?.first,
                                                nextSnippetLine = nextSnippetLine,
                                                snippetProgress = coverLineProgress,
                                                snippetWaiting = coverWaitingForIntro,
                                                cardModifier = Modifier.size(minOf(availableWidth, 280.dp)),
                                                artworkModifier = artworkModifier,
                                                onSwipeNext = triggerNext,
                                                onSwipePrev = triggerPrev,
                                                onRawDragChange = { rawCoverDragX = it },
                                                onOpenLyrics = { overlayMode = PlayerOverlayMode.FULL_LYRICS }
                                            )

                                            ControlsGlassCard(
                                                track = track,
                                                playbackState = playbackState,
                                                isLiked = isLiked,
                                                isOfflineSaved = isOfflineSaved,
                                                downloadStatus = downloadStatus,
                                                slideDirection = slideDirection,
                                                fraction = fraction,
                                                displayedTimeMs = displayedTimeMs,
                                                durationMs = durationMs,
                                                titleModifier = titleModifier,
                                                playButtonModifier = playButtonModifier,
                                                onSeekTo = onSeekTo,
                                                onDragFractionChanged = { dragPreviewFraction = it },
                                                onTogglePlayPause = onTogglePlayPause,
                                                onPrev = triggerPrev,
                                                onNext = triggerNext,
                                                onToggleShuffle = onToggleShuffle,
                                                onCycleRepeat = onCycleRepeat,
                                                onToggleLike = { onToggleLike(track) },
                                                onToggleOffline = { onToggleOffline(track) },
                                                onAddToPlaylist = { onAddToPlaylist(track) },
                                                onOpenQueue = { overlayMode = PlayerOverlayMode.QUEUE },
                                                onOpenOptions = { showOptionsMenu = true },
                                                sleepTimerRemainingSec = sleepTimerRemainingSec,
                                                sleepTimerEndOfTrack = sleepTimerEndOfTrack,
                                                onOpenArtist = onOpenArtist,
                                                backdropLayer = npBackdropLayer,
                                                backdropOriginInRoot = npOriginInRoot
                                            )

                                            Spacer(modifier = Modifier.height(10.dp))
                                        }
                                    }
                                }
                            }

                            if (isWideScreen && playbackState.queue.size > 1) {
                                Spacer(modifier = Modifier.height(10.dp))
                                FloatingTrackSwitcherStrip(
                                    queue = playbackState.queue,
                                    currentIndex = playbackState.queueIndex,
                                    onSelectTrackIndex = triggerQueueIndex
                                )
                            }
                        }
                    }
                }
            }
        }

        // Floating Blur-Glass Three-Dot Song Options Bar (full-bleed scrim, floating glass bar above safe area)
        SongOptionsBlurSheet(
            visible = showOptionsMenu,
            track = track,
            isLiked = isLiked,
            isOfflineSaved = isOfflineSaved,
            downloadStatus = downloadStatus,
            downloadQuality = downloadQuality,
            glassBlurLevel = glassBlurLevel,
            sleepTimerRemainingSec = sleepTimerRemainingSec,
            sleepTimerEndOfTrack = sleepTimerEndOfTrack,
            backdropLayer = npBackdropLayer,
            backdropOriginInRoot = npOriginInRoot,
            onDismiss = { showOptionsMenu = false },
            onToggleOffline = {
                onToggleOffline(track)
                if (downloadStatus !is DownloadStatus.Downloading) {
                    showOptionsMenu = false
                }
            },
            onSetSleepTimerMinutes = onSetSleepTimerMinutes,
            onToggleSleepTimerEndOfTrack = onToggleSleepTimerEndOfTrack,
            onAddToPlaylist = {
                showOptionsMenu = false
                onAddToPlaylist(track)
            },
            onToggleLike = { onToggleLike(track) },
            onAddToQueue = {
                showOptionsMenu = false
                onAddToQueue(track)
            },
            onOpenArtist = {
                showOptionsMenu = false
                onOpenArtist(track.displayArtist)
            },
            onOpenLyrics = {
                showOptionsMenu = false
                overlayMode = PlayerOverlayMode.FULL_LYRICS
            },
            onOpenQueue = {
                showOptionsMenu = false
                overlayMode = PlayerOverlayMode.QUEUE
            },
            onShareLyric = snippet?.first?.let { line ->
                {
                    showOptionsMenu = false
                    shareLyricText = line
                }
            }
        )

        // Long-press Share Lyric Card preview modal (in-window overlay)
        ShareLyricCardOverlay(
            track = track,
            lyricText = shareLyricText,
            onDismiss = { shareLyricText = null }
        )
    }
}

@Composable
private fun CinematicHeroArtCard(
    track: Track,
    isPlaying: Boolean,
    slideDirection: Int,
    animatedDragX: Float,
    snippetLine: String?,
    nextSnippetLine: String?,
    snippetProgress: Float,
    snippetWaiting: Boolean = false,
    cardModifier: Modifier = Modifier.fillMaxWidth(),
    artworkModifier: Modifier = Modifier,
    onSwipeNext: () -> Unit,
    onSwipePrev: () -> Unit,
    onRawDragChange: (Float) -> Unit,
    onOpenLyrics: () -> Unit
) {
    val palette = LocalRetroPalette.current
    val density = LocalDensity.current
    val swipeThresholdPx = with(density) { 82.dp.toPx() }
    var dragAccum by remember { mutableFloatStateOf(0f) }

    // Smooth spring scale down to 0.92 when paused, expand smoothly to 1.0 when playing
    val playScale by animateFloatAsState(
        targetValue = if (isPlaying) 1.0f else 0.92f,
        animationSpec = spring(
            dampingRatio = 0.82f,
            stiffness = 200f
        ),
        label = "heroPlayScale"
    )

    // Smoothly dimmed ambient glow when paused, gentle breathing pulse when playing
    val glowActivity by animateFloatAsState(
        targetValue = if (isPlaying) 1.0f else 0.25f,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 120f),
        label = "heroGlowActivity"
    )
    var glowPhase by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(isPlaying) {
        if (!isPlaying) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            androidx.compose.runtime.withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dt = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    glowPhase += dt
                }
                lastNanos = frameNanos
            }
        }
    }
    Box(
        modifier = cardModifier
            .aspectRatio(1f)
            .pointerInput(track.id) {
                detectHorizontalDragGestures(
                    onDragStart = { dragAccum = 0f },
                    onDragEnd = {
                        when {
                            dragAccum < -swipeThresholdPx -> onSwipeNext()
                            dragAccum > swipeThresholdPx -> onSwipePrev()
                        }
                        dragAccum = 0f
                        onRawDragChange(0f)
                    },
                    onDragCancel = {
                        dragAccum = 0f
                        onRawDragChange(0f)
                    },
                    onHorizontalDrag = { _, dragAmount ->
                        dragAccum += dragAmount
                        onRawDragChange(dragAccum)
                    }
                )
            }
            .graphicsLayer {
                val floatY = kotlin.math.sin(glowPhase * 1.05f) * 3f
                scaleX = playScale
                scaleY = playScale
                translationX = animatedDragX * 0.42f
                translationY = if (isPlaying) floatY * density.density else 0f
                // Subtle 3D tilt following drag
                cameraDistance = 14f * density.density
                rotationY = (animatedDragX / 36f).coerceIn(-9f, 9f)
                rotationX = if (isPlaying) -1.2f else 0f
            },
        contentAlignment = Alignment.Center
    ) {
        // Soft pulsing ambient back-glow synced to active track color and play/pause state
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val pulse = 0.5f + 0.5f * kotlin.math.sin(glowPhase * 1.45f)
                    val gScale = 1.06f + 0.05f * pulse * glowActivity
                    scaleX = gScale
                    scaleY = gScale
                    alpha = (0.28f + 0.24f * pulse) * glowActivity
                }
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            palette.accent.copy(alpha = 0.58f),
                            palette.secondaryAccent.copy(alpha = 0.24f),
                            Color.Transparent
                        )
                    ),
                    shape = RectangleShape
                )
        )

        AnimatedContent(
            targetState = track,
            transitionSpec = {
                val dir = slideDirection
                (slideInHorizontally(
                    initialOffsetX = { w -> dir * (w * 0.92f).toInt() },
                    animationSpec = spring(dampingRatio = 0.84f, stiffness = Spring.StiffnessMediumLow)
                ) + scaleIn(
                    initialScale = 0.90f,
                    animationSpec = spring(dampingRatio = 0.80f, stiffness = Spring.StiffnessMediumLow)
                ) + fadeIn(tween(220))) togetherWith
                    (slideOutHorizontally(
                        targetOffsetX = { w -> -dir * (w * 0.92f).toInt() },
                        animationSpec = tween(250, easing = FastOutSlowInEasing)
                    ) + scaleOut(
                        targetScale = 0.88f,
                        animationSpec = tween(240)
                    ) + fadeOut(tween(180)))
            },
            label = "heroArtSlide"
        ) { currentTrack ->
            Box(
                modifier = artworkModifier
                    .fillMaxSize()
                    .pixelBevelBorder(
                        fillColor = McStonePanel,
                        outerColor = McObsidianInk,
                        highlightColor = McBevelHighlight,
                        shadowColor = McBevelShadow,
                        pixelSize = 3.dp,
                        steppedCorners = true,
                        accentCornerColor = McXpLime,
                        pixelNotches = true
                    )
                    .padding(6.dp)
            ) {
                AlbumArtwork(
                    url = currentTrack.artworkUrl,
                    contentDescription = "${currentTrack.title} album cover",
                    cornerRadius = 0.dp,
                    modifier = Modifier.fillMaxSize()
                )

                // Subtle top specular hairline gradient
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to McWoolWhite.copy(alpha = 0.05f),
                                0.22f to Color.Transparent,
                                1f to Color.Transparent
                            )
                        )
                )

                // Frame-locked word-by-word lyrics on blended black lower cover region
                if (!snippetLine.isNullOrBlank() && currentTrack.id == track.id) {
                    val liveCoverProgress = if (snippetWaiting) 0f else snippetProgress.coerceIn(0f, 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.62f)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    0.00f to Color.Transparent,
                                    0.26f to Color.Black.copy(alpha = 0.28f),
                                    0.54f to Color.Black.copy(alpha = 0.74f),
                                    0.78f to Color.Black.copy(alpha = 0.92f),
                                    1.00f to Color.Black.copy(alpha = 0.99f)
                                )
                            )
                            .clickable(onClick = onOpenLyrics)
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        contentAlignment = Alignment.BottomStart
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            AnimatedContent(
                                targetState = snippetLine,
                                transitionSpec = {
                                    (fadeIn(tween(180, easing = FastOutSlowInEasing)) +
                                        androidx.compose.animation.slideInVertically(tween(200, easing = FastOutSlowInEasing)) { 18 }) togetherWith
                                        (fadeOut(tween(120)) +
                                            androidx.compose.animation.slideOutVertically(tween(140)) { -14 })
                                },
                                label = "heroCaptionLyric"
                            ) { line ->
                                val cleanLine = remember(line) { capitalizeFirstLetter(line) }
                                val isCurrentLine = cleanLine == remember(snippetLine) { capitalizeFirstLetter(snippetLine) }
                                val coverAnnotated = remember(cleanLine, liveCoverProgress, isCurrentLine, snippetWaiting, palette.accentHighlight, palette.accent) {
                                    if (isCurrentLine && !snippetWaiting) {
                                        buildWordByWordKaraokeText(
                                            text = cleanLine,
                                            smoothProgress = liveCoverProgress,
                                            glowColor = palette.accent,
                                            unfilledAlpha = 0.36f,
                                            filledColor = Color.White,
                                            leadColor = palette.accentHighlight
                                        )
                                    } else {
                                        buildWordByWordKaraokeText(
                                            text = cleanLine,
                                            smoothProgress = if (snippetWaiting) 0f else 1f,
                                            glowColor = Color.Transparent,
                                            unfilledAlpha = 0.45f,
                                            filledColor = Color.White.copy(alpha = 0.56f),
                                            leadColor = Color.White
                                        )
                                    }
                                }
                                Text(
                                    text = coverAnnotated,
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontSize = 27.sp,
                                        lineHeight = 33.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = (-0.75).sp,
                                        shadow = Shadow(
                                            color = Color.Black.copy(alpha = 0.90f),
                                            offset = Offset(0f, 2f),
                                            blurRadius = 12f
                                        )
                                    ),
                                    color = Color.White,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Start,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            if (!nextSnippetLine.isNullOrBlank()) {
                                val cleanNext = remember(nextSnippetLine) { capitalizeFirstLetter(nextSnippetLine) }
                                Text(
                                    text = cleanNext,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontSize = 18.sp,
                                        lineHeight = 23.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = (-0.4).sp
                                    ),
                                    color = McWoolWhite.copy(alpha = 0.48f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Start,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            // Thin live pixel sync bar showing exact current lyric line fill
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 2.dp)
                                    .height(2.dp)
                                    .background(Color.White.copy(alpha = 0.16f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(fraction = liveCoverProgress)
                                        .height(2.dp)
                                        .background(palette.accentHighlight)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ControlsGlassCard(
    track: Track,
    playbackState: PlaybackState,
    isLiked: Boolean,
    isOfflineSaved: Boolean,
    downloadStatus: DownloadStatus,
    slideDirection: Int,
    fraction: Float,
    displayedTimeMs: Long,
    durationMs: Long,
    titleModifier: Modifier = Modifier,
    playButtonModifier: Modifier = Modifier,
    onSeekTo: (Long) -> Unit,
    onDragFractionChanged: (Float?) -> Unit,
    onTogglePlayPause: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleLike: () -> Unit,
    onToggleOffline: () -> Unit = {},
    onAddToPlaylist: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenOptions: () -> Unit,
    sleepTimerRemainingSec: Int? = null,
    sleepTimerEndOfTrack: Boolean = false,
    onOpenArtist: (String) -> Unit = {},
    backdropLayer: GraphicsLayer? = null,
    backdropOriginInRoot: Offset = Offset.Zero
) {
    val palette = LocalRetroPalette.current

    // Open layout directly on the blurred album-art backdrop — NO big box/bar around the song name
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
            // Animated Track Title + Artist + Burst Heart Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedContent(
                    targetState = track,
                    transitionSpec = {
                        val dir = slideDirection
                        (slideInHorizontally(
                            initialOffsetX = { w -> dir * (w / 3) },
                            animationSpec = tween(320, easing = FastOutSlowInEasing)
                        ) + fadeIn(tween(240))) togetherWith
                            (slideOutHorizontally(
                                targetOffsetX = { w -> -dir * (w / 3) },
                                animationSpec = tween(260, easing = FastOutSlowInEasing)
                            ) + fadeOut(tween(180)))
                    },
                    modifier = Modifier.weight(1f),
                    label = "titleSlide"
                ) { t ->
                    Column {
                        Text(
                            text = t.title,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.5).sp
                            ),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = titleModifier
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onOpenArtist(t.displayArtist) }
                                .padding(vertical = 4.dp)
                                .testTag("np_artist_btn")
                        ) {
                            Text(
                                text = t.displayArtist,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Medium
                                ),
                                color = Color.White.copy(alpha = 0.78f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = "View artist albums",
                                tint = Color.White.copy(alpha = 0.56f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                IconButton(
                    onClick = onToggleOffline,
                    modifier = Modifier.testTag("np_download_btn")
                ) {
                    if (downloadStatus is DownloadStatus.Downloading) {
                        CircularProgressIndicator(
                            progress = { downloadStatus.progress.coerceIn(0f, 1f) },
                            color = palette.accentHighlight,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Icon(
                            imageVector = if (isOfflineSaved) Icons.Rounded.DownloadDone else Icons.Rounded.Download,
                            contentDescription = if (isOfflineSaved) "Saved offline with lyrics" else "Download song with lyrics",
                            tint = if (isOfflineSaved) palette.accentHighlight else Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                BurstHeartButton(
                    isLiked = isLiked,
                    onToggle = onToggleLike
                )
            }

            if (!playbackState.errorMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = playbackState.errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.secondaryAccent,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Waves-only audio-reactive seekbar
            WaveformProgressBar(
                fraction = fraction,
                displayedTimeMs = displayedTimeMs,
                durationMs = durationMs,
                isPlaying = playbackState.isPlaying,
                seedKey = track.id,
                onDragFractionChanged = onDragFractionChanged,
                onSeekFractionFinished = { frac ->
                    onSeekTo((frac * durationMs).toLong())
                }
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Rectangular pixelated Minecraft playback control dock
            BlurGlassSurface(
                cornerRadius = 0.dp,
                blurRadius = 0.dp,
                tintColor = McStonePanel,
                tintAlpha = 0.96f,
                borderTopAlpha = 1f,
                borderBottomAlpha = 1f,
                borderWidth = 2.dp,
                shadowElevation = 0.dp,
                backdropLayer = backdropLayer,
                backdropOriginInRoot = backdropOriginInRoot,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TactileControlIconButton(
                        onClick = onToggleShuffle,
                        isActive = playbackState.shuffleEnabled,
                        activeColor = Color(0xFF22D3EE),
                        modifier = Modifier.testTag("np_shuffle_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shuffle,
                            contentDescription = "Shuffle",
                            tint = if (playbackState.shuffleEnabled) Color(0xFF22D3EE) else Color.White.copy(alpha = 0.72f),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    TactileControlIconButton(
                        onClick = onPrev,
                        modifier = Modifier.testTag("np_prev_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipPrevious,
                            contentDescription = "Previous track",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    TactilePlayPauseButton(
                        isPlaying = playbackState.isPlaying,
                        isBuffering = playbackState.isBuffering,
                        onClick = onTogglePlayPause,
                        size = 62.dp,
                        modifier = playButtonModifier
                    )

                    TactileControlIconButton(
                        onClick = onNext,
                        modifier = Modifier.testTag("np_next_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = "Next track",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    TactileControlIconButton(
                        onClick = onCycleRepeat,
                        isActive = playbackState.repeatMode != PlayerRepeatMode.OFF,
                        activeColor = Color(0xFF22D3EE),
                        modifier = Modifier.testTag("np_repeat_btn")
                    ) {
                        val icon = if (playbackState.repeatMode == PlayerRepeatMode.ONE) {
                            Icons.Rounded.RepeatOne
                        } else {
                            Icons.Rounded.Repeat
                        }
                        Icon(
                            imageVector = icon,
                            contentDescription = "Repeat mode",
                            tint = if (playbackState.repeatMode != PlayerRepeatMode.OFF) Color(0xFF22D3EE) else Color.White.copy(alpha = 0.72f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }

@Composable
private fun InlineSyncedLyricsColumn(
    lyricsState: LyricsState,
    positionMs: Long,
    durationMs: Long,
    hasOriginalHindi: Boolean,
    showOriginalLyrics: Boolean,
    onToggleLanguage: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onLongPressLyric: (String) -> Unit,
    onExpand: () -> Unit,
    showFullList: Boolean
) {
    val palette = LocalRetroPalette.current
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (showFullList) Modifier.fillMaxHeight() else Modifier)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (showFullList) Modifier.fillMaxHeight() else Modifier)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (hasOriginalHindi && !showOriginalLyrics) "Lyrics · Hinglish" else "Synced Lyrics",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (hasOriginalHindi) {
                        Surface(
                            onClick = onToggleLanguage,
                            shape = RectangleShape,
                            color = Color.Transparent,
                            modifier = Modifier
                                .height(40.dp)
                                .pixelBevelBorder(
                                    fillColor = McStoneElevated,
                                    outerColor = McObsidianInk,
                                    highlightColor = McXpLime,
                                    shadowColor = McBevelShadow,
                                    pixelSize = 1.5.dp,
                                    steppedCorners = true
                                )
                                .testTag("lyrics_language_toggle")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.Translate, null, tint = McXpLime, modifier = Modifier.size(14.dp))
                                Text(
                                    text = if (showOriginalLyrics) "HINGLISH" else "ORIGINAL",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = MonoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = McWoolWhite
                                )
                            }
                        }
                    }
                    IconButton(onClick = onExpand) {
                        Icon(
                            imageVector = Icons.Rounded.OpenInFull,
                            contentDescription = "Expand full lyrics",
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            when (lyricsState) {
                LyricsState.Idle -> {
                    Text("Play a track to illuminate lyrics.", color = Color.White.copy(alpha = 0.55f))
                }
                LyricsState.Loading -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(vertical = 12.dp)
                    ) {
                        CircularProgressIndicator(color = palette.accent, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                        Text("Syncing lyrics…", color = Color.White.copy(alpha = 0.72f))
                    }
                }
                is LyricsState.NotFound -> {
                    Text(
                        text = lyricsState.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.65f)
                    )
                }
                is LyricsState.Plain -> {
                    val content = if (showOriginalLyrics) lyricsState.originalText else lyricsState.text
                    Column(
                        modifier = if (showFullList) Modifier.weight(1f).verticalScroll(rememberScrollState()) else Modifier
                    ) {
                        val lines = if (showFullList) {
                            content.lineSequence().filter { it.isNotBlank() }.toList()
                        } else {
                            content.lineSequence().filter { it.isNotBlank() }.take(5).toList()
                        }
                        lines.forEach { line ->
                            WordByWordLyricLineRow(
                                text = line,
                                isActive = false,
                                lineProgress = 0f,
                                distance = 1,
                                glowColor = palette.accent,
                                onClick = onExpand,
                                onLongClick = { onLongPressLyric(line) }
                            )
                        }
                    }
                }
                is LyricsState.Synced -> {
                    val sync = remember(lyricsState.lines, positionMs, durationMs) {
                        computeLiveLyricSync(lyricsState.lines, positionMs, durationMs)
                    }
                    val activeIndex = sync.activeIndex
                    val activeProgress = sync.lineProgress

                    if (showFullList) {
                        val listState = rememberLazyListState()
                        var userScrolledManually by remember { mutableStateOf(false) }

                        LaunchedEffect(listState.interactionSource) {
                            listState.interactionSource.interactions.collect { interaction ->
                                if (interaction is DragInteraction.Start) {
                                    userScrolledManually = true
                                }
                            }
                        }

                        LaunchedEffect(activeIndex, userScrolledManually) {
                            if (!userScrolledManually && activeIndex >= 0 && activeIndex < lyricsState.lines.size) {
                                val vpHeight = listState.layoutInfo.viewportSize.height
                                val centerOffset = if (vpHeight > 0) -(vpHeight / 2 - 64) else 0
                                listState.animateScrollToItem(index = activeIndex, scrollOffset = centerOffset)
                            }
                        }

                        Box(modifier = Modifier.weight(1f)) {
                            LazyColumn(
                                state = listState,
                                contentPadding = PaddingValues(top = 12.dp, bottom = 72.dp),
                                verticalArrangement = Arrangement.spacedBy(18.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                itemsIndexed(
                                    items = lyricsState.lines,
                                    key = { idx, line -> "inline_${idx}_${line.timeMs}" }
                                ) { idx, line ->
                                    val displayText = if (showOriginalLyrics) line.originalText else line.text
                                    WordByWordLyricLineRow(
                                        text = displayText,
                                        isActive = idx == activeIndex,
                                        lineProgress = if (idx == activeIndex) activeProgress else 0f,
                                        distance = abs(idx - activeIndex),
                                        glowColor = palette.accent,
                                        timeMs = line.timeMs,
                                        isWaiting = sync.isBeforeFirstLine && idx == 0,
                                        onClick = {
                                            userScrolledManually = false
                                            onSeekTo(line.timeMs)
                                            scope.launch {
                                                val vpHeight = listState.layoutInfo.viewportSize.height
                                                val centerOffset = if (vpHeight > 0) -(vpHeight / 2 - 64) else 0
                                                listState.animateScrollToItem(index = idx, scrollOffset = centerOffset)
                                            }
                                        },
                                        onLongClick = { onLongPressLyric(displayText) }
                                    )
                                }
                            }

                            FloatingSyncPill(
                                visible = userScrolledManually,
                                onClick = {
                                    userScrolledManually = false
                                    scope.launch {
                                        val vpHeight = listState.layoutInfo.viewportSize.height
                                        val centerOffset = if (vpHeight > 0) -(vpHeight / 2 - 64) else 0
                                        listState.animateScrollToItem(index = activeIndex, scrollOffset = centerOffset)
                                    }
                                },
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(bottom = 12.dp)
                            )
                        }
                    } else {
                        val start = (activeIndex - 1).coerceAtLeast(0)
                        val end = (start + 4).coerceAtMost(lyricsState.lines.size)
                        AnimatedContent(
                            targetState = activeIndex,
                            transitionSpec = {
                                (fadeIn(tween(260, easing = FastOutSlowInEasing)) +
                                    androidx.compose.animation.slideInVertically(tween(280, easing = FastOutSlowInEasing)) { 28 }) togetherWith
                                    (fadeOut(tween(180)) +
                                        androidx.compose.animation.slideOutVertically(tween(200)) { -22 })
                            },
                            label = "inlineLyricsGlide"
                        ) { centerIdx ->
                            val winStart = (centerIdx - 1).coerceAtLeast(0)
                            val winEnd = (winStart + 4).coerceAtMost(lyricsState.lines.size)
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                for (i in winStart until winEnd) {
                                    val line = lyricsState.lines[i]
                                    val displayText = if (showOriginalLyrics) line.originalText else line.text
                                    WordByWordLyricLineRow(
                                        text = displayText,
                                        isActive = i == centerIdx,
                                        lineProgress = if (i == centerIdx) activeProgress else 0f,
                                        distance = abs(i - centerIdx),
                                        glowColor = palette.accent,
                                        timeMs = line.timeMs,
                                        isWaiting = sync.isBeforeFirstLine && i == 0,
                                        onClick = { onSeekTo(line.timeMs) },
                                        onLongClick = { onLongPressLyric(displayText) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppleMusicFullLyricsGlassView(
    track: Track,
    lyricsState: LyricsState,
    playbackState: PlaybackState,
    fraction: Float,
    displayedTimeMs: Long,
    durationMs: Long,
    hasOriginalHindi: Boolean,
    showOriginalLyrics: Boolean,
    onToggleLanguage: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onDragFractionChanged: (Float?) -> Unit,
    onLongPressLyric: (String) -> Unit,
    onTogglePlayPause: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onOpenQueue: () -> Unit,
    onClose: () -> Unit,
    onOpenArtist: (String) -> Unit = {},
    backdropLayer: GraphicsLayer? = null,
    backdropOriginInRoot: Offset = Offset.Zero
) {
    val palette = LocalRetroPalette.current
    val scope = rememberCoroutineScope()
    val positionMs = displayedTimeMs
    val isPlaying = playbackState.isPlaying
    val isBuffering = playbackState.isBuffering

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 10.dp)
    ) {
        // Minimal Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                AlbumArtwork(
                    url = track.artworkUrl,
                    contentDescription = track.title,
                    cornerRadius = 0.dp,
                    modifier = Modifier.size(48.dp)
                )
                Column {
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = McWoolWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clickable { onOpenArtist(track.displayArtist) }
                            .padding(vertical = 2.dp)
                            .testTag("full_lyrics_artist_btn")
                    ) {
                        Text(
                            text = track.displayArtist,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = McXpLime,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = "View artist albums",
                            tint = McXpLime.copy(alpha = 0.8f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            if (hasOriginalHindi) {
                Surface(
                    onClick = onToggleLanguage,
                    shape = RectangleShape,
                    color = Color.Transparent,
                    modifier = Modifier
                        .height(40.dp)
                        .pixelBevelBorder(
                            fillColor = McStoneElevated,
                            outerColor = McObsidianInk,
                            highlightColor = McXpLime,
                            shadowColor = McBevelShadow,
                            pixelSize = 1.5.dp,
                            steppedCorners = true
                        )
                        .testTag("full_lyrics_language_toggle")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Translate, null, tint = McXpLime, modifier = Modifier.size(16.dp))
                        Text(
                            text = if (showOriginalLyrics) "HINGLISH" else "ORIGINAL",
                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
                            color = McWoolWhite
                        )
                    }
                }
            }

            IconButton(onClick = onClose) {
                Icon(
                    imageVector = Icons.Rounded.CloseFullscreen,
                    contentDescription = "Close full lyrics",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Tap any line to jump · Long-press to share",
                style = MaterialTheme.typography.labelSmall,
                color = palette.mutedInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (lyricsState is LyricsState.Synced) {
                Text(
                    text = "${if (isPlaying) "SYNC" else "PAUSED"} · ${formatTimeMs(positionMs)}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    ),
                    color = if (isPlaying) palette.accentHighlight else palette.mutedInk
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))

        Box(modifier = Modifier.weight(1f)) {
            when (lyricsState) {
                LyricsState.Idle -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Play a song to load lyrics", color = Color.White.copy(alpha = 0.65f))
                    }
                }
                LyricsState.Loading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color.White)
                    }
                }
                is LyricsState.NotFound -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(lyricsState.message, color = Color.White.copy(alpha = 0.78f), textAlign = TextAlign.Center)
                    }
                }
                is LyricsState.Plain -> {
                    val content = if (showOriginalLyrics) lyricsState.originalText else lyricsState.text
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(vertical = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        content.lineSequence().filter { it.isNotBlank() }.forEach { line ->
                            WordByWordLyricLineRow(
                                text = line,
                                isActive = false,
                                lineProgress = 0f,
                                distance = 1,
                                glowColor = palette.accent,
                                onClick = {},
                                onLongClick = { onLongPressLyric(line) }
                            )
                        }
                    }
                }
                is LyricsState.Synced -> {
                    val sync = remember(lyricsState.lines, positionMs, durationMs) {
                        computeLiveLyricSync(lyricsState.lines, positionMs, durationMs)
                    }
                    val activeIndex = sync.activeIndex
                    val activeProgress = sync.lineProgress

                    val listState = rememberLazyListState()
                    var userScrolledManually by remember { mutableStateOf(false) }

                    LaunchedEffect(listState.interactionSource) {
                        listState.interactionSource.interactions.collect { interaction ->
                            if (interaction is DragInteraction.Start) {
                                userScrolledManually = true
                            }
                        }
                    }

                    LaunchedEffect(activeIndex, userScrolledManually) {
                        if (!userScrolledManually && activeIndex >= 0 && activeIndex < lyricsState.lines.size) {
                            val vpHeight = listState.layoutInfo.viewportSize.height
                            // Classic Apple Music reading eye-line (~34% from top)
                            val centerOffset = if (vpHeight > 0) -(vpHeight * 0.34f).toInt() else 0
                            listState.animateScrollToItem(index = activeIndex, scrollOffset = centerOffset)
                        }
                    }

                    Box(modifier = Modifier.fillMaxSize()) {
                        LazyColumn(
                            state = listState,
                            contentPadding = PaddingValues(top = 56.dp, bottom = 140.dp),
                            verticalArrangement = Arrangement.spacedBy(24.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            itemsIndexed(
                                items = lyricsState.lines,
                                key = { index, line -> "full_${index}_${line.timeMs}" }
                            ) { index, line ->
                                val displayText = if (showOriginalLyrics) line.originalText else line.text
                                WordByWordLyricLineRow(
                                    text = displayText,
                                    isActive = index == activeIndex,
                                    lineProgress = if (index == activeIndex) activeProgress else 0f,
                                    distance = abs(index - activeIndex),
                                    glowColor = palette.accent,
                                    timeMs = line.timeMs,
                                    isWaiting = sync.isBeforeFirstLine && index == 0,
                                    onClick = {
                                        userScrolledManually = false
                                        onSeekTo(line.timeMs)
                                        scope.launch {
                                            val vpHeight = listState.layoutInfo.viewportSize.height
                                            val centerOffset = if (vpHeight > 0) -(vpHeight * 0.34f).toInt() else 0
                                            listState.animateScrollToItem(index = index, scrollOffset = centerOffset)
                                        }
                                    },
                                    onLongClick = { onLongPressLyric(displayText) }
                                )
                            }
                        }

                        // Soft top & bottom fade masks so Apple Music lyrics dissolve smoothly into glass
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp)
                                .align(Alignment.TopCenter)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xFF0A0A12).copy(alpha = 0.85f), Color.Transparent)
                                    )
                                )
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .align(Alignment.BottomCenter)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Color(0xFF090910).copy(alpha = 0.90f))
                                    )
                                )
                        )

                        FloatingSyncPill(
                            visible = userScrolledManually,
                            onClick = {
                                userScrolledManually = false
                                scope.launch {
                                    val vpHeight = listState.layoutInfo.viewportSize.height
                                    val centerOffset = if (vpHeight > 0) -(vpHeight * 0.34f).toInt() else 0
                                    listState.animateScrollToItem(index = activeIndex, scrollOffset = centerOffset)
                                }
                            },
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(bottom = 16.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        WaveformProgressBar(
            fraction = fraction,
            displayedTimeMs = displayedTimeMs,
            durationMs = durationMs,
            isPlaying = isPlaying,
            seedKey = track.id,
            onDragFractionChanged = onDragFractionChanged,
            onSeekFractionFinished = { frac ->
                onSeekTo((frac * durationMs).toLong())
            }
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Rectangular pixelated Minecraft playback dock
        BlurGlassSurface(
            cornerRadius = 0.dp,
            blurRadius = 0.dp,
            tintColor = McStonePanel,
            tintAlpha = 0.96f,
            borderTopAlpha = 1f,
            borderBottomAlpha = 1f,
            borderWidth = 2.dp,
            shadowElevation = 0.dp,
            backdropLayer = backdropLayer,
            backdropOriginInRoot = backdropOriginInRoot,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                TactileControlIconButton(
                    onClick = onToggleShuffle,
                    isActive = playbackState.shuffleEnabled,
                    activeColor = Color(0xFF22D3EE)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shuffle,
                        contentDescription = "Shuffle",
                        tint = if (playbackState.shuffleEnabled) Color(0xFF22D3EE) else Color.White.copy(alpha = 0.72f),
                        modifier = Modifier.size(19.dp)
                    )
                }
                TactileControlIconButton(onClick = onPrev) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = "Previous track",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
                TactilePlayPauseButton(
                    isPlaying = isPlaying,
                    isBuffering = isBuffering,
                    onClick = onTogglePlayPause,
                    size = 58.dp
                )
                TactileControlIconButton(onClick = onNext) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Next track",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
                TactileControlIconButton(
                    onClick = onCycleRepeat,
                    isActive = playbackState.repeatMode != PlayerRepeatMode.OFF,
                    activeColor = Color(0xFF22D3EE)
                ) {
                    val icon = if (playbackState.repeatMode == PlayerRepeatMode.ONE) {
                        Icons.Rounded.RepeatOne
                    } else {
                        Icons.Rounded.Repeat
                    }
                    Icon(
                        imageVector = icon,
                        contentDescription = "Repeat mode",
                        tint = if (playbackState.repeatMode != PlayerRepeatMode.OFF) Color(0xFF22D3EE) else Color.White.copy(alpha = 0.72f),
                        modifier = Modifier.size(19.dp)
                    )
                }
                TactileControlIconButton(onClick = onOpenQueue) {
                    Icon(
                        imageVector = Icons.Rounded.QueueMusic,
                        contentDescription = "Open queue",
                        tint = Color.White.copy(alpha = 0.78f),
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun QueueGlassPanel(
    queue: List<Track>,
    currentIndex: Int,
    isPlaying: Boolean,
    onPlayIndex: (Int) -> Unit,
    onRemoveIndex: (Int) -> Unit
) {
    val palette = LocalRetroPalette.current
    FrostedGlassPanel(
        cornerRadius = 0.dp,
        fillAlpha = 0.96f,
        borderAlpha = 1f,
        borderWidth = 2.dp,
        modifier = Modifier.fillMaxSize()
    ) {
        if (queue.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Queue is empty", color = McWoolWhite.copy(alpha = 0.65f))
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                itemsIndexed(queue, key = { idx, t -> "q_${idx}_${t.id}" }) { idx, track ->
                    val isCurrent = idx == currentIndex
                    Surface(
                        onClick = { onPlayIndex(idx) },
                        shape = RectangleShape,
                        color = Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .pixelBevelBorder(
                                fillColor = if (isCurrent) McStoneElevated else McStoneSlot,
                                outerColor = McObsidianInk,
                                highlightColor = if (isCurrent) McXpLime else McBevelHighlight,
                                shadowColor = McBevelShadow,
                                pixelSize = 2.dp,
                                steppedCorners = true
                            )
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 8.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.size(48.dp).pixelInsetSlot(McStoneSlot, 1.5.dp)) {
                                AlbumArtwork(
                                    url = track.artworkUrl,
                                    contentDescription = track.title,
                                    cornerRadius = 0.dp,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = track.title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (isCurrent) Color.White else Color.White.copy(alpha = 0.90f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = track.displayArtist,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.60f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (isCurrent) {
                                EqualizerBars(isPlaying = isPlaying, modifier = Modifier.padding(horizontal = 8.dp))
                            } else {
                                IconButton(onClick = { onRemoveIndex(idx) }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Remove from queue", tint = Color.White.copy(alpha = 0.60f), modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SongOptionsBlurSheet(
    visible: Boolean,
    track: Track,
    isLiked: Boolean,
    isOfflineSaved: Boolean,
    downloadStatus: DownloadStatus,
    downloadQuality: String,
    glassBlurLevel: GlassBlurLevel,
    sleepTimerRemainingSec: Int?,
    sleepTimerEndOfTrack: Boolean,
    backdropLayer: GraphicsLayer? = null,
    backdropOriginInRoot: Offset,
    onDismiss: () -> Unit,
    onToggleOffline: () -> Unit,
    onSetSleepTimerMinutes: (Int) -> Unit,
    onToggleSleepTimerEndOfTrack: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onToggleLike: () -> Unit,
    onAddToQueue: () -> Unit,
    onOpenArtist: () -> Unit,
    onOpenLyrics: () -> Unit,
    onOpenQueue: () -> Unit,
    onShareLyric: (() -> Unit)?
) {
    val palette = LocalRetroPalette.current
    val density = LocalDensity.current
    var sleepExpanded by remember { mutableStateOf(false) }
    var rawSheetDragY by remember { mutableFloatStateOf(0f) }
    val animatedSheetDragY by animateFloatAsState(
        targetValue = rawSheetDragY,
        animationSpec = spring(dampingRatio = 0.88f, stiffness = Spring.StiffnessMediumLow),
        label = "optionsSheetDragY"
    )
    val dismissThresholdPx = with(density) { 80.dp.toPx() }

    LaunchedEffect(visible) {
        if (!visible) {
            sleepExpanded = false
            rawSheetDragY = 0f
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(200)),
            exit = fadeOut(tween(170))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.36f))
                    .clickable(onClick = onDismiss)
            )
        }

        AnimatedVisibility(
            visible = visible,
            enter = slideInVertically(
                initialOffsetY = { it / 2 },
                animationSpec = spring(dampingRatio = 0.84f, stiffness = 320f)
            ) + scaleIn(
                initialScale = 0.94f,
                animationSpec = spring(dampingRatio = 0.84f, stiffness = 320f)
            ) + fadeIn(tween(180)),
            exit = slideOutVertically(
                targetOffsetY = { it / 2 },
                animationSpec = spring(dampingRatio = 0.92f, stiffness = 320f)
            ) + scaleOut(
                targetScale = 0.95f,
                animationSpec = tween(150)
            ) + fadeOut(tween(150)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 18.dp)
                .padding(bottom = 22.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                BlurGlassSurface(
                    cornerRadius = 0.dp,
                    blurRadius = 0.dp,
                    tintColor = McStonePanel,
                    tintAlpha = 0.98f,
                    saturationBoost = glassBlurLevel.saturationBoost,
                    grainAlpha = glassBlurLevel.grainAlpha,
                    borderTopAlpha = 1f,
                    borderBottomAlpha = 1f,
                    borderWidth = 3.dp,
                    shadowElevation = 0.dp,
                    backdropLayer = backdropLayer,
                    backdropOriginInRoot = backdropOriginInRoot,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 440.dp)
                        .graphicsLayer {
                            translationY = animatedSheetDragY.coerceAtLeast(0f)
                        }
                        .testTag("np_options_blur_sheet")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(vertical = 8.dp)
                    ) {
                        // Drag handle
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .pointerInput(Unit) {
                                    detectVerticalDragGestures(
                                        onDragEnd = {
                                            if (rawSheetDragY >= dismissThresholdPx) {
                                                rawSheetDragY = 0f
                                                onDismiss()
                                            } else {
                                                rawSheetDragY = 0f
                                            }
                                        },
                                        onDragCancel = { rawSheetDragY = 0f },
                                        onVerticalDrag = { _, delta ->
                                            rawSheetDragY = (rawSheetDragY + delta).coerceAtLeast(0f)
                                        }
                                    )
                                }
                                .padding(top = 4.dp, bottom = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(44.dp)
                                    .height(6.dp)
                                    .background(McBevelHighlight, RectangleShape)
                                    .brokenPixelOutline(McObsidianInk, pixelSize = 1.5.dp, seed = 29)
                            )
                        }

                        // Compact track header inside the single floating bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 18.dp, end = 8.dp, top = 2.dp, bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.size(44.dp).pixelInsetSlot(McStoneSlot, 1.5.dp)) {
                                AlbumArtwork(
                                    url = track.artworkUrl,
                                    contentDescription = track.title,
                                    cornerRadius = 0.dp,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = track.title,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${track.displayArtist} · ${track.displayAlbum}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.68f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier.testTag("np_options_close_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Close options",
                                    tint = Color.White.copy(alpha = 0.80f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        OptionBarDivider(fullWidth = true)

                        // Download / Offline Save Option
                        val downloadTitle = when {
                            downloadStatus is DownloadStatus.Downloading ->
                                "Downloading… ${(downloadStatus.progress * 100).toInt()}%"
                            isOfflineSaved -> "Remove Offline Copy"
                            else -> "Download Song ($downloadQuality)"
                        }
                        val downloadSubtitle = when {
                            downloadStatus is DownloadStatus.Downloading -> "Saving compact low-MB copy"
                            isOfflineSaved -> "Saved locally on this device"
                            else -> when (downloadQuality) {
                                "48kbps" -> "Ultra low size (~1 MB)"
                                "96kbps" -> "Low MB saver (~2 MB)"
                                "160kbps" -> "Balanced quality (~4 MB)"
                                else -> "HD audio (~9 MB)"
                            }
                        }
                        SongOptionRow(
                            icon = if (isOfflineSaved) Icons.Rounded.DownloadDone else Icons.Rounded.Download,
                            title = downloadTitle,
                            subtitle = downloadSubtitle,
                            tint = if (isOfflineSaved) palette.accent else Color.White,
                            trailing = if (downloadStatus is DownloadStatus.Downloading) {
                                {
                                    CircularProgressIndicator(
                                        progress = { downloadStatus.progress.coerceAtLeast(0.08f) },
                                        color = palette.accent,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            } else null,
                            onClick = onToggleOffline,
                            modifier = Modifier.testTag("np_option_download")
                        )

                        OptionBarDivider()

                        // Sleep Timer Option (expandable inline toggles inside the same bar)
                        val sleepStatusText = when {
                            sleepTimerEndOfTrack -> "End of track"
                            sleepTimerRemainingSec != null ->
                                "%d:%02d left".format(sleepTimerRemainingSec / 60, sleepTimerRemainingSec % 60)
                            else -> "Off"
                        }
                        val isSleepActive = sleepTimerEndOfTrack || sleepTimerRemainingSec != null
                        SongOptionRow(
                            icon = Icons.Rounded.Bedtime,
                            title = "Sleep Timer",
                            subtitle = if (isSleepActive) "Active · $sleepStatusText" else "Pause playback automatically",
                            tint = if (isSleepActive) palette.secondaryAccent else Color.White,
                            trailing = {
                                Text(
                                    text = sleepStatusText,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (isSleepActive) palette.secondaryAccent else Color.White.copy(alpha = 0.70f)
                                )
                            },
                            onClick = { sleepExpanded = !sleepExpanded },
                            modifier = Modifier.testTag("np_option_sleep_timer")
                        )

                        AnimatedVisibility(
                            visible = sleepExpanded,
                            enter = expandVertically(tween(200)) + fadeIn(tween(180)),
                            exit = shrinkVertically(tween(170)) + fadeOut(tween(140))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 52.dp, end = 18.dp, bottom = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    listOf(0 to "Off", 15 to "15m", 30 to "30m", 45 to "45m").forEach { (mins, label) ->
                                        val active = if (mins == 0) {
                                            !isSleepActive
                                        } else {
                                            sleepTimerRemainingSec != null &&
                                                sleepTimerRemainingSec in ((mins - 1) * 60 + 1)..(mins * 60)
                                        }
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .minimumInteractiveComponentSize()
                                                .pixelBevelBorder(
                                                    fillColor = if (active) McGrassGreen else McStoneSlot,
                                                    outerColor = McObsidianInk,
                                                    highlightColor = if (active) McGrassHighlight else McBevelHighlight,
                                                    shadowColor = if (active) McGrassShadow else McBevelShadow,
                                                    pixelSize = 1.5.dp,
                                                    steppedCorners = false
                                                )
                                                .clickable { onSetSleepTimerMinutes(mins) }
                                                .padding(vertical = 8.dp)
                                                .testTag("sleep_timer_${mins}m"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontFamily = MonoFontFamily,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = if (active) McWoolWhite else McWoolWhite.copy(alpha = 0.85f)
                                            )
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    val sixtyActive = sleepTimerRemainingSec != null &&
                                        sleepTimerRemainingSec in (59 * 60 + 1)..(60 * 60)
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .pixelBevelBorder(
                                                fillColor = if (sixtyActive) McGrassGreen else McStoneSlot,
                                                outerColor = McObsidianInk,
                                                highlightColor = if (sixtyActive) McGrassHighlight else McBevelHighlight,
                                                shadowColor = if (sixtyActive) McGrassShadow else McBevelShadow,
                                                pixelSize = 1.5.dp,
                                                steppedCorners = false
                                            )
                                            .clickable { onSetSleepTimerMinutes(60) }
                                            .padding(vertical = 8.dp)
                                            .testTag("sleep_timer_60m"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "60 min",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFamily = MonoFontFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = if (sixtyActive) McWoolWhite else McWoolWhite.copy(alpha = 0.85f)
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .pixelBevelBorder(
                                                fillColor = if (sleepTimerEndOfTrack) McGrassGreen else McStoneSlot,
                                                outerColor = McObsidianInk,
                                                highlightColor = if (sleepTimerEndOfTrack) McGrassHighlight else McBevelHighlight,
                                                shadowColor = if (sleepTimerEndOfTrack) McGrassShadow else McBevelShadow,
                                                pixelSize = 1.5.dp,
                                                steppedCorners = false
                                            )
                                            .clickable { onToggleSleepTimerEndOfTrack() }
                                            .padding(vertical = 8.dp)
                                            .testTag("sleep_timer_end_track"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "End of Track",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFamily = MonoFontFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = if (sleepTimerEndOfTrack) McWoolWhite else McWoolWhite.copy(alpha = 0.85f)
                                        )
                                    }
                                }
                            }
                        }

                        OptionBarDivider()

                        // Add to Playlist
                        SongOptionRow(
                            icon = Icons.AutoMirrored.Rounded.PlaylistAdd,
                            title = "Add to Playlist",
                            subtitle = "Save to a custom MineChord mixtape",
                            onClick = onAddToPlaylist,
                            modifier = Modifier.testTag("np_option_playlist")
                        )

                        OptionBarDivider()

                        // Like / Favorite
                        SongOptionRow(
                            icon = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            title = if (isLiked) "Remove from Liked" else "Add to Liked Songs",
                            tint = if (isLiked) Color(0xFFEC4899) else Color.White,
                            onClick = onToggleLike,
                            modifier = Modifier.testTag("np_option_like")
                        )

                        OptionBarDivider()

                        // Add to Queue
                        SongOptionRow(
                            icon = Icons.Rounded.QueueMusic,
                            title = "Add to Up Next Queue",
                            subtitle = "Play later in this session",
                            onClick = onAddToQueue,
                            modifier = Modifier.testTag("np_option_add_queue")
                        )

                        OptionBarDivider()

                        // View Artist Album
                        SongOptionRow(
                            icon = Icons.Rounded.Album,
                            title = "View Artist & Albums",
                            subtitle = track.displayArtist,
                            onClick = onOpenArtist,
                            modifier = Modifier.testTag("np_option_artist")
                        )

                        OptionBarDivider()

                        // Open Full Lyrics
                        SongOptionRow(
                            icon = Icons.Rounded.Lyrics,
                            title = "Full Synced Lyrics",
                            onClick = onOpenLyrics,
                            modifier = Modifier.testTag("np_option_lyrics")
                        )

                        OptionBarDivider()

                        // View Queue
                        SongOptionRow(
                            icon = Icons.Rounded.QueueMusic,
                            title = "Open Up Next Queue",
                            onClick = onOpenQueue,
                            modifier = Modifier.testTag("np_option_queue")
                        )

                        // Share Active Lyric Line (if synced/available)
                        if (onShareLyric != null) {
                            OptionBarDivider()
                            SongOptionRow(
                                icon = Icons.Rounded.Share,
                                title = "Share Active Lyric Card",
                                onClick = onShareLyric,
                                modifier = Modifier.testTag("np_option_share")
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OptionBarDivider(fullWidth: Boolean = false) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = if (fullWidth) 0.dp else 52.dp,
                end = if (fullWidth) 0.dp else 18.dp
            )
            .height(0.5.dp)
            .background(Color.White.copy(alpha = if (fullWidth) 0.14f else 0.08f))
    )
}

@Composable
private fun SongOptionRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    tint: Color = Color.White,
    trailing: (@Composable () -> Unit)? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.62f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        trailing?.invoke()
    }
}

