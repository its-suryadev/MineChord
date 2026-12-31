package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.example.ui.components.FrostedGlassPanel
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.LibraryTab
import com.example.data.model.PlaybackState
import com.example.data.model.PlaylistSummary
import com.example.data.model.Track
import com.example.ui.components.AlbumArtwork
import com.example.ui.components.MinecraftBevelButton
import com.example.ui.components.RetroBadge
import com.example.ui.components.RetroEmptyState
import com.example.ui.components.TrackListRow
import com.example.ui.components.formatFileSize
import com.example.ui.components.pixelBevelBorder
import com.example.ui.components.pixelInsetSlot
import com.example.ui.theme.LocalRetroPalette
import com.example.ui.theme.McBevelHighlight
import com.example.ui.theme.McBevelHighlightBright
import com.example.ui.theme.McBevelShadow
import com.example.ui.theme.McDiamondCyan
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

@Composable
fun LibraryScreen(
    activeTab: LibraryTab,
    likedTracks: List<Track>,
    playlists: List<PlaylistSummary>,
    selectedPlaylistId: Long?,
    selectedPlaylistTracks: List<Track>,
    offlineTracks: List<Track>,
    recentTracks: List<Track>,
    offlineTotalBytes: Long,
    playbackState: PlaybackState,
    likedIds: Set<String>,
    offlineIds: Set<String>,
    onSelectTab: (LibraryTab) -> Unit,
    onCreatePlaylist: (String) -> Unit,
    onDeletePlaylist: (Long) -> Unit,
    onSelectPlaylist: (Long?) -> Unit,
    onRemoveFromPlaylist: (Long, String) -> Unit,
    onClearHistory: () -> Unit,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onToggleLike: (Track) -> Unit,
    onAddToQueue: (Track) -> Unit,
    onAddToPlaylist: (Track) -> Unit,
    onToggleOffline: (Track) -> Unit,
    onOpenSettings: () -> Unit = {},
    bottomPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val palette = LocalRetroPalette.current
    val currentId = playbackState.currentTrack?.id
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    var showCreateDialog by remember { mutableStateOf(false) }
    var newPlaylistName by remember { mutableStateOf("") }
    val dismissCreateDialog: () -> Unit = {
        focusManager.clearFocus()
        keyboardController?.hide()
        showCreateDialog = false
    }

    if (selectedPlaylistId != null && activeTab == LibraryTab.PLAYLISTS) {
        BackHandler { onSelectPlaylist(null) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(top = 12.dp)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.nav_library),
                style = MaterialTheme.typography.headlineLarge,
                color = palette.onSurface
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MinecraftBevelButton(
                    onClick = onOpenSettings,
                    fillColor = McStoneElevated,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("library_settings_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = stringResource(R.string.nav_settings),
                        tint = McWoolWhite,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Individual Minecraft Inventory/Chest Box Bars for every Library section (2x2 grid)
        val libraryBoxes = listOf(
            LibraryBoxItem(
                tab = LibraryTab.LIKED,
                label = stringResource(R.string.library_liked),
                subtitle = if (likedTracks.size == 1) "1 song" else "${likedTracks.size} songs",
                icon = Icons.Rounded.Favorite,
                accentColor = McRedstoneRed
            ),
            LibraryBoxItem(
                tab = LibraryTab.PLAYLISTS,
                label = stringResource(R.string.library_playlists),
                subtitle = if (playlists.size == 1) "1 playlist" else "${playlists.size} playlists",
                icon = Icons.Rounded.LibraryMusic,
                accentColor = McGrassGreen
            ),
            LibraryBoxItem(
                tab = LibraryTab.OFFLINE,
                label = stringResource(R.string.library_offline),
                subtitle = if (offlineTracks.size == 1) "1 saved" else "${offlineTracks.size} saved",
                icon = Icons.Rounded.DownloadDone,
                accentColor = McDiamondCyan
            ),
            LibraryBoxItem(
                tab = LibraryTab.HISTORY,
                label = stringResource(R.string.library_history),
                subtitle = if (recentTracks.size == 1) "1 played" else "${recentTracks.size} played",
                icon = Icons.Rounded.History,
                accentColor = McGoldYellow
            )
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            libraryBoxes.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { item ->
                        LibraryBoxBar(
                            item = item,
                            selected = activeTab == item.tab,
                            onClick = {
                                onSelectTab(item.tab)
                                if (item.tab != LibraryTab.PLAYLISTS) onSelectPlaylist(null)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        AnimatedContent(
            targetState = activeTab,
            transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) },
            label = "library_section_transition",
            modifier = Modifier.weight(1f)
        ) { currentTab ->
        when (currentTab) {
            LibraryTab.LIKED -> {
                if (likedTracks.isEmpty()) {
                    RetroEmptyState(
                        title = "No Liked Songs Yet",
                        subtitle = "Tap the heart icon on any track to keep your favorites right here."
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            bottom = bottomPadding.calculateBottomPadding() + 20.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(bottom = 4.dp)
                            ) {
                                Icon(Icons.Rounded.Favorite, null, tint = palette.secondaryAccent, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "${likedTracks.size} saved favorites",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.mutedInk
                                )
                            }
                        }
                        items(likedTracks, key = { "liked_${it.id}" }) { track ->
                            TrackListRow(
                                track = track,
                                isCurrent = track.id == currentId,
                                isPlaying = playbackState.isPlaying,
                                isLiked = true,
                                isOfflineSaved = track.id in offlineIds,
                                onPlay = { onPlayTrack(track, likedTracks) },
                                onToggleLike = { onToggleLike(track) },
                                onAddToQueue = { onAddToQueue(track) },
                                onAddToPlaylist = { onAddToPlaylist(track) },
                                onToggleOffline = { onToggleOffline(track) },
                                modifier = Modifier.animateItem()
                            )
                        }
                    }
                }
            }

            LibraryTab.PLAYLISTS -> {
                val selectedSummary = playlists.firstOrNull { it.id == selectedPlaylistId }
                if (selectedSummary != null) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { onSelectPlaylist(null) },
                                modifier = Modifier.testTag("playlist_back_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back to playlists",
                                    tint = palette.onSurface
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = selectedSummary.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = palette.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${selectedPlaylistTracks.size} tracks",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.mutedInk
                                )
                            }
                            IconButton(
                                onClick = { onDeletePlaylist(selectedSummary.id) },
                                modifier = Modifier.testTag("playlist_delete_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete playlist",
                                    tint = palette.secondaryAccent
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        if (selectedPlaylistTracks.isEmpty()) {
                            RetroEmptyState(
                                title = "Playlist is Empty",
                                subtitle = "Use the menu on any song to add it to \"${selectedSummary.name}\"."
                            )
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(
                                    start = 16.dp,
                                    end = 16.dp,
                                    bottom = bottomPadding.calculateBottomPadding() + 20.dp
                                ),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(selectedPlaylistTracks, key = { "pl_${selectedSummary.id}_${it.id}" }) { track ->
                                    TrackListRow(
                                        track = track,
                                        isCurrent = track.id == currentId,
                                        isPlaying = playbackState.isPlaying,
                                        isLiked = track.id in likedIds,
                                        isOfflineSaved = track.id in offlineIds,
                                        onPlay = { onPlayTrack(track, selectedPlaylistTracks) },
                                        onToggleLike = { onToggleLike(track) },
                                        onAddToQueue = { onAddToQueue(track) },
                                        onAddToPlaylist = { onAddToPlaylist(track) },
                                        onToggleOffline = { onToggleOffline(track) },
                                        onRemove = { onRemoveFromPlaylist(selectedSummary.id, track.id) },
                                        removeLabel = "Remove from Playlist"
                                    )
                                }
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            bottom = bottomPadding.calculateBottomPadding() + 20.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item {
                            MinecraftBevelButton(
                                onClick = {
                                    newPlaylistName = ""
                                    showCreateDialog = true
                                },
                                isAccent = true,
                                fillColor = McGrassGreen,
                                highlightColor = McGrassHighlight,
                                shadowColor = McGrassShadow,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("create_playlist_btn")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.Add, null, tint = McWoolWhite, modifier = Modifier.size(18.dp))
                                    Text(
                                        stringResource(R.string.new_playlist).uppercase(),
                                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
                                        color = McWoolWhite
                                    )
                                }
                            }
                        }

                        if (playlists.isEmpty()) {
                            item {
                                RetroEmptyState(
                                    title = "No Mixtapes Yet",
                                    subtitle = "Create a custom playlist to curate late-night Bollywood sessions."
                                )
                            }
                        } else {
                            items(playlists, key = { "playlist_${it.id}" }) { playlist ->
                                Surface(
                                    onClick = { onSelectPlaylist(playlist.id) },
                                    color = McStonePanel,
                                    shape = RectangleShape,
                                    border = BorderStroke(2.dp, McObsidianInk),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .pixelBevelBorder(
                                            fillColor = McStonePanel,
                                            outerColor = McObsidianInk,
                                            highlightColor = McBevelHighlight,
                                            shadowColor = McBevelShadow,
                                            pixelSize = 2.dp,
                                            steppedCorners = true
                                        )
                                        .testTag("playlist_card_${playlist.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(modifier = Modifier.size(56.dp).pixelInsetSlot(McStoneSlot, 1.5.dp)) {
                                            AlbumArtwork(
                                                url = playlist.coverUrl,
                                                contentDescription = playlist.name,
                                                cornerRadius = 0.dp,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = playlist.name,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = palette.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.height(3.dp))
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.LibraryMusic,
                                                    contentDescription = null,
                                                    tint = palette.accent,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Text(
                                                    text = "${playlist.trackCount} tracks",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = palette.mutedInk
                                                )
                                            }
                                        }
                                        IconButton(
                                            onClick = { onDeletePlaylist(playlist.id) },
                                            modifier = Modifier.testTag("delete_playlist_${playlist.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = "Delete playlist",
                                                tint = palette.mutedInk
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            LibraryTab.OFFLINE -> {
                if (offlineTracks.isEmpty()) {
                    RetroEmptyState(
                        title = "No Offline Audio",
                        subtitle = "Save streaming tracks offline from Now Playing to listen without internet."
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            bottom = bottomPadding.calculateBottomPadding() + 20.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 4.dp)
                                    .pixelBevelBorder(
                                        fillColor = McStonePanel,
                                        outerColor = McObsidianInk,
                                        highlightColor = McDiamondCyan,
                                        shadowColor = McBevelShadow,
                                        pixelSize = 2.dp,
                                        steppedCorners = true
                                    )
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DownloadDone,
                                            contentDescription = null,
                                            tint = palette.secondaryAccent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "${offlineTracks.size} offline files",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = palette.onSurface
                                        )
                                    }
                                    RetroBadge(label = formatFileSize(offlineTotalBytes), useSecondary = true)
                                }
                            }
                        }
                        items(offlineTracks, key = { "offline_${it.id}" }) { track ->
                            TrackListRow(
                                track = track,
                                isCurrent = track.id == currentId,
                                isPlaying = playbackState.isPlaying,
                                isLiked = track.id in likedIds,
                                isOfflineSaved = true,
                                onPlay = { onPlayTrack(track, offlineTracks) },
                                onToggleLike = { onToggleLike(track) },
                                onAddToQueue = { onAddToQueue(track) },
                                onAddToPlaylist = { onAddToPlaylist(track) },
                                onToggleOffline = { onToggleOffline(track) },
                                modifier = Modifier.animateItem()
                            )
                        }
                    }
                }
            }

            LibraryTab.HISTORY -> {
                val totalSec = remember(recentTracks) { recentTracks.sumOf { it.durationSec.coerceAtLeast(0) } }
                val totalTimeLabel = remember(totalSec) {
                    val mins = totalSec / 60
                    val hrs = mins / 60
                    val remMins = mins % 60
                    when {
                        totalSec <= 0 -> "0m"
                        hrs > 0 -> "${hrs}h ${remMins}m"
                        else -> "${mins.coerceAtLeast(1)}m"
                    }
                }
                val topArtist = remember(recentTracks, likedTracks) {
                    val combined = recentTracks + likedTracks
                    combined
                        .map { it.displayArtist.substringBefore(",").trim() }
                        .filter { it.isNotBlank() && it != "Unknown Artist" }
                        .groupingBy { it }
                        .eachCount()
                        .maxByOrNull { it.value }
                        ?.key ?: "—"
                }

                LazyColumn(
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        bottom = bottomPadding.calculateBottomPadding() + 20.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("library_history_list")
                ) {
                    item(key = "stats_card") {
                        FrostedGlassPanel(
                            cornerRadius = 0.dp,
                            fillAlpha = 0.96f,
                            borderAlpha = 1f,
                            borderWidth = 2.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateItem()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .pixelInsetSlot(fillColor = McStoneSlot, pixelSize = 1.5.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.AutoGraph,
                                                contentDescription = null,
                                                tint = McXpLime,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Text(
                                            text = stringResource(R.string.section_listening_stats),
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = McWoolWhite
                                        )
                                    }
                                    if (recentTracks.isNotEmpty()) {
                                        TextButton(
                                            onClick = onClearHistory,
                                            modifier = Modifier.testTag("history_clear_btn")
                                        ) {
                                            Text("CLEAR", color = McRedstoneRed, style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily))
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    StatTile(
                                        label = "Played",
                                        value = "${recentTracks.size}",
                                        accentColor = McXpLime,
                                        modifier = Modifier.weight(1f)
                                    )
                                    StatTile(
                                        label = "Time",
                                        value = totalTimeLabel,
                                        accentColor = McDiamondCyan,
                                        modifier = Modifier.weight(1f)
                                    )
                                    StatTile(
                                        label = "Liked",
                                        value = "${likedTracks.size}",
                                        accentColor = McRedstoneRed,
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Schedule,
                                        contentDescription = null,
                                        tint = Color.White.copy(alpha = 0.56f),
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "Top Artist: ",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.60f)
                                    )
                                    Text(
                                        text = topArtist,
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    item(key = "history_header") {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                        ) {
                            Icon(Icons.Rounded.History, null, tint = Color.White.copy(alpha = 0.72f), modifier = Modifier.size(16.dp))
                            Text(
                                text = "Recently Played History",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }

                    if (recentTracks.isEmpty()) {
                        item(key = "history_empty") {
                            RetroEmptyState(
                                title = "No Listening History",
                                subtitle = "Play any track on MineChord and your song stats and history will appear here."
                            )
                        }
                    } else {
                        items(recentTracks, key = { "history_${it.id}" }) { track ->
                            TrackListRow(
                                track = track,
                                isCurrent = track.id == currentId,
                                isPlaying = playbackState.isPlaying,
                                isLiked = track.id in likedIds,
                                isOfflineSaved = track.id in offlineIds,
                                onPlay = { onPlayTrack(track, recentTracks) },
                                onToggleLike = { onToggleLike(track) },
                                onAddToQueue = { onAddToQueue(track) },
                                onAddToPlaylist = { onAddToPlaylist(track) },
                                onToggleOffline = { onToggleOffline(track) },
                                modifier = Modifier.animateItem()
                            )
                        }
                    }
                }
            }
        }
        }
    }

    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = dismissCreateDialog,
            shape = RectangleShape,
            containerColor = McStonePanel,
            title = {
                Text(stringResource(R.string.new_playlist).uppercase(), color = McWoolWhite, style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily))
            },
            text = {
                OutlinedTextField(
                    value = newPlaylistName,
                    onValueChange = { newPlaylistName = it },
                    placeholder = { Text("e.g. Monsoon 90s Mixtape", color = palette.mutedInk) },
                    singleLine = true,
                    shape = RectangleShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = McStoneSlot,
                        unfocusedContainerColor = McStoneSlot,
                        focusedBorderColor = McGrassGreen,
                        unfocusedBorderColor = McBevelHighlight,
                        focusedTextColor = McWoolWhite,
                        unfocusedTextColor = McWoolWhite,
                        cursorColor = McXpLime
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("playlist_name_input")
                )
            },
            confirmButton = {
                MinecraftBevelButton(
                    onClick = {
                        if (newPlaylistName.isNotBlank()) {
                            onCreatePlaylist(newPlaylistName)
                            dismissCreateDialog()
                        }
                    },
                    isAccent = true,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("confirm_create_playlist_btn")
                ) {
                    Text(
                        "CREATE",
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
                        color = McWoolWhite,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = dismissCreateDialog) {
                    Text("CANCEL", color = palette.mutedInk, style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily))
                }
            }
        )
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.pixelInsetSlot(fillColor = McStoneSlot, pixelSize = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                color = McWoolWhite.copy(alpha = 0.72f),
                maxLines = 1
            )
        }
    }
}

private data class LibraryBoxItem(
    val tab: LibraryTab,
    val label: String,
    val subtitle: String,
    val icon: ImageVector,
    val accentColor: Color
)

@Composable
private fun LibraryBoxBar(
    item: LibraryBoxItem,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.02f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = 380f
        ),
        label = "library_box_scale_${item.tab.name}"
    )
    val bgColor by animateColorAsState(
        targetValue = if (selected) McStoneElevated else McStonePanel,
        animationSpec = tween(160),
        label = "library_box_bg_${item.tab.name}"
    )
    val highlightColor by animateColorAsState(
        targetValue = if (selected) item.accentColor else McBevelHighlight,
        animationSpec = tween(160),
        label = "library_box_border_${item.tab.name}"
    )
    val iconBgColor by animateColorAsState(
        targetValue = if (selected) item.accentColor else McStoneSlot,
        animationSpec = tween(160),
        label = "library_box_icon_bg_${item.tab.name}"
    )
    val iconTint by animateColorAsState(
        targetValue = if (selected) McObsidianInk else item.accentColor,
        animationSpec = tween(160),
        label = "library_box_icon_tint_${item.tab.name}"
    )

    Surface(
        onClick = onClick,
        shape = RectangleShape,
        color = Color.Transparent,
        modifier = modifier
            .height(66.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .pixelBevelBorder(
                fillColor = bgColor,
                outerColor = McObsidianInk,
                highlightColor = highlightColor,
                shadowColor = McBevelShadow,
                pixelSize = 2.5.dp,
                steppedCorners = true,
                accentCornerColor = if (selected) item.accentColor else null
            )
            .testTag("library_tab_${item.tab.name.lowercase()}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .pixelInsetSlot(fillColor = iconBgColor, pixelSize = 1.5.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.label,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.label,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = McWoolWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                    color = if (selected) item.accentColor else McWoolWhite.copy(alpha = 0.65f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

