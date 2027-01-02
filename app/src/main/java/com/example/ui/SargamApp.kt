package com.example.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.DownloadStatus
import com.example.data.model.GlassBlurLevel
import com.example.data.model.MainTab
import com.example.data.model.PlaylistSummary
import com.example.data.model.Track
import com.example.ui.components.AlbumArtwork
import com.example.ui.components.MiniPlayerBar
import com.example.ui.screens.AlbumDetailScreen
import com.example.ui.screens.ArtistAlbumScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.MusicPreferencesScreen
import com.example.ui.screens.NowPlayingScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.util.lerp
import com.example.ui.components.AnimatedMeshBackground
import com.example.ui.components.BlurGlassSurface
import com.example.ui.components.MinecraftBevelButton
import com.example.ui.components.PixelBreakEvent
import com.example.ui.components.PixelBreakOverlay
import com.example.ui.components.brokenPixelOutline
import com.example.ui.components.pixelBevelBorder
import com.example.ui.theme.McBedrockBg
import com.example.ui.theme.McBevelHighlight
import com.example.ui.theme.McBevelShadow
import com.example.ui.theme.McConcreteMuted
import com.example.ui.theme.McDeepslateSurface
import com.example.ui.theme.McDiamondCyan
import com.example.ui.theme.McGoldYellow
import com.example.ui.theme.McGrassGreen
import com.example.ui.theme.McGrassHighlight
import com.example.ui.theme.McObsidianInk
import com.example.ui.theme.McStoneElevated
import com.example.ui.theme.McStonePanel
import com.example.ui.theme.McStoneSlot
import com.example.ui.theme.McWoolWhite
import com.example.ui.theme.McXpLime
import kotlinx.coroutines.launch
import kotlin.math.abs
import com.example.ui.theme.LocalRetroPalette
import com.example.ui.theme.SargamTheme
import com.example.ui.viewmodel.MainViewModel

