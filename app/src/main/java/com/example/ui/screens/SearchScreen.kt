package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.PlaybackState
import com.example.data.model.ShelfState
import com.example.data.model.Track
import com.example.ui.components.AlbumArtwork
import com.example.ui.components.MinecraftBevelButton
import com.example.ui.components.RetroEmptyState
import com.example.ui.components.TrackListRow
import com.example.ui.components.VoiceSearchOverlay
import com.example.ui.components.formatDurationSec
import com.example.ui.components.pixelBevelBorder
import com.example.ui.components.pixelInsetSlot
import com.example.ui.theme.LocalRetroPalette
import com.example.ui.theme.McBevelHighlight
import com.example.ui.theme.McBevelShadow
import com.example.ui.theme.McDiamondCyan
import com.example.ui.theme.McEmerald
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

private val QUICK_SEARCH_CHIPS = listOf(
    "Arijit Singh",
    "90s Bollywood",
    "Shreya Ghoshal",
    "A.R. Rahman",
    "Kishore Kumar",
    "Lofi Hindi",
    "Pritam",
    "Old Retro"
)

private data class BrowseCategory(
    val title: String,
    val query: String,
    val startColor: Color,
    val endColor: Color,
    val icon: ImageVector
)

private val BROWSE_CATEGORIES = listOf(
    BrowseCategory("Bollywood", "trending bollywood hits", Color(0xFF8B5CF6), Color(0xFFEC4899), Icons.Rounded.MusicNote),
    BrowseCategory("Lo-Fi", "hindi lofi chill", Color(0xFFD946EF), Color(0xFF6366F1), Icons.Rounded.Headphones),
    BrowseCategory("Chill", "hindi romantic chill", Color(0xFF06B6D4), Color(0xFF3B82F6), Icons.Rounded.GraphicEq),
    BrowseCategory("Workout", "bollywood gym workout", Color(0xFFF97316), Color(0xFFEF4444), Icons.Rounded.Whatshot),
    BrowseCategory("Acoustic", "hindi unplugged acoustic", Color(0xFFF59E0B), Color(0xFFEC4899), Icons.Rounded.QueueMusic),
    BrowseCategory("Late Night", "hindi late night songs", Color(0xFF4F46E5), Color(0xFF9333EA), Icons.Rounded.NightlightRound),
    BrowseCategory("Retro 90s", "90s bollywood classics", Color(0xFF6366F1), Color(0xFFEC4899), Icons.Rounded.MusicNote),
    BrowseCategory("Electronic", "bollywood remix dance", Color(0xFF7C3AED), Color(0xFF22D3EE), Icons.Rounded.GraphicEq)
)

private fun rankByExactMatch(query: String, tracks: List<Track>): Pair<Track?, List<Track>> {
    if (tracks.isEmpty()) return null to emptyList()
    val q = query.trim().lowercase()
    if (q.isEmpty()) return null to tracks
    val qTokens = q.split(Regex("\\s+")).filter { it.isNotBlank() }

    val scored = tracks.mapIndexed { index, track ->
        val title = track.title.trim().lowercase()
        val artist = track.artist.trim().lowercase()
        val album = track.album.trim().lowercase()

        val score = when {
            title == q -> 1000
            title.startsWith(q) -> 850
            title.contains(q) -> 700
            qTokens.isNotEmpty() && qTokens.all { title.contains(it) } -> 600
            artist == q -> 500
            artist.startsWith(q) -> 420
            artist.contains(q) -> 320
            album.contains(q) -> 240
            qTokens.any { title.contains(it) || artist.contains(it) } -> 140
            else -> 0
        }
        Triple(track, score, index)
    }.sortedWith(compareByDescending<Triple<Track, Int, Int>> { it.second }.thenBy { it.third })

    val top = scored.first().first
    val rest = scored.drop(1).map { it.first }
    return top to rest
}

