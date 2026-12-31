package com.aetherstream.app.player

import com.aetherstream.app.data.MediaItem
import `is`.xyz.mpv.MPVLib
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import kotlin.math.abs
import kotlin.math.max

enum class SkipSegmentType(val label: String) {
    RECAP("Recap"),
    INTRO("Intro"),
    CREDITS("Credits"),
}

data class SkipSegment(
    val type: SkipSegmentType,
    val startSec: Double,
    val endSec: Double,
    val source: String,
) {
    val id: String get() = "${type.name}_${startSec.toInt()}_${endSec.toInt()}"
}

object SkipSegmentResolver {
    private val http = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(7, TimeUnit.SECONDS)
        .build()

    private val onlineCache = ConcurrentHashMap<String, List<SkipSegment>>()
    private val tmdbTvIdCache = ConcurrentHashMap<String, Int>()
    private val imdbIdCache = ConcurrentHashMap<Int, String>()

    private val sxeRegex = Regex("""(?i)\bS(\d{1,2})[\s._-]*E(\d{1,3})\b""")
    private val xRegex = Regex("""(?i)\b(\d{1,2})x(\d{1,3})\b""")
    private val wordRegex = Regex("""(?i)\bSeason[\s._-]*(\d{1,2})\b.*?\b(?:Episode|Ep)[\s._-]*(\d{1,3})\b""")
    private val yearRegex = Regex("""\b(19[5-9]\d|20[0-3]\d)\b""")

    private val recapChapterRegex = Regex("""(?i)^(?:recap|previously(?:\s+on.*)?|last\s+time(?:\s+on.*)?)$""")
    private val introChapterRegex = Regex("""(?i)^(?:intro|opening|op|op\s*\d*|opening\s+(?:credits|theme|sequence|song)|title\s+sequence|main\s+title(?:s)?|theme\s+song|prologue\s+op)$""")
    private val creditsChapterRegex = Regex("""(?i)^(?:credits|end\s+credits|closing(?:\s+credits)?|ending|ed|ed\s*\d*|ending\s+(?:theme|credits|song)|outro)$""")

    private data class CandidateSegment(
        val type: SkipSegmentType,
        val startSec: Double,
        val endSec: Double,
        val source: String,
        val weight: Double,
        val verified: Boolean = false,
    )

    private data class IntroDbResult(
        val candidates: List<CandidateSegment>,
        val absentTypes: Set<SkipSegmentType>,
    )

    fun extractEmbeddedChapters(durationSec: Double): List<SkipSegment> {
        val count = runCatching { MPVLib.getPropertyInt("chapter-list/count") }.getOrNull() ?: 0
        if (count <= 0) return emptyList()

        data class RawChapter(val title: String, val startSec: Double)
        val chapters = mutableListOf<RawChapter>()
        for (i in 0 until count) {
            val title = runCatching { MPVLib.getPropertyString("chapter-list/$i/title") }.getOrNull()?.trim().orEmpty()
            val time = runCatching { MPVLib.getPropertyDouble("chapter-list/$i/time") }.getOrNull() ?: continue
            if (time >= 0.0) chapters += RawChapter(title, time)
        }
        if (chapters.isEmpty()) return emptyList()

        val out = mutableListOf<SkipSegment>()
        for (i in chapters.indices) {
            val ch = chapters[i]
            val title = ch.title
            if (title.isBlank()) continue
            val end = if (i + 1 < chapters.size) chapters[i + 1].startSec else durationSec
            val len = end - ch.startSec
            if (end <= ch.startSec || len < 5.0) continue

            val type = when {
                recapChapterRegex.matches(title) && len <= 240.0 -> SkipSegmentType.RECAP
                introChapterRegex.matches(title) && len <= 240.0 -> SkipSegmentType.INTRO
                creditsChapterRegex.matches(title) && (durationSec <= 0.0 || ch.startSec >= durationSec * 0.55) -> SkipSegmentType.CREDITS
                else -> null
            } ?: continue

            if (out.none { it.type == type }) {
                out += SkipSegment(type = type, startSec = ch.startSec, endSec = end, source = "chapters")
            }
        }
        return out
    }