private data class NavDestination(
    val tab: MainTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val NAV_DESTINATIONS = listOf(
    NavDestination(MainTab.HOME, R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home),
    NavDestination(MainTab.SEARCH, R.string.nav_search, Icons.Rounded.Search, Icons.Outlined.Search),
    NavDestination(MainTab.LIBRARY, R.string.nav_library, Icons.Rounded.LibraryMusic, Icons.Outlined.LibraryMusic)
)

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SargamApp(viewModel: MainViewModel) {
    val retroPalette by viewModel.retroPalette.collectAsStateWithLifecycle()
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val activeLibraryTab by viewModel.activeLibraryTab.collectAsStateWithLifecycle()
    val nowPlayingOpen by viewModel.nowPlayingOpen.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()

    val trendingShelf by viewModel.trendingShelf.collectAsStateWithLifecycle()
    val ninetiesShelf by viewModel.ninetiesShelf.collectAsStateWithLifecycle()
    val acousticShelf by viewModel.acousticShelf.collectAsStateWithLifecycle()
    val albumsShelf by viewModel.albumsShelf.collectAsStateWithLifecycle()
    val trendingAlbumsShelf by viewModel.trendingAlbumsShelf.collectAsStateWithLifecycle()

    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchState by viewModel.searchState.collectAsStateWithLifecycle()
    val isSearching by viewModel.isSearching.collectAsStateWithLifecycle()

    val likedTracks by viewModel.likedTracks.collectAsStateWithLifecycle()
    val likedIds by viewModel.likedIds.collectAsStateWithLifecycle()
    val recentTracks by viewModel.recentTracks.collectAsStateWithLifecycle()
    val offlineTracks by viewModel.offlineTracks.collectAsStateWithLifecycle()
    val offlineIds by viewModel.offlineIds.collectAsStateWithLifecycle()
    val offlineTotalBytes by viewModel.offlineTotalBytes.collectAsStateWithLifecycle()

    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val selectedPlaylistId by viewModel.selectedPlaylistId.collectAsStateWithLifecycle()
    val selectedPlaylistTracks by viewModel.selectedPlaylistTracks.collectAsStateWithLifecycle()

    val downloadStates by viewModel.downloadStates.collectAsStateWithLifecycle()
    val albumDownloadProgress by viewModel.albumDownloadProgress.collectAsStateWithLifecycle()
    val lyricsState by viewModel.lyricsState.collectAsStateWithLifecycle()

    val apiBaseUrl by viewModel.apiBaseUrl.collectAsStateWithLifecycle()
    val downloadQuality by viewModel.downloadQuality.collectAsStateWithLifecycle()
    val glassBlurLevel by viewModel.glassBlurLevel.collectAsStateWithLifecycle()
    val voiceChangerEnabled by viewModel.voiceChangerEnabled.collectAsStateWithLifecycle()
    val dynamicIslandEnabled by viewModel.dynamicIslandEnabled.collectAsStateWithLifecycle()
    val hasCompletedOnboarding by viewModel.hasCompletedOnboarding.collectAsStateWithLifecycle()
    val preferredLanguages by viewModel.preferredLanguages.collectAsStateWithLifecycle()
    val preferredCountry by viewModel.preferredCountry.collectAsStateWithLifecycle()
    val showPreferencesPicker by viewModel.showPreferencesPicker.collectAsStateWithLifecycle()
    val sleepTimerRemainingSec by viewModel.sleepTimerRemainingSec.collectAsStateWithLifecycle()
    val sleepTimerEndOfTrack by viewModel.sleepTimerEndOfTrack.collectAsStateWithLifecycle()
    val apiTestMessage by viewModel.apiTestMessage.collectAsStateWithLifecycle()
    val isTestingApi by viewModel.isTestingApi.collectAsStateWithLifecycle()
    val trackForPlaylist by viewModel.trackForPlaylistSheet.collectAsStateWithLifecycle()
    val selectedArtistName by viewModel.selectedArtistName.collectAsStateWithLifecycle()
    val artistShelfState by viewModel.artistShelfState.collectAsStateWithLifecycle()
    val selectedAlbum by viewModel.selectedAlbum.collectAsStateWithLifecycle()
    val albumTracksState by viewModel.albumTracksState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    // Request POST_NOTIFICATIONS on Android 13+ when playback starts for media notification controls
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { /* playback proceeds either way */ }

    var askedNotificationPermission by remember { mutableStateOf(false) }
    LaunchedEffect(playbackState.isPlaying) {
        if (playbackState.isPlaying && !askedNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                askedNotificationPermission = true
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    LaunchedEffect(playbackState.errorMessage) {
        val err = playbackState.errorMessage
        if (!err.isNullOrBlank()) {
            snackbarHostState.showSnackbar(err)
        }
    }

    SargamTheme(targetPalette = retroPalette) {
        val palette = LocalRetroPalette.current
        val density = LocalDensity.current
        val uiScope = rememberCoroutineScope()
        var pixelBreakEvent by remember { mutableStateOf<PixelBreakEvent?>(null) }
        var closedByBreak by remember { mutableStateOf(false) }

        // Continuous song bar <-> song card morph progress (0f = inside bar, 1f = full card)
        val playerExpandAnim = remember { Animatable(if (nowPlayingOpen) 1f else 0f) }
        var isDraggingPlayerSheet by remember { mutableStateOf(false) }
        var miniBarTopLeftInRoot by remember { mutableStateOf(Offset.Zero) }
        var miniBarSizePx by remember { mutableStateOf(IntSize.Zero) }

        LaunchedEffect(nowPlayingOpen, playbackState.currentTrack != null) {
            if (playbackState.currentTrack == null) {
                isDraggingPlayerSheet = false
                playerExpandAnim.snapTo(0f)
            } else if (!isDraggingPlayerSheet) {
                val target = if (nowPlayingOpen) 1f else 0f
                val spec = if (nowPlayingOpen) {
                    spring<Float>(dampingRatio = 0.86f, stiffness = 265f)
                } else {
                    spring<Float>(dampingRatio = 0.90f, stiffness = 285f)
                }
                playerExpandAnim.animateTo(target, spec)
            }
        }

        val showNowPlaying by remember {
            derivedStateOf { playerExpandAnim.value > 0.002f }
        }

        LaunchedEffect(playbackState.currentTrack?.id) {
            if (playbackState.currentTrack != null) {
                closedByBreak = false
            }
        }

        Box(modifier = Modifier.fillMaxSize().background(palette.primarySurface)) {
            var contentOriginInRoot by remember { mutableStateOf(Offset.Zero) }

            // Direct GPU compositing (skips redundant offscreen GraphicsLayer pass for smooth Android 9+ FPS)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .onGloballyPositioned { coords ->
                        contentOriginInRoot = coords.positionInRoot()
                    }
            ) {
                AnimatedMeshBackground(
                    isPlaying = playbackState.isPlaying && !nowPlayingOpen,
                    modifier = Modifier.fillMaxSize()
                ) {
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                    ) {
                        val useNavRail = maxWidth >= 700.dp
                        val miniPlayerReserve = if (playbackState.currentTrack != null) 82.dp else 0.dp
                        val contentBottomPadding = PaddingValues(
                            bottom = miniPlayerReserve + if (useNavRail) 12.dp else 94.dp
                        )

                        Row(modifier = Modifier.fillMaxSize()) {
                            if (useNavRail) {
                                NavigationRail(
                                    containerColor = palette.cardSurface,
                                    contentColor = palette.onSurface,
                                    modifier = Modifier.fillMaxHeight()
                                ) {
                                    Spacer(modifier = Modifier.height(16.dp))
                                    NAV_DESTINATIONS.forEach { dest ->
                                        val selected = activeTab == dest.tab
                                        NavigationRailItem(
                                            selected = selected,
                                            onClick = { viewModel.selectTab(dest.tab) },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                    contentDescription = stringResource(dest.labelRes)
                                                )
                                            },
                                            label = { Text(stringResource(dest.labelRes)) },
                                            colors = NavigationRailItemDefaults.colors(
                                                selectedIconColor = palette.onAccent,
                                                selectedTextColor = palette.accent,
                                                indicatorColor = palette.accent,
                                                unselectedIconColor = palette.mutedInk,
                                                unselectedTextColor = palette.mutedInk
                                            ),
                                            modifier = Modifier.testTag("nav_rail_${dest.tab.name.lowercase()}")
                                        )
                                    }
                                }
                            }

                            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                AnimatedContent(
                                    targetState = activeTab,
                                    transitionSpec = {
                                        (fadeIn(tween(210, easing = FastOutSlowInEasing)) +
                                            slideInVertically(
                                                initialOffsetY = { (it * 0.03f).toInt() },
                                                animationSpec = spring(dampingRatio = 0.88f, stiffness = 360f)
                                            )) togetherWith
                                            fadeOut(tween(130, easing = FastOutSlowInEasing))
                                    },
                                    label = "mainTabContent"
                                ) { tab ->
                            when (tab) {
                                MainTab.HOME -> {
                                    HomeScreen(
                                        trendingShelf = trendingShelf,
                                        ninetiesShelf = ninetiesShelf,
                                        acousticShelf = acousticShelf,
                                        recentTracks = recentTracks,
                                        playbackState = playbackState,
                                        lyricsState = lyricsState,
                                        likedIds = likedIds,
                                        offlineIds = offlineIds,
                                        onPlayTrack = { track, q -> viewModel.playTrack(track, q) },
                                        onTogglePlayPause = { viewModel.playerController.togglePlayPause() },
                                        onOpenNowPlaying = { viewModel.setNowPlayingOpen(true) },
                                        onOpenSearch = { viewModel.selectTab(MainTab.SEARCH) },
                                        onOpenSettings = { viewModel.selectTab(MainTab.SETTINGS) },
                                        onToggleLike = viewModel::toggleLike,
                                        onAddToQueue = viewModel::addToQueue,
                                        onAddToPlaylist = viewModel::openPlaylistPicker,
                                        onToggleOffline = viewModel::toggleOfflineDownload,
                                        onQuickSearch = viewModel::submitQuickSearch,
                                        onRetryShelves = viewModel::loadHomeShelves,
                                        bottomPadding = contentBottomPadding,
                                        albumsShelf = albumsShelf,
                                        trendingAlbumsShelf = trendingAlbumsShelf,
                                        albumDownloadProgress = albumDownloadProgress,
                                        preferredLanguages = preferredLanguages,
                                        preferredCountry = preferredCountry,
                                        onOpenAlbum = viewModel::openAlbum,
                                        onQuickDownloadAlbum = viewModel::quickDownloadAlbum,
                                        onOpenPreferences = viewModel::openPreferencesPicker
                                    )
                                }

                                MainTab.SEARCH -> {
                                    SearchScreen(
                                        query = searchQuery,
                                        searchState = searchState,
                                        isSearching = isSearching,
                                        playbackState = playbackState,
                                        likedIds = likedIds,
                                        offlineIds = offlineIds,
                                        onQueryChange = viewModel::onSearchQueryChanged,
                                        onQuickChipClick = viewModel::submitQuickSearch,
                                        onPlayTrack = { track, q -> viewModel.playTrack(track, q) },
                                        onToggleLike = viewModel::toggleLike,
                                        onAddToQueue = viewModel::addToQueue,
                                        onAddToPlaylist = viewModel::openPlaylistPicker,
                                        onToggleOffline = viewModel::toggleOfflineDownload,
                                        bottomPadding = contentBottomPadding
                                    )
                                }

                                MainTab.LIBRARY -> {
                                    LibraryScreen(
                                        activeTab = activeLibraryTab,
                                        likedTracks = likedTracks,
                                        playlists = playlists,
                                        selectedPlaylistId = selectedPlaylistId,
                                        selectedPlaylistTracks = selectedPlaylistTracks,
                                        offlineTracks = offlineTracks,
                                        recentTracks = recentTracks,
                                        offlineTotalBytes = offlineTotalBytes,
                                        playbackState = playbackState,
                                        likedIds = likedIds,
                                        offlineIds = offlineIds,
                                        onSelectTab = viewModel::selectLibraryTab,
                                        onCreatePlaylist = viewModel::createPlaylist,
                                        onDeletePlaylist = viewModel::deletePlaylist,
                                        onSelectPlaylist = viewModel::selectPlaylist,
                                        onRemoveFromPlaylist = viewModel::removeTrackFromPlaylist,
                                        onClearHistory = viewModel::clearRecents,
                                        onPlayTrack = { track, q -> viewModel.playTrack(track, q) },
                                        onToggleLike = viewModel::toggleLike,
                                        onAddToQueue = viewModel::addToQueue,
                                        onAddToPlaylist = viewModel::openPlaylistPicker,
                                        onToggleOffline = viewModel::toggleOfflineDownload,
                                        onOpenSettings = { viewModel.selectTab(MainTab.SETTINGS) },
                                        bottomPadding = contentBottomPadding
                                    )
                                }

                                MainTab.SETTINGS -> {
                                    SettingsScreen(
                                        apiBaseUrl = apiBaseUrl,
                                        apiTestMessage = apiTestMessage,
                                        isTestingApi = isTestingApi,
                                        offlineCount = offlineTracks.size,
                                        offlineTotalBytes = offlineTotalBytes,
                                        downloadQuality = downloadQuality,
                                        onSelectDownloadQuality = viewModel::setDownloadQuality,
                                        glassBlurLevel = glassBlurLevel,
                                        onSelectGlassBlurLevel = viewModel::setGlassBlurLevel,
                                        voiceChangerEnabled = voiceChangerEnabled,
                                        onToggleVoiceChanger = viewModel::setVoiceChangerEnabled,
                                        dynamicIslandEnabled = dynamicIslandEnabled,
                                        onToggleDynamicIsland = viewModel::setDynamicIslandEnabled,
                                        onSaveApiUrl = viewModel::saveApiBaseUrl,
                                        onResetApiUrl = viewModel::resetApiBaseUrl,
                                        onTestApiConnection = viewModel::testApiConnection,
                                        onClearOffline = viewModel::clearAllOffline,
                                        onClearRecents = viewModel::clearRecents,
                                        onBack = { viewModel.selectTab(MainTab.LIBRARY) },
                                        bottomPadding = contentBottomPadding,
                                        preferredLanguages = preferredLanguages,
                                        preferredCountry = preferredCountry,
                                        onOpenPreferences = viewModel::openPreferencesPicker
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

            // Floating Rectangular Minecraft Pixel Song Bar + Hotbar Navigation Dock
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                val useNavRail = maxWidth >= 700.dp
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(start = if (useNavRail) 80.dp else 0.dp)
                ) {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )

                    AnimatedVisibility(
                        visible = playbackState.currentTrack != null,
                        enter = slideInVertically(
                            initialOffsetY = { it },
                            animationSpec = spring(dampingRatio = 0.82f, stiffness = 340f)
                        ) + fadeIn(tween(180)),
                        exit = if (closedByBreak) {
                            ExitTransition.None
                        } else {
                            slideOutVertically(
                                targetOffsetY = { it },
                                animationSpec = tween(200, easing = FastOutSlowInEasing)
                            ) + fadeOut(tween(160))
                        }
                    ) {
                        MiniPlayerBar(
                            playbackState = playbackState,
                            lyricsState = lyricsState,
                            onOpenNowPlaying = {
                                isDraggingPlayerSheet = false
                                viewModel.setNowPlayingOpen(true)
                            },
                            onTogglePlayPause = { viewModel.playerController.togglePlayPause() },
                            onSkipNext = { viewModel.playerController.skipNext() },
                            onSkipPrevious = { viewModel.playerController.skipPrevious() },
                            onCloseMusic = viewModel::closePlayer,
                            onCloseWithBreak = { pos, w, h ->
                                closedByBreak = true
                                pixelBreakEvent = PixelBreakEvent(
                                    id = System.nanoTime(),
                                    topLeftInRoot = pos,
                                    widthPx = w,
                                    heightPx = h,
                                    panelColor = palette.cardSurface,
                                    elevatedColor = palette.elevatedSurface,
                                    highlightColor = palette.bevelHighlight,
                                    accentColor = palette.accent,
                                    secondaryColor = palette.secondaryAccent
                                )
                                viewModel.closePlayer()
                            },
                            onBarBoundsChanged = { pos, size ->
                                miniBarTopLeftInRoot = pos
                                miniBarSizePx = size
                            },
                            onExpandDragFraction = { frac ->
                                isDraggingPlayerSheet = true
                                uiScope.launch { playerExpandAnim.snapTo(frac.coerceIn(0f, 1f)) }
                            },
                            onExpandDragCancel = {
                                if (isDraggingPlayerSheet && !nowPlayingOpen) {
                                    isDraggingPlayerSheet = false
                                    uiScope.launch {
                                        playerExpandAnim.animateTo(
                                            0f,
                                            spring(dampingRatio = 0.88f, stiffness = 300f)
                                        )
                                    }
                                }
                            },
                            backdropLayer = null,
                            backdropOriginInRoot = contentOriginInRoot,
                            glassBlurLevel = glassBlurLevel,
                            modifier = Modifier
                                .padding(start = 12.dp, end = 12.dp, bottom = 8.dp)
                                .graphicsLayer {
                                    val p = playerExpandAnim.value.coerceIn(0f, 1f)
                                    val barAlpha = (1f - p * 1.85f).coerceIn(0f, 1f)
                                    val barScale = 1f - p * 0.035f
                                    alpha = barAlpha
                                    scaleX = barScale
                                    scaleY = barScale
                                }
                        )
                    }

                    if (!useNavRail) {
                        FloatingGlassNavDock(
                            activeTab = if (activeTab == MainTab.SETTINGS) MainTab.LIBRARY else activeTab,
                            onSelectTab = viewModel::selectTab,
                            backdropLayer = null,
                            backdropOriginInRoot = contentOriginInRoot,
                            glassBlurLevel = glassBlurLevel,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 12.dp, end = 12.dp, bottom = 12.dp)
                                .height(68.dp)
                                .graphicsLayer {
                                    val p = playerExpandAnim.value.coerceIn(0f, 1f)
                                    alpha = (1f - p * 1.4f).coerceIn(0f, 1f)
                                    translationY = p * with(density) { 26.dp.toPx() }
                                }
                        )
                    }
                }
            }

            // Root-level smooth pixel-break & float-down close animation overlay
            PixelBreakOverlay(
                event = pixelBreakEvent,
                onFinished = { pixelBreakEvent = null },
                modifier = Modifier.fillMaxSize()
            )

            // Full-Screen Now Playing Song Card morphing smoothly out of and back into MiniPlayerBar
            val currentTrackForPlayer = playbackState.currentTrack
            if (currentTrackForPlayer != null && showNowPlaying) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val rootWidthPx = with(density) { maxWidth.toPx() }
                    val rootHeightPx = with(density) { maxHeight.toPx() }
                    val fallbackMarginPx = with(density) { 12.dp.toPx() }
                    val fallbackBarHeightPx = with(density) { 68.dp.toPx() }
                    val fallbackBarTopPx = (rootHeightPx - with(density) { 156.dp.toPx() }).coerceAtLeast(0f)

                    val startLeft = if (miniBarSizePx.width > 0) miniBarTopLeftInRoot.x else fallbackMarginPx
                    val startTop = if (miniBarSizePx.height > 0) miniBarTopLeftInRoot.y else fallbackBarTopPx
                    val startRight = if (miniBarSizePx.width > 0) {
                        startLeft + miniBarSizePx.width
                    } else {
                        rootWidthPx - fallbackMarginPx
                    }
                    val startBottom = if (miniBarSizePx.height > 0) {
                        startTop + miniBarSizePx.height
                    } else {
                        startTop + fallbackBarHeightPx
                    }
                    val barCenterY = (startTop + startBottom) * 0.5f
                    val rootCenterY = rootHeightPx * 0.5f
                    val borderStrokePx = with(density) { 3.dp.toPx() }

                    // Soft dark scrim behind the rising song card (GPU-only alpha)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                alpha = 0.58f * playerExpandAnim.value.coerceIn(0f, 1f)
                            }
                            .background(McObsidianInk)
                    )

                    // Clipped morph container interpolating purely in draw phase (zero recomposition per frame)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .drawWithContent {
                                val p = playerExpandAnim.value.coerceIn(0f, 1f)
                                val rectLeft = lerp(startLeft, 0f, p)
                                val rectTop = lerp(startTop, 0f, p)
                                val rectRight = lerp(startRight, rootWidthPx, p)
                                val rectBottom = lerp(startBottom, rootHeightPx, p)
                                clipRect(
                                    left = rectLeft,
                                    top = rectTop,
                                    right = rectRight,
                                    bottom = rectBottom
                                ) {
                                    this@drawWithContent.drawContent()
                                }
                                if (p in 0.01f..0.985f) {
                                    val frameAlpha = ((1f - (p - 0.85f) / 0.135f)).coerceIn(0f, 1f)
                                    val rw = (rectRight - rectLeft).coerceAtLeast(0f)
                                    val rh = (rectBottom - rectTop).coerceAtLeast(0f)
                                    drawRect(
                                        color = palette.accentHighlight.copy(alpha = frameAlpha * 0.92f),
                                        topLeft = Offset(rectLeft, rectTop),
                                        size = Size(rw, rh),
                                        style = Stroke(width = borderStrokePx)
                                    )
                                }
                            }
                    ) {
                        NowPlayingScreen(
                            playbackState = playbackState,
                            lyricsState = lyricsState,
                            isLiked = currentTrackForPlayer.id in likedIds,
                            isOfflineSaved = currentTrackForPlayer.id in offlineIds,
                            downloadStatus = downloadStates[currentTrackForPlayer.id] ?: DownloadStatus.Idle,
                            downloadQuality = downloadQuality,
                            glassBlurLevel = glassBlurLevel,
                            sleepTimerRemainingSec = sleepTimerRemainingSec,
                            sleepTimerEndOfTrack = sleepTimerEndOfTrack,
                            onSetSleepTimerMinutes = viewModel::setSleepTimerMinutes,
                            onToggleSleepTimerEndOfTrack = viewModel::toggleSleepTimerEndOfTrack,
                            onAddToQueue = viewModel::addToQueue,
                            onDismiss = {
                                isDraggingPlayerSheet = false
                                viewModel.setNowPlayingOpen(false)
                            },
                            onOpenArtist = { artist -> viewModel.openArtistAlbum(artist) },
                            onTogglePlayPause = { viewModel.playerController.togglePlayPause() },
                            onSeekTo = { pos -> viewModel.playerController.seekTo(pos) },
                            onSkipPrevious = { viewModel.playerController.skipPrevious() },
                            onSkipNext = { viewModel.playerController.skipNext() },
                            onToggleShuffle = { viewModel.playerController.toggleShuffle() },
                            onCycleRepeat = { viewModel.playerController.cycleRepeatMode() },
                            onToggleLike = viewModel::toggleLike,
                            onAddToPlaylist = viewModel::openPlaylistPicker,
                            onToggleOffline = viewModel::toggleOfflineDownload,
                            onPlayQueueIndex = { idx -> viewModel.playerController.playFromQueueIndex(idx) },
                            onRemoveQueueIndex = { idx -> viewModel.playerController.removeFromQueue(idx) },
                            onCollapseDragFraction = { dragDownFrac ->
                                isDraggingPlayerSheet = true
                                uiScope.launch {
                                    playerExpandAnim.snapTo((1f - dragDownFrac).coerceIn(0f, 1f))
                                }
                            },
                            onCollapseDragEnd = { shouldDismiss ->
                                isDraggingPlayerSheet = false
                                if (shouldDismiss) {
                                    viewModel.setNowPlayingOpen(false)
                                } else {
                                    uiScope.launch {
                                        playerExpandAnim.animateTo(
                                            1f,
                                            spring(dampingRatio = 0.86f, stiffness = 265f)
                                        )
                                    }
                                }
                            },
                            modifier = Modifier.graphicsLayer {
                                val p = playerExpandAnim.value.coerceIn(0f, 1f)
                                val contentScale = lerp(0.90f, 1f, p)
                                scaleX = contentScale
                                scaleY = contentScale
                                translationY = (1f - p) * (barCenterY - rootCenterY) * 0.42f
                                alpha = (p / 0.25f).coerceIn(0f, 1f)
                            }
                        )
                    }
                }
            }

            // Full-Screen Artist Album Page (slides in when user taps singer/artist name)
            AnimatedVisibility(
                visible = selectedArtistName != null,
                enter = slideInVertically(
                    initialOffsetY = { fullHeight -> fullHeight / 3 },
                    animationSpec = spring(dampingRatio = 0.86f, stiffness = 290f)
                ) + fadeIn(tween(220)),
                exit = slideOutVertically(
                    targetOffsetY = { fullHeight -> fullHeight / 3 },
                    animationSpec = tween(220, easing = FastOutSlowInEasing)
                ) + fadeOut(tween(180)),
                modifier = Modifier.fillMaxSize()
            ) {
                val artist = selectedArtistName
                if (artist != null) {
                    ArtistAlbumScreen(
                        artistName = artist,
                        shelfState = artistShelfState,
                        playbackState = playbackState,
                        likedIds = likedIds,
                        offlineIds = offlineIds,
                        onBack = { viewModel.closeArtistAlbum() },
                        onRetry = { viewModel.openArtistAlbum(artist) },
                        onPlayTrack = { track, queue -> viewModel.playTrack(track, queue) },
                        onToggleLike = viewModel::toggleLike,
                        onAddToQueue = viewModel::addToQueue,
                        onAddToPlaylist = viewModel::openPlaylistPicker,
                        onToggleOffline = viewModel::toggleOfflineDownload,
                        albumDownloadProgress = albumDownloadProgress,
                        onDownloadTracks = viewModel::downloadAlbum
                    )
                }
            }

            // Full-Screen Album Detail Page (with Download Album + synced lyrics)
            AnimatedVisibility(
                visible = selectedAlbum != null,
                enter = slideInVertically(
                    initialOffsetY = { fullHeight -> fullHeight / 3 },
                    animationSpec = spring(dampingRatio = 0.86f, stiffness = 290f)
                ) + fadeIn(tween(220)),
                exit = slideOutVertically(
                    targetOffsetY = { fullHeight -> fullHeight / 3 },
                    animationSpec = tween(220, easing = FastOutSlowInEasing)
                ) + fadeOut(tween(180)),
                modifier = Modifier.fillMaxSize()
            ) {
                val album = selectedAlbum
                if (album != null) {
                    AlbumDetailScreen(
                        album = album,
                        tracksState = albumTracksState,
                        playbackState = playbackState,
                        likedIds = likedIds,
                        offlineIds = offlineIds,
                        albumDownloadProgress = albumDownloadProgress,
                        onBack = { viewModel.closeAlbum() },
                        onRetry = { viewModel.openAlbum(album) },
                        onPlayTrack = { track, queue -> viewModel.playTrack(track, queue) },
                        onToggleLike = viewModel::toggleLike,
                        onAddToQueue = viewModel::addToQueue,
                        onAddToPlaylist = viewModel::openPlaylistPicker,
                        onToggleOffline = viewModel::toggleOfflineDownload,
                        onDownloadAlbum = viewModel::downloadAlbum
                    )
                }
            }

            // In-window Animated Add-to-Playlist Chest Panel
            val pickerTrack = trackForPlaylist
            val focusManager = LocalFocusManager.current
            val keyboardController = LocalSoftwareKeyboardController.current
            val closePickerCleanly: () -> Unit = {
                focusManager.clearFocus()
                keyboardController?.hide()
                viewModel.closePlaylistPicker()
            }

            if (pickerTrack != null) {
                BackHandler { closePickerCleanly() }
            }

            AnimatedVisibility(
                visible = pickerTrack != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.65f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = closePickerCleanly
                        )
                )
            }

            AnimatedVisibility(
                visible = pickerTrack != null,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    if (pickerTrack != null) {
                        Box(
                            modifier = Modifier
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
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = {}
                                )
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 12.dp, bottom = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(42.dp)
                                            .height(6.dp)
                                            .background(palette.accentHighlight)
                                    )
                                }
                                AddToPlaylistSheetContent(
                                    track = pickerTrack,
                                    playlists = playlists,
                                    onSelectPlaylist = { playlistId ->
                                        viewModel.addTrackToPlaylist(playlistId, pickerTrack)
                                        closePickerCleanly()
                                    },
                                    onCreateAndAdd = { name ->
                                        viewModel.createPlaylist(name)
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // First-Time Song Type & Country Setup (or reopenable from Home/Settings)
            val isFirstTimeGate = hasCompletedOnboarding == false
            val showPrefsScreen = isFirstTimeGate || showPreferencesPicker
            AnimatedVisibility(
                visible = showPrefsScreen,
                enter = fadeIn(tween(220)),
                exit = fadeOut(tween(200)),
                modifier = Modifier.fillMaxSize()
            ) {
                MusicPreferencesScreen(
                    initialLanguages = preferredLanguages,
                    initialCountry = preferredCountry,
                    isFirstTime = isFirstTimeGate,
                    onSave = { langs, country ->
                        viewModel.saveMusicPreferences(langs, country)
                    },
                    onDismiss = if (isFirstTimeGate) null else ({ viewModel.closePreferencesPicker() })
                )
            }
        }
    }
}