@Composable
fun SearchScreen(
    query: String,
    searchState: ShelfState,
    isSearching: Boolean,
    playbackState: PlaybackState,
    likedIds: Set<String>,
    offlineIds: Set<String>,
    onQueryChange: (String) -> Unit,
    onQuickChipClick: (String) -> Unit,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onToggleLike: (Track) -> Unit,
    onAddToQueue: (Track) -> Unit,
    onAddToPlaylist: (Track) -> Unit,
    onToggleOffline: (Track) -> Unit,
    bottomPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val palette = LocalRetroPalette.current
    val context = LocalContext.current
    val currentId = playbackState.currentTrack?.id
    val unavailableMsg = stringResource(R.string.search_voice_unavailable)
    val retryMsg = stringResource(R.string.search_voice_retry)
    val promptMsg = stringResource(R.string.search_voice_prompt)

    var isListening by remember { mutableStateOf(false) }
    var voiceRms by remember { mutableFloatStateOf(0f) }
    var voicePartial by remember { mutableStateOf("") }
    var voiceNotice by remember { mutableStateOf<String?>(null) }

    val recognizer = remember(context) {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            runCatching { SpeechRecognizer.createSpeechRecognizer(context) }.getOrNull()
        } else {
            null
        }
    }

    val stopListening: () -> Unit = {
        isListening = false
        voiceRms = 0f
        voicePartial = ""
        runCatching { recognizer?.stopListening() }
        runCatching { recognizer?.cancel() }
    }

    DisposableEffect(recognizer) {
        val listener = object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                isListening = true
                voiceNotice = null
            }

            override fun onBeginningOfSpeech() = Unit

            override fun onRmsChanged(rmsdB: Float) {
                voiceRms = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
            }

            override fun onBufferReceived(buffer: ByteArray?) = Unit
            override fun onEndOfSpeech() = Unit

            override fun onError(error: Int) {
                isListening = false
                voiceRms = 0f
                voicePartial = ""
                if (error == SpeechRecognizer.ERROR_NO_MATCH || error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT) {
                    voiceNotice = retryMsg
                }
            }

            override fun onResults(results: Bundle?) {
                isListening = false
                voiceRms = 0f
                voicePartial = ""
                val spoken = results
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    ?.trim()
                if (!spoken.isNullOrEmpty()) {
                    voiceNotice = null
                    onQuickChipClick(spoken)
                } else {
                    voiceNotice = retryMsg
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val spoken = partialResults
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    ?.trim()
                if (!spoken.isNullOrEmpty()) {
                    voicePartial = spoken
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) = Unit
        }
        recognizer?.setRecognitionListener(listener)
        onDispose {
            runCatching { recognizer?.destroy() }
        }
    }

    BackHandler(enabled = isListening) {
        stopListening()
    }

    val systemVoiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
            if (!spoken.isNullOrEmpty()) {
                voiceNotice = null
                onQuickChipClick(spoken)
            }
        }
    }

    val launchSystemVoice: () -> Unit = {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PROMPT, promptMsg)
        }
        runCatching { systemVoiceLauncher.launch(intent) }
            .onFailure { voiceNotice = unavailableMsg }
    }

    val startInAppListening: () -> Unit = {
        voiceNotice = null
        if (recognizer != null) {
            voicePartial = ""
            voiceRms = 0.08f
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }
            val started = runCatching {
                recognizer.startListening(intent)
                true
            }.getOrDefault(false)
            if (started) {
                isListening = true
            } else {
                launchSystemVoice()
            }
        } else {
            launchSystemVoice()
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startInAppListening()
        } else {
            launchSystemVoice()
        }
    }

    val onVoiceClick: () -> Unit = {
        if (isListening) {
            stopListening()
        } else {
            val hasAudioPerm = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (hasAudioPerm) {
                startInAppListening()
            } else {
                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 12.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.nav_search),
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.6).sp
                    ),
                    color = palette.onSurface
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Recessed Minecraft Anvil-style Rectangular Search Input
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = {
                    Text(
                        text = stringResource(R.string.search_hint),
                        color = palette.mutedInk
                    )
                },
                leadingIcon = {
                    if (isSearching) {
                        CircularProgressIndicator(
                            color = McXpLime,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search",
                            tint = McXpLime
                        )
                    }
                },
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (query.isNotBlank()) {
                            IconButton(
                                onClick = {
                                    voiceNotice = null
                                    onQueryChange("")
                                },
                                modifier = Modifier.testTag("search_clear_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear search",
                                    tint = McWoolWhite
                                )
                            }
                        }
                        IconButton(
                            onClick = onVoiceClick,
                            modifier = Modifier.testTag("search_voice_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Mic,
                                contentDescription = stringResource(R.string.search_voice_cd),
                                tint = if (isListening) McRedstoneRed else McXpLime
                            )
                        }
                    }
                },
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
                    .testTag("search_input")
            )

            if (!voiceNotice.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = voiceNotice.orEmpty(),
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                    color = palette.secondaryAccent,
                    modifier = Modifier.testTag("search_voice_notice")
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(QUICK_SEARCH_CHIPS) { chip ->
                val selected = query.equals(chip, ignoreCase = true)
                FilterChip(
                    selected = selected,
                    onClick = { onQuickChipClick(chip) },
                    label = {
                        Text(
                            text = chip.uppercase(),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = MonoFontFamily,
                                fontSize = 11.sp
                            )
                        )
                    },
                    shape = RectangleShape,
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = McStonePanel,
                        labelColor = McWoolWhite.copy(alpha = 0.88f),
                        selectedContainerColor = McGrassGreen,
                        selectedLabelColor = McWoolWhite
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = McBevelHighlight,
                        selectedBorderColor = McGrassHighlight,
                        borderWidth = 2.dp,
                        selectedBorderWidth = 2.dp
                    ),
                    modifier = Modifier.testTag("quick_chip_${chip.lowercase().replace(" ", "_")}")
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        when {
            query.isBlank() -> {
                Text(
                    text = stringResource(R.string.section_browse_all),
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(
                        start = 18.dp,
                        end = 18.dp,
                        top = 4.dp,
                        bottom = bottomPadding.calculateBottomPadding() + 28.dp
                    ),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("browse_all_grid")
                ) {
                    items(BROWSE_CATEGORIES, key = { it.title }) { category ->
                        BrowseCategoryTile(
                            category = category,
                            onClick = { onQuickChipClick(category.query) }
                        )
                    }
                }
            }

            isSearching && (searchState as? ShelfState.Ready)?.tracks.isNullOrEmpty() -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = palette.accent, strokeWidth = 2.5.dp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Searching catalog…",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.mutedInk
                    )
                }
            }

            searchState is ShelfState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                        .pixelBevelBorder(
                            fillColor = McStonePanel,
                            outerColor = McObsidianInk,
                            highlightColor = McRedstoneRed,
                            shadowColor = McBevelShadow,
                            pixelSize = 2.dp,
                            steppedCorners = true
                        )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Search error",
                            style = MaterialTheme.typography.titleMedium,
                            color = McWoolWhite
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = searchState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.mutedInk
                        )
                    }
                }
            }

            searchState is ShelfState.Ready -> {
                if (searchState.tracks.isEmpty()) {
                    RetroEmptyState(
                        title = "No matching tracks",
                        subtitle = "Try a different song title, singer, or Bollywood film name."
                    )
                } else {
                    val (topMatch, otherTracks) = remember(query, searchState.tracks) {
                        rankByExactMatch(query, searchState.tracks)
                    }
                    val orderedAll = remember(topMatch, otherTracks) {
                        if (topMatch != null) listOf(topMatch) + otherTracks else otherTracks
                    }
                    val isExactTitleMatch = topMatch != null &&
                        topMatch.title.trim().equals(query.trim(), ignoreCase = true)

                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = 18.dp,
                            end = 18.dp,
                            top = 4.dp,
                            bottom = bottomPadding.calculateBottomPadding() + 24.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("search_results_list")
                    ) {
                        if (topMatch != null) {
                            item(key = "top_match_${topMatch.id}") {
                                TopMatchHeroCard(
                                    track = topMatch,
                                    badgeLabel = if (isExactTitleMatch) "EXACT MATCH" else "TOP MATCH",
                                    isLiked = topMatch.id in likedIds,
                                    onPlay = { onPlayTrack(topMatch, orderedAll) },
                                    onToggleLike = { onToggleLike(topMatch) }
                                )
                            }
                        }

                        if (otherTracks.isNotEmpty()) {
                            item {
                                Text(
                                    text = "More Results",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.mutedInk,
                                    modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                                )
                            }
                            items(otherTracks, key = { "sr_${it.id}" }) { track ->
                                TrackListRow(
                                    track = track,
                                    isCurrent = track.id == currentId,
                                    isPlaying = playbackState.isPlaying,
                                    isLiked = track.id in likedIds,
                                    isOfflineSaved = track.id in offlineIds,
                                    onPlay = { onPlayTrack(track, orderedAll) },
                                    onToggleLike = { onToggleLike(track) },
                                    onAddToQueue = { onAddToQueue(track) },
                                    onAddToPlaylist = { onAddToPlaylist(track) },
                                    onToggleOffline = { onToggleOffline(track) }
                                )
                            }
                        }
                    }
                }
            }
        }
        }

        AnimatedVisibility(
            visible = isListening,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            VoiceSearchOverlay(
                rmsLevel = voiceRms,
                partialText = voicePartial,
                onCancel = stopListening
            )
        }
    }
}