    suspend fun fetchOnlineSegments(
        item: MediaItem,
        tmdbApiKey: String,
        durationSec: Double,
    ): List<SkipSegment> = withContext(Dispatchers.IO) {
        onlineCache[item.key]?.let { return@withContext it }

        val epInfo = parseEpisodeInfo(item)
        if (epInfo == null) {
            onlineCache[item.key] = emptyList()
            return@withContext emptyList()
        }

        val (season, episode) = epInfo
        val tmdbId = resolveTmdbTvId(item, tmdbApiKey)
        if (tmdbId == null) {
            onlineCache[item.key] = emptyList()
            return@withContext emptyList()
        }

        val imdbId = resolveImdbId(tmdbId, tmdbApiKey)

        val (theIntroDbList, introDbRes, introHaterList) = coroutineScope {
            val d1 = async { fetchTheIntroDb(tmdbId, season, episode, durationSec) }
            val d2 = async {
                if (!imdbId.isNullOrBlank()) fetchIntroDb(imdbId, season, episode, durationSec)
                else IntroDbResult(emptyList(), emptySet())
            }
            val d3 = async { fetchIntroHater(tmdbId, imdbId, season, episode, durationSec) }
            Triple(d1.await(), d2.await(), d3.await())
        }

        val allCandidates = theIntroDbList + introDbRes.candidates + introHaterList
        val result = resolveConsensus(allCandidates, introDbRes.absentTypes)
        onlineCache[item.key] = result
        result
    }

    private fun resolveConsensus(
        candidates: List<CandidateSegment>,
        absentTypes: Set<SkipSegmentType>,
    ): List<SkipSegment> {
        if (candidates.isEmpty()) return emptyList()
        val out = mutableListOf<SkipSegment>()
        val toleranceSec = 6.0

        for (type in SkipSegmentType.entries) {
            val list = candidates.filter { it.type == type }
            if (list.isEmpty()) continue

            // Build agreement clusters where start & end are within +-6s
            val clusters = mutableListOf<MutableList<CandidateSegment>>()
            for (cand in list) {
                val match = clusters.firstOrNull { cluster ->
                    cluster.any { existing ->
                        existing.source != cand.source &&
                            abs(existing.startSec - cand.startSec) <= toleranceSec &&
                            abs(existing.endSec - cand.endSec) <= toleranceSec
                    }
                }
                if (match != null) match += cand else clusters += mutableListOf(cand)
            }

            // Rank clusters by distinct source count first, then verified flag, then total weight
            val ranked = clusters.sortedWith(
                compareByDescending<List<CandidateSegment>> { c -> c.map { it.source }.distinct().size }
                    .thenByDescending { c -> if (c.any { it.verified }) 1 else 0 }
                    .thenByDescending { c -> c.sumOf { it.weight } },
            )

            val best = ranked.first()
            val distinctSources = best.map { it.source }.distinct()
            val hasVerified = best.any { it.verified }

            if (distinctSources.size >= 2) {
                // Majority consensus (2/3 or 3/3 DBs agree) -> take median timestamps
                val startMed = median(best.map { it.startSec })
                val endMed = median(best.map { it.endSec })
                out += SkipSegment(
                    type = type,
                    startSec = startMed,
                    endSec = endMed,
                    source = "consensus:${distinctSources.joinToString("+")}",
                )
            } else {
                // Single-source or conflicting DBs
                if (type in absentTypes && !hasVerified) continue
                val distinctTotalSources = list.map { it.source }.distinct().size
                val top = best.maxBy { it.weight }
                if (distinctTotalSources >= 2) {
                    // DBs actively disagreed -> only accept verified or high-confidence entry
                    if (!top.verified && top.weight < 0.78) continue
                } else {
                    // Only 1 DB had data -> require reasonable confidence
                    if (!top.verified && top.weight < 0.55) continue
                }
                out += SkipSegment(
                    type = type,
                    startSec = top.startSec,
                    endSec = top.endSec,
                    source = top.source,
                )
            }
        }
        return out.sortedBy { it.startSec }
    }

    private fun median(values: List<Double>): Double {
        val sorted = values.sorted()
        val mid = sorted.size / 2
        return if (sorted.size % 2 == 1) sorted[mid] else (sorted[mid - 1] + sorted[mid]) / 2.0
    }