/**
 * Iconic Minecraft Hotbar navigation dock: rectangular pixel slots side-by-side
 * with stepped outer pixel borders, recessed stone wells, and a crisp white/emerald
 * active slot selector box!
 */
@Composable
private fun FloatingGlassNavDock(
    activeTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    backdropLayer: GraphicsLayer? = null,
    backdropOriginInRoot: Offset,
    glassBlurLevel: GlassBlurLevel,
    modifier: Modifier = Modifier
) {
    val palette = LocalRetroPalette.current
    Box(
        modifier = modifier
            .pixelBevelBorder(
                fillColor = palette.cardSurface,
                outerColor = McObsidianInk,
                highlightColor = palette.bevelHighlight,
                shadowColor = palette.bevelShadow,
                pixelSize = 3.dp,
                steppedCorners = true,
                accentCornerColor = palette.accentHighlight,
                pixelNotches = true
            )
            .padding(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NAV_DESTINATIONS.forEachIndexed { idx, dest ->
                val selected = activeTab == dest.tab
                val iconScale by animateFloatAsState(
                    targetValue = if (selected) 1.14f else 0.96f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = 380f
                    ),
                    label = "hotbar_icon_scale_${dest.tab.name}"
                )
                val slotBg by animateColorAsState(
                    targetValue = if (selected) palette.elevatedSurface else palette.slotSurface,
                    animationSpec = tween(220, easing = FastOutSlowInEasing),
                    label = "hotbar_bg_${dest.tab.name}"
                )
                val iconTint by animateColorAsState(
                    targetValue = if (selected) palette.accentHighlight else palette.mutedInk,
                    animationSpec = tween(220),
                    label = "hotbar_tint_${dest.tab.name}"
                )
                val labelTint by animateColorAsState(
                    targetValue = if (selected) palette.onSurface else palette.mutedInk,
                    animationSpec = tween(220),
                    label = "hotbar_label_${dest.tab.name}"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(slotBg)
                        .brokenPixelOutline(
                            color = if (selected) palette.accentHighlight else McObsidianInk,
                            pixelSize = if (selected) 2.5.dp else 2.dp,
                            seed = 101 + idx * 17,
                            gapChancePercent = if (selected) 22 else 30,
                            drawCrumbs = selected
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onSelectTab(dest.tab) }
                        .testTag("nav_bar_${dest.tab.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    // Inner broken cover-secondary accent on selected hotbar slot
                    if (selected) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .padding(3.dp)
                                .brokenPixelOutline(
                                    color = palette.secondaryAccent,
                                    pixelSize = 1.5.dp,
                                    seed = 211 + idx * 13,
                                    gapChancePercent = 32,
                                    drawCrumbs = false
                                )
                        )
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                            contentDescription = stringResource(dest.labelRes),
                            tint = iconTint,
                            modifier = Modifier
                                .size(22.dp)
                                .graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
                                }
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(dest.labelRes).uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Normal
                            ),
                            color = labelTint,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AddToPlaylistSheetContent(
    track: Track,
    playlists: List<PlaylistSummary>,
    onSelectPlaylist: (Long) -> Unit,
    onCreateAndAdd: (String) -> Unit
) {
    val palette = LocalRetroPalette.current
    var newName by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .navigationBarsPadding()
            .padding(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AlbumArtwork(
                url = track.artworkUrl,
                contentDescription = track.title,
                cornerRadius = 0.dp,
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text("Add to Playlist", style = MaterialTheme.typography.titleLarge, color = palette.onSurface)
                Text(track.title, style = MaterialTheme.typography.bodySmall, color = com.example.ui.theme.McDiamondCyan, maxLines = 1)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = newName,
                onValueChange = { newName = it },
                placeholder = { Text("New playlist name", color = palette.mutedInk) },
                singleLine = true,
                shape = androidx.compose.ui.graphics.RectangleShape,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = com.example.ui.theme.McStoneSlot,
                    unfocusedContainerColor = com.example.ui.theme.McStoneSlot,
                    focusedBorderColor = com.example.ui.theme.McGrassGreen,
                    unfocusedBorderColor = com.example.ui.theme.McBevelHighlight,
                    focusedTextColor = palette.onSurface,
                    unfocusedTextColor = palette.onSurface
                ),
                modifier = Modifier.weight(1f)
            )
            MinecraftBevelButton(
                onClick = {
                    if (newName.isNotBlank()) {
                        onCreateAndAdd(newName)
                        newName = ""
                    }
                },
                isAccent = true,
                modifier = Modifier.size(54.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Create playlist", tint = McObsidianInk)
            }
        }

        if (playlists.isEmpty()) {
            Text(
                text = "Create your first playlist above, then tap it to save this song.",
                style = MaterialTheme.typography.bodySmall,
                color = palette.mutedInk
            )
        } else {
            playlists.forEach { playlist ->
                Surface(
                    onClick = { onSelectPlaylist(playlist.id) },
                    shape = androidx.compose.ui.graphics.RectangleShape,
                    color = com.example.ui.theme.McStoneElevated,
                    modifier = Modifier
                        .fillMaxWidth()
                        .pixelBevelBorder(
                            fillColor = McStoneElevated,
                            outerColor = McObsidianInk,
                            highlightColor = McBevelHighlight,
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
                        Text(playlist.name, style = MaterialTheme.typography.titleMedium, color = palette.onSurface)
                        Text("${playlist.trackCount} songs", style = MaterialTheme.typography.labelSmall, color = com.example.ui.theme.McXpLime)
                    }
                }
            }
        }
    }
}