@Composable
private fun BrowseCategoryTile(
    category: BrowseCategory,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1.48f)
            .pixelBevelBorder(
                fillColor = category.startColor.copy(alpha = 0.42f),
                outerColor = McObsidianInk,
                highlightColor = category.startColor.copy(alpha = 0.92f),
                shadowColor = McObsidianInk.copy(alpha = 0.92f),
                pixelSize = 3.dp,
                steppedCorners = true,
                accentCornerColor = category.endColor
            )
            .background(
                Brush.linearGradient(
                    listOf(
                        category.startColor.copy(alpha = 0.55f),
                        category.endColor.copy(alpha = 0.35f),
                        McStoneSlot.copy(alpha = 0.85f)
                    )
                ),
                shape = RectangleShape
            )
            .clickable(onClick = onClick)
            .testTag("browse_tile_${category.title.lowercase().replace(" ", "_")}")
    ) {
        Icon(
            imageVector = category.icon,
            contentDescription = null,
            tint = McWoolWhite.copy(alpha = 0.24f),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(10.dp)
                .size(44.dp)
        )

        Text(
            text = category.title.uppercase(),
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            ),
            color = McWoolWhite,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 12.dp)
        )
    }
}

@Composable
private fun TopMatchHeroCard(
    track: Track,
    badgeLabel: String,
    isLiked: Boolean,
    onPlay: () -> Unit,
    onToggleLike: () -> Unit
) {
    val palette = LocalRetroPalette.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .pixelBevelBorder(
                fillColor = McStonePanel,
                outerColor = McObsidianInk,
                highlightColor = McBevelHighlight,
                shadowColor = McBevelShadow,
                pixelSize = 3.dp,
                steppedCorners = true,
                accentCornerColor = McEmerald,
                pixelNotches = true
            )
            .clickable(onClick = onPlay)
            .testTag("search_top_match_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = badgeLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = McDiamondCyan
                    )
                    if (track.durationSec > 0) {
                        Text(
                            text = formatDurationSec(track.durationSec),
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                            color = palette.mutedInk
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .pixelInsetSlot(fillColor = McStoneSlot, pixelSize = 2.dp)
                    ) {
                        AlbumArtwork(
                            url = track.artworkUrl,
                            contentDescription = track.title,
                            cornerRadius = 0.dp,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = track.title,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontSize = 22.sp,
                                lineHeight = 26.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = McWoolWhite,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = track.displayArtist,
                            style = MaterialTheme.typography.titleSmall,
                            color = McXpLime,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (track.displayAlbum.isNotBlank()) {
                            Text(
                                text = track.displayAlbum,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.mutedInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MinecraftBevelButton(
                        onClick = onToggleLike,
                        fillColor = if (isLiked) McRedstoneRed.copy(alpha = 0.25f) else McStoneElevated,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = if (isLiked) "Unlike" else "Like",
                            tint = if (isLiked) McRedstoneRed else McWoolWhite
                        )
                    }

                    MinecraftBevelButton(
                        onClick = onPlay,
                        isAccent = true,
                        fillColor = McGrassGreen,
                        highlightColor = McGrassHighlight,
                        shadowColor = McGrassShadow,
                        modifier = Modifier.height(48.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Play top match",
                                tint = McWoolWhite,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "PLAY NOW",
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
