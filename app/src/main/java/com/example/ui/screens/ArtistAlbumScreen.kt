package com.example.ui.screens

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.AlbumSummary
import com.example.data.model.PlaybackState
import com.example.data.model.ShelfState
import com.example.data.model.Track
import com.example.ui.components.AlbumArtwork
import com.example.ui.components.BlurGlassSurface
import com.example.ui.components.MinecraftBevelButton
import com.example.ui.components.MinecraftWorldBackground
import com.example.ui.components.TrackListRow
import com.example.ui.components.pixelBevelBorder
import com.example.ui.components.pixelInsetSlot
import com.example.ui.components.resolveArtworkModel
import com.example.ui.theme.LocalRetroPalette
import com.example.ui.theme.McBevelHighlight
import com.example.ui.theme.McBevelShadow
import com.example.ui.theme.McDiamondCyan
import com.example.ui.theme.McGrassGreen
import com.example.ui.theme.McGrassHighlight
import com.example.ui.theme.McGrassShadow
import com.example.ui.theme.McObsidianInk
import com.example.ui.theme.McStoneElevated
import com.example.ui.theme.McStonePanel
import com.example.ui.theme.McStoneSlot
import com.example.ui.theme.McWoolWhite
import com.example.ui.theme.McXpLime
import com.example.ui.theme.MonoFontFamily

private data class ArtistAlbumGroup(
    val name: String,
    val artworkUrl: String,
    val year: String,
    val tracks: List<Track>
)

