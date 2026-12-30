package com.aetherstream.app.data

import kotlinx.serialization.Serializable

enum class MediaKind { VIDEO, AUDIO, IMAGE }

enum class CardDesign(val label: String, val ratio: Float) {
    SQUARE("Square", 1f),
    WIDE("Wide (16:9)", 16f / 9f),
    PORTRAIT("Portrait (2:3)", 2f / 3f),
}

data class UserProfile(
    val userId: Long = 0L,
    val displayName: String = "Streamer",
    val photoFileId: Int? = null,
)

data class TelegramFolder(
    val id: Int,
    val title: String,
    val chatIds: List<Long> = emptyList(),
)

data class ChannelInfo(
    val chatId: Long,
    val title: String,
    val subtitle: String,
    val isChannel: Boolean,
    val photoFileId: Int? = null,
    val unreadCount: Int = 0,
)

data class ParsedMeta(
    val displayTitle: String,
    val quality: String? = null,
    val codec: String? = null,
    val audio: String? = null,
    val sizeLabel: String = "",
)

data class MediaItem(
    val chatId: Long,
    val channelTitle: String,
    val messageId: Long,
    val fileId: Int,
    val thumbFileId: Int?,
    val rawFileName: String,
    val caption: String,
    val durationSec: Int,
    val sizeBytes: Long,
    val dateEpochSec: Int,
    val kind: MediaKind,
    val meta: ParsedMeta,
) {
    val key: String get() = "${chatId}_$messageId"
}

@Serializable
data class SavedCollection(
    val id: String,
    val name: String,
    val itemKeys: List<String> = emptyList(),
)

@Serializable
data class WatchProgress(
    val key: String,
    val chatId: Long,
    val messageId: Long,
    val fileId: Int,
    val title: String,
    val channelTitle: String,
    val positionSec: Double,
    val durationSec: Double,
    val updatedAtMs: Long,
    val thumbFileId: Int? = null,
    val rawFileName: String = "",
)

@Serializable
data class AetherBackupData(
    val version: Int = 1,
    val exportedAtMs: Long = 0L,
    val movieTemplate: String = "T Y",
    val showTemplate: String = "T Y",
    val episodeTemplate: String = "S E",
    val mediaCardDesign: String = "WIDE",
    val channelCardDesign: String = "PORTRAIT",
    val showSeeAllCards: Boolean = true,
    val badgesMode: String = "Search only",
    val contentControlsEnabled: Boolean = false,
    val pinCode: String = "",
    val lockedScreens: List<String> = emptyList(),
    val lockedChannelIds: List<Long> = emptyList(),
    val lockedFolderIds: List<Int> = emptyList(),
    val hiddenChannelIds: List<Long> = emptyList(),
    val hiddenFolderIds: List<Int> = emptyList(),
    val hwDecode: Boolean = true,
    val autoPlayNext: Boolean = true,
    val rememberLoop: Boolean = false,
    val doubleTapSeek: Boolean = true,
    val swipeBrightness: Boolean = false,
    val swipeVolume: Boolean = false,
    val doubleBackToExit: Boolean = false,
    val subTextSizeSp: Int = 20,
    val subFontFamily: String = "Default",
    val subBold: Boolean = false,
    val subBgBox: Boolean = false,
    val pinnedChannelIds: List<Long> = emptyList(),
    val collections: List<SavedCollection> = emptyList(),
    val watchProgress: List<WatchProgress> = emptyList(),
    val channelSortModes: Map<String, String> = emptyMap(),
)

data class StorageBreakdown(
    val videoBytes: Long = 0L,
    val documentBytes: Long = 0L,
    val thumbBytes: Long = 0L,
    val otherBytes: Long = 0L,
    val fileCount: Int = 0,
) {
    val totalBytes: Long get() = videoBytes + documentBytes + thumbBytes + otherBytes
}

