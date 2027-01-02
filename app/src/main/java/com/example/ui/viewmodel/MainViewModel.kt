package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.SargamApplication
import com.example.data.model.AlbumShelfState
import com.example.data.model.AlbumSummary
import com.example.data.model.DownloadStatus
import com.example.data.model.GlassBlurLevel
import com.example.data.model.LibraryTab
import com.example.data.model.LyricsState
import com.example.data.model.MainTab
import com.example.data.model.PlaybackState
import com.example.data.model.PlaylistSummary
import com.example.data.model.RetroPalette
import com.example.data.model.ShelfState
import com.example.data.model.Track
import com.example.ui.theme.PaletteExtractor
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as SargamApplication
    private val repository = app.repository
    val playerController = app.playerController

    val playbackState: StateFlow<PlaybackState> = playerController.state

    private val _activeTab = MutableStateFlow(MainTab.HOME)
    val activeTab: StateFlow<MainTab> = _activeTab.asStateFlow()

    private val _activeLibraryTab = MutableStateFlow(LibraryTab.LIKED)
    val activeLibraryTab: StateFlow<LibraryTab> = _activeLibraryTab.asStateFlow()

    private val _retroPalette = MutableStateFlow(RetroPalette.Default)
    val retroPalette: StateFlow<RetroPalette> = _retroPalette.asStateFlow()

    private val _nowPlayingOpen = MutableStateFlow(false)
    val nowPlayingOpen: StateFlow<Boolean> = _nowPlayingOpen.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    // Home Shelves
    private val _trendingShelf = MutableStateFlow<ShelfState>(ShelfState.Loading)
    val trendingShelf: StateFlow<ShelfState> = _trendingShelf.asStateFlow()

    private val _ninetiesShelf = MutableStateFlow<ShelfState>(ShelfState.Loading)
    val ninetiesShelf: StateFlow<ShelfState> = _ninetiesShelf.asStateFlow()

    private val _acousticShelf = MutableStateFlow<ShelfState>(ShelfState.Loading)
    val acousticShelf: StateFlow<ShelfState> = _acousticShelf.asStateFlow()

    private val _albumsShelf = MutableStateFlow<AlbumShelfState>(AlbumShelfState.Loading)
    val albumsShelf: StateFlow<AlbumShelfState> = _albumsShelf.asStateFlow()

    private val _trendingAlbumsShelf = MutableStateFlow<AlbumShelfState>(AlbumShelfState.Loading)
    val trendingAlbumsShelf: StateFlow<AlbumShelfState> = _trendingAlbumsShelf.asStateFlow()

    // Search
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchState = MutableStateFlow<ShelfState>(ShelfState.Ready(emptyList()))
    val searchState: StateFlow<ShelfState> = _searchState.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    // Library
    val likedTracks: StateFlow<List<Track>> = repository.likedTracks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val likedIds: StateFlow<Set<String>> = repository.likedIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val recentTracks: StateFlow<List<Track>> = repository.recentTracks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val offlineTracks: StateFlow<List<Track>> = repository.offlineTracks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val offlineIds: StateFlow<Set<String>> = repository.offlineEntities
        .map { list -> list.map { it.id }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val offlineTotalBytes: StateFlow<Long> = repository.offlineEntities
        .map { list -> list.sumOf { it.fileSizeBytes } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    val playlists: StateFlow<List<PlaylistSummary>> = repository.playlistSummaries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedPlaylistId = MutableStateFlow<Long?>(null)
    val selectedPlaylistId: StateFlow<Long?> = _selectedPlaylistId.asStateFlow()

    val selectedPlaylistTracks: StateFlow<List<Track>> = _selectedPlaylistId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.observePlaylistTracks(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Downloads
    private val _downloadStates = MutableStateFlow<Map<String, DownloadStatus>>(emptyMap())
    val downloadStates: StateFlow<Map<String, DownloadStatus>> = _downloadStates.asStateFlow()

    // Album batch download progress: albumKey -> (completedCount, totalCount)
    private val _albumDownloadProgress = MutableStateFlow<Map<String, Pair<Int, Int>>>(emptyMap())
    val albumDownloadProgress: StateFlow<Map<String, Pair<Int, Int>>> = _albumDownloadProgress.asStateFlow()

    // Lyrics (single source of truth shared with PlaybackService & Dynamic Island)
    val lyricsState: StateFlow<LyricsState> = playerController.lyricsState

    // Settings
    val apiBaseUrl: StateFlow<String> = repository.apiBaseUrl
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "https://saavnx.vercel.app")

    // Always low-MB 48kbps downloads
    val downloadQuality: StateFlow<String> = repository.downloadQuality
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            com.example.data.local.SettingsStore.DEFAULT_DOWNLOAD_QUALITY
        )

    fun setDownloadQuality(@Suppress("UNUSED_PARAMETER") quality: String) {
        viewModelScope.launch {
            repository.setDownloadQuality(com.example.data.local.SettingsStore.DEFAULT_DOWNLOAD_QUALITY)
            _snackbarEvents.tryEmit("Downloads locked to low MB (48kbps · ~1 MB/song)")
        }
    }

    // First-time song type & country onboarding
    val hasCompletedOnboarding: StateFlow<Boolean?> = repository.hasCompletedOnboarding
        .map<Boolean, Boolean?> { it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val preferredLanguages: StateFlow<Set<String>> = repository.preferredLanguages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), setOf("hindi"))

    val preferredCountry: StateFlow<String> = repository.preferredCountry
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "in")

    private val _showPreferencesPicker = MutableStateFlow(false)
    val showPreferencesPicker: StateFlow<Boolean> = _showPreferencesPicker.asStateFlow()

    fun openPreferencesPicker() {
        _showPreferencesPicker.value = true
    }

    fun closePreferencesPicker() {
        _showPreferencesPicker.value = false
    }

    fun saveMusicPreferences(languages: Set<String>, countryCode: String) {
        viewModelScope.launch {
            repository.saveMusicPreferences(languages, countryCode)
            _showPreferencesPicker.value = false
            loadHomeShelves(overrideLanguages = languages, overrideCountry = countryCode)
            val langText = languages.joinToString(", ") { it.replaceFirstChar { c -> c.uppercase() } }
            _snackbarEvents.tryEmit("Updated suggestions for $langText")
        }
    }

    val glassBlurLevel: StateFlow<GlassBlurLevel> = repository.glassBlurLevel
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GlassBlurLevel.BALANCED)

    fun setGlassBlurLevel(level: GlassBlurLevel) {
        viewModelScope.launch {
            repository.setGlassBlurLevel(level)
        }
    }

    val voiceChangerEnabled: StateFlow<Boolean> = repository.voiceChangerEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun setVoiceChangerEnabled(enabled: Boolean) {
        playerController.updateVoiceChanger(enabled)
        viewModelScope.launch {
            repository.setVoiceChangerEnabled(enabled)
        }
        _snackbarEvents.tryEmit(
            if (enabled) "Minecraft Pixel Voice ON" else "Minecraft Pixel Voice OFF · Normal audio"
        )
    }

    val dynamicIslandEnabled: StateFlow<Boolean> = repository.dynamicIslandEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    fun setDynamicIslandEnabled(enabled: Boolean) {
        playerController.updateDynamicIslandEnabled(enabled)
        viewModelScope.launch {
            repository.setDynamicIslandEnabled(enabled)
        }
        _snackbarEvents.tryEmit(
            if (enabled) "Dynamic Island Pixel ON" else "Dynamic Island Pixel OFF"
        )
    }

    private val _apiTestMessage = MutableStateFlow<String?>(null)
    val apiTestMessage: StateFlow<String?> = _apiTestMessage.asStateFlow()

    private val _isTestingApi = MutableStateFlow(false)
    val isTestingApi: StateFlow<Boolean> = _isTestingApi.asStateFlow()

    // Playlist picker target
    private val _trackForPlaylistSheet = MutableStateFlow<Track?>(null)
    val trackForPlaylistSheet: StateFlow<Track?> = _trackForPlaylistSheet.asStateFlow()

    // Artist Album view
    private val _selectedArtistName = MutableStateFlow<String?>(null)
    val selectedArtistName: StateFlow<String?> = _selectedArtistName.asStateFlow()

    private val _artistShelfState = MutableStateFlow<ShelfState>(ShelfState.Loading)
    val artistShelfState: StateFlow<ShelfState> = _artistShelfState.asStateFlow()

    // Dedicated Album detail view
    private val _selectedAlbum = MutableStateFlow<AlbumSummary?>(null)
    val selectedAlbum: StateFlow<AlbumSummary?> = _selectedAlbum.asStateFlow()

    private val _albumTracksState = MutableStateFlow<ShelfState>(ShelfState.Loading)
    val albumTracksState: StateFlow<ShelfState> = _albumTracksState.asStateFlow()

    private var lastPaletteArtworkUrl: String? = null
    private var lastLyricsTrackId: String? = null
    private var paletteJob: Job? = null
    private var searchJob: Job? = null
    private var artistSearchJob: Job? = null
    private var albumLoadJob: Job? = null
    private val activeAlbumDownloads = mutableSetOf<String>()

    val sleepTimerRemainingSec: StateFlow<Int?> = playerController.sleepTimerRemainingSec
    val sleepTimerEndOfTrack: StateFlow<Boolean> = playerController.sleepTimerEndOfTrack

    init {
        playerController.onSleepTimerTriggered = {
            _snackbarEvents.tryEmit("Sleep timer paused playback")
        }
        loadHomeShelves()
        observeDebouncedSearch()
        observeCurrentTrackSideEffects()
        observeVoiceChangerSettings()
        observeDynamicIslandSettings()
    }

    private fun observeVoiceChangerSettings() {
        viewModelScope.launch {
            repository.voiceChangerEnabled.collect { enabled ->
                playerController.updateVoiceChanger(enabled)
            }
        }
    }

    private fun observeDynamicIslandSettings() {
        viewModelScope.launch {
            repository.dynamicIslandEnabled.collect { enabled ->
                playerController.updateDynamicIslandEnabled(enabled)
            }
        }
    }

    fun setSleepTimerMinutes(minutes: Int) {
        playerController.setSleepTimerMinutes(minutes)
        if (minutes <= 0) {
            _snackbarEvents.tryEmit("Sleep timer turned off")
        } else {
            _snackbarEvents.tryEmit("Sleep timer set for $minutes min")
        }
    }

    fun toggleSleepTimerEndOfTrack() {
        val next = !sleepTimerEndOfTrack.value
        playerController.setSleepTimerEndOfTrack(next)
        _snackbarEvents.tryEmit(
            if (next) "Playback will pause after this track" else "Sleep timer turned off"
        )
    }

    fun cancelSleepTimer() {
        playerController.cancelSleepTimer()
        _snackbarEvents.tryEmit("Sleep timer turned off")
    }

    fun closePlayer() {
        _nowPlayingOpen.value = false
        playerController.stopAndClose()
    }

    fun selectTab(tab: MainTab) {
        _activeTab.value = tab
    }

    fun selectLibraryTab(tab: LibraryTab) {
        _activeLibraryTab.value = tab
    }

    fun setNowPlayingOpen(open: Boolean) {
        _nowPlayingOpen.value = open
    }

    fun openArtistAlbum(rawArtist: String) {
        // Extract primary singer name when comma-separated (e.g. "Arijit Singh, Shilpa Rao" -> "Arijit Singh")
        val primaryArtist = rawArtist
            .split(",", "&", "feat.", "ft.", "Feat.")
            .map { it.trim() }
            .firstOrNull { it.isNotBlank() && !it.equals("Unknown Artist", ignoreCase = true) }
            ?: return

        _selectedArtistName.value = primaryArtist
        _artistShelfState.value = ShelfState.Loading
        artistSearchJob?.cancel()
        artistSearchJob = viewModelScope.launch {
            repository.searchSongs(primaryArtist, limit = 28)
                .onSuccess { results ->
                    _artistShelfState.value = ShelfState.Ready(results)
                }
                .onFailure { err ->
                    _artistShelfState.value = ShelfState.Error(err.message ?: "Unable to load artist albums")
                }
        }
    }

    fun closeArtistAlbum() {
        artistSearchJob?.cancel()
        _selectedArtistName.value = null
    }

    fun openAlbum(album: AlbumSummary) {
        _selectedArtistName.value = null
        _selectedAlbum.value = album
        _albumTracksState.value = ShelfState.Loading
        albumLoadJob?.cancel()
        albumLoadJob = viewModelScope.launch {
            repository.fetchAlbumTracks(album)
                .onSuccess { tracks ->
                    _albumTracksState.value = ShelfState.Ready(tracks)
                }
                .onFailure { err ->
                    _albumTracksState.value = ShelfState.Error(
                        err.message ?: "Unable to load album tracks"
                    )
                }
        }
    }

    fun closeAlbum() {
        albumLoadJob?.cancel()
        _selectedAlbum.value = null
    }

    fun downloadAlbum(albumKey: String, albumName: String, tracks: List<Track>) {
        if (tracks.isEmpty()) return
        if (albumKey in activeAlbumDownloads) {
            _snackbarEvents.tryEmit("Already downloading \"$albumName\"…")
            return
        }
        val toDownload = tracks.filter { it.id !in offlineIds.value }
        if (toDownload.isEmpty()) {
            _snackbarEvents.tryEmit("\"$albumName\" is already downloaded")
            return
        }
        activeAlbumDownloads.add(albumKey)
        val total = toDownload.size
        _albumDownloadProgress.update { it + (albumKey to (0 to total)) }
        viewModelScope.launch {
            var savedCount = 0
            var lyricsCount = 0
            try {
                toDownload.forEachIndexed { idx, track ->
                    _downloadStates.update { it + (track.id to DownloadStatus.Downloading(0f)) }
                    repository.saveTrackOffline(track) { progress ->
                        _downloadStates.update { it + (track.id to DownloadStatus.Downloading(progress)) }
                    }.onSuccess { (entity, savedLyrics) ->
                        savedCount++
                        if (savedLyrics) lyricsCount++
                        _downloadStates.update {
                            it + (track.id to DownloadStatus.Saved(entity.localFilePath, entity.fileSizeBytes))
                        }
                        if (savedLyrics && playbackState.value.currentTrack?.id == track.id) {
                            playerController.refreshLyricsForTrack(track.id)
                        }
                    }.onFailure { err ->
                        _downloadStates.update {
                            it + (track.id to DownloadStatus.Failed(err.message ?: "Download failed"))
                        }
                    }
                    _albumDownloadProgress.update { it + (albumKey to ((idx + 1) to total)) }
                }
            } finally {
                activeAlbumDownloads.remove(albumKey)
                _albumDownloadProgress.update { it - albumKey }
            }
            if (savedCount > 0) {
                val lyricNote = if (lyricsCount > 0) " + $lyricsCount synced lyrics" else ""
                _snackbarEvents.tryEmit("Downloaded \"$albumName\" ($savedCount/$total songs$lyricNote)")
            } else {
                _snackbarEvents.tryEmit("Couldn't download \"$albumName\"")
            }
        }
    }

    fun quickDownloadAlbum(album: AlbumSummary) {
        val albumKey = "album_${album.id.ifBlank { album.name.hashCode() }}"
        if (albumKey in activeAlbumDownloads) {
            _snackbarEvents.tryEmit("Already downloading \"${album.name}\"…")
            return
        }
        _snackbarEvents.tryEmit("Preparing 48k download for \"${album.name}\"…")
        viewModelScope.launch {
            repository.fetchAlbumTracks(album)
                .onSuccess { tracks ->
                    if (tracks.isEmpty()) {
                        _snackbarEvents.tryEmit("No tracks found in \"${album.name}\"")
                    } else {
                        downloadAlbum(albumKey, album.name, tracks)
                    }
                }
                .onFailure { err ->
                    _snackbarEvents.tryEmit("Failed to load \"${album.name}\": ${err.message ?: "Network error"}")
                }
        }
    }

    fun loadHomeShelves(
        overrideLanguages: Set<String>? = null,
        overrideCountry: String? = null
    ) {
        viewModelScope.launch {
            _trendingShelf.value = ShelfState.Loading
            _ninetiesShelf.value = ShelfState.Loading
            _acousticShelf.value = ShelfState.Loading
            _albumsShelf.value = AlbumShelfState.Loading
            _trendingAlbumsShelf.value = AlbumShelfState.Loading

            val activeLangs = overrideLanguages ?: preferredLanguages.value
            val activeCountry = overrideCountry ?: preferredCountry.value
            val primaryLang = activeLangs.firstOrNull { it != "all" } ?: "hindi"

            val trendingResult = repository.fetchLiveInternetTrending(
                targetCount = 18,
                countryCode = activeCountry,
                languages = activeLangs
            )
            val trendingList = trendingResult.getOrNull().orEmpty()
            val trendingIds = trendingList.map { it.id.trim() }.filter { it.isNotEmpty() }.toSet()
            val trendingKeys = trendingList.map {
                com.example.data.remote.JioSaavnClient.normalizeSongKey(it.title, it.artist)
            }.filter { it.isNotEmpty() }.toSet()

            if (trendingResult.isSuccess) {
                _trendingShelf.value = ShelfState.Ready(trendingList)
            } else {
                _trendingShelf.value = ShelfState.Error(
                    trendingResult.exceptionOrNull()?.message ?: "Unable to load internet trending songs"
                )
            }

            launch {
                val ninetiesQueries = when {
                    primaryLang == "english" -> listOf("90s english pop classics", "2000s billboard hits")
                    primaryLang == "punjabi" -> listOf("classic punjabi evergreen hits", "2000s punjabi hits")
                    primaryLang == "tamil" -> listOf("90s tamil classic hits", "ilayaraja ar rahman tamil")
                    primaryLang == "telugu" -> listOf("90s telugu classic hits", "evergreen telugu songs")
                    primaryLang == "korean" -> listOf("classic kpop hits", "kpop chill playlist")
                    primaryLang == "spanish" -> listOf("classic latin pop hits", "spanish romantic hits")
                    else -> listOf(
                        "90s bollywood classic hindi",
                        "kumar sanu udit narayan 90s",
                        "alka yagnik evergreen 90s"
                    )
                }.shuffled()
                repository.searchSongs(ninetiesQueries.first(), limit = 20)
                    .onSuccess { list ->
                        val deduped = com.example.data.remote.JioSaavnClient.deduplicateTracks(
                            tracks = list,
                            excludeIds = trendingIds,
                            excludeSongKeys = trendingKeys
                        )
                        _ninetiesShelf.value = ShelfState.Ready(deduped.take(14))
                    }
                    .onFailure { err ->
                        _ninetiesShelf.value = ShelfState.Error(err.message ?: "Unable to load classic hits")
                    }
            }

            launch {
                val acousticQueries = if (primaryLang == "english") {
                    listOf("english acoustic covers", "chill indie pop acoustic")
                } else {
                    listOf(
                        "$primaryLang acoustic unplugged",
                        "$primaryLang chill lofi",
                        "acoustic guitar covers $primaryLang"
                    )
                }.shuffled()
                repository.searchSongs(acousticQueries.first(), limit = 20)
                    .onSuccess { list ->
                        val deduped = com.example.data.remote.JioSaavnClient.deduplicateTracks(
                            tracks = list,
                            excludeIds = trendingIds,
                            excludeSongKeys = trendingKeys
                        )
                        _acousticShelf.value = ShelfState.Ready(deduped.take(14))
                    }
                    .onFailure { err ->
                        _acousticShelf.value = ShelfState.Error(err.message ?: "Unable to load acoustic shelf")
                    }
            }

            launch {
                // Live Trending Albums from RSS + language boost
                repository.fetchTrendingAlbums(
                    countryCode = activeCountry,
                    languages = activeLangs,
                    limit = 14
                ).onSuccess { list ->
                    if (list.isNotEmpty()) {
                        _trendingAlbumsShelf.value = AlbumShelfState.Ready(list)
                    } else {
                        _trendingAlbumsShelf.value = AlbumShelfState.Ready(deriveAlbumsFromTracks(trendingList))
                    }
                }.onFailure { err ->
                    val fallback = deriveAlbumsFromTracks(trendingList)
                    if (fallback.isNotEmpty()) {
                        _trendingAlbumsShelf.value = AlbumShelfState.Ready(fallback)
                    } else {
                        _trendingAlbumsShelf.value = AlbumShelfState.Error(
                            err.message ?: "Unable to load trending albums"
                        )
                    }
                }
            }

            launch {
                val albumQueries = if ("all" in activeLangs) {
                    listOf("latest bollywood albums 2026", "top english albums 2026", "indian hit albums")
                } else {
                    listOf(
                        "latest $primaryLang albums 2026",
                        "top $primaryLang movie albums",
                        "best $primaryLang albums"
                    )
                }
                val collected = mutableListOf<AlbumSummary>()
                val seenIds = mutableSetOf<String>()
                var lastErr: Throwable? = null
                for (q in albumQueries) {
                    val res = repository.searchAlbums(q, limit = 10)
                    res.onSuccess { list ->
                        list.forEach { album ->
                            val key = album.id.ifBlank { album.name.lowercase() }
                            if (seenIds.add(key)) collected.add(album)
                        }
                    }.onFailure { err -> lastErr = err }
                    if (collected.size >= 10) break
                }

                if (collected.isEmpty() && trendingList.isNotEmpty()) {
                    collected.addAll(deriveAlbumsFromTracks(trendingList))
                }

                if (collected.isNotEmpty()) {
                    _albumsShelf.value = AlbumShelfState.Ready(collected.take(14))
                } else {
                    _albumsShelf.value = AlbumShelfState.Error(
                        lastErr?.message ?: "Unable to load albums"
                    )
                }
            }
        }
    }

    private fun deriveAlbumsFromTracks(tracks: List<Track>): List<AlbumSummary> {
        return tracks
            .filter { it.displayAlbum.isNotBlank() }
            .groupBy { it.displayAlbum }
            .entries
            .take(10)
            .map { (albumName, list) ->
                val first = list.first()
                AlbumSummary(
                    id = "derived_${albumName.hashCode()}",
                    name = albumName,
                    artist = first.displayArtist,
                    artworkUrl = list.firstOrNull { it.artworkUrl.isNotBlank() }?.artworkUrl.orEmpty(),
                    year = first.year,
                    songCount = list.size,
                    language = first.language
                )
            }
    }

    private fun observeDebouncedSearch() {
        viewModelScope.launch {
            _searchQuery
                .debounce(380L)
                .distinctUntilChanged()
                .collect { query ->
                    performSearch(query)
                }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
        if (query.isBlank()) {
            _isSearching.value = false
            _searchState.value = ShelfState.Ready(emptyList())
        }
    }

    fun submitQuickSearch(term: String) {
        _activeTab.value = MainTab.SEARCH
        _searchQuery.value = term
        performSearch(term)
    }

    private fun performSearch(query: String) {
        searchJob?.cancel()
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            _isSearching.value = false
            _searchState.value = ShelfState.Ready(emptyList())
            return
        }
        searchJob = viewModelScope.launch {
            _isSearching.value = true
            repository.searchSongs(trimmed, limit = 25)
                .onSuccess { results ->
                    _searchState.value = ShelfState.Ready(results)
                }
                .onFailure { err ->
                    _searchState.value = ShelfState.Error(err.message ?: "Search failed. Check API URL in Settings.")
                }
            _isSearching.value = false
        }
    }

    private fun observeCurrentTrackSideEffects() {
        viewModelScope.launch {
            playbackState
                .map { it.currentTrack }
                .distinctUntilChanged { a, b -> a?.id == b?.id && a?.artworkUrl == b?.artworkUrl }
                .collect { track ->
                    if (track == null) {
                        paletteJob?.cancel()
                        paletteJob = null
                        _retroPalette.value = RetroPalette.Default
                        playerController.updatePalette(RetroPalette.Default)
                        lastPaletteArtworkUrl = null
                        lastLyricsTrackId = null
                        return@collect
                    }

                    // 1) Dynamic full-app colorful palette extraction (non-blocking & cancellable)
                    if (track.artworkUrl != lastPaletteArtworkUrl) {
                        lastPaletteArtworkUrl = track.artworkUrl
                        paletteJob?.cancel()
                        if (track.artworkUrl.isNotBlank()) {
                            val coverUrl = track.artworkUrl
                            paletteJob = viewModelScope.launch {
                                val extracted = PaletteExtractor.extractFromUrl(app, coverUrl)
                                if (lastPaletteArtworkUrl == coverUrl) {
                                    _retroPalette.value = extracted
                                    playerController.updatePalette(extracted)
                                }
                            }
                        } else {
                            _retroPalette.value = RetroPalette.Default
                            playerController.updatePalette(RetroPalette.Default)
                        }
                    }

                    lastLyricsTrackId = track.id
                }
        }
    }

    fun playTrack(track: Track, queue: List<Track>? = null) {
        playerController.playTrack(track, queue)
        _selectedArtistName.value = null
        _selectedAlbum.value = null
        _nowPlayingOpen.value = true
    }

    fun addToQueue(track: Track) {
        playerController.addToQueue(track)
        _snackbarEvents.tryEmit("Added \"${track.title}\" to queue")
    }

    fun toggleLike(track: Track) {
        val isLiked = track.id in likedIds.value
        viewModelScope.launch {
            repository.toggleLike(track, isLiked)
            _snackbarEvents.tryEmit(if (isLiked) "Removed from Liked" else "Saved to Liked Songs")
        }
    }

    fun openPlaylistPicker(track: Track) {
        _trackForPlaylistSheet.value = track
    }

    fun closePlaylistPicker() {
        _trackForPlaylistSheet.value = null
    }

    fun createPlaylist(name: String) {
        viewModelScope.launch {
            val id = repository.createPlaylist(name)
            if (id > 0L) {
                _snackbarEvents.tryEmit("Created playlist \"${name.trim()}\"")
            }
        }
    }

    fun deletePlaylist(playlistId: Long) {
        viewModelScope.launch {
            repository.deletePlaylist(playlistId)
            if (_selectedPlaylistId.value == playlistId) {
                _selectedPlaylistId.value = null
            }
            _snackbarEvents.tryEmit("Playlist deleted")
        }
    }

    fun selectPlaylist(playlistId: Long?) {
        _selectedPlaylistId.value = playlistId
    }

    fun addTrackToPlaylist(playlistId: Long, track: Track) {
        viewModelScope.launch {
            repository.addTrackToPlaylist(playlistId, track)
            _snackbarEvents.tryEmit("Added to playlist")
        }
    }

    fun removeTrackFromPlaylist(playlistId: Long, trackId: String) {
        viewModelScope.launch {
            repository.removeTrackFromPlaylist(playlistId, trackId)
        }
    }

    fun toggleOfflineDownload(track: Track) {
        val isSaved = track.id in offlineIds.value
        if (isSaved) {
            viewModelScope.launch {
                repository.removeOfflineTrack(track.id)
                _downloadStates.update { it - track.id }
                _snackbarEvents.tryEmit("Removed offline copy")
            }
            return
        }

        val currentStatus = _downloadStates.value[track.id]
        if (currentStatus is DownloadStatus.Downloading) return

        viewModelScope.launch {
            _downloadStates.update { it + (track.id to DownloadStatus.Downloading(0f)) }
            repository.saveTrackOffline(track) { progress ->
                _downloadStates.update { it + (track.id to DownloadStatus.Downloading(progress)) }
            }.onSuccess { (entity, savedLyrics) ->
                _downloadStates.update {
                    it + (track.id to DownloadStatus.Saved(entity.localFilePath, entity.fileSizeBytes))
                }
                if (savedLyrics && playbackState.value.currentTrack?.id == track.id) {
                    playerController.refreshLyricsForTrack(track.id)
                }
                val mbText = String.format(java.util.Locale.US, "%.1f MB", entity.fileSizeBytes / (1024f * 1024f))
                val qLabel = entity.qualityLabel.ifBlank { downloadQuality.value }
                val lyricSuffix = if (savedLyrics) " + synced lyrics" else ""
                _snackbarEvents.tryEmit("Saved \"${track.title}\"$lyricSuffix ($mbText · $qLabel)")
            }.onFailure { err ->
                _downloadStates.update {
                    it + (track.id to DownloadStatus.Failed(err.message ?: "Download failed"))
                }
                _snackbarEvents.tryEmit("Offline save failed: ${err.message ?: "Network error"}")
            }
        }
    }

    fun importLocalAudio(uri: Uri) {
        viewModelScope.launch {
            repository.importLocalAudio(uri)
                .onSuccess { track ->
                    _snackbarEvents.tryEmit("Imported \"${track.title}\"")
                    playTrack(track)
                    _nowPlayingOpen.value = true
                }
                .onFailure { err ->
                    _snackbarEvents.tryEmit("Couldn't import audio: ${err.message ?: "Invalid file"}")
                }
        }
    }

    fun saveApiBaseUrl(url: String) {
        viewModelScope.launch {
            repository.saveApiBaseUrl(url)
            _apiTestMessage.value = "Saved API URL. Refreshing shelves…"
            loadHomeShelves()
            _snackbarEvents.tryEmit("API Base URL updated")
        }
    }

    fun resetApiBaseUrl() {
        viewModelScope.launch {
            repository.resetApiBaseUrl()
            _apiTestMessage.value = "Reset to https://saavnx.vercel.app"
            loadHomeShelves()
        }
    }

    fun testApiConnection(url: String) {
        viewModelScope.launch {
            _isTestingApi.value = true
            _apiTestMessage.value = null
            repository.testApiConnection(url)
                .onSuccess { count ->
                    _apiTestMessage.value = "Connected! Sample query returned $count tracks."
                }
                .onFailure { err ->
                    _apiTestMessage.value = "Connection failed: ${err.message ?: "Unreachable"}"
                }
            _isTestingApi.value = false
        }
    }

    fun clearAllOffline() {
        viewModelScope.launch {
            repository.clearAllOfflineDownloads()
            _downloadStates.value = emptyMap()
            _snackbarEvents.tryEmit("Cleared offline downloads")
        }
    }

    fun clearRecents() {
        viewModelScope.launch {
            repository.clearRecents()
            _snackbarEvents.tryEmit("Cleared recently played")
        }
    }
}