    private fun isValidSegment(type: SkipSegmentType, startSec: Double, endSec: Double, durationSec: Double): Boolean {
        val len = endSec - startSec
        if (startSec < 0.0 || len < 5.0) return false
        if (durationSec > 10.0 && startSec >= durationSec - 2.0) return false
        return when (type) {
            SkipSegmentType.RECAP -> len <= 240.0 && (durationSec <= 60.0 || startSec <= max(300.0, durationSec * 0.35))
            SkipSegmentType.INTRO -> len <= 210.0 && (durationSec <= 60.0 || startSec <= durationSec * 0.55)
            SkipSegmentType.CREDITS -> durationSec <= 60.0 || startSec >= durationSec * 0.55
        }
    }

    private fun parseEpisodeInfo(item: MediaItem): Pair<Int, Int>? {
        val candidates = listOf(item.rawFileName, item.meta.displayTitle, item.caption)
        for (text in candidates) {
            if (text.isBlank()) continue
            for (rx in listOf(sxeRegex, xRegex, wordRegex)) {
                val m = rx.find(text) ?: continue
                val s = m.groupValues[1].toIntOrNull() ?: continue
                val e = m.groupValues[2].toIntOrNull() ?: continue
                if (s in 0..99 && e in 1..999) return s to e
            }
        }
        return null
    }

    private fun cleanShowQuery(raw: String): String {
        var s = raw
        s = s.replace(Regex("""(?i)\.[a-z0-9]{2,4}$"""), "")
        s = s.replace(Regex("""(?i)\bS\d{1,2}[\s._-]*E\d{1,3}.*$"""), "")
        s = s.replace(Regex("""(?i)\b\d{1,2}x\d{1,3}.*$"""), "")
        s = s.replace(Regex("""(?i)\bSeason[\s._-]*\d{1,2}.*$"""), "")
        s = s.replace(Regex("""\[[^\]]*\]|\([^)]*\)"""), " ")
        s = s.replace(Regex("""(?i)\b(?:2160p|1080p|720p|480p|4k|web-?dl|webrip|bluray|remux|hdr10\+?|dv|hevc|x265|x264|10bit|dual\s*audio|hindi|english|esub|mkv|mp4)\b.*$"""), "")
        s = s.replace(Regex("""[._]+"""), " ")
        s = s.replace(Regex("""\s+"""), " ").trim(' ', '-', '_', ':', '|')
        return s
    }

    private fun normTokens(s: String): List<String> =
        s.lowercase()
            .replace(Regex("""[^a-z0-9]+"""), " ")
            .trim()
            .split(Regex("""\s+"""))
            .filter { it.isNotBlank() }

    private fun titleSimilarity(query: String, candidate: String): Double {
        val qTokens = normTokens(query)
        val cTokens = normTokens(candidate)
        if (qTokens.isEmpty() || cTokens.isEmpty()) return 0.0
        val qStr = qTokens.joinToString(" ")
        val cStr = cTokens.joinToString(" ")
        if (qStr == cStr) return 1.0
        val qSet = qTokens.toSet()
        val cSet = cTokens.toSet()
        val inter = qSet.intersect(cSet).size.toDouble()
        val union = qSet.union(cSet).size.toDouble()
        val jaccard = if (union > 0.0) inter / union else 0.0
        val containment = inter / minOf(qSet.size, cSet.size).toDouble()
        return max(jaccard, containment * 0.85)
    }