object FilenameParser {
    private val hexHashRegex = Regex("^[a-f0-9]{20,}$", RegexOption.IGNORE_CASE)
    private val botIdRegex = Regex("^\\d{1,3}[_\\-\\s]+[A-Za-z0-9_\\-]{8,16}$")
    private val captionHeaderRegex = Regex("(?i)^[^A-Za-z0-9]*caption\\s*:\\s*(.*)$")
    private val metaLineRegex = Regex("(?i)^[^A-Za-z0-9]*(name|username|quality|link|description|credits)\\s*:|^https?://")
    private val mediaExtRegex = Regex("(?i)(?:\\.|\\s+)(mkv|mp4|webm|avi|mov|m4v|ts|mp3|m4a|flac)$")
    private val qualityRegex = Regex("(4320p|8K|2160p|4K|1440p|1080p|720p|480p)", RegexOption.IGNORE_CASE)
    private val codecRegex = Regex("(HEVC|x265|H\\.?265|x264|H\\.?264|AV1)", RegexOption.IGNORE_CASE)
    private val audioRegex = Regex("(DDP\\s?5\\.1|DD5\\.1|Atmos|TrueHD|DTS|AAC)", RegexOption.IGNORE_CASE)

    private fun extractCaptionTitle(caption: String): String {
        val lines = caption.lineSequence().map { it.trim() }.filter { it.isNotBlank() }.toList()
        if (lines.isEmpty()) return ""

        // 1. Structured bot captions: prefer text on or right after "Caption:"
        for (i in lines.indices) {
            val match = captionHeaderRegex.find(lines[i]) ?: continue
            val inline = match.groupValues[1].trim()
            if (inline.isNotBlank()) return inline
            val next = lines.getOrNull(i + 1)?.trim().orEmpty()
            if (next.isNotBlank() && !metaLineRegex.containsMatchIn(next)) return next
        }

        // 2. Otherwise use the first meaningful non-metadata line
        return lines.firstOrNull { !metaLineRegex.containsMatchIn(it) } ?: lines.first()
    }

