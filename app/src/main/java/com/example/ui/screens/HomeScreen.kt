package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.Image
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.derivedStateOf
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Locale
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import kotlin.math.abs
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AlbumShelfState
import com.example.data.model.AlbumSummary
import com.example.data.model.LyricsState
import com.example.data.model.PlaybackState
import com.example.data.model.ShelfState
import com.example.data.model.Track
import com.example.ui.components.AlbumArtwork
import com.example.ui.components.EqualizerBars
import com.example.ui.components.FrostedGlassPanel
import com.example.ui.components.MinecraftBevelButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.ShelfTrackCard
import com.example.ui.components.activeLyricSnippet
import com.example.ui.components.brokenPixelOutline
import com.example.ui.components.formatDurationSec
import com.example.ui.components.pixelBevelBorder
import com.example.ui.components.pixelInsetSlot
import com.example.ui.components.resolveArtworkModel
import com.example.ui.theme.LocalRetroPalette
import com.example.ui.theme.McBevelHighlight
import com.example.ui.theme.McBevelHighlightBright
import com.example.ui.theme.McBevelShadow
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
import com.example.ui.theme.NeonMagenta
import java.util.Calendar

private data class MoodChipItem(val label: String, val query: String)

private val HOME_MOOD_CHIPS = listOf(
    MoodChipItem("Chill", "hindi chill lofi"),
    MoodChipItem("Focus", "hindi instrumental acoustic"),
    MoodChipItem("Workout", "bollywood gym workout"),
    MoodChipItem("Energy", "bollywood party dance"),
    MoodChipItem("Late Night", "hindi late night romantic")
)

private fun currentGreeting(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 5..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        else -> "Good evening"
    }
}

