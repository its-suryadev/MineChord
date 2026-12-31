package com.example.data.remote

import com.example.data.model.LyricLine
import com.example.data.model.LyricsState
import com.example.data.model.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

class LrclibClient(
    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()
) {
    suspend fun fetchLyrics(track: Track): LyricsState = withContext(Dispatchers.IO) {
        if (track.title.isBlank()) return@withContext LyricsState.NotFound("No title available")

        // First try exact /api/get
        val primaryArtist = track.artist.split(",", "&", "feat.", "ft.")
            .firstOrNull()?.trim().orEmpty()
        val exact = queryGet(
            trackName = track.title,
            artistName = primaryArtist,
            albumName = track.album,
            durationSec = track.durationSec
        )
        if (exact != null) return@withContext exact

        // Fallback to /api/search for broader Bollywood/Hindi matching
        val searched = querySearch(track.title, primaryArtist)
        if (searched != null) return@withContext searched

        LyricsState.NotFound("No synced lyrics found for this track.")
    }

    private fun queryGet(
        trackName: String,
        artistName: String,
        albumName: String,
        durationSec: Int
    ): LyricsState? {
        return runCatching {
            val params = buildList {
                add("track_name=${encode(trackName)}")
                if (artistName.isNotBlank() && artistName != "Unknown Artist") {
                    add("artist_name=${encode(artistName)}")
                }
                if (albumName.isNotBlank() && albumName != "Single" && albumName != "Local Audio") {
                    add("album_name=${encode(albumName)}")
                }
                if (durationSec > 0) {
                    add("duration=$durationSec")
                }
            }.joinToString("&")

            val request = Request.Builder()
                .url("https://lrclib.net/api/get?$params")
                .header("Accept", "application/json")
                .header("User-Agent", "MineChordMusicPlayer/1.0")
                .build()

            okHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return null
                val body = response.body?.string().orEmpty()
                if (body.isBlank()) return null
                parseLyricsObject(JSONObject(body))
            }
        }.getOrNull()
    }

    private fun querySearch(trackName: String, artistName: String): LyricsState? {
        return runCatching {
            val query = "$trackName ${if (artistName == "Unknown Artist") "" else artistName}".trim()
            val request = Request.Builder()
                .url("https://lrclib.net/api/search?q=${encode(query)}")
                .header("Accept", "application/json")
                .header("User-Agent", "MineChordMusicPlayer/1.0")
                .build()

            okHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return null
                val body = response.body?.string().orEmpty()
                if (body.isBlank()) return null
                val arr = JSONArray(body)
                if (arr.length() == 0) return null

                // Prefer synced Roman/Hinglish lyrics first, then any synced lyrics, then plain
                var firstSynced: LyricsState? = null
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val synced = obj.optString("syncedLyrics")
                    if (synced.isNotBlank() && synced != "null") {
                        val parsed = parseLyricsObject(obj) ?: continue
                        if (!HinglishTransliterator.containsDevanagari(synced)) {
                            return parsed
                        }
                        if (firstSynced == null) firstSynced = parsed
                    }
                }
                if (firstSynced != null) return firstSynced
                parseLyricsObject(arr.optJSONObject(0) ?: return null)
            }
        }.getOrNull()
    }

    private fun parseLyricsObject(obj: JSONObject): LyricsState? {
        val syncedRaw = obj.optString("syncedLyrics").takeIf { it.isNotBlank() && it != "null" }
        if (syncedRaw != null) {
            val rawLines = parseLrc(syncedRaw)
            if (rawLines.isNotEmpty()) {
                val hasDevanagari = rawLines.any { HinglishTransliterator.containsDevanagari(it.originalText) }
                val lines = if (hasDevanagari) {
                    rawLines.map { line ->
                        line.copy(text = HinglishTransliterator.toHinglish(line.originalText))
                    }
                } else {
                    rawLines
                }
                return LyricsState.Synced(
                    lines = lines,
                    hasDevanagariOriginal = hasDevanagari
                )
            }
        }
        val plainRaw = obj.optString("plainLyrics").takeIf { it.isNotBlank() && it != "null" }
        if (plainRaw != null) {
            val original = plainRaw.trim()
            val hasDevanagari = HinglishTransliterator.containsDevanagari(original)
            val hinglish = if (hasDevanagari) {
                original.lineSequence().joinToString("\n") { HinglishTransliterator.toHinglish(it) }
            } else {
                original
            }
            return LyricsState.Plain(
                text = hinglish,
                originalText = original,
                hasDevanagariOriginal = hasDevanagari
            )
        }
        return null
    }

    private fun encode(value: String): String = URLEncoder.encode(value.trim(), "UTF-8")

    companion object {
        private val LRC_REGEX = Regex("""\[(\d{1,2}):(\d{2})(?:\.(\d{1,3}))?\]""")

        fun parseLrc(raw: String): List<LyricLine> {
            val result = mutableListOf<LyricLine>()
            raw.lineSequence().forEach { line ->
                val matches = LRC_REGEX.findAll(line).toList()
                if (matches.isEmpty()) return@forEach
                val text = line.replace(LRC_REGEX, "").trim()
                if (text.isEmpty()) return@forEach
                matches.forEach { match ->
                    val mins = match.groupValues[1].toLongOrNull() ?: 0L
                    val secs = match.groupValues[2].toLongOrNull() ?: 0L
                    val fracStr = match.groupValues[3]
                    val ms = when (fracStr.length) {
                        1 -> (fracStr.toLongOrNull() ?: 0L) * 100L
                        2 -> (fracStr.toLongOrNull() ?: 0L) * 10L
                        3 -> fracStr.toLongOrNull() ?: 0L
                        else -> 0L
                    }
                    result.add(
                        LyricLine(
                            timeMs = mins * 60_000L + secs * 1_000L + ms,
                            text = text,
                            originalText = text
                        )
                    )
                }
            }
            return result.sortedBy { it.timeMs }
        }
    }
}
