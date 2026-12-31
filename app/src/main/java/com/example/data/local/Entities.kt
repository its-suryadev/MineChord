package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.data.model.Track

@Entity(tableName = "liked_tracks")
data class LikedTrackEntity(
    @PrimaryKey val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val artworkUrl: String,
    val streamUrl: String,
    val durationSec: Int,
    val year: String,
    val language: String,
    val isLocal: Boolean,
    val localFilePath: String?,
    val qualityLabel: String,
    val likedAt: Long = System.currentTimeMillis()
) {
    fun toTrack(): Track = Track(
        id = id,
        title = title,
        artist = artist,
        album = album,
        artworkUrl = artworkUrl,
        streamUrl = streamUrl,
        durationSec = durationSec,
        year = year,
        language = language,
        isLocal = isLocal,
        localFilePath = localFilePath,
        qualityLabel = qualityLabel
    )
}

@Entity(tableName = "recent_tracks")
data class RecentTrackEntity(
    @PrimaryKey val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val artworkUrl: String,
    val streamUrl: String,
    val durationSec: Int,
    val year: String,
    val language: String,
    val isLocal: Boolean,
    val localFilePath: String?,
    val qualityLabel: String,
    val playedAt: Long = System.currentTimeMillis()
) {
    fun toTrack(): Track = Track(
        id = id,
        title = title,
        artist = artist,
        album = album,
        artworkUrl = artworkUrl,
        streamUrl = streamUrl,
        durationSec = durationSec,
        year = year,
        language = language,
        isLocal = isLocal,
        localFilePath = localFilePath,
        qualityLabel = qualityLabel
    )
}

@Entity(tableName = "offline_tracks")
data class OfflineTrackEntity(
    @PrimaryKey val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val artworkUrl: String,
    val streamUrl: String,
    val durationSec: Int,
    val year: String,
    val language: String,
    val isLocal: Boolean,
    val localFilePath: String,
    val qualityLabel: String,
    val fileSizeBytes: Long,
    val savedAt: Long = System.currentTimeMillis()
) {
    fun toTrack(): Track = Track(
        id = id,
        title = title,
        artist = artist,
        album = album,
        artworkUrl = artworkUrl,
        streamUrl = streamUrl,
        durationSec = durationSec,
        year = year,
        language = language,
        isLocal = isLocal,
        localFilePath = localFilePath,
        qualityLabel = qualityLabel
    )
}

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "playlist_tracks",
    primaryKeys = ["playlistId", "trackId"],
    foreignKeys = [
        ForeignKey(
            entity = PlaylistEntity::class,
            parentColumns = ["id"],
            childColumns = ["playlistId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("playlistId"), Index("trackId")]
)
data class PlaylistTrackEntity(
    val playlistId: Long,
    val trackId: String,
    val title: String,
    val artist: String,
    val album: String,
    val artworkUrl: String,
    val streamUrl: String,
    val durationSec: Int,
    val year: String,
    val language: String,
    val isLocal: Boolean,
    val localFilePath: String?,
    val qualityLabel: String,
    val addedAt: Long = System.currentTimeMillis()
) {
    fun toTrack(): Track = Track(
        id = trackId,
        title = title,
        artist = artist,
        album = album,
        artworkUrl = artworkUrl,
        streamUrl = streamUrl,
        durationSec = durationSec,
        year = year,
        language = language,
        isLocal = isLocal,
        localFilePath = localFilePath,
        qualityLabel = qualityLabel
    )
}

fun Track.toLikedEntity(): LikedTrackEntity = LikedTrackEntity(
    id = id,
    title = title,
    artist = artist,
    album = album,
    artworkUrl = artworkUrl,
    streamUrl = streamUrl,
    durationSec = durationSec,
    year = year,
    language = language,
    isLocal = isLocal,
    localFilePath = localFilePath,
    qualityLabel = qualityLabel
)

fun Track.toRecentEntity(): RecentTrackEntity = RecentTrackEntity(
    id = id,
    title = title,
    artist = artist,
    album = album,
    artworkUrl = artworkUrl,
    streamUrl = streamUrl,
    durationSec = durationSec,
    year = year,
    language = language,
    isLocal = isLocal,
    localFilePath = localFilePath,
    qualityLabel = qualityLabel
)

fun Track.toOfflineEntity(localPath: String, sizeBytes: Long): OfflineTrackEntity = OfflineTrackEntity(
    id = id,
    title = title,
    artist = artist,
    album = album,
    artworkUrl = artworkUrl,
    streamUrl = streamUrl,
    durationSec = durationSec,
    year = year,
    language = language,
    isLocal = isLocal,
    localFilePath = localPath,
    qualityLabel = qualityLabel,
    fileSizeBytes = sizeBytes
)

fun Track.toPlaylistTrackEntity(playlistId: Long): PlaylistTrackEntity = PlaylistTrackEntity(
    playlistId = playlistId,
    trackId = id,
    title = title,
    artist = artist,
    album = album,
    artworkUrl = artworkUrl,
    streamUrl = streamUrl,
    durationSec = durationSec,
    year = year,
    language = language,
    isLocal = isLocal,
    localFilePath = localFilePath,
    qualityLabel = qualityLabel
)