@Composable
fun HomeScreen(
    trendingShelf: ShelfState,
    ninetiesShelf: ShelfState,
    acousticShelf: ShelfState,
    recentTracks: List<Track>,
    playbackState: PlaybackState,
    lyricsState: LyricsState,
    likedIds: Set<String>,
    offlineIds: Set<String>,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onTogglePlayPause: () -> Unit,
    onOpenNowPlaying: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleLike: (Track) -> Unit,
    onAddToQueue: (Track) -> Unit,
    onAddToPlaylist: (Track) -> Unit,
    onToggleOffline: (Track) -> Unit,
    onQuickSearch: (String) -> Unit,
    onRetryShelves: () -> Unit,
    bottomPadding: PaddingValues,
    albumsShelf: AlbumShelfState = AlbumShelfState.Loading,
    trendingAlbumsShelf: AlbumShelfState = AlbumShelfState.Loading,
    albumDownloadProgress: Map<String, Pair<Int, Int>> = emptyMap(),
    preferredLanguages: Set<String> = setOf("hindi"),
    preferredCountry: String = "in",
    onOpenAlbum: (AlbumSummary) -> Unit = {},
    onQuickDownloadAlbum: (AlbumSummary) -> Unit = {},
    onOpenPreferences: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val palette = LocalRetroPalette.current
    val currentId = playbackState.currentTrack?.id
    val regionLabel = remember(preferredLanguages, preferredCountry) {
        "${formatLanguageLabel(preferredLanguages)} · ${formatCountryLabel(preferredCountry)}"
    }
    var selectedMood by remember { mutableStateOf("Chill") }
    val greeting = remember { currentGreeting() }

    val trendingTracks = (trendingShelf as? ShelfState.Ready)?.tracks.orEmpty()
    val ninetiesTracks = (ninetiesShelf as? ShelfState.Ready)?.tracks.orEmpty()
    val acousticTracks = (acousticShelf as? ShelfState.Ready)?.tracks.orEmpty()

    val dailySpotlightTracks = remember(trendingTracks) { trendingTracks.take(5) }
    var spotlightIndex by remember(dailySpotlightTracks.size) { mutableIntStateOf(0) }
    val todayLabel = remember {
        SimpleDateFormat("MMM d", Locale.getDefault()).format(Calendar.getInstance().time).uppercase(Locale.getDefault())
    }

    // Automatically rotate the top Daily Trending spotlight song every 6 seconds when idle
    LaunchedEffect(dailySpotlightTracks.size, playbackState.currentTrack) {
        if (playbackState.currentTrack == null && dailySpotlightTracks.size > 1) {
            while (true) {
                delay(6000L)
                spotlightIndex = (spotlightIndex + 1) % dailySpotlightTracks.size
            }
        }
    }
    val featuredTrendingTrack = dailySpotlightTracks.getOrNull(spotlightIndex)

    val listState = rememberLazyListState()
    val headerScrollOffset by remember {
        derivedStateOf {
            if (listState.firstVisibleItemIndex == 0) listState.firstVisibleItemScrollOffset.toFloat() else 300f
        }
    }

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .testTag("home_screen_list"),
        contentPadding = PaddingValues(
            top = 12.dp,
            bottom = bottomPadding.calculateBottomPadding() + 28.dp
        ),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        // Top Bar: MineChord Pixel Emblem (Settings) + Full Left-Aligned MineChord Wordmark + Refresh + Search
        item(key = "home_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .graphicsLayer {
                        val scrollY = headerScrollOffset
                        translationY = scrollY * 0.12f
                    }
                    .animateItem(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .pixelInsetSlot(fillColor = Color(0xFF141517), pixelSize = 2.dp)
                            .clickable(onClick = onOpenSettings)
                            .testTag("home_avatar_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_minechord_badge),
                            contentDescription = "MineChord logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(40.dp)
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.Start,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontSize = 17.sp,
                                lineHeight = 20.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.6).sp,
                                shadow = androidx.compose.ui.graphics.Shadow(
                                    color = McObsidianInk,
                                    offset = Offset(2f, 2f),
                                    blurRadius = 0f
                                )
                            ),
                            color = palette.accentHighlight,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Clip,
                            modifier = Modifier.testTag("home_brand_title")
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .clickable(onClick = onOpenPreferences)
                                .padding(vertical = 2.dp)
                                .testTag("home_preferences_chip")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "Change song type and country",
                                tint = palette.secondaryAccent,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = "${regionLabel.uppercase(Locale.getDefault())} · $todayLabel",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = MonoFontFamily,
                                    fontSize = 8.5.sp,
                                    letterSpacing = 0.4.sp
                                ),
                                color = palette.secondaryAccent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    MinecraftBevelButton(
                        onClick = onRetryShelves,
                        fillColor = palette.cardSurface,
                        highlightColor = palette.bevelHighlight,
                        shadowColor = palette.bevelShadow,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("home_refresh_trending_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Refresh trending songs",
                            tint = palette.secondaryAccent,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    MinecraftBevelButton(
                        onClick = onOpenSearch,
                        fillColor = palette.cardSurface,
                        highlightColor = palette.bevelHighlight,
                        shadowColor = palette.bevelShadow,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("home_search_icon_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = stringResource(R.string.nav_search),
                            tint = palette.onSurface,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        // 3D Depth Coverflow Carousel showcasing India Top Trending Songs (#1..#10)
        item(key = "home_3d_trending_section") {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .scrollDepthMotion(listState = listState, itemKey = "home_3d_trending_section", isHero = true)
                    .animateItem()
            ) {
                SectionHeader(
                    eyebrow = "$regionLabel · Live Charts",
                    title = "Trending For You",
                    actionLabel = "Change",
                    onActionClick = onOpenPreferences,
                    modifier = Modifier.padding(horizontal = 18.dp)
                )
                when (trendingShelf) {
                    ShelfState.Loading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(260.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(
                                    color = palette.accentHighlight,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(28.dp)
                                )
                                Text(
                                    text = "Loading India Top Trending…",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                    color = palette.mutedInk
                                )
                            }
                        }
                    }

                    is ShelfState.Error -> {
                        FrostedGlassPanel(
                            cornerRadius = 0.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = trendingShelf.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.mutedInk,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                MinecraftBevelButton(
                                    onClick = onRetryShelves,
                                    isAccent = true,
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text(
                                        text = "RETRY",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                        color = palette.onAccent,
                                        modifier = Modifier.padding(horizontal = 14.dp)
                                    )
                                }
                            }
                        }
                    }

                    is ShelfState.Ready -> {
                        if (trendingShelf.tracks.isNotEmpty()) {
                            Depth3DSongCarousel(
                                tracks = trendingShelf.tracks.take(10),
                                currentTrackId = currentId,
                                isPlaying = playbackState.isPlaying,
                                showRankBadges = true,
                                onPlayTrack = { track -> onPlayTrack(track, trendingTracks) },
                                onOpenNowPlaying = onOpenNowPlaying
                            )
                        }
                    }
                }
            }
        }

        // 2x2 Quick-Access Bento Grid with smooth scroll-in animation
        item(key = "home_bento_grid") {
            val topChartTrack = trendingTracks.firstOrNull()
            val secondTileTrack = recentTracks.firstOrNull() ?: trendingTracks.getOrNull(1)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .scrollDepthMotion(listState = listState, itemKey = "home_bento_grid")
                    .animateItem(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HomeBentoShortcutTile(
                        title = "India #1 Hit",
                        subtitle = topChartTrack?.title ?: "Loading chart",
                        coverUrl = topChartTrack?.artworkUrl.orEmpty(),
                        accentColor = palette.accentHighlight,
                        onClick = {
                            if (topChartTrack != null) {
                                onPlayTrack(topChartTrack, trendingTracks)
                            } else {
                                onRetryShelves()
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_bento_top_hit")
                    )
                    HomeBentoShortcutTile(
                        title = if (recentTracks.isNotEmpty()) "Jump Back In" else "Viral Mix",
                        subtitle = secondTileTrack?.title ?: "Fresh picks",
                        coverUrl = secondTileTrack?.artworkUrl.orEmpty(),
                        accentColor = palette.secondaryAccent,
                        onClick = {
                            if (recentTracks.isNotEmpty()) {
                                onPlayTrack(recentTracks.first(), recentTracks)
                            } else if (secondTileTrack != null) {
                                onPlayTrack(secondTileTrack, trendingTracks)
                            } else {
                                onQuickSearch("india viral hits")
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_bento_recent")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HomeBentoShortcutTile(
                        title = "90s Classics",
                        subtitle = ninetiesTracks.firstOrNull()?.displayArtist ?: "Evergreen gold",
                        coverUrl = ninetiesTracks.firstOrNull()?.artworkUrl.orEmpty(),
                        accentColor = palette.tertiaryAccent,
                        onClick = {
                            if (ninetiesTracks.isNotEmpty()) {
                                onPlayTrack(ninetiesTracks.first(), ninetiesTracks)
                            } else {
                                onQuickSearch("90s bollywood")
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_bento_90s")
                    )
                    HomeBentoShortcutTile(
                        title = "Unplugged",
                        subtitle = acousticTracks.firstOrNull()?.displayArtist ?: "Acoustic chill",
                        coverUrl = acousticTracks.firstOrNull()?.artworkUrl.orEmpty(),
                        accentColor = NeonMagenta,
                        onClick = {
                            if (acousticTracks.isNotEmpty()) {
                                onPlayTrack(acousticTracks.first(), acousticTracks)
                            } else {
                                onQuickSearch("hindi unplugged acoustic")
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_bento_acoustic")
                    )
                }
            }
        }

        // Compact Mood Filter Bar
        item(key = "home_mood_chips") {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.scrollDepthMotion(listState = listState, itemKey = "home_mood_chips")
            ) {
                items(HOME_MOOD_CHIPS, key = { it.label }) { chip ->
                    val isSelected = selectedMood == chip.label
                    MinecraftBevelButton(
                        onClick = {
                            selectedMood = chip.label
                            onQuickSearch(chip.query)
                        },
                        isAccent = isSelected,
                        fillColor = if (isSelected) palette.accent else palette.cardSurface,
                        highlightColor = if (isSelected) palette.accentHighlight else palette.bevelHighlight,
                        shadowColor = if (isSelected) palette.accentShadow else palette.bevelShadow,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("mood_chip_${chip.label.lowercase().replace(" ", "_")}")
                    ) {
                        Text(
                            text = chip.label.uppercase(),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            ),
                            color = if (isSelected) palette.onAccent else palette.onSurface.copy(alpha = 0.88f),
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }
        }

        // Active Lyrics & Now Spinning Quick Strip
        item(key = "home_live_lyrics_banner_item") {
            LiveLyricsBannerCard(
                playbackState = playbackState,
                lyricsState = lyricsState,
                onClick = {
                    if (playbackState.currentTrack != null) {
                        onOpenNowPlaying()
                    } else if (trendingTracks.isNotEmpty()) {
                        onPlayTrack(trendingTracks.first(), trendingTracks)
                    } else {
                        onQuickSearch("trending hits")
                    }
                },
                modifier = Modifier
                    .padding(horizontal = 18.dp)
                    .scrollDepthMotion(listState = listState, itemKey = "home_live_lyrics_banner_item")
            )
        }

        // Remaining unique live trending songs (#11+) so nothing repeats from the 3D carousel above
        val moreTrendingTracks = trendingTracks.drop(10)
        if (moreTrendingTracks.isNotEmpty()) {
            item(key = "home_more_trending_shelf") {
                Box(
                    modifier = Modifier
                        .scrollDepthMotion(listState = listState, itemKey = "home_more_trending_shelf")
                ) {
                    TrackShelfSection(
                        eyebrow = "Rising On The Web",
                        title = "More Live Trending",
                        state = ShelfState.Ready(moreTrendingTracks),
                        currentTrackId = currentId,
                        isPlaying = playbackState.isPlaying,
                        onPlayTrack = { track, _ -> onPlayTrack(track, trendingTracks) },
                        onMoreClick = { onQuickSearch("global top songs") },
                        onRetry = onRetryShelves
                    )
                }
            }
        }

        // Shelf: Trending Albums (live RSS + language boost with quick 48k Download button!)
        item(key = "home_trending_albums_shelf") {
            Box(
                modifier = Modifier
                    .scrollDepthMotion(listState = listState, itemKey = "home_trending_albums_shelf")
            ) {
                AlbumsShelfSection(
                    eyebrow = "$regionLabel · 48k Low MB",
                    title = "Trending Albums",
                    state = trendingAlbumsShelf,
                    albumDownloadProgress = albumDownloadProgress,
                    onOpenAlbum = onOpenAlbum,
                    onQuickDownloadAlbum = onQuickDownloadAlbum,
                    onRetry = onRetryShelves
                )
            }
        }

        // Shelf: Top Albums (tap to open full Album Detail or tap Download for 48k offline!)
        item(key = "home_albums_shelf") {
            Box(
                modifier = Modifier
                    .scrollDepthMotion(listState = listState, itemKey = "home_albums_shelf")
            ) {
                AlbumsShelfSection(
                    eyebrow = "Full Collections · Offline Ready",
                    title = "Top Albums",
                    state = albumsShelf,
                    albumDownloadProgress = albumDownloadProgress,
                    onOpenAlbum = onOpenAlbum,
                    onQuickDownloadAlbum = onQuickDownloadAlbum,
                    onRetry = onRetryShelves
                )
            }
        }

        // Shelf: Recently Played (when user has history)
        if (recentTracks.isNotEmpty()) {
            item(key = "home_recent_shelf") {
                Box(
                    modifier = Modifier
                        .scrollDepthMotion(listState = listState, itemKey = "home_recent_shelf")
                ) {
                    TrackShelfSection(
                        eyebrow = "Jump Back In",
                        title = stringResource(R.string.section_recent),
                        state = ShelfState.Ready(recentTracks.take(12)),
                        currentTrackId = currentId,
                        isPlaying = playbackState.isPlaying,
                        onPlayTrack = onPlayTrack,
                        onMoreClick = onOpenSearch,
                        onRetry = onRetryShelves
                    )
                }
            }
        }

        // Shelf: 90s Bollywood Gold (deduped against Trending)
        item(key = "home_nineties_shelf") {
            Box(
                modifier = Modifier
                    .scrollDepthMotion(listState = listState, itemKey = "home_nineties_shelf")
            ) {
                TrackShelfSection(
                    eyebrow = "Classics",
                    title = stringResource(R.string.section_nineties),
                    state = ninetiesShelf,
                    currentTrackId = currentId,
                    isPlaying = playbackState.isPlaying,
                    onPlayTrack = onPlayTrack,
                    onMoreClick = { onQuickSearch("90s bollywood") },
                    onRetry = onRetryShelves
                )
            }
        }

        // Shelf: Acoustic & Unplugged (deduped against Trending)
        item(key = "home_acoustic_shelf") {
            Box(
                modifier = Modifier
                    .scrollDepthMotion(listState = listState, itemKey = "home_acoustic_shelf")
            ) {
                TrackShelfSection(
                    eyebrow = "Unplugged",
                    title = stringResource(R.string.section_acoustic),
                    state = acousticShelf,
                    currentTrackId = currentId,
                    isPlaying = playbackState.isPlaying,
                    onPlayTrack = onPlayTrack,
                    onMoreClick = { onQuickSearch("hindi unplugged acoustic") },
                    onRetry = onRetryShelves
                )
            }
        }
    }
}

/**
 * Smooth GPU-driven scroll-linked 3D depth animation for Home sections:
 * - Entering from the bottom tilts gently forward, rises, scales up, and fades in.
 * - Scrolling past the top subtly recedes with soft 3D depth tilt and parallax.
 */
private fun Modifier.scrollDepthMotion(
    listState: LazyListState,
    itemKey: String,
    isHero: Boolean = false
): Modifier = this.graphicsLayer {
    val layoutInfo = listState.layoutInfo
    val viewportHeight = layoutInfo.viewportSize.height.toFloat().coerceAtLeast(1f)
    val itemInfo = layoutInfo.visibleItemsInfo.firstOrNull { it.key == itemKey } ?: return@graphicsLayer

    val itemTop = itemInfo.offset.toFloat()
    val itemHeight = itemInfo.size.toFloat().coerceAtLeast(1f)
    val itemCenter = itemTop + itemHeight * 0.5f

    cameraDistance = 14f * density

    when {
        itemCenter < 0f || itemTop < 0f -> {
            // Leaving top of viewport while scrolling down
            val exitFrac = ((-itemTop) / (itemHeight + 120f)).coerceIn(0f, 1f)
            val s = 1f - exitFrac * (if (isHero) 0.11f else 0.08f)
            scaleX = s
            scaleY = s
            rotationX = -exitFrac * (if (isHero) 12f else 7f)
            translationY = exitFrac * (if (isHero) 46f else 26f)
            alpha = (1f - exitFrac * (if (isHero) 0.42f else 0.48f)).coerceIn(0.45f, 1f)
            transformOrigin = TransformOrigin(0.5f, 0.25f)
        }
        itemTop > viewportHeight * 0.72f -> {
            // Entering from bottom of viewport while scrolling down
            val enterRange = (viewportHeight * 0.34f).coerceAtLeast(1f)
            val enterFrac = ((itemTop - viewportHeight * 0.72f) / enterRange).coerceIn(0f, 1f)
            val s = 1f - enterFrac * 0.09f
            scaleX = s
            scaleY = s
            rotationX = enterFrac * 10f
            translationY = enterFrac * 44f
            alpha = (1f - enterFrac * 0.52f).coerceIn(0.42f, 1f)
            transformOrigin = TransformOrigin(0.5f, 0.85f)
        }
        else -> {
            scaleX = 1f
            scaleY = 1f
            rotationX = 0f
            translationY = 0f
            alpha = 1f
        }
    }
}

@Composable
private fun AlbumsShelfSection(
    eyebrow: String,
    title: String,
    state: AlbumShelfState,
    albumDownloadProgress: Map<String, Pair<Int, Int>>,
    onOpenAlbum: (AlbumSummary) -> Unit,
    onQuickDownloadAlbum: (AlbumSummary) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRetroPalette.current
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader(
            eyebrow = eyebrow,
            title = title,
            actionLabel = if (state is AlbumShelfState.Error) "Retry" else null,
            onActionClick = onRetry,
            modifier = Modifier.padding(horizontal = 18.dp)
        )
        when (state) {
            AlbumShelfState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = palette.accentHighlight,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            is AlbumShelfState.Error -> {
                FrostedGlassPanel(
                    cornerRadius = 0.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.mutedInk,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        MinecraftBevelButton(
                            onClick = onRetry,
                            isAccent = true,
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text(
                                text = "RETRY",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                color = palette.onAccent,
                                modifier = Modifier.padding(horizontal = 14.dp)
                            )
                        }
                    }
                }
            }
            is AlbumShelfState.Ready -> {
                if (state.albums.isEmpty()) {
                    Text(
                        text = "No albums loaded yet. Tap refresh to retry.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.mutedInk,
                        modifier = Modifier.padding(horizontal = 18.dp)
                    )
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(state.albums, key = { "${title}_${it.id}_${it.name}" }) { album ->
                            val albumKey = "album_${album.id.ifBlank { album.name.hashCode() }}"
                            val dlProgress = albumDownloadProgress[albumKey]
                            Surface(
                                onClick = { onOpenAlbum(album) },
                                shape = RectangleShape,
                                color = Color.Transparent,
                                modifier = Modifier
                                    .width(156.dp)
                                    .pixelBevelBorder(
                                        fillColor = palette.cardSurface,
                                        outerColor = McObsidianInk,
                                        highlightColor = palette.bevelHighlight,
                                        shadowColor = palette.bevelShadow,
                                        pixelSize = 2.dp,
                                        steppedCorners = true,
                                        accentCornerColor = palette.secondaryAccent
                                    )
                                    .testTag("home_album_card_${album.id.hashCode()}")
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(1f)
                                            .pixelInsetSlot(fillColor = palette.slotSurface, pixelSize = 1.5.dp)
                                    ) {
                                        AlbumArtwork(
                                            url = album.artworkUrl,
                                            contentDescription = "${album.name} album art",
                                            cornerRadius = 0.dp,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = album.name,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = palette.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = album.artist.ifBlank { "Album" },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.secondaryAccent,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val meta = when {
                                        dlProgress != null -> "Saving ${dlProgress.first}/${dlProgress.second}…"
                                        else -> buildString {
                                            if (album.year.isNotBlank()) append(album.year)
                                            if (album.songCount > 0) {
                                                if (isNotEmpty()) append(" · ")
                                                append("${album.songCount} tracks")
                                            }
                                        }
                                    }
                                    if (meta.isNotBlank()) {
                                        Text(
                                            text = meta,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = MonoFontFamily,
                                                fontSize = 10.sp
                                            ),
                                            color = if (dlProgress != null) McXpLime else palette.mutedInk,
                                            maxLines = 1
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
}

@Composable
private fun HomeBentoShortcutTile(
    title: String,
    subtitle: String,
    coverUrl: String,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRetroPalette.current
    Box(
        modifier = modifier
            .height(64.dp)
            .pixelBevelBorder(
                fillColor = palette.cardSurface,
                outerColor = McObsidianInk,
                highlightColor = palette.bevelHighlight,
                shadowColor = palette.bevelShadow,
                pixelSize = 2.dp,
                steppedCorners = true,
                accentCornerColor = accentColor
            )
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .pixelInsetSlot(fillColor = palette.slotSurface, pixelSize = 1.5.dp)
            ) {
                if (coverUrl.isNotBlank()) {
                    AlbumArtwork(
                        url = coverUrl,
                        contentDescription = title,
                        cornerRadius = 0.dp,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(accentColor.copy(alpha = 0.65f), palette.slotSurface)
                                )
                            )
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    ),
                    color = palette.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = MonoFontFamily,
                        fontSize = 10.sp
                    ),
                    color = accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun LiveInternetTrendingChartCard(
    trendingShelf: ShelfState,
    todayLabel: String,
    currentTrackId: String?,
    isPlaying: Boolean,
    onPlayTrack: (Track) -> Unit,
    onRefresh: () -> Unit,
    onSeeAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRetroPalette.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .pixelBevelBorder(
                fillColor = palette.cardSurface,
                outerColor = McObsidianInk,
                highlightColor = palette.accentHighlight,
                shadowColor = palette.bevelShadow,
                pixelSize = 3.dp,
                steppedCorners = true,
                accentCornerColor = palette.secondaryAccent,
                pixelNotches = true
            )
            .testTag("home_live_chart_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(palette.accentHighlight, RectangleShape)
                        )
                        Text(
                            text = "LIVE INTERNET CHARTS · $todayLabel",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = MonoFontFamily,
                                letterSpacing = 0.9.sp
                            ),
                            color = palette.secondaryAccent,
                            maxLines = 1
                        )
                    }
                    Text(
                        text = "Top Trending Now",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                        color = palette.onSurface,
                        maxLines = 1
                    )
                }

                MinecraftBevelButton(
                    onClick = onSeeAll,
                    fillColor = palette.slotSurface,
                    highlightColor = palette.secondaryAccent,
                    shadowColor = McObsidianInk,
                    pixelSize = 1.5.dp,
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(
                        text = "SEE ALL",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = palette.secondaryAccent,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }
            }

            when (trendingShelf) {
                ShelfState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(
                                color = palette.accentHighlight,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(26.dp)
                            )
                            Text(
                                text = "Fetching live internet charts…",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                color = palette.mutedInk
                            )
                        }
                    }
                }

                is ShelfState.Error -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = trendingShelf.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.mutedInk,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        MinecraftBevelButton(
                            onClick = onRefresh,
                            isAccent = true,
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text(
                                text = "RETRY",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                color = palette.onAccent,
                                modifier = Modifier.padding(horizontal = 14.dp)
                            )
                        }
                    }
                }

                is ShelfState.Ready -> {
                    val topSix = trendingShelf.tracks.take(6)
                    if (topSix.isEmpty()) {
                        Text(
                            text = "No trending songs found. Tap refresh to try again.",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.mutedInk
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            topSix.forEachIndexed { idx, track ->
                                val isCurrent = track.id == currentTrackId
                                val rankColor = when (idx) {
                                    0 -> palette.tertiaryAccent
                                    1 -> palette.secondaryAccent
                                    2 -> palette.accentHighlight
                                    else -> palette.mutedInk
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .pixelInsetSlot(
                                            fillColor = if (isCurrent) palette.accentShadow.copy(alpha = 0.55f) else palette.slotSurface,
                                            pixelSize = 1.5.dp
                                        )
                                        .clickable { onPlayTrack(track) }
                                        .padding(horizontal = 10.dp, vertical = 8.dp)
                                        .testTag("home_chart_row_${idx + 1}"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "%02d".format(idx + 1),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = MonoFontFamily,
                                            fontWeight = FontWeight.Black
                                        ),
                                        color = if (isCurrent) palette.accentHighlight else rankColor,
                                        modifier = Modifier.width(28.dp)
                                    )

                                    Box(modifier = Modifier.size(44.dp)) {
                                        AlbumArtwork(
                                            url = track.artworkUrl,
                                            contentDescription = track.title,
                                            cornerRadius = 0.dp,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        if (isCurrent) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(McObsidianInk.copy(alpha = 0.58f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                EqualizerBars(isPlaying = isPlaying)
                                            }
                                        }
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = track.title,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = if (isCurrent) palette.accentHighlight else palette.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = track.displayArtist,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.mutedInk,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    if (track.durationSec > 0) {
                                        Text(
                                            text = formatDurationSec(track.durationSec),
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                            color = palette.mutedInk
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
}

@Composable
private fun DailyMixHeroCard(
    activeTrack: Track?,
    featuredTrendingTrack: Track?,
    featuredRank: Int,
    featuredCount: Int,
    todayLabel: String,
    isPlaying: Boolean,
    onCardClick: () -> Unit,
    onPlayClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRetroPalette.current
    val heroFallback = painterResource(R.drawable.img_mc_jukebox_hero_1798694901340)
    val displayTrack = activeTrack ?: featuredTrendingTrack
    val showingAutoTrending = activeTrack == null && featuredTrendingTrack != null

    Box(
        modifier = modifier
            .fillMaxWidth()
            .pixelBevelBorder(
                fillColor = palette.cardSurface,
                outerColor = McObsidianInk,
                highlightColor = palette.bevelHighlight,
                shadowColor = palette.bevelShadow,
                pixelSize = 3.dp,
                steppedCorners = true,
                accentCornerColor = palette.accent,
                pixelNotches = true
            )
            .padding(5.dp)
            .clickable(onClick = onCardClick)
            .testTag("home_now_spinning_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9.4f)
        ) {
            AnimatedContent(
                targetState = displayTrack?.artworkUrl.orEmpty(),
                transitionSpec = { fadeIn(tween(520)) togetherWith fadeOut(tween(420)) },
                label = "heroArtCrossfade"
            ) { artUrl ->
                val resolvedArtModel = remember(artUrl) { resolveArtworkModel(artUrl) }
                if (resolvedArtModel != null && !LocalInspectionMode.current) {
                    AsyncImage(
                        model = resolvedArtModel,
                        contentDescription = displayTrack?.title ?: "Daily Trending Song",
                        placeholder = heroFallback,
                        error = heroFallback,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    AsyncImage(
                        model = R.drawable.img_mc_jukebox_hero_1798694901340,
                        contentDescription = "Daily Trending banner",
                        placeholder = heroFallback,
                        error = heroFallback,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Atmospheric Minecraft night scrim for crisp pixel text legibility
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to palette.accent.copy(alpha = if (palette.isExtracted) 0.24f else 0.14f),
                            0.48f to palette.primarySurface.copy(alpha = 0.56f),
                            1f to McObsidianInk.copy(alpha = 0.92f)
                        )
                    )
            )

            // Top-right rectangular pixel XP dots when auto-rotating daily trending picks
            if (showingAutoTrending && featuredCount > 1) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (i in 0 until featuredCount) {
                        val active = (i + 1) == featuredRank
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(if (active) 20.dp else 6.dp)
                                .background(
                                    color = if (active) palette.accentHighlight else palette.slotSurface.copy(alpha = 0.85f),
                                    shape = RectangleShape
                                )
                                .brokenPixelOutline(McObsidianInk, pixelSize = 1.dp, seed = 41 + i)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                AnimatedContent(
                    targetState = displayTrack,
                    transitionSpec = { fadeIn(tween(380)) togetherWith fadeOut(tween(240)) },
                    modifier = Modifier.weight(1f),
                    label = "heroMetaFade"
                ) { shown ->
                    Column {
                        Box(
                            modifier = Modifier
                                .pixelBevelBorder(
                                    fillColor = if (showingAutoTrending) palette.slotSurface.copy(alpha = 0.94f) else palette.accentShadow.copy(alpha = 0.94f),
                                    outerColor = McObsidianInk,
                                    highlightColor = if (showingAutoTrending) palette.secondaryAccent else palette.accentHighlight,
                                    shadowColor = McObsidianInk,
                                    pixelSize = 1.5.dp,
                                    steppedCorners = false
                                )
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = when {
                                    activeTrack != null -> if (isPlaying) "NOW PLAYING" else "PAUSED"
                                    showingAutoTrending -> "#$featuredRank DAILY TRENDING · $todayLabel"
                                    else -> "DAILY TRENDING"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                ),
                                color = if (showingAutoTrending) McDiamondCyan else McXpLime
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = shown?.title ?: stringResource(R.string.daily_mix_title),
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = McWoolWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = shown?.displayArtist ?: "• ${stringResource(R.string.daily_mix_subtitle)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = McWoolWhite.copy(alpha = 0.84f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                MinecraftBevelButton(
                    onClick = onPlayClick,
                    isAccent = true,
                    fillColor = McGrassGreen,
                    highlightColor = McGrassHighlight,
                    shadowColor = McGrassShadow,
                    pixelSize = 2.5.dp,
                    modifier = Modifier
                        .size(52.dp)
                        .testTag("home_card_play_pause_btn")
                ) {
                    Icon(
                        imageVector = if (isPlaying && activeTrack != null) {
                            Icons.Rounded.Pause
                        } else {
                            Icons.Rounded.PlayArrow
                        },
                        contentDescription = if (isPlaying && activeTrack != null) "Pause" else "Play",
                        tint = McWoolWhite,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LiveLyricsBannerCard(
    playbackState: PlaybackState,
    lyricsState: LyricsState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRetroPalette.current
    val snippet = remember(lyricsState, playbackState.positionMs) {
        activeLyricSnippet(lyricsState, playbackState.positionMs)
    }

    FrostedGlassPanel(
        cornerRadius = 0.dp,
        fillAlpha = 0.96f,
        borderAlpha = 1f,
        borderWidth = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("home_live_lyrics_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Square pixel recessed waveform badge
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .pixelInsetSlot(fillColor = McStoneSlot, pixelSize = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                LiveMiniWaveform(
                    isPlaying = playbackState.isPlaying,
                    color = McXpLime,
                    modifier = Modifier.size(width = 24.dp, height = 18.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = stringResource(R.string.live_lyrics_banner_title),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (snippet != null) {
                    AnimatedContent(
                        targetState = snippet.first,
                        transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(180)) },
                        label = "liveBannerLyric"
                    ) { line ->
                        Text(
                            text = line,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = palette.secondaryAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    Text(
                        text = if (lyricsState is LyricsState.Loading) {
                            "Syncing lyrics…"
                        } else {
                            "Tap to open full-screen synced lyrics"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.mutedInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (playbackState.isPlaying) {
                EqualizerBars(isPlaying = true)
            }
        }
    }
}

@Composable
private fun LiveMiniWaveform(
    isPlaying: Boolean,
    color: Color,
    modifier: Modifier = Modifier
) {
    val levels = if (isPlaying) {
        val transition = rememberInfiniteTransition(label = "miniWave")
        val p1 by transition.animateFloat(
            initialValue = 0.30f,
            targetValue = 0.95f,
            animationSpec = infiniteRepeatable(tween(420, easing = LinearEasing), RepeatMode.Reverse),
            label = "w1"
        )
        val p2 by transition.animateFloat(
            initialValue = 0.85f,
            targetValue = 0.25f,
            animationSpec = infiniteRepeatable(tween(360, easing = LinearEasing), RepeatMode.Reverse),
            label = "w2"
        )
        val p3 by transition.animateFloat(
            initialValue = 0.45f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(tween(500, easing = LinearEasing), RepeatMode.Reverse),
            label = "w3"
        )
        val p4 by transition.animateFloat(
            initialValue = 0.90f,
            targetValue = 0.35f,
            animationSpec = infiniteRepeatable(tween(390, easing = LinearEasing), RepeatMode.Reverse),
            label = "w4"
        )
        val p5 by transition.animateFloat(
            initialValue = 0.35f,
            targetValue = 0.80f,
            animationSpec = infiniteRepeatable(tween(460, easing = LinearEasing), RepeatMode.Reverse),
            label = "w5"
        )
        listOf(p1, p2, p3, p4, p5)
    } else {
        listOf(0.35f, 0.60f, 0.90f, 0.55f, 0.32f)
    }

    Canvas(modifier = modifier) {
        val barWidth = size.width / (levels.size * 1.8f)
        val gap = (size.width - barWidth * levels.size) / (levels.size - 1).coerceAtLeast(1)
        levels.forEachIndexed { i, frac ->
            val h = (size.height * frac).coerceAtLeast(barWidth)
            val x = i * (barWidth + gap)
            val y = (size.height - h) / 2f
            drawRect(
                color = color,
                topLeft = Offset(x, y),
                size = Size(barWidth, h)
            )
        }
    }
}

@Composable
private fun MadeForYouSquareCard(
    title: String,
    subtitle: String,
    coverUrl: String,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .pixelBevelBorder(
                fillColor = McStonePanel,
                outerColor = McObsidianInk,
                highlightColor = McBevelHighlight,
                shadowColor = McBevelShadow,
                pixelSize = 2.dp,
                steppedCorners = true,
                accentCornerColor = accentColor
            )
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .pixelInsetSlot(fillColor = McStoneSlot, pixelSize = 1.5.dp)
            ) {
                if (coverUrl.isNotBlank()) {
                    AlbumArtwork(
                        url = coverUrl,
                        contentDescription = title,
                        cornerRadius = 0.dp,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(accentColor.copy(alpha = 0.55f), McStoneSlot)
                                )
                            )
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, McObsidianInk.copy(alpha = 0.35f))
                            )
                        )
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = McWoolWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 2.dp)
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 2.dp, vertical = 1.dp)
            )
        }
    }
}

@Composable
private fun TrackShelfSection(
    eyebrow: String,
    title: String,
    state: ShelfState,
    currentTrackId: String?,
    isPlaying: Boolean,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onMoreClick: () -> Unit,
    onRetry: () -> Unit
) {
    val palette = LocalRetroPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader(
            eyebrow = eyebrow,
            title = title,
            actionLabel = "See all",
            onActionClick = onMoreClick,
            modifier = Modifier.padding(horizontal = 18.dp)
        )

        when (state) {
            ShelfState.Loading -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(
                        color = palette.accent,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            is ShelfState.Error -> {
                FrostedGlassPanel(
                    cornerRadius = 0.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.mutedInk,
                            modifier = Modifier.weight(1f)
                        )
                        MinecraftBevelButton(
                            onClick = onRetry,
                            isAccent = true,
                            modifier = Modifier.height(48.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.Refresh, null, tint = McWoolWhite, modifier = Modifier.size(16.dp))
                                Text("RETRY", style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily), color = McWoolWhite)
                            }
                        }
                    }
                }
            }

            is ShelfState.Ready -> {
                if (state.tracks.isNotEmpty()) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(state.tracks, key = { "${title}_${it.id}" }) { track ->
                            ShelfTrackCard(
                                track = track,
                                isCurrent = track.id == currentTrackId,
                                isPlaying = isPlaying,
                                onClick = { onPlayTrack(track, state.tracks) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Depth3DSongCarousel(
    tracks: List<Track>,
    currentTrackId: String?,
    isPlaying: Boolean,
    showRankBadges: Boolean = false,
    onPlayTrack: (Track) -> Unit,
    onOpenNowPlaying: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRetroPalette.current
    val scope = rememberCoroutineScope()
    val startIndex = 0
    val pagerState = rememberPagerState(
        initialPage = startIndex,
        pageCount = { tracks.size }
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 66.dp),
            pageSpacing = 12.dp,
            beyondViewportPageCount = 2,
            modifier = Modifier
                .fillMaxWidth()
                .height(276.dp)
                .testTag("home_3d_carousel")
        ) { page ->
            val track = tracks[page]
            val isCurrent = track.id == currentTrackId

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val rawPageOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                        val absOffset = abs(rawPageOffset).coerceIn(0f, 1.5f)
                        val focus = (1f - absOffset).coerceIn(0f, 1f)
                        val s = 0.78f + 0.22f * focus
                        cameraDistance = 15f * density
                        scaleX = s
                        scaleY = s
                        rotationY = (rawPageOffset * -28f).coerceIn(-34f, 34f)
                        translationY = (1f - focus) * 24f
                        this.alpha = 0.48f + 0.52f * focus
                        transformOrigin = TransformOrigin.Center
                    }
                    .pixelBevelBorder(
                        fillColor = palette.cardSurface,
                        outerColor = McObsidianInk,
                        highlightColor = if (isCurrent) palette.accentHighlight else palette.bevelHighlight,
                        shadowColor = palette.bevelShadow,
                        pixelSize = 3.dp,
                        steppedCorners = true,
                        accentCornerColor = when {
                            isCurrent -> palette.accentHighlight
                            page == 0 -> palette.tertiaryAccent
                            else -> palette.secondaryAccent
                        },
                        pixelNotches = true
                    )
                    .padding(5.dp)
                    .clickable {
                        if (page != pagerState.currentPage) {
                            scope.launch { pagerState.animateScrollToPage(page) }
                        } else if (isCurrent) {
                            onOpenNowPlaying()
                        } else {
                            onPlayTrack(track)
                        }
                    }
                    .testTag("carousel_card_$page")
            ) {
                AlbumArtwork(
                    url = track.artworkUrl,
                    contentDescription = track.title,
                    cornerRadius = 0.dp,
                    modifier = Modifier.fillMaxSize()
                )

                if (showRankBadges) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                            .pixelBevelBorder(
                                fillColor = palette.slotSurface.copy(alpha = 0.94f),
                                outerColor = McObsidianInk,
                                highlightColor = when (page) {
                                    0 -> palette.tertiaryAccent
                                    1 -> palette.secondaryAccent
                                    else -> palette.accentHighlight
                                },
                                shadowColor = McObsidianInk,
                                pixelSize = 1.5.dp,
                                steppedCorners = false
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (page == 0) "#1 IN" else "#${page + 1}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.4.sp
                            ),
                            color = when (page) {
                                0 -> palette.tertiaryAccent
                                1 -> palette.secondaryAccent
                                else -> palette.onSurface
                            }
                        )
                    }
                }

                // Soft dark bottom vignette so title and artist stay razor crisp
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(106.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color.Transparent,
                                0.45f to McObsidianInk.copy(alpha = 0.62f),
                                1.0f to McObsidianInk.copy(alpha = 0.94f)
                            )
                        )
                )

                // Bottom track metadata + square emerald play button on centered card
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = track.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = palette.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = track.displayArtist,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.onSurface.copy(alpha = 0.78f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .graphicsLayer {
                                val rawPageOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                                val f = (1f - abs(rawPageOffset).coerceIn(0f, 1.5f)).coerceIn(0f, 1f)
                                val vis = ((f - 0.35f) / 0.45f).coerceIn(0f, 1f)
                                alpha = vis
                                scaleX = 0.72f + 0.28f * vis
                                scaleY = 0.72f + 0.28f * vis
                            }
                            .pixelBevelBorder(
                                fillColor = palette.accent,
                                outerColor = McObsidianInk,
                                highlightColor = palette.accentHighlight,
                                shadowColor = palette.accentShadow,
                                pixelSize = 2.dp,
                                steppedCorners = true
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isCurrent && isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isCurrent && isPlaying) "Pause" else "Play",
                            tint = palette.onAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Rectangular pixel dot page indicator
        if (tracks.size > 1) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val indicatorCount = tracks.size.coerceAtMost(8)
                val activeDot = pagerState.currentPage % indicatorCount
                for (i in 0 until indicatorCount) {
                    val selected = i == activeDot
                    Box(
                        modifier = Modifier
                            .height(6.dp)
                            .width(if (selected) 20.dp else 6.dp)
                            .background(
                                color = if (selected) McXpLime else McStoneElevated,
                                shape = RectangleShape
                            )
                            .brokenPixelOutline(McObsidianInk, pixelSize = 1.dp, seed = 73 + i)
                    )
                }
            }
        }
    }
}
