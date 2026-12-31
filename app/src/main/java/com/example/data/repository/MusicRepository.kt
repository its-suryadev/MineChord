package com.example.data.repository

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import com.example.data.local.OfflineTrackEntity
import com.example.data.local.PlaylistEntity
import com.example.data.local.PlaylistTrackEntity
import com.example.data.local.SargamDao
import com.example.data.local.SettingsStore
import com.example.data.local.toLikedEntity
import com.example.data.local.toOfflineEntity
import com.example.data.local.toPlaylistTrackEntity
import com.example.data.local.toRecentEntity
import com.example.data.model.GlassBlurLevel
import com.example.data.model.LyricsState
import com.example.data.model.PlaylistSummary
import com.example.data.model.Track
import com.example.data.remote.JioSaavnClient
import com.example.data.remote.LrclibClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class MusicRepository(
    private val context: Context,
    private val dao: SargamDao,
    private val settingsStore: SettingsStore,
    private val jioSaavnClient: JioSaavnClient,
    private val lrclibClient: LrclibClient
) {
    private val offlineDir: File
        get() = File(context.filesDir, "offline_audio").apply { mkdirs() }

    val apiBaseUrl: Flow<String> = settingsStore.apiBaseUrl
    val downloadQuality: Flow<String> = settingsStore.downloadQuality
    val glassBlurLevel: Flow<GlassBlurLevel> = settingsStore.glassBlurLevel
    val voiceChangerEnabled: Flow<Boolean> = settingsStore.voiceChangerEnabled

    val likedTracks: Flow<List<Track>> = dao.observeLikedTracks()
        .map { list -> list.map { it.toTrack() } }

    val likedIds: Flow<Set<String>> = dao.observeLikedIds()
        .map { it.toSet() }

    val recentTracks: Flow<List<Track>> = dao.observeRecentTracks()
        .map { list -> list.map { it.toTrack() } }

    val offlineEntities: Flow<List<OfflineTrackEntity>> = dao.observeOfflineTracks()

    val offlineTracks: Flow<List<Track>> = dao.observeOfflineTracks()
        .map { list -> list.map { it.toTrack() } }

    val playlistSummaries: Flow<List<PlaylistSummary>> = combine(
        dao.observePlaylists(),
        dao.observeAllPlaylistTracks()
    ) { playlists, entries ->
        val byPlaylist = entries.groupBy { it.playlistId }
        playlists.map { playlist ->
            val items = byPlaylist[playlist.id].orEmpty()
            PlaylistSummary(
                id = playlist.id,
                name = playlist.name,
                createdAt = playlist.createdAt,
                trackCount = items.size,
                coverUrl = items.firstOrNull { it.artworkUrl.isNotBlank() }?.artworkUrl.orEmpty()
            )
        }
    }

    fun observePlaylistTracks(playlistId: Long): Flow<List<Track>> =
        dao.observePlaylistTracks(playlistId).map { list -> list.map(PlaylistTrackEntity::toTrack) }

    suspend fun searchSongs(query: String, limit: Int = 20): Result<List<Track>> {
        val baseUrl = settingsStore.apiBaseUrl.first()
        return jioSaavnClient.searchSongs(baseUrl, query, limit)
    }

    suspend fun fetchLiveInternetTrending(targetCount: Int = 18): Result<List<Track>> {
        val baseUrl = settingsStore.apiBaseUrl.first()
        return jioSaavnClient.fetchLiveInternetTrending(baseUrl, targetCount)
    }

    suspend fun testApiConnection(baseUrl: String): Result<Int> {
        return jioSaavnClient.testConnection(baseUrl)
    }

    suspend fun saveApiBaseUrl(url: String) {
        settingsStore.setApiBaseUrl(url)
    }

    suspend fun resetApiBaseUrl() {
        settingsStore.resetApiBaseUrl()
    }

    suspend fun setDownloadQuality(quality: String) {
        settingsStore.setDownloadQuality(quality)
    }

    suspend fun setGlassBlurLevel(level: GlassBlurLevel) {
        settingsStore.setGlassBlurLevel(level)
    }

    suspend fun setVoiceChangerEnabled(enabled: Boolean) {
        settingsStore.setVoiceChangerEnabled(enabled)
    }

    suspend fun fetchLyrics(track: Track): LyricsState {
        return lrclibClient.fetchLyrics(track)
    }

    suspend fun toggleLike(track: Track, isCurrentlyLiked: Boolean) {
        if (isCurrentlyLiked) {
            dao.deleteLiked(track.id)
        } else {
            dao.upsertLiked(track.toLikedEntity())
        }
    }

    suspend fun recordRecentPlay(track: Track) {
        dao.upsertRecent(track.toRecentEntity())
    }

    suspend fun clearRecents() {
        dao.clearRecents()
    }

    suspend fun createPlaylist(name: String): Long {
        val clean = name.trim()
        if (clean.isEmpty()) return -1L
        return dao.insertPlaylist(PlaylistEntity(name = clean))
    }

    suspend fun deletePlaylist(playlistId: Long) {
        dao.deletePlaylist(playlistId)
    }

    suspend fun addTrackToPlaylist(playlistId: Long, track: Track) {
        dao.insertTrackIntoPlaylist(track.toPlaylistTrackEntity(playlistId))
    }

    suspend fun removeTrackFromPlaylist(playlistId: Long, trackId: String) {
        dao.removeTrackFromPlaylist(playlistId, trackId)
    }

    suspend fun resolveOfflinePathIfPresent(trackId: String): String? {
        val entity = dao.getOfflineTrack(trackId) ?: return null
        val file = File(entity.localFilePath)
        return if (file.exists() && file.length() > 0L) file.absolutePath else null
    }

    suspend fun saveTrackOffline(
        track: Track,
        onProgress: (Float) -> Unit
    ): Result<OfflineTrackEntity> {
        if (track.isLocal && !track.localFilePath.isNullOrBlank()) {
            val file = File(track.localFilePath)
            val entity = track.toOfflineEntity(file.absolutePath, file.length())
            dao.upsertOffline(entity)
            onProgress(1f)
            return Result.success(entity)
        }

        if (track.streamUrl.isBlank()) {
            return Result.failure(IllegalStateException("No downloadable stream URL available"))
        }

        val safeId = track.id.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        val preferredQuality = settingsStore.downloadQuality.first()
        val baseUrl = settingsStore.apiBaseUrl.first()
        val candidates = jioSaavnClient.resolveDownloadCandidates(
            baseUrl = baseUrl,
            track = track,
            preferredQuality = preferredQuality
        )
        return jioSaavnClient.downloadFirstAvailable(
            candidates = candidates,
            destDir = offlineDir,
            safeId = safeId,
            onProgress = onProgress
        ).map { (destFile, size, actualQuality) ->
            val entity = track.copy(qualityLabel = actualQuality)
                .toOfflineEntity(destFile.absolutePath, size)
            dao.upsertOffline(entity)
            entity
        }
    }

    suspend fun removeOfflineTrack(trackId: String) = withContext(Dispatchers.IO) {
        val existing = dao.getOfflineTrack(trackId)
        if (existing != null) {
            runCatching { File(existing.localFilePath).delete() }
        }
        dao.deleteOffline(trackId)
    }

    suspend fun clearAllOfflineDownloads() = withContext(Dispatchers.IO) {
        val current = dao.observeOfflineTracks().first()
        current.forEach { entity ->
            runCatching { File(entity.localFilePath).delete() }
            dao.deleteOffline(entity.id)
        }
        offlineDir.listFiles()?.forEach { runCatching { it.delete() } }
    }

    suspend fun importLocalAudio(uri: Uri): Result<Track> = withContext(Dispatchers.IO) {
        runCatching {
            val displayName = queryDisplayName(uri) ?: "Imported Track"
            val cleanBaseName = displayName.substringBeforeLast('.')
            val ext = displayName.substringAfterLast('.', "mp3").lowercase().take(4)
            val localId = "local_${UUID.randomUUID().toString().take(12)}"
            val destFile = File(offlineDir, "${localId}.$ext")

            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            } ?: throw IllegalStateException("Could not open selected audio file")

            var title = cleanBaseName
            var artist = "Local File"
            var album = "Imported MP3"
            var durationSec = 0
            var artworkPath = ""

            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(destFile.absolutePath)
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
                    ?.takeIf { it.isNotBlank() }?.let { title = it }
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
                    ?.takeIf { it.isNotBlank() }?.let { artist = it }
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)
                    ?.takeIf { it.isNotBlank() }?.let { album = it }
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                    ?.toLongOrNull()?.let { durationSec = (it / 1000L).toInt() }
                retriever.embeddedPicture?.takeIf { it.isNotEmpty() }?.let { artBytes ->
                    val artDir = File(context.filesDir, "offline_art").apply { mkdirs() }
                    val artFile = File(artDir, "${localId}.jpg")
                    FileOutputStream(artFile).use { out ->
                        out.write(artBytes)
                        out.flush()
                    }
                    artworkPath = artFile.absolutePath
                }
            } catch (_: Exception) {
                // Keep filename fallback metadata
            } finally {
                runCatching { retriever.release() }
            }

            val track = Track(
                id = localId,
                title = title,
                artist = artist,
                album = album,
                artworkUrl = artworkPath,
                streamUrl = destFile.absolutePath,
                durationSec = durationSec,
                isLocal = true,
                localFilePath = destFile.absolutePath,
                qualityLabel = ext.uppercase()
            )
            dao.upsertOffline(track.toOfflineEntity(destFile.absolutePath, destFile.length()))
            dao.upsertRecent(track.toRecentEntity())
            track
        }
    }

    private fun queryDisplayName(uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(0) else null
                }
        }.getOrNull()
    }
}
