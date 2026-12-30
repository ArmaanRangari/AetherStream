package com.aetherstream.app.player

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class ParsedVideoQuery(
    val title: String,
    val year: String? = null,
    val season: Int? = null,
    val episode: Int? = null,
)

data class OnlineSubtitleItem(
    val id: String,
    val langCode: String,
    val langName: String,
    val url: String,
    val indexInLang: Int,
)

data class OnlineSubtitleSearchResult(
    val matchedLabel: String,
    val imdbId: String,
    val items: List<OnlineSubtitleItem>,
)

object OnlineSubtitleClient {

    private val http: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(18, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    private val langMap = mapOf(
        "eng" to "English",
        "en" to "English",
        "hin" to "Hindi",
        "hi" to "Hindi",
        "tam" to "Tamil",
        "tel" to "Telugu",
        "mal" to "Malayalam",
        "kan" to "Kannada",
        "ben" to "Bengali",
        "mar" to "Marathi",
        "spa" to "Spanish",
        "fre" to "French",
        "fra" to "French",
        "ger" to "German",
        "deu" to "German",
        "ita" to "Italian",
        "por" to "Portuguese",
        "pob" to "Portuguese (BR)",
        "rus" to "Russian",
        "jpn" to "Japanese",
        "kor" to "Korean",
        "chi" to "Chinese",
        "zho" to "Chinese",
        "ara" to "Arabic",
        "tur" to "Turkish",
        "ind" to "Indonesian",
        "msa" to "Malay",
        "vie" to "Vietnamese",
        "tha" to "Thai",
        "dut" to "Dutch",
        "nld" to "Dutch",
        "pol" to "Polish",
        "ukr" to "Ukrainian",
    )

    fun parseQueryFromMedia(displayTitle: String, rawFileName: String): ParsedVideoQuery {
        val combined = "$displayTitle $rawFileName"
        val seMatch = Regex("""(?i)\bS(\d{1,2})\s*[.\-_ ]?\s*E(\d{1,2})\b""").find(combined)
            ?: Regex("""(?i)\b(\d{1,2})x(\d{1,2})\b""").find(combined)
        val season = seMatch?.groupValues?.getOrNull(1)?.toIntOrNull()
        val episode = seMatch?.groupValues?.getOrNull(2)?.toIntOrNull()

        val source = displayTitle.ifBlank { rawFileName }
            .replace(Regex("""\.[a-zA-Z0-9]{2,4}$"""), "")
            .replace(Regex("""\[[^\]]*]"""), " ")
            .replace(Regex("""\([^)]*\)"""), " ")
            .replace(Regex("""[._]+"""), " ")

        val yearMatch = Regex("""\b(19\d{2}|20\d{2})\b""").find(source)
        val year = yearMatch?.groupValues?.getOrNull(1)

        var cutIdx = source.length
        val stopPatterns = listOf(
            Regex("""(?i)\bS\d{1,2}\s*E\d{1,2}\b"""),
            Regex("""(?i)\b\d{1,2}x\d{1,2}\b"""),
            Regex("""(?i)\b(2160p|1080p|720p|480p|360p|4k|uhd|web[\s-]?dl|webrip|bluray|brrip|hdrip|dvdrip|camrip|amzn|nf|hotstar|dsnp|ddp\d|aac|ac3|atmos|x26[45]|h\.?26[45]|hevc|avc|10bit|hdr|dv|dual[\s-]?audio|esub|msub|hindi|tamil|telugu|english)\b"""),
        )
        for (rx in stopPatterns) {
            val idx = rx.find(source)?.range?.first
            if (idx != null && idx in 2 until cutIdx) cutIdx = idx
        }
        if (yearMatch != null && yearMatch.range.first in 2 until cutIdx) {
            cutIdx = yearMatch.range.first
        }

        val cleanTitle = source.substring(0, cutIdx)
            .replace(Regex("""\s+"""), " ")
            .trim(' ', '-', '|', ':', '.', '_')
            .ifBlank { displayTitle.trim() }

        return ParsedVideoQuery(
            title = cleanTitle,
            year = year,
            season = season,
            episode = episode,
        )
    }

    suspend fun searchSubtitles(
        query: String,
        year: String? = null,
        season: Int? = null,
        episode: Int? = null,
        tmdbApiKey: String? = null,
    ): Result<OnlineSubtitleSearchResult> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanQuery = query.trim()
            require(cleanQuery.isNotBlank()) { "Enter a movie or series title to search" }

            val isSeries = season != null && episode != null && season > 0 && episode > 0
            val resolved = resolveImdbIdViaCinemeta(cleanQuery, year, isSeries)
                ?: resolveImdbIdViaTmdb(cleanQuery, year, isSeries, tmdbApiKey)
                ?: error("No matching title found for \"$cleanQuery\"")

            val (imdbId, matchedLabel, resolvedIsSeries) = resolved
            val mediaType = if (resolvedIsSeries && isSeries) "series" else "movie"
            val idParam = if (mediaType == "series") "$imdbId:$season:$episode" else imdbId
            val subUrl = "https://opensubtitles-v3.strem.io/subtitles/$mediaType/$idParam.json"

            val body = getJson(subUrl) ?: error("OpenSubtitles server did not respond")
            val arr = body.optJSONArray("subtitles") ?: error("No subtitles returned")

            val rawItems = mutableListOf<Triple<String, String, String>>()
            val seenUrls = HashSet<String>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val url = obj.optString("url").trim()
                if (url.isBlank() || !seenUrls.add(url)) continue
                val code = obj.optString("lang").lowercase().ifBlank { "und" }
                val id = obj.optString("id").ifBlank { "${code}_$i" }
                rawItems.add(Triple(id, code, url))
            }