@Composable
fun ArtistAlbumScreen(
    artistName: String,
    shelfState: ShelfState,
    playbackState: PlaybackState,
    likedIds: Set<String>,
    offlineIds: Set<String>,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onToggleLike: (Track) -> Unit,
    onAddToQueue: (Track) -> Unit,
    onAddToPlaylist: (Track) -> Unit,
    onToggleOffline: (Track) -> Unit,
    albumDownloadProgress: Map<String, Pair<Int, Int>> = emptyMap(),
    onDownloadTracks: (String, String, List<Track>) -> Unit = { _, _, _ -> },
    modifier: Modifier = Modifier
) {
    val palette = LocalRetroPalette.current
    var selectedAlbumName by remember(artistName) { mutableStateOf<String?>(null) }

    BackHandler(onBack = onBack)

    val allTracks = (shelfState as? ShelfState.Ready)?.tracks.orEmpty()
    val heroArtwork = remember(allTracks, playbackState.currentTrack) {
        allTracks.firstOrNull { it.artworkUrl.isNotBlank() }?.artworkUrl
            ?: playbackState.currentTrack?.artworkUrl.orEmpty()
    }

    val albumGroups = remember(allTracks) {
        allTracks
            .groupBy { it.displayAlbum }
            .map { (albumName, tracks) ->
                ArtistAlbumGroup(
                    name = albumName,
                    artworkUrl = tracks.firstOrNull { it.artworkUrl.isNotBlank() }?.artworkUrl.orEmpty(),
                    year = tracks.firstOrNull { it.year.isNotBlank() }?.year.orEmpty(),
                    tracks = tracks
                )
            }
            .sortedByDescending { it.tracks.size }
    }

    val displayedTracks = remember(allTracks, selectedAlbumName, albumGroups) {
        if (selectedAlbumName == null) {
            allTracks
        } else {
            albumGroups.firstOrNull { it.name == selectedAlbumName }?.tracks ?: allTracks
        }
    }

    MinecraftWorldBackground(
        isPlaying = playbackState.isPlaying,
        modifier = modifier
            .fillMaxSize()
            .testTag("artist_album_screen")
    ) {
        val resolvedHeroArtwork = remember(heroArtwork) { resolveArtworkModel(heroArtwork) }
        if (resolvedHeroArtwork != null) {
            AsyncImage(
                model = resolvedHeroArtwork,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = 0.24f
                        scaleX = 1.15f
                        scaleY = 1.15f
                    }
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.00f to McObsidianInk.copy(alpha = 0.56f),
                        0.40f to Color(0xFF0E1310).copy(alpha = 0.80f),
                        1.00f to McObsidianInk.copy(alpha = 0.96f)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            // Top bar with frosted back button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("artist_album_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }

                Text(
                    text = "ARTIST ALBUMS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 1.6.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = Color.White.copy(alpha = 0.70f)
                )

                Spacer(modifier = Modifier.size(48.dp))
            }

            LazyColumn(
                contentPadding = PaddingValues(bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // Hero Artist Banner (no bulky outer card — sits directly on blurred backdrop)
                item(key = "artist_hero") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(136.dp)
                                .pixelBevelBorder(
                                    fillColor = McStonePanel,
                                    outerColor = McObsidianInk,
                                    highlightColor = McXpLime,
                                    shadowColor = McBevelShadow,
                                    pixelSize = 3.dp,
                                    steppedCorners = true,
                                    accentCornerColor = McXpLime
                                )
                                .padding(5.dp)
                        ) {
                            AlbumArtwork(
                                url = heroArtwork,
                                contentDescription = "$artistName artwork",
                                cornerRadius = 0.dp,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = artistName,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = McWoolWhite,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = when (shelfState) {
                                is ShelfState.Ready -> "${albumGroups.size} albums · ${allTracks.size} songs"
                                is ShelfState.Loading -> "Loading albums & tracks…"
                                is ShelfState.Error -> "Could not load catalog"
                            },
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = MonoFontFamily),
                            color = McXpLime
                        )

                        if (allTracks.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                MinecraftBevelButton(
                                    onClick = {
                                        onPlayTrack(displayedTracks.first(), displayedTracks)
                                    },
                                    isAccent = true,
                                    fillColor = McGrassGreen,
                                    highlightColor = McGrassHighlight,
                                    shadowColor = McGrassShadow,
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("artist_play_all_btn")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 18.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.PlayArrow,
                                            contentDescription = null,
                                            tint = McWoolWhite,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = if (selectedAlbumName != null) "PLAY ALBUM" else "PLAY ALL",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontFamily = MonoFontFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = McWoolWhite
                                        )
                                    }
                                }

                                MinecraftBevelButton(
                                    onClick = {
                                        val shuffled = displayedTracks.shuffled()
                                        onPlayTrack(shuffled.first(), shuffled)
                                    },
                                    fillColor = McStoneElevated,
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("artist_shuffle_btn")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Shuffle,
                                            contentDescription = null,
                                            tint = McDiamondCyan,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "SHUFFLE",
                                            color = McWoolWhite,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontFamily = MonoFontFamily,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                }
                            }

                            val downloadKey = selectedAlbumName?.let { "artist_${artistName}_$it" }
                                ?: "artist_$artistName"
                            val downloadLabel = selectedAlbumName ?: artistName
                            val activeProgress = albumDownloadProgress[downloadKey]
                            val allSaved = displayedTracks.isNotEmpty() && displayedTracks.all { it.id in offlineIds }
                            Spacer(modifier = Modifier.height(10.dp))
                            MinecraftBevelButton(
                                onClick = {
                                    if (activeProgress == null) {
                                        onDownloadTracks(downloadKey, downloadLabel, displayedTracks)
                                    }
                                },
                                fillColor = if (allSaved) McStoneSlot else McStoneElevated,
                                highlightColor = if (allSaved) McXpLime else McDiamondCyan,
                                shadowColor = McBevelShadow,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("artist_download_album_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 18.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    when {
                                        activeProgress != null -> {
                                            CircularProgressIndicator(
                                                color = McDiamondCyan,
                                                strokeWidth = 2.dp,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "SAVING ${activeProgress.first}/${activeProgress.second}",
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontFamily = MonoFontFamily,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = McDiamondCyan
                                            )
                                        }
                                        allSaved -> {
                                            Icon(
                                                imageVector = Icons.Rounded.DownloadDone,
                                                contentDescription = null,
                                                tint = McXpLime,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = "SAVED (+ LYRICS)",
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontFamily = MonoFontFamily,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = McXpLime
                                            )
                                        }
                                        else -> {
                                            Icon(
                                                imageVector = Icons.Rounded.Download,
                                                contentDescription = null,
                                                tint = McDiamondCyan,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = if (selectedAlbumName != null) "DOWNLOAD ALBUM" else "DOWNLOAD ALL",
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontFamily = MonoFontFamily,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = McWoolWhite
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                when (shelfState) {
                    is ShelfState.Loading -> {
                        item(key = "artist_loading") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 48.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = Color.White, strokeWidth = 2.5.dp)
                            }
                        }
                    }

                    is ShelfState.Error -> {
                        item(key = "artist_error") {
                            BlurGlassSurface(
                                cornerRadius = 0.dp,
                                tintAlpha = 0.94f,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = shelfState.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = McWoolWhite.copy(alpha = 0.85f),
                                        textAlign = TextAlign.Center
                                    )
                                    MinecraftBevelButton(
                                        onClick = onRetry,
                                        isAccent = true,
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 16.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(Icons.Rounded.Refresh, contentDescription = null, tint = McWoolWhite, modifier = Modifier.size(18.dp))
                                            Text("RETRY", style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily), color = McWoolWhite)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    is ShelfState.Ready -> {
                        if (albumGroups.isNotEmpty()) {
                            item(key = "artist_albums_header") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Album,
                                            contentDescription = null,
                                            tint = McXpLime,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = "Albums & Singles",
                                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                            color = McWoolWhite
                                        )
                                    }

                                    if (selectedAlbumName != null) {
                                        Text(
                                            text = "SHOW ALL",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontFamily = MonoFontFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = McDiamondCyan,
                                            modifier = Modifier
                                                .clickable { selectedAlbumName = null }
                                                .padding(horizontal = 10.dp, vertical = 12.dp)
                                        )
                                    }
                                }
                            }

                            item(key = "artist_albums_row") {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 20.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(albumGroups, key = { it.name }) { album ->
                                        val isSelected = selectedAlbumName == album.name
                                        Surface(
                                            onClick = {
                                                selectedAlbumName = if (isSelected) null else album.name
                                            },
                                            shape = RectangleShape,
                                            color = Color.Transparent,
                                            modifier = Modifier
                                                .width(142.dp)
                                                .pixelBevelBorder(
                                                    fillColor = if (isSelected) McStoneElevated else McStonePanel,
                                                    outerColor = McObsidianInk,
                                                    highlightColor = if (isSelected) McXpLime else McBevelHighlight,
                                                    shadowColor = McBevelShadow,
                                                    pixelSize = 2.dp,
                                                    steppedCorners = true,
                                                    accentCornerColor = if (isSelected) McXpLime else null
                                                )
                                                .testTag("artist_album_card_${album.name.hashCode()}")
                                        ) {
                                            Column(modifier = Modifier.padding(8.dp)) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .aspectRatio(1f)
                                                        .pixelInsetSlot(fillColor = McStoneSlot, pixelSize = 1.5.dp)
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
                                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                    color = if (isSelected) McXpLime else McWoolWhite,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = buildString {
                                                        if (album.year.isNotBlank()) {
                                                            append(album.year)
                                                            append(" · ")
                                                        }
                                                        append("${album.tracks.size} ${if (album.tracks.size == 1) "song" else "songs"}")
                                                    },
                                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                                    color = McWoolWhite.copy(alpha = 0.65f),
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item(key = "artist_songs_header") {
                            Text(
                                text = selectedAlbumName ?: "Songs",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                            )
                        }

                        if (displayedTracks.isEmpty()) {
                            item(key = "artist_empty") {
                                Text(
                                    text = "No songs found for $artistName.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.68f),
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp)
                                )
                            }
                        } else {
                            itemsIndexed(displayedTracks, key = { idx, t -> "artist_${idx}_${t.id}" }) { _, track ->
                                TrackListRow(
                                    track = track,
                                    isCurrent = playbackState.currentTrack?.id == track.id,
                                    isPlaying = playbackState.isPlaying && playbackState.currentTrack?.id == track.id,
                                    isLiked = track.id in likedIds,
                                    isOfflineSaved = track.id in offlineIds,
                                    onPlay = { onPlayTrack(track, displayedTracks) },
                                    onToggleLike = { onToggleLike(track) },
                                    onAddToQueue = { onAddToQueue(track) },
                                    onAddToPlaylist = { onAddToPlaylist(track) },
                                    onToggleOffline = { onToggleOffline(track) },
                                    modifier = Modifier
                                        .padding(horizontal = 18.dp)
                                        .animateItem()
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
fun AlbumDetailScreen(
    album: AlbumSummary,
    tracksState: ShelfState,
    playbackState: PlaybackState,
    likedIds: Set<String>,
    offlineIds: Set<String>,
    albumDownloadProgress: Map<String, Pair<Int, Int>>,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onToggleLike: (Track) -> Unit,
    onAddToQueue: (Track) -> Unit,
    onAddToPlaylist: (Track) -> Unit,
    onToggleOffline: (Track) -> Unit,
    onDownloadAlbum: (String, String, List<Track>) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val tracks = (tracksState as? ShelfState.Ready)?.tracks.orEmpty()
    val heroArtwork = remember(album.artworkUrl, tracks) {
        album.artworkUrl.ifBlank { tracks.firstOrNull { it.artworkUrl.isNotBlank() }?.artworkUrl.orEmpty() }
    }
    val albumKey = remember(album.id, album.name) { "album_${album.id.ifBlank { album.name.hashCode() }}" }
    val activeProgress = albumDownloadProgress[albumKey]
    val allSaved = tracks.isNotEmpty() && tracks.all { it.id in offlineIds }

    MinecraftWorldBackground(
        isPlaying = playbackState.isPlaying,
        modifier = modifier
            .fillMaxSize()
            .testTag("album_detail_screen")
    ) {
        val resolvedHero = remember(heroArtwork) { resolveArtworkModel(heroArtwork) }
        if (resolvedHero != null) {
            AsyncImage(
                model = resolvedHero,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = 0.26f
                        scaleX = 1.14f
                        scaleY = 1.14f
                    }
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.00f to McObsidianInk.copy(alpha = 0.52f),
                        0.42f to Color(0xFF0E1310).copy(alpha = 0.82f),
                        1.00f to McObsidianInk.copy(alpha = 0.96f)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("album_detail_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }

                Text(
                    text = "ALBUM",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 1.8.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = MonoFontFamily
                    ),
                    color = Color.White.copy(alpha = 0.72f)
                )

                Spacer(modifier = Modifier.size(48.dp))
            }

            LazyColumn(
                contentPadding = PaddingValues(bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item(key = "album_hero") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(172.dp)
                                .pixelBevelBorder(
                                    fillColor = McStonePanel,
                                    outerColor = McObsidianInk,
                                    highlightColor = McXpLime,
                                    shadowColor = McBevelShadow,
                                    pixelSize = 3.dp,
                                    steppedCorners = true,
                                    accentCornerColor = McDiamondCyan,
                                    pixelNotches = true
                                )
                                .padding(6.dp)
                        ) {
                            AlbumArtwork(
                                url = heroArtwork,
                                contentDescription = "${album.name} cover art",
                                cornerRadius = 0.dp,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = album.name,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = 23.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = McWoolWhite,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = album.artist.ifBlank { "Various Artists" },
                            style = MaterialTheme.typography.bodyMedium,
                            color = McDiamondCyan,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = buildString {
                                if (album.year.isNotBlank()) {
                                    append(album.year)
                                    append(" · ")
                                }
                                val count = if (tracks.isNotEmpty()) tracks.size else album.songCount
                                if (count > 0) {
                                    append("$count ${if (count == 1) "song" else "songs"}")
                                } else {
                                    append("Album")
                                }
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                            color = McXpLime
                        )

                        if (tracks.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                MinecraftBevelButton(
                                    onClick = { onPlayTrack(tracks.first(), tracks) },
                                    isAccent = true,
                                    fillColor = McGrassGreen,
                                    highlightColor = McGrassHighlight,
                                    shadowColor = McGrassShadow,
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("album_play_all_btn")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 18.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.PlayArrow,
                                            contentDescription = null,
                                            tint = McWoolWhite,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = "PLAY ALL",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontFamily = MonoFontFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = McWoolWhite
                                        )
                                    }
                                }

                                MinecraftBevelButton(
                                    onClick = {
                                        val shuffled = tracks.shuffled()
                                        onPlayTrack(shuffled.first(), shuffled)
                                    },
                                    fillColor = McStoneElevated,
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("album_shuffle_btn")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Shuffle,
                                            contentDescription = null,
                                            tint = McDiamondCyan,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "SHUFFLE",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontFamily = MonoFontFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = McWoolWhite
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            MinecraftBevelButton(
                                onClick = {
                                    if (activeProgress == null) {
                                        onDownloadAlbum(albumKey, album.name, tracks)
                                    }
                                },
                                fillColor = if (allSaved) McStoneSlot else McStoneElevated,
                                highlightColor = if (allSaved) McXpLime else McDiamondCyan,
                                shadowColor = McBevelShadow,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("album_download_all_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 20.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    when {
                                        activeProgress != null -> {
                                            CircularProgressIndicator(
                                                color = McDiamondCyan,
                                                strokeWidth = 2.dp,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "DOWNLOADING ${activeProgress.first}/${activeProgress.second}",
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontFamily = MonoFontFamily,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = McDiamondCyan
                                            )
                                        }
                                        allSaved -> {
                                            Icon(
                                                imageVector = Icons.Rounded.DownloadDone,
                                                contentDescription = null,
                                                tint = McXpLime,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = "ALBUM SAVED (+ LYRICS)",
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontFamily = MonoFontFamily,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = McXpLime
                                            )
                                        }
                                        else -> {
                                            Icon(
                                                imageVector = Icons.Rounded.Download,
                                                contentDescription = null,
                                                tint = McDiamondCyan,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = "SAVE ALBUM (48K)",
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontFamily = MonoFontFamily,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = McWoolWhite
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                when (tracksState) {
                    is ShelfState.Loading -> {
                        item(key = "album_loading") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 48.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = McXpLime, strokeWidth = 2.5.dp)
                            }
                        }
                    }

                    is ShelfState.Error -> {
                        item(key = "album_error") {
                            BlurGlassSurface(
                                cornerRadius = 0.dp,
                                tintAlpha = 0.94f,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = tracksState.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = McWoolWhite.copy(alpha = 0.85f),
                                        textAlign = TextAlign.Center
                                    )
                                    MinecraftBevelButton(
                                        onClick = onRetry,
                                        isAccent = true,
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 16.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(Icons.Rounded.Refresh, contentDescription = null, tint = McWoolWhite, modifier = Modifier.size(18.dp))
                                            Text("RETRY", style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily), color = McWoolWhite)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    is ShelfState.Ready -> {
                        if (tracks.isEmpty()) {
                            item(key = "album_empty") {
                                Text(
                                    text = "No songs found in this album.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.68f),
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp)
                                )
                            }
                        } else {
                            item(key = "album_tracklist_header") {
                                Text(
                                    text = "Tracklist",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                                )
                            }
                            itemsIndexed(tracks, key = { idx, t -> "album_${idx}_${t.id}" }) { _, track ->
                                TrackListRow(
                                    track = track,
                                    isCurrent = playbackState.currentTrack?.id == track.id,
                                    isPlaying = playbackState.isPlaying && playbackState.currentTrack?.id == track.id,
                                    isLiked = track.id in likedIds,
                                    isOfflineSaved = track.id in offlineIds,
                                    onPlay = { onPlayTrack(track, tracks) },
                                    onToggleLike = { onToggleLike(track) },
                                    onAddToQueue = { onAddToQueue(track) },
                                    onAddToPlaylist = { onAddToPlaylist(track) },
                                    onToggleOffline = { onToggleOffline(track) },
                                    modifier = Modifier
                                        .padding(horizontal = 18.dp)
                                        .animateItem()
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