    private fun resolveTmdbTvId(item: MediaItem, apiKey: String): Int? {
        if (apiKey.isBlank()) return null
        val yearHint = yearRegex.find(item.rawFileName)?.groupValues?.getOrNull(1)
            ?: yearRegex.find(item.channelTitle)?.groupValues?.getOrNull(1)

        val queries = linkedSetOf<String>()
        val fromFile = cleanShowQuery(item.rawFileName)
        val fromDisplay = cleanShowQuery(item.meta.displayTitle)
        val fromChannel = cleanShowQuery(item.channelTitle)
        if (fromFile.length >= 2) queries += fromFile
        if (fromDisplay.length >= 2) queries += fromDisplay
        if (fromChannel.length >= 2) queries += fromChannel

        for (q in queries) {
            val cacheKey = "${q.lowercase()}|${yearHint.orEmpty()}"
            tmdbTvIdCache[cacheKey]?.let { if (it > 0) return it }
            val enc = URLEncoder.encode(q, "UTF-8")
            val body = getText("https://api.themoviedb.org/3/search/tv?api_key=$apiKey&query=$enc") ?: continue
            val bestId = runCatching {
                val arr = JSONObject(body).optJSONArray("results") ?: return@runCatching 0
                var topId = 0
                var topScore = 0.0
                val limit = minOf(arr.length(), 8)
                for (i in 0 until limit) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optInt("id", 0)
                    if (id <= 0) continue
                    val name = obj.optString("name", "")
                    val orig = obj.optString("original_name", "")
                    val airYear = obj.optString("first_air_date", "").take(4)
                    var score = max(titleSimilarity(q, name), titleSimilarity(q, orig))
                    if (yearHint != null && airYear.isNotBlank()) {
                        score += if (airYear == yearHint) 0.15 else -0.10
                    }
                    if (score > topScore) {
                        topScore = score
                        topId = id
                    }
                }
                if (topScore >= 0.65) topId else 0
            }.getOrDefault(0)
            if (bestId > 0) {
                tmdbTvIdCache[cacheKey] = bestId
                return bestId
            }
        }
        return null
    }

    private fun resolveImdbId(tmdbId: Int, apiKey: String): String? {
        if (apiKey.isBlank()) return null
        imdbIdCache[tmdbId]?.let { return it.ifBlank { null } }
        val body = getText("https://api.themoviedb.org/3/tv/$tmdbId/external_ids?api_key=$apiKey") ?: return null
        val imdb = runCatching { JSONObject(body).optString("imdb_id", "").trim() }.getOrDefault("")
        imdbIdCache[tmdbId] = imdb
        return imdb.ifBlank { null }
    }

    private fun fetchTheIntroDb(
        tmdbId: Int,
        season: Int,
        episode: Int,
        durationSec: Double,
    ): List<CandidateSegment> {
        val durParam = if (durationSec > 10.0) "&duration_ms=${(durationSec * 1000.0).toLong()}" else ""
        val v3Url = "https://api.theintrodb.org/v3/media?tmdb_id=$tmdbId&season=$season&episode=$episode$durParam"
        val body = getText(v3Url)
            ?: getText("https://api.theintrodb.org/v1/media?tmdb_id=$tmdbId&season=$season&episode=$episode")
            ?: return emptyList()
        val root = runCatching { JSONObject(body) }.getOrNull() ?: return emptyList()

        val out = mutableListOf<CandidateSegment>()
        parseSegmentField(root, "recap", SkipSegmentType.RECAP, durationSec, "theintrodb", 0.72)?.let { out += it }
        parseSegmentField(root, "intro", SkipSegmentType.INTRO, durationSec, "theintrodb", 0.72)?.let { out += it }
        parseSegmentField(root, "credits", SkipSegmentType.CREDITS, durationSec, "theintrodb", 0.72)?.let { out += it }
        return out
    }

    private fun fetchIntroDb(
        imdbId: String,
        season: Int,
        episode: Int,
        durationSec: Double,
    ): IntroDbResult {
        val url = "https://api.introdb.app/segments?imdb_id=$imdbId&season=$season&episode=$episode"
        val body = getText(url) ?: return IntroDbResult(emptyList(), emptySet())
        val root = runCatching { JSONObject(body) }.getOrNull() ?: return IntroDbResult(emptyList(), emptySet())

        val absent = mutableSetOf<SkipSegmentType>()
        if (root.optBoolean("no_recap", false)) absent += SkipSegmentType.RECAP
        if (root.optBoolean("no_intro", false)) absent += SkipSegmentType.INTRO
        if (root.optBoolean("no_outro", false)) absent += SkipSegmentType.CREDITS

        val out = mutableListOf<CandidateSegment>()
        parseSegmentField(root, "recap", SkipSegmentType.RECAP, durationSec, "introdb", 0.65)?.let { out += it }
        parseSegmentField(root, "intro", SkipSegmentType.INTRO, durationSec, "introdb", 0.65)?.let { out += it }
        parseSegmentField(root, "outro", SkipSegmentType.CREDITS, durationSec, "introdb", 0.65)?.let { out += it }
        parseSegmentField(root, "credits", SkipSegmentType.CREDITS, durationSec, "introdb", 0.65)?.let { out += it }
        return IntroDbResult(out, absent)
    }

    private fun fetchIntroHater(
        tmdbId: Int,
        imdbId: String?,
        season: Int,
        episode: Int,
        durationSec: Double,
    ): List<CandidateSegment> {
        val url = if (!imdbId.isNullOrBlank()) {
            "https://introhater.com/api/v1/segments/$imdbId:$season:$episode"
        } else {
            "https://introhater.com/api/v1/segments?tmdb_id=$tmdbId&season=$season&episode=$episode"
        }
        val body = getText(url) ?: return emptyList()
        val arr = runCatching { JSONArray(body) }.getOrNull() ?: return emptyList()

        val out = mutableListOf<CandidateSegment>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val label = obj.optString("label", "").trim().lowercase()
            val type = when (label) {
                "recap" -> SkipSegmentType.RECAP
                "intro", "opening" -> SkipSegmentType.INTRO
                "credits", "outro", "ending" -> SkipSegmentType.CREDITS
                else -> null
            } ?: continue

            val startSec = obj.optDouble("start", -1.0)
            var endSec = obj.optDouble("end", -1.0)
            if (startSec < 0.0) continue
            if (endSec <= 0.0 && type == SkipSegmentType.CREDITS && durationSec > startSec + 5.0) {
                endSec = durationSec
            }
            if (durationSec > 10.0 && endSec > durationSec) endSec = durationSec
            if (!isValidSegment(type, startSec, endSec, durationSec)) continue

            val verified = obj.optBoolean("verified", false)
            val conf = obj.optDouble("confidence", 0.6).coerceIn(0.1, 1.0)
            val votes = obj.optInt("votes", 1).coerceAtLeast(0)
            val weight = (conf + (if (verified) 0.25 else 0.0) + minOf(votes, 5) * 0.03).coerceAtMost(1.2)
            out += CandidateSegment(
                type = type,
                startSec = startSec,
                endSec = endSec,
                source = "introhater",
                weight = weight,
                verified = verified,
            )
        }
        return out
    }

    private fun parseSegmentField(
        root: JSONObject,
        key: String,
        type: SkipSegmentType,
        durationSec: Double,
        source: String,
        defaultWeight: Double,
    ): CandidateSegment? {
        if (!root.has(key) || root.isNull(key)) return null
        val obj = when (val raw = root.opt(key)) {
            is JSONObject -> raw
            is JSONArray -> if (raw.length() > 0) raw.optJSONObject(0) else null
            else -> null
        } ?: return null

        val startSec = when {
            obj.has("start_sec") && !obj.isNull("start_sec") -> obj.optDouble("start_sec", -1.0)
            obj.has("start_ms") && !obj.isNull("start_ms") -> obj.optDouble("start_ms", -1.0) / 1000.0
            obj.has("start_ms") && obj.isNull("start_ms") -> 0.0
            else -> -1.0
        }
        var endSec = when {
            obj.has("end_sec") && !obj.isNull("end_sec") -> obj.optDouble("end_sec", -1.0)
            obj.has("end_ms") && !obj.isNull("end_ms") -> obj.optDouble("end_ms", -1.0) / 1000.0
            else -> -1.0
        }

        if (startSec < 0.0) return null
        if (endSec <= 0.0 && type == SkipSegmentType.CREDITS && durationSec > startSec + 5.0) {
            endSec = durationSec
        }
        if (durationSec > 10.0 && endSec > durationSec) endSec = durationSec
        if (!isValidSegment(type, startSec, endSec, durationSec)) return null

        val conf = if (obj.has("confidence") && !obj.isNull("confidence")) {
            obj.optDouble("confidence", defaultWeight).coerceIn(0.1, 1.0)
        } else {
            defaultWeight
        }
        val subs = obj.optInt("submission_count", 1).coerceAtLeast(1)
        val weight = (conf + minOf(subs - 1, 5) * 0.04).coerceAtMost(1.1)

        return CandidateSegment(
            type = type,
            startSec = startSec,
            endSec = endSec,
            source = source,
            weight = weight,
            verified = conf >= 0.85 && subs >= 2,
        )
    }

    private fun getText(url: String): String? = runCatching {
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", "AetherStream/1.0")
            .build()
        http.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) null else resp.body?.string()
        }
    }.getOrNull()
}