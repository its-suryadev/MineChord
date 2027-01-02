package com.example.data.remote

import com.example.data.local.SettingsStore
import com.example.data.model.AlbumSummary
import com.example.data.model.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

class JioSaavnClient(
    private val okHttpClient: OkHttpClient = defaultClient()
) {
    suspend fun searchSongs(
        baseUrl: String,
        query: String,
        limit: Int = 20
    ): Result<List<Track>> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanBase = SettingsStore.normalizeBaseUrl(baseUrl)
            val encoded = URLEncoder.encode(query.trim(), "UTF-8")
            val url = "$cleanBase/api/search/songs?query=$encoded&limit=$limit"
            val request = Request.Builder()
                .url(url)
                .header("Accept", "application/json")
                .build()

            okHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IllegalStateException("API returned HTTP ${response.code}")
                }
                val body = response.body?.string().orEmpty()
                if (body.isBlank()) {
                    throw IllegalStateException("Empty response from music API")
                }
                parseSongsResponse(body)
            }
        }
    }

    suspend fun searchAlbums(
        baseUrl: String,
        query: String,
        limit: Int = 14
    ): Result<List<AlbumSummary>> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanBase = SettingsStore.normalizeBaseUrl(baseUrl)
            val encoded = URLEncoder.encode(query.trim(), "UTF-8")
            val url = "$cleanBase/api/search/albums?query=$encoded&limit=$limit"
            val request = Request.Builder()
                .url(url)
                .header("Accept", "application/json")
                .build()

            okHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IllegalStateException("API returned HTTP ${response.code}")
                }
                val body = response.body?.string().orEmpty()
                if (body.isBlank()) {
                    throw IllegalStateException("Empty album response")
                }
                parseAlbumsResponse(body)
            }
        }
    }

    suspend fun fetchAlbumTracks(
        baseUrl: String,
        album: AlbumSummary
    ): Result<List<Track>> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanBase = SettingsStore.normalizeBaseUrl(baseUrl)
            if (album.id.isNotBlank() && !album.id.startsWith("local_")) {
                val encodedId = URLEncoder.encode(album.id.trim(), "UTF-8")
                val url = "$cleanBase/api/albums?id=$encodedId"
                val request = Request.Builder()
                    .url(url)
                    .header("Accept", "application/json")
                    .build()
                val fetched = runCatching {
                    okHttpClient.newCall(request).execute().use { response ->
                        if (!response.isSuccessful) return@use emptyList()
                        val body = response.body?.string().orEmpty()
                        if (body.isBlank()) return@use emptyList()
                        val parsed = parseSongsResponse(body)
                        parsed.map { t ->
                            if (t.album.isBlank()) t.copy(album = album.name) else t
                        }
                    }
                }.getOrDefault(emptyList())
                if (fetched.isNotEmpty()) return@runCatching fetched
            }
            // Fallback search by album name + artist if /api/albums returns empty or isn't supported
            val fallbackQuery = "${album.name} ${album.artist}".trim()
            val searched = searchSongs(baseUrl, fallbackQuery, limit = 16).getOrThrow()
            val normAlbum = normalizeSongTitle(album.name)
            val exactMatches = searched.filter {
                val candidate = normalizeSongTitle(it.album)
                candidate.isNotBlank() && (candidate == normAlbum || candidate.contains(normAlbum) || normAlbum.contains(candidate))
            }
            if (exactMatches.isNotEmpty()) exactMatches else searched
        }
    }

    private fun parseAlbumsResponse(rawJson: String): List<AlbumSummary> {
        val root = JSONObject(rawJson)
        val arr = root.optJSONObject("data")?.optJSONArray("results")
            ?: root.optJSONObject("data")?.optJSONArray("albums")
            ?: root.optJSONArray("data")
            ?: root.optJSONArray("results")
            ?: return emptyList()

        val albums = mutableListOf<AlbumSummary>()
        val seen = mutableSetOf<String>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val id = obj.optString("id").trim()
            val name = decodeHtml(obj.optString("name").ifBlank { obj.optString("title") })
            if (name.isBlank()) continue
            val key = id.ifBlank { normalizeSongTitle(name) }
            if (!seen.add(key)) continue
            val artist = decodeHtml(extractArtist(obj)).takeIf { it != "Unknown Artist" }.orEmpty()
            val artworkUrl = normalizeArtworkUrl(extractArtworkUrl(obj))
            val year = obj.optString("year").takeIf { it != "null" }.orEmpty()
            val songCount = obj.optInt("songCount", obj.optInt("playCount", 0).let { 0 })
                .takeIf { it > 0 } ?: obj.optJSONArray("songs")?.length() ?: 0
            val language = obj.optString("language").ifBlank { "hindi" }
            albums.add(
                AlbumSummary(
                    id = id,
                    name = name,
                    artist = artist,
                    artworkUrl = artworkUrl,
                    year = year,
                    songCount = songCount,
                    language = language
                )
            )
        }
        return albums
    }

    /**
     * Fetches real-time trending songs from the internet via public Apple Music Top Songs RSS
     * for the user's chosen country + song type/language(s), resolves playable streams via the
     * configured JioSaavn API, and strictly deduplicates by track ID and normalized title + artist.
     */
    suspend fun fetchLiveInternetTrending(
        baseUrl: String,
        targetCount: Int = 18,
        countryCode: String = "in",
        languages: Set<String> = setOf("hindi")
    ): Result<List<Track>> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanLangs = languages.map { it.trim().lowercase() }.filter { it.isNotBlank() }.toSet()
            val chartQueries = fetchAppleMusicTrendingQueries(countryCode)
            val collected = mutableListOf<Track>()
            val seenIds = mutableSetOf<String>()
            val seenSongKeys = mutableSetOf<String>()

            fun addUnique(candidate: Track): Boolean {
                if (candidate.streamUrl.isBlank()) return false
                val idKey = candidate.id.trim()
                val songKey = normalizeSongKey(candidate.title, candidate.artist)
                if (idKey.isNotEmpty() && idKey in seenIds) return false
                if (songKey.isNotEmpty() && songKey in seenSongKeys) return false
                if (idKey.isNotEmpty()) seenIds.add(idKey)
                if (songKey.isNotEmpty()) seenSongKeys.add(songKey)
                collected.add(candidate)
                return true
            }

            // If user picked specific song types/languages (not "all"), prioritize those picks first
            val useLangBoost = cleanLangs.isNotEmpty() && "all" !in cleanLangs
            if (useLangBoost) {
                val langQueries = cleanLangs.flatMap { lang ->
                    when (lang) {
                        "hindi" -> listOf("top hindi songs 2026", "latest bollywood hits")
                        "english" -> listOf("top english songs 2026", "billboard hot 100 hits")
                        "punjabi" -> listOf("trending punjabi songs 2026", "latest punjabi hits")
                        "tamil" -> listOf("top tamil songs 2026", "latest kollywood hits")
                        "telugu" -> listOf("top telugu songs 2026", "latest tollywood hits")
                        "marathi" -> listOf("top marathi songs 2026")
                        "bhojpuri" -> listOf("trending bhojpuri songs 2026")
                        "haryanvi" -> listOf("trending haryanvi songs 2026")
                        "malayalam" -> listOf("top malayalam songs 2026")
                        "bengali" -> listOf("top bengali songs 2026")
                        "korean" -> listOf("top kpop songs 2026", "trending korean songs")
                        "spanish" -> listOf("top spanish songs 2026", "latin viral hits")
                        else -> listOf("top $lang songs 2026")
                    }
                }
                for (q in langQueries.take(6)) {
                    if (collected.size >= targetCount) break
                    val results = searchSongs(baseUrl, q, limit = 10).getOrNull().orEmpty()
                    results.forEach { if (collected.size < targetCount) addUnique(it) }
                }
            }

            // Resolve live Apple Music RSS chart entries for the selected country
            val batches = chartQueries.take(24).chunked(6)
            for (batch in batches) {
                if (collected.size >= targetCount) break
                val batchResults = coroutineScope {
                    batch.map { (title, artist) ->
                        async {
                            val cleanTitle = cleanQueryPart(title)
                            val primaryArtist = artist.split(",", "&", "feat.", "ft.").firstOrNull().orEmpty().trim()
                            val query = "$cleanTitle $primaryArtist".trim()
                            searchSongs(baseUrl, query, limit = 3).getOrNull().orEmpty()
                                .firstOrNull { track ->
                                    track.streamUrl.isNotBlank() &&
                                        normalizeSongTitle(track.title).contains(normalizeSongTitle(cleanTitle).take(8), ignoreCase = true)
                                }
                                ?: searchSongs(baseUrl, cleanTitle, limit = 2).getOrNull().orEmpty()
                                    .firstOrNull { it.streamUrl.isNotBlank() }
                        }
                    }.awaitAll()
                }
                batchResults.filterNotNull().forEach { addUnique(it) }
            }

            // Supplement only if RSS returned fewer tracks than requested
            if (collected.size < targetCount) {
                val fallbackQueries = listOf(
                    "top hindi songs 2026",
                    "india viral hits",
                    "global top songs",
                    "latest chartbusters"
                )
                for (q in fallbackQueries) {
                    if (collected.size >= targetCount) break
                    val results = searchSongs(baseUrl, q, limit = 12).getOrNull().orEmpty()
                    results.forEach { if (collected.size < targetCount) addUnique(it) }
                }
            }

            if (collected.isEmpty()) {
                throw IllegalStateException("No trending tracks available right now")
            }
            collected
        }
    }

    /**
     * Fetches live Trending Albums using Apple Music Top Albums RSS for the user's selected
     * country combined with language-targeted album search queries.
     */
    suspend fun fetchTrendingAlbums(
        baseUrl: String,
        countryCode: String = "in",
        languages: Set<String> = setOf("hindi"),
        limit: Int = 14
    ): Result<List<AlbumSummary>> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanLangs = languages.map { it.trim().lowercase() }.filter { it.isNotBlank() }.toSet()
            val collected = mutableListOf<AlbumSummary>()
            val seen = mutableSetOf<String>()

            fun addUnique(album: AlbumSummary) {
                if (album.name.isBlank()) return
                val key = album.id.ifBlank { normalizeSongTitle(album.name) }
                if (seen.add(key)) collected.add(album)
            }

            // 1. Live Apple Music Top Albums RSS for selected country
            val rssAlbums = fetchAppleMusicTrendingAlbumQueries(countryCode).take(12)
            for (batch in rssAlbums.chunked(4)) {
                if (collected.size >= limit) break
                val resolved = coroutineScope {
                    batch.map { (title, artist) ->
                        async {
                            val cleanTitle = cleanQueryPart(title)
                            val primaryArtist = artist.split(",", "&", "feat.", "ft.").firstOrNull().orEmpty().trim()
                            searchAlbums(baseUrl, "$cleanTitle $primaryArtist".trim(), limit = 2).getOrNull().orEmpty()
                                .firstOrNull { it.name.isNotBlank() }
                        }
                    }.awaitAll()
                }
                resolved.filterNotNull().forEach(::addUnique)
            }

            // 2. Language-targeted trending album queries
            val queries = if (cleanLangs.isNotEmpty() && "all" !in cleanLangs) {
                cleanLangs.map { lang -> "trending $lang albums 2026" } + listOf("latest $countryCode hit albums")
            } else {
                listOf("trending bollywood albums 2026", "top english albums 2026", "viral hit albums 2026")
            }
            for (q in queries) {
                if (collected.size >= limit) break
                searchAlbums(baseUrl, q, limit = 10).getOrNull().orEmpty().forEach(::addUnique)
            }

            collected.take(limit)
        }
    }

    private fun fetchAppleMusicTrendingAlbumQueries(countryCode: String): List<Pair<String, String>> {
        val code = countryCode.trim().lowercase()
        val urls = when (code) {
            "global", "all", "" -> listOf(
                "https://rss.applemarketingtools.com/api/v2/in/music/most-played/15/albums.json",
                "https://rss.applemarketingtools.com/api/v2/us/music/most-played/15/albums.json"
            )
            "in" -> listOf(
                "https://rss.applemarketingtools.com/api/v2/in/music/most-played/15/albums.json",
                "https://rss.applemarketingtools.com/api/v2/us/music/most-played/10/albums.json"
            )
            else -> listOf(
                "https://rss.applemarketingtools.com/api/v2/$code/music/most-played/15/albums.json",
                "https://rss.applemarketingtools.com/api/v2/us/music/most-played/10/albums.json"
            )
        }
        return fetchRssNameArtistPairs(urls)
    }

    private fun fetchAppleMusicTrendingQueries(countryCode: String = "in"): List<Pair<String, String>> {
        val code = countryCode.trim().lowercase()
        val urls = when (code) {
            "global", "all", "" -> listOf(
                "https://rss.applemarketingtools.com/api/v2/in/music/most-played/20/songs.json",
                "https://rss.applemarketingtools.com/api/v2/us/music/most-played/20/songs.json"
            )
            "in" -> listOf(
                "https://rss.applemarketingtools.com/api/v2/in/music/most-played/30/songs.json",
                "https://rss.applemarketingtools.com/api/v2/us/music/most-played/15/songs.json"
            )
            else -> listOf(
                "https://rss.applemarketingtools.com/api/v2/$code/music/most-played/25/songs.json",
                "https://rss.applemarketingtools.com/api/v2/us/music/most-played/10/songs.json"
            )
        }
        return fetchRssNameArtistPairs(urls)
    }

    private fun fetchRssNameArtistPairs(urls: List<String>): List<Pair<String, String>> {
        val regionLists: List<List<Pair<String, String>>> = urls.mapNotNull { url ->
            runCatching<List<Pair<String, String>>?> {
                val req = Request.Builder()
                    .url(url)
                    .header("Accept", "application/json")
                    .build()
                okHttpClient.newCall(req).execute().use { res ->
                    if (!res.isSuccessful) return@use null
                    val body = res.body?.string().orEmpty()
                    val results = JSONObject(body).optJSONObject("feed")?.optJSONArray("results")
                        ?: return@use null
                    val items = mutableListOf<Pair<String, String>>()
                    for (i in 0 until results.length()) {
                        val obj = results.optJSONObject(i) ?: continue
                        val name = obj.optString("name").trim()
                        val artist = obj.optString("artistName").trim()
                        if (name.isNotBlank()) items.add(name to artist)
                    }
                    items
                }
            }.getOrNull()
        }
        // Strictly keep ALL India trending songs FIRST in chart order, then append global tracks
        val merged = mutableListOf<Pair<String, String>>()
        val seen = mutableSetOf<String>()
        for (list in regionLists) {
            for (pair in list) {
                val key = normalizeSongKey(pair.first, pair.second)
                if (key.isNotBlank() && seen.add(key)) {
                    merged.add(pair)
                }
            }
        }
        return merged
    }

    suspend fun testConnection(baseUrl: String): Result<Int> = withContext(Dispatchers.IO) {
        searchSongs(baseUrl = baseUrl, query = "hindi", limit = 5).map { it.size }
    }

    suspend fun downloadAudioFile(
        url: String,
        destFile: File,
        onProgress: (Float) -> Unit
    ): Result<Long> = withContext(Dispatchers.IO) {
        runCatching {
            destFile.parentFile?.mkdirs()
            val tmpFile = File(destFile.parentFile, "${destFile.name}.part")
            val request = Request.Builder().url(url).build()

            okHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IllegalStateException("Download failed (HTTP ${response.code})")
                }
                val body = response.body ?: throw IllegalStateException("Empty audio stream")
                val totalLength = body.contentLength()
                var downloaded = 0L

                body.byteStream().use { input ->
                    FileOutputStream(tmpFile).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            if (totalLength > 0L) {
                                onProgress((downloaded.toFloat() / totalLength.toFloat()).coerceIn(0f, 1f))
                            }
                        }
                        output.flush()
                    }
                }

                if (destFile.exists()) destFile.delete()
                if (!tmpFile.renameTo(destFile)) {
                    tmpFile.copyTo(destFile, overwrite = true)
                    tmpFile.delete()
                }
                onProgress(1f)
                destFile.length()
            }
        }
    }

    suspend fun resolveDownloadCandidates(
        baseUrl: String,
        track: Track,
        preferredQuality: String
    ): List<Pair<String, String>> = withContext(Dispatchers.IO) {
        val priority = listOf("48kbps", "96kbps", "12kbps", "160kbps", "320kbps")

        val ordered = LinkedHashMap<String, String>()

        // 1. Fetch official per-bitrate downloadUrl list for this song ID if possible
        if (!track.isLocal && track.id.isNotBlank()) {
            runCatching {
                val cleanBase = SettingsStore.normalizeBaseUrl(baseUrl)
                val encodedId = URLEncoder.encode(track.id, "UTF-8")
                val req = Request.Builder()
                    .url("$cleanBase/api/songs/$encodedId")
                    .header("Accept", "application/json")
                    .build()
                okHttpClient.newCall(req).execute().use { res ->
                    if (!res.isSuccessful) return@use
                    val body = res.body?.string().orEmpty()
                    if (body.isBlank()) return@use
                    val root = JSONObject(body)
                    val songObj = root.optJSONArray("data")?.optJSONObject(0)
                        ?: root.optJSONObject("data")
                        ?: root
                    val arr = songObj.optJSONArray("downloadUrl") ?: songObj.optJSONArray("download_url")
                    if (arr != null) {
                        for (target in priority) {
                            for (i in 0 until arr.length()) {
                                val entry = arr.optJSONObject(i) ?: continue
                                val q = entry.optString("quality")
                                val u = entry.optString("url").ifBlank { entry.optString("link") }
                                if (q.equals(target, ignoreCase = true) && u.startsWith("http")) {
                                    ordered.putIfAbsent(u, target)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Synthesize compact CDN bitrate swap URLs from track.streamUrl (e.g. _320.mp4 -> _96.mp4)
        if (track.streamUrl.startsWith("http")) {
            val bitrateRegex = Regex("([_-])(320|160|96|48|12)(\\.(?:mp4|m4a|mp3))(?:$|\\?)", RegexOption.IGNORE_CASE)
            val match = bitrateRegex.find(track.streamUrl)
            val bitrateGroup = match?.groups?.get(2)
            if (bitrateGroup != null) {
                for (target in priority) {
                    val num = target.removeSuffix("kbps")
                    val candidate = track.streamUrl.replaceRange(bitrateGroup.range, num)
                    if (candidate.startsWith("http")) {
                        ordered.putIfAbsent(candidate, target)
                    }
                }
            }
            ordered.putIfAbsent(track.streamUrl, track.qualityLabel.ifBlank { preferredQuality })
        }

        ordered.entries.map { it.key to it.value }
    }

    suspend fun downloadFirstAvailable(
        candidates: List<Pair<String, String>>,
        destDir: File,
        safeId: String,
        onProgress: (Float) -> Unit
    ): Result<Triple<File, Long, String>> = withContext(Dispatchers.IO) {
        if (candidates.isEmpty()) {
            return@withContext Result.failure(IllegalStateException("No downloadable stream URL available"))
        }
        var lastError: Throwable? = null
        for ((url, quality) in candidates) {
            val ext = when {
                url.contains(".mp3", ignoreCase = true) -> "mp3"
                url.contains(".m4a", ignoreCase = true) -> "m4a"
                else -> "mp4"
            }
            val destFile = File(destDir, "${safeId}.$ext")
            val result = downloadAudioFile(url, destFile, onProgress)
            if (result.isSuccess) {
                val bytes = result.getOrThrow()
                if (bytes >= 16 * 1024L) {
                    return@withContext Result.success(Triple(destFile, bytes, quality))
                } else {
                    runCatching { destFile.delete() }
                    lastError = IllegalStateException("Audio file was too small/invalid")
                }
            } else {
                lastError = result.exceptionOrNull()
            }
        }
        Result.failure(lastError ?: IllegalStateException("Download failed"))
    }

    private fun parseSongsResponse(rawJson: String): List<Track> {
        val root = JSONObject(rawJson)
        val resultsArray = extractResultsArray(root) ?: return emptyList()
        val tracks = mutableListOf<Track>()

        for (i in 0 until resultsArray.length()) {
            val item = resultsArray.optJSONObject(i) ?: continue
            val track = parseSingleTrack(item)
            if (track != null && track.streamUrl.isNotBlank()) {
                tracks.add(track)
            }
        }
        return tracks
    }

    private fun extractResultsArray(root: JSONObject): JSONArray? {
        root.optJSONObject("data")?.let { dataObj ->
            dataObj.optJSONArray("results")?.let { return it }
            dataObj.optJSONArray("songs")?.let { return it }
        }
        root.optJSONArray("data")?.let { return it }
        root.optJSONArray("results")?.let { return it }
        root.optJSONArray("songs")?.let { return it }
        return null
    }

    private fun parseSingleTrack(obj: JSONObject): Track? {
        val id = obj.optString("id").ifBlank { return null }
        val title = decodeHtml(obj.optString("name").ifBlank { obj.optString("title") })
        if (title.isBlank()) return null

        val artist = decodeHtml(extractArtist(obj))
        val album = decodeHtml(extractAlbum(obj))
        val artworkUrl = normalizeArtworkUrl(
            extractArtworkUrl(obj)
        )

        val (streamUrl, qualityLabel) = extractBestAudioUrl(obj)
        val durationSec = parseDurationSeconds(obj.opt("duration"))
        val year = obj.optString("year").takeIf { it != "null" }.orEmpty()
        val language = obj.optString("language").ifBlank { "hindi" }

        return Track(
            id = id,
            title = title,
            artist = artist,
            album = album,
            artworkUrl = artworkUrl,
            streamUrl = streamUrl,
            durationSec = durationSec,
            year = year,
            language = language,
            isLocal = false,
            qualityLabel = qualityLabel
        )
    }

    private fun extractArtist(obj: JSONObject): String {
        obj.optJSONObject("artists")?.optJSONArray("primary")?.let { primary ->
            val names = (0 until primary.length()).mapNotNull { idx ->
                primary.optJSONObject(idx)?.optString("name")?.takeIf { it.isNotBlank() }
            }
            if (names.isNotEmpty()) return names.joinToString(", ")
        }
        obj.optString("primaryArtists").takeIf { it.isNotBlank() && it != "null" }?.let { return it }
        obj.optString("singers").takeIf { it.isNotBlank() && it != "null" }?.let { return it }
        obj.optString("artist").takeIf { it.isNotBlank() && it != "null" }?.let { return it }
        obj.optJSONObject("more_info")?.optJSONObject("artistMap")?.optJSONArray("primary_artists")?.let { arr ->
            val names = (0 until arr.length()).mapNotNull { idx ->
                arr.optJSONObject(idx)?.optString("name")?.takeIf { it.isNotBlank() }
            }
            if (names.isNotEmpty()) return names.joinToString(", ")
        }
        return "Unknown Artist"
    }

    private fun extractAlbum(obj: JSONObject): String {
        obj.optJSONObject("album")?.optString("name")?.takeIf { it.isNotBlank() && it != "null" }?.let { return it }
        obj.optString("album").takeIf { it.isNotBlank() && it != "null" && !it.startsWith("{") }?.let { return it }
        return ""
    }

    private fun extractBestAudioUrl(obj: JSONObject): Pair<String, String> {
        val arr = obj.optJSONArray("downloadUrl") ?: obj.optJSONArray("download_url")
        if (arr != null && arr.length() > 0) {
            val priority = listOf("320kbps", "160kbps", "96kbps", "48kbps", "12kbps")
            for (target in priority) {
                for (i in 0 until arr.length()) {
                    val entry = arr.optJSONObject(i) ?: continue
                    val quality = entry.optString("quality")
                    val candidate = entry.optString("url").ifBlank { entry.optString("link") }
                    if (quality.equals(target, ignoreCase = true) && candidate.startsWith("http")) {
                        return candidate to target
                    }
                }
            }
            val lastObj = arr.optJSONObject(arr.length() - 1)
            val fallback = lastObj?.optString("url").orEmpty().ifBlank { lastObj?.optString("link").orEmpty() }
            val fallbackQuality = lastObj?.optString("quality").orEmpty()
            if (fallback.startsWith("http")) return fallback to fallbackQuality
        }
        val direct = obj.optString("url").ifBlank { obj.optString("media_url") }
        return if (direct.startsWith("http")) direct to "" else "" to ""
    }

    private fun extractArtworkUrl(obj: JSONObject): String {
        val preferred = listOf("500x500", "480x480", "150x150", "50x50")
        extractBestUrl(obj.optJSONArray("image"), preferred).takeIf { it.isNotBlank() }?.let { return it }
        extractBestUrl(obj.optJSONArray("images"), preferred).takeIf { it.isNotBlank() }?.let { return it }
        extractBestUrl(obj.optJSONObject("album")?.optJSONArray("image"), preferred).takeIf { it.isNotBlank() }?.let { return it }
        listOf("image", "artwork", "thumbnail", "cover").forEach { key ->
            val raw = obj.optString(key)
            if (raw.startsWith("http", ignoreCase = true) || raw.startsWith("//")) {
                return raw
            }
        }
        obj.optJSONObject("album")?.optString("image")
            ?.takeIf { it.startsWith("http", ignoreCase = true) || it.startsWith("//") }
            ?.let { return it }
        return ""
    }

    private fun extractBestUrl(arr: JSONArray?, preferredTokens: List<String>): String {
        if (arr == null || arr.length() == 0) return ""
        for (token in preferredTokens) {
            for (i in 0 until arr.length()) {
                val entry = arr.optJSONObject(i) ?: continue
                val quality = entry.optString("quality")
                val url = entry.optString("url")
                    .ifBlank { entry.optString("link") }
                    .ifBlank { entry.optString("src") }
                if (quality.contains(token, ignoreCase = true) && (url.startsWith("http", ignoreCase = true) || url.startsWith("//"))) {
                    return url
                }
            }
        }
        // Fallback: pick the last string or object entry in the array
        val lastObj = arr.optJSONObject(arr.length() - 1)
        if (lastObj != null) {
            val u = lastObj.optString("url")
                .ifBlank { lastObj.optString("link") }
                .ifBlank { lastObj.optString("src") }
            if (u.startsWith("http", ignoreCase = true) || u.startsWith("//")) return u
        }
        val lastStr = arr.optString(arr.length() - 1)
        return if (lastStr.startsWith("http", ignoreCase = true) || lastStr.startsWith("//")) lastStr else ""
    }

    private fun normalizeArtworkUrl(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isBlank()) return ""
        val httpsUrl = when {
            trimmed.startsWith("//") -> "https:$trimmed"
            trimmed.startsWith("http://", ignoreCase = true) -> "https://" + trimmed.removePrefix("http://").removePrefix("HTTP://")
            else -> trimmed
        }
        return httpsUrl
            .replace("-50x50.", "-500x500.")
            .replace("-150x150.", "-500x500.")
            .replace("_50x50.", "_500x500.")
            .replace("_150x150.", "_500x500.")
    }

    private fun parseDurationSeconds(raw: Any?): Int {
        return when (raw) {
            is Int -> raw
            is Long -> raw.toInt()
            is Double -> raw.toInt()
            is String -> raw.toIntOrNull() ?: 0
            else -> 0
        }.coerceAtLeast(0)
    }

    companion object {
        private val PAREN_NOISE_REGEX = Regex("\\s*\\([^)]*(?:from|feat|ft|version|remix|lofi|slowed|reverb|unplugged|original|movie|audio|video)[^)]*\\)", RegexOption.IGNORE_CASE)
        private val NON_ALNUM_REGEX = Regex("[^a-z0-9\\s]")
        private val MULTI_SPACE_REGEX = Regex("\\s+")

        fun normalizeSongTitle(raw: String): String {
            return decodeHtml(raw)
                .replace(PAREN_NOISE_REGEX, " ")
                .substringBefore(" - ")
                .lowercase()
                .replace(NON_ALNUM_REGEX, " ")
                .replace(MULTI_SPACE_REGEX, " ")
                .trim()
        }

        private fun cleanQueryPart(raw: String): String {
            return decodeHtml(raw)
                .replace(PAREN_NOISE_REGEX, " ")
                .substringBefore(" - ")
                .trim()
        }

        fun normalizeSongKey(title: String, artist: String): String {
            val cleanTitle = normalizeSongTitle(title)
            val primaryArtist = decodeHtml(artist)
                .split(",", "&", "feat.", "ft.")
                .firstOrNull()
                .orEmpty()
                .lowercase()
                .replace(NON_ALNUM_REGEX, " ")
                .replace(MULTI_SPACE_REGEX, " ")
                .trim()
            return if (cleanTitle.isBlank()) "" else "$cleanTitle|$primaryArtist"
        }

        fun deduplicateTracks(
            tracks: List<Track>,
            excludeIds: Set<String> = emptySet(),
            excludeSongKeys: Set<String> = emptySet()
        ): List<Track> {
            val seenIds = excludeIds.toMutableSet()
            val seenKeys = excludeSongKeys.toMutableSet()
            val out = mutableListOf<Track>()
            for (track in tracks) {
                val id = track.id.trim()
                val key = normalizeSongKey(track.title, track.artist)
                if (id.isNotEmpty() && id in seenIds) continue
                if (key.isNotEmpty() && key in seenKeys) continue
                if (id.isNotEmpty()) seenIds.add(id)
                if (key.isNotEmpty()) seenKeys.add(key)
                out.add(track)
            }
            return out
        }

        fun decodeHtml(input: String): String {
            return input
                .replace("&quot;", "\"")
                .replace("&#039;", "'")
                .replace("&apos;", "'")
                .replace("&amp;", "&")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&#x27;", "'")
                .trim()
        }

        fun defaultClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }
}