    fun parse(rawName: String, caption: String, sizeBytes: Long): ParsedMeta {
        val nameNoExt = rawName.substringBeforeLast('.').trim()
        val captionTitle = extractCaptionTitle(caption)
        val isOpaqueName = nameNoExt.isBlank() ||
            hexHashRegex.matches(nameNoExt) ||
            botIdRegex.matches(nameNoExt) ||
            nameNoExt.startsWith("video_", ignoreCase = true)

        val base = when {
            captionTitle.isNotBlank() -> captionTitle
            !isOpaqueName -> nameNoExt
            else -> rawName.ifBlank { "Untitled Media" }
        }

        val metaSource = "$base $rawName $caption"
        val quality = qualityRegex.find(metaSource)?.value?.uppercase()
        val codec = codecRegex.find(metaSource)?.value?.uppercase()
        val audio = audioRegex.find(metaSource)?.value?.uppercase()

        val display = base
            .replace(mediaExtRegex, "")
            .replace('_', ' ')
            .replace(Regex("(?<!\\d)\\.(?!\\d)"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
            .ifBlank { "Untitled Media" }

        return ParsedMeta(
            displayTitle = display,
            quality = quality,
            codec = codec,
            audio = audio,
            sizeLabel = formatBytes(sizeBytes),
        )
    }

    fun formatBytes(bytes: Long): String {
        if (bytes <= 0L) return "0 KB"
        val gb = bytes / (1024.0 * 1024.0 * 1024.0)
        if (gb >= 1.0) return "%.2f GB".format(gb)
        val mb = bytes / (1024.0 * 1024.0)
        if (mb >= 1.0) return "%.0f MB".format(mb)
        return "${(bytes / 1024L).coerceAtLeast(1L)} KB"
    }
}

enum class ChannelSortMode(val shortLabel: String) {
    AUTO("Auto"),
    SEQUENCE("1\u21929"),
    NEWEST("Newest"),
    OLDEST("Oldest"),
}

object MediaSequenceSorter {
    private data class SeqKey(val kind: Int, val season: Int, val bonus: Int, val number: Int)

    private val seasonEpRegex = Regex(
        "(?i)\\bS(\\d{1,2})[\\s._-]*(?:(bonus|special|ova|extra)[\\s._-]*)?E(?:p(?:isode)?)?[\\s._-]*(\\d{1,4})\\b",
    )
    private val partRegex = Regex(
        "(?i)\\b(?:part|pt|episode|ep|chapter|ch|vol|volume)[\\s._-]*(?:(\\d{1,4})|(one|two|three|four|five|six|seven|eight|nine|ten|viii|vii|vi|iv|iii|ii|ix|x|v|i))\\b",
    )
    private val yearRegex = Regex("(?<!\\d)(19[2-9]\\d|20[0-3]\\d)(?![\\dpPkK])")
    private val titleCutoffRegex = Regex("(?i)(?:\\(?\\b(?:19[2-9]\\d|20[0-3]\\d)\\b\\)?|\\b(?:4320p|2160p|1440p|1080p|720p|480p|4k|10bit|web[- ]?dl|webrip|bluray|hdrip|amzn|nf|hindi|english|dual|x264|x265|hevc)\\b)")
    private val seriesChannelRegex = Regex("(?i)\\b(trilogy|duology|quadrilogy|pentalogy|saga|franchise|collection|series|anthology|parts|universe)\\b")
    private val stopWords = setOf(
        "the", "and", "for", "with", "from", "part", "chapter", "movie", "movies", "film",
        "our", "your", "my", "his", "her", "its", "one", "two", "three", "four", "five",
        "new", "old", "big", "last", "first", "return", "returns", "rise", "revenge",
    )

    private fun wordToNumber(raw: String): Int? = when (raw.lowercase()) {
        "one", "i" -> 1
        "two", "ii" -> 2
        "three", "iii" -> 3
        "four", "iv" -> 4
        "five", "v" -> 5
        "six", "vi" -> 6
        "seven", "vii" -> 7
        "eight", "viii" -> 8
        "nine", "ix" -> 9
        "ten", "x" -> 10
        else -> null
    }

    private fun extractKey(item: MediaItem): SeqKey? {
        val text = "${item.meta.displayTitle} ${item.rawFileName}"
        val hasBonusWord = text.contains("bonus", ignoreCase = true) ||
            text.contains("special", ignoreCase = true) ||
            text.contains("extra", ignoreCase = true)

        seasonEpRegex.find(text)?.let { m ->
            val season = m.groupValues[1].toIntOrNull() ?: 0
            val bonus = if (m.groupValues[2].isNotBlank() || hasBonusWord) 1 else 0
            val ep = m.groupValues[3].toIntOrNull() ?: 0
            return SeqKey(kind = 0, season = season, bonus = bonus, number = ep)
        }

        partRegex.find(text)?.let { m ->
            val num = m.groupValues[1].toIntOrNull() ?: wordToNumber(m.groupValues[2]) ?: 0
            val bonus = if (hasBonusWord) 1 else 0
            return SeqKey(kind = 1, season = 0, bonus = bonus, number = num)
        }

        return null
    }

    private fun extractYear(item: MediaItem): Int? {
        val text = "${item.meta.displayTitle} ${item.rawFileName}"
        return yearRegex.find(text)?.groupValues?.get(1)?.toIntOrNull()
    }

    private fun extractTitleTokens(item: MediaItem): Set<String> {
        val raw = item.meta.displayTitle
        val cut = titleCutoffRegex.find(raw)?.let { raw.substring(0, it.range.first) } ?: raw
        return Regex("[A-Za-z]{3,}").findAll(cut.lowercase())
            .map { it.value }
            .filter { it !in stopWords }
            .toSet()
    }

    private fun isEpisodeSequential(items: List<MediaItem>): Boolean {
        if (items.size < 2) return false
        val matched = items.count { extractKey(it) != null }
        return matched >= 2 && matched * 2 >= items.size
    }

    private fun isMovieSeries(items: List<MediaItem>, channelTitle: String = ""): Boolean {
        if (items.size !in 2..25) return false
        val years = items.mapNotNull { extractYear(it) }
        val distinctYears = years.toSet().size
        val hasPartMarker = items.any { extractKey(it) != null }
        if (distinctYears < 2 && !hasPartMarker) return false

        if (channelTitle.isNotBlank() && seriesChannelRegex.containsMatchIn(channelTitle)) {
            return true
        }

        // Check if >= 60% of items share a movie-title word (e.g. "dune", "fault", "wick", "kgf")
        val counts = mutableMapOf<String, Int>()
        items.forEach { item ->
            extractTitleTokens(item).forEach { tok ->
                counts[tok] = (counts[tok] ?: 0) + 1
            }
        }
        val maxShared = counts.values.maxOrNull() ?: 0
        return maxShared >= 2 && maxShared * 5 >= items.size * 3
    }

    fun isSequential(items: List<MediaItem>, channelTitle: String = ""): Boolean {
        return isEpisodeSequential(items) || isMovieSeries(items, channelTitle)
    }

    fun sort(items: List<MediaItem>, mode: ChannelSortMode, channelTitle: String = ""): List<MediaItem> {
        val epSeq = isEpisodeSequential(items)
        val movieSeries = !epSeq && isMovieSeries(items, channelTitle)
        val effective = if (mode == ChannelSortMode.AUTO) {
            if (epSeq || movieSeries) ChannelSortMode.SEQUENCE else ChannelSortMode.NEWEST
        } else {
            mode
        }
        return when (effective) {
            ChannelSortMode.NEWEST -> items
            ChannelSortMode.OLDEST -> items.sortedBy { it.messageId }
            ChannelSortMode.SEQUENCE -> {
                val useChronological = movieSeries || (!epSeq && items.count { extractYear(it) != null } * 2 >= items.size)
                if (useChronological) {
                    items.sortedWith(
                        compareBy<MediaItem>(
                            { extractYear(it) ?: Int.MAX_VALUE },
                            { extractKey(it)?.number ?: 0 },
                            { it.messageId },
                        ),
                    )
                } else {
                    items.sortedWith(
                        compareBy<MediaItem>(
                            { if (extractKey(it) != null) 0 else 1 },
                            { extractKey(it)?.kind ?: 99 },
                            { extractKey(it)?.season ?: Int.MAX_VALUE },
                            { extractKey(it)?.bonus ?: Int.MAX_VALUE },
                            { extractKey(it)?.number ?: Int.MAX_VALUE },
                            { it.messageId },
                        ),
                    )
                }
            }
            ChannelSortMode.AUTO -> items
        }
    }
}

object SearchTemplateFormatter {
    fun formatMovie(template: String, title: String, year: String?): String {
        val cleanTitle = title.replace(Regex("[^A-Za-z0-9 ]"), " ").replace(Regex("\\s+"), " ").trim()
        val cleanYear = year?.take(4).orEmpty()
        return template
            .replace("T", cleanTitle)
            .replace("Y", cleanYear)
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    fun formatEpisode(template: String, showTitle: String, season: Int, episode: Int): String {
        val cleanTitle = showTitle.replace(Regex("[^A-Za-z0-9 ]"), " ").replace(Regex("\\s+"), " ").trim()
        val s2 = season.toString().padStart(2, '0')
        val e2 = episode.toString().padStart(2, '0')
        return template
            .replace("SxxExx", "S${s2}E${e2}")
            .replace("S", season.toString())
            .replace("E", episode.toString())
            .replace("T", cleanTitle)
            .replace(Regex("\\s+"), " ")
            .trim()
    }
}
