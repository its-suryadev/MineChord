package com.example.data.model

import androidx.compose.ui.graphics.Color

data class Track(
    val id: String,
    val title: String,
    val artist: String,
    val album: String = "",
    val artworkUrl: String = "",
    val streamUrl: String = "",
    val durationSec: Int = 0,
    val year: String = "",
    val language: String = "hindi",
    val isLocal: Boolean = false,
    val localFilePath: String? = null,
    val qualityLabel: String = ""
) {
    val displayArtist: String get() = artist.ifBlank { "Unknown Artist" }
    val displayAlbum: String get() = album.ifBlank { if (isLocal) "Local Audio" else "Single" }
    val effectiveSource: String get() = localFilePath?.takeIf { it.isNotBlank() } ?: streamUrl
}

data class AlbumSummary(
    val id: String,
    val name: String,
    val artist: String = "",
    val artworkUrl: String = "",
    val year: String = "",
    val songCount: Int = 0,
    val language: String = "hindi"
) {
    val displayArtist: String get() = artist.ifBlank { "Various Artists" }
}

sealed interface AlbumShelfState {
    data object Loading : AlbumShelfState
    data class Ready(val albums: List<AlbumSummary>) : AlbumShelfState
    data class Error(val message: String) : AlbumShelfState
}

data class PlaylistSummary(
    val id: Long,
    val name: String,
    val createdAt: Long,
    val trackCount: Int,
    val coverUrl: String
)

data class LyricLine(
    val timeMs: Long,
    val text: String,
    val originalText: String = text
)

sealed interface LyricsState {
    data object Idle : LyricsState
    data object Loading : LyricsState
    data class Synced(
        val lines: List<LyricLine>,
        val hasDevanagariOriginal: Boolean = false,
        val source: String = "LRCLib"
    ) : LyricsState
    data class Plain(
        val text: String,
        val originalText: String = text,
        val hasDevanagariOriginal: Boolean = false,
        val source: String = "LRCLib"
    ) : LyricsState
    data class NotFound(val message: String) : LyricsState
}

enum class RepeatMode {
    OFF, ALL, ONE
}

data class RetroPalette(
    val primarySurface: Color = Color(0xFF141716),
    val cardSurface: Color = Color(0xFF2B2F2D),
    val elevatedSurface: Color = Color(0xFF393E3B),
    val slotSurface: Color = Color(0xFF191C1B),
    val bevelHighlight: Color = Color(0xFF6B736E),
    val bevelShadow: Color = Color(0xFF111412),
    val accent: Color = Color(0xFF5CC43F),
    val accentHighlight: Color = Color(0xFF8CF264),
    val accentShadow: Color = Color(0xFF2B6E1C),
    val secondaryAccent: Color = Color(0xFF4AEDD9),
    val tertiaryAccent: Color = Color(0xFFFCD82B),
    val onSurface: Color = Color(0xFFF4F6EE),
    val onAccent: Color = Color(0xFF0A0C0B),
    val mutedInk: Color = Color(0xFFAAB4AB),
    val outline: Color = Color(0xFF4F5752),
    val isExtracted: Boolean = false
) {
    companion object {
        val Default = RetroPalette()
    }
}

sealed interface ShelfState {
    data object Loading : ShelfState
    data class Ready(val tracks: List<Track>) : ShelfState
    data class Error(val message: String) : ShelfState
}

enum class MainTab {
    HOME, SEARCH, LIBRARY, SETTINGS
}

enum class LibraryTab {
    LIKED, PLAYLISTS, OFFLINE, HISTORY
}

enum class GlassBlurLevel(
    val label: String,
    val blurDp: Float,
    val dockTintAlpha: Float,
    val playerTintAlpha: Float,
    val saturationBoost: Float,
    val borderTopAlpha: Float,
    val borderBottomAlpha: Float,
    val shadowDp: Float,
    val grainAlpha: Float,
    val summary: String
) {
    SUBTLE(
        label = "Light",
        blurDp = 10f,
        dockTintAlpha = 0.20f,
        playerTintAlpha = 0.24f,
        saturationBoost = 1.38f,
        borderTopAlpha = 0.40f,
        borderBottomAlpha = 0.14f,
        shadowDp = 16f,
        grainAlpha = 0.032f,
        summary = "Crisp album art shimmer with airy translucent frost"
    ),
    BALANCED(
        label = "Medium",
        blurDp = 20f,
        dockTintAlpha = 0.34f,
        playerTintAlpha = 0.36f,
        saturationBoost = 1.32f,
        borderTopAlpha = 0.44f,
        borderBottomAlpha = 0.16f,
        shadowDp = 22f,
        grainAlpha = 0.044f,
        summary = "Rich vibrancy-boosted frosted glass with balanced legibility"
    ),
    DEEP(
        label = "Deep",
        blurDp = 34f,
        dockTintAlpha = 0.48f,
        playerTintAlpha = 0.50f,
        saturationBoost = 1.24f,
        borderTopAlpha = 0.48f,
        borderBottomAlpha = 0.18f,
        shadowDp = 28f,
        grainAlpha = 0.055f,
        summary = "Thick smoked glass depth with stronger contrast over bright covers"
    ),
    ULTRA(
        label = "Max",
        blurDp = 48f,
        dockTintAlpha = 0.62f,
        playerTintAlpha = 0.64f,
        saturationBoost = 1.18f,
        borderTopAlpha = 0.52f,
        borderBottomAlpha = 0.20f,
        shadowDp = 32f,
        grainAlpha = 0.065f,
        summary = "Velvet studio frost for maximum separation and depth"
    );

    companion object {
        fun fromName(raw: String?): GlassBlurLevel =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: BALANCED
    }
}

sealed interface DownloadStatus {
    data object Idle : DownloadStatus
    data class Downloading(val progress: Float) : DownloadStatus
    data class Saved(val localPath: String, val sizeBytes: Long) : DownloadStatus
    data class Failed(val error: String) : DownloadStatus
}

data class PlaybackState(
    val currentTrack: Track? = null,
    val queue: List<Track> = emptyList(),
    val queueIndex: Int = -1,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val positionMs: Long = 0L,
    val positionAnchorElapsedMs: Long = 0L,
    val durationMs: Long = 0L,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val lastSkipDirection: Int = 1,
    val errorMessage: String? = null
)