            if (rawItems.isEmpty()) {
                error("No online subtitles found for $matchedLabel")
            }

            // Sort English first, then Hindi, then alphabetically by language name
            val sorted = rawItems.sortedWith(
                compareBy<Triple<String, String, String>> { (_, code, _) ->
                    when (code) {
                        "eng", "en" -> 0
                        "hin", "hi" -> 1
                        else -> 2
                    }
                }.thenBy { (_, code, _) -> langNameFor(code) },
            )

            val langCounters = HashMap<String, Int>()
            val items = sorted.map { (id, code, url) ->
                val name = langNameFor(code)
                val count = (langCounters[name] ?: 0) + 1
                langCounters[name] = count
                OnlineSubtitleItem(
                    id = id,
                    langCode = code,
                    langName = name,
                    url = url,
                    indexInLang = count,
                )
            }

            OnlineSubtitleSearchResult(
                matchedLabel = matchedLabel,
                imdbId = imdbId,
                items = items,
            )
        }
    }

    suspend fun downloadSubtitle(context: Context, item: OnlineSubtitleItem): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val req = Request.Builder()
                .url(item.url)
                .header("User-Agent", "AetherStream/1.0")
                .build()
            http.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) error("Download failed (HTTP ${resp.code})")
                val bytes = resp.body?.bytes() ?: error("Empty subtitle file")
                if (bytes.size < 16) error("Subtitle file is empty or invalid")

                val dir = File(context.cacheDir, "online_subs").apply { mkdirs() }
                val safeId = item.id.replace(Regex("[^A-Za-z0-9_-]"), "_").take(32)
                val outFile = File(dir, "sub_${item.langCode}_${safeId}.srt")
                val text = bytes.toString(Charsets.UTF_8).removePrefix("\uFEFF")
                outFile.writeText(text, Charsets.UTF_8)
                outFile
            }
        }
    }

    private fun langNameFor(code: String): String {
        val lower = code.lowercase()
        return langMap[lower] ?: lower.uppercase()
    }

    private fun resolveImdbIdViaCinemeta(
        query: String,
        year: String?,
        preferSeries: Boolean,
    ): Triple<String, String, Boolean>? {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val order = if (preferSeries) listOf("series", "movie") else listOf("movie", "series")
        for (type in order) {
            val url = "https://v3-cinemeta.strem.io/catalog/$type/top/search=$encoded.json"
            val json = getJson(url) ?: continue
            val metas = json.optJSONArray("metas") ?: continue
            if (metas.length() == 0) continue

            var bestIdx = 0
            if (!year.isNullOrBlank()) {
                for (i in 0 until minOf(metas.length(), 8)) {
                    val m = metas.optJSONObject(i) ?: continue
                    if (m.optString("releaseInfo").contains(year)) {
                        bestIdx = i
                        break
                    }
                }
            }

            val picked = metas.optJSONObject(bestIdx) ?: continue
            val id = picked.optString("id").trim()
            if (!id.startsWith("tt")) continue
            val name = picked.optString("name").ifBlank { query }
            val rel = picked.optString("releaseInfo").take(4)
            val label = if (rel.isNotBlank()) "$name ($rel)" else name
            return Triple(id, label, type == "series")
        }
        return null
    }

    private fun resolveImdbIdViaTmdb(
        query: String,
        year: String?,
        preferSeries: Boolean,
        apiKey: String?,
    ): Triple<String, String, Boolean>? {
        val key = apiKey?.trim().orEmpty()
        if (key.isBlank()) return null
        val encoded = URLEncoder.encode(query, "UTF-8")
        val searchUrl = "https://api.themoviedb.org/3/search/multi?api_key=$key&query=$encoded"
        val json = getJson(searchUrl) ?: return null
        val results = json.optJSONArray("results") ?: return null
        if (results.length() == 0) return null

        var picked: JSONObject? = null
        val desiredType = if (preferSeries) "tv" else "movie"
        for (i in 0 until minOf(results.length(), 10)) {
            val r = results.optJSONObject(i) ?: continue
            val mt = r.optString("media_type")
            if (mt != "movie" && mt != "tv") continue
            val rYear = (r.optString("release_date").ifBlank { r.optString("first_air_date") }).take(4)
            if (mt == desiredType && (year.isNullOrBlank() || rYear == year)) {
                picked = r
                break
            }
            if (picked == null) picked = r
        }
        val match = picked ?: return null
        val tmdbId = match.optInt("id", 0)
        if (tmdbId <= 0) return null
        val mt = if (match.optString("media_type") == "tv") "tv" else "movie"
        val extJson = getJson("https://api.themoviedb.org/3/$mt/$tmdbId/external_ids?api_key=$key") ?: return null
        val imdbId = extJson.optString("imdb_id").trim()
        if (!imdbId.startsWith("tt")) return null
        val title = match.optString("title").ifBlank { match.optString("name").ifBlank { query } }
        val rYear = (match.optString("release_date").ifBlank { match.optString("first_air_date") }).take(4)
        val label = if (rYear.isNotBlank()) "$title ($rYear)" else title
        return Triple(imdbId, label, mt == "tv")
    }

    private fun getJson(url: String): JSONObject? {
        return runCatching {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "AetherStream/1.0")
                .build()
            http.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@runCatching null
                val raw = resp.body?.string().orEmpty()
                if (raw.isBlank()) null else JSONObject(raw)
            }
        }.getOrNull()
    }
}