package com.aetherstream.app.data

import android.content.Context
import android.util.Base64
import com.aetherstream.app.BuildConfig
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

class AetherPrefs(context: Context) {
    private val prefs = context.getSharedPreferences("aether_prefs", Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true }
    private val backupJson = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        encodeDefaults = true
    }

    var apiId: Int
        get() = prefs.getInt("api_id", 0)
        set(value) = prefs.edit().putInt("api_id", value).apply()

    var apiHash: String
        get() = prefs.getString("api_hash", "").orEmpty()
        set(value) = prefs.edit().putString("api_hash", value.trim()).apply()

    var tmdbApiKey: String
        get() = prefs.getString("tmdb_api_key", "").orEmpty().ifBlank { BuildConfig.TMDB_API_KEY.trim() }
        set(value) = prefs.edit().putString("tmdb_api_key", value.trim()).apply()

    var movieTemplate: String
        get() = prefs.getString("tpl_movie", "T Y").orEmpty().ifBlank { "T Y" }
        set(value) = prefs.edit().putString("tpl_movie", value.trim().ifBlank { "T Y" }).apply()

    var showTemplate: String
        get() = prefs.getString("tpl_show", "T Y").orEmpty().ifBlank { "T Y" }
        set(value) = prefs.edit().putString("tpl_show", value.trim().ifBlank { "T Y" }).apply()

    var episodeTemplate: String
        get() = prefs.getString("tpl_episode", "S E").orEmpty().ifBlank { "S E" }
        set(value) = prefs.edit().putString("tpl_episode", value.trim().ifBlank { "S E" }).apply()

    var mediaCardDesign: CardDesign
        get() = CardDesign.entries.firstOrNull { it.name == prefs.getString("card_media", CardDesign.WIDE.name) } ?: CardDesign.WIDE
        set(value) = prefs.edit().putString("card_media", value.name).apply()

    var channelCardDesign: CardDesign
        get() = CardDesign.entries.firstOrNull { it.name == prefs.getString("card_channel", CardDesign.PORTRAIT.name) } ?: CardDesign.PORTRAIT
        set(value) = prefs.edit().putString("card_channel", value.name).apply()

    var showSeeAllCards: Boolean
        get() = prefs.getBoolean("show_see_all", true)
        set(value) = prefs.edit().putBoolean("show_see_all", value).apply()

    var badgesMode: String
        get() = prefs.getString("badges_mode", "Search only").orEmpty()
        set(value) = prefs.edit().putString("badges_mode", value).apply()

    var contentControlsEnabled: Boolean
        get() = prefs.getBoolean("cc_enabled", false)
        set(value) = prefs.edit().putBoolean("cc_enabled", value).apply()

    var libraryOrder: List<String>
        get() = prefs.getString("library_order", "").orEmpty()
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        set(value) = prefs.edit().putString("library_order", value.distinct().joinToString(",")).apply()

    var tmdbChannelCovers: Boolean
        get() = prefs.getBoolean("tmdb_channel_covers", true)
        set(value) = prefs.edit().putBoolean("tmdb_channel_covers", value).apply()

    var tmdbMediaThumbnails: Boolean
        get() = prefs.getBoolean("tmdb_media_thumbnails", true)
        set(value) = prefs.edit().putBoolean("tmdb_media_thumbnails", value).apply()

    var tmdbEpisodeTitles: Boolean
        get() = prefs.getBoolean("tmdb_episode_titles", true)
        set(value) = prefs.edit().putBoolean("tmdb_episode_titles", value).apply()

    private fun getChatIdSet(key: String, fallbackKey: String): Set<Long> {
        val raw = if (prefs.contains(key)) prefs.getString(key, "") else prefs.getString(fallbackKey, "")
        return raw.orEmpty().split(",").mapNotNull { it.trim().toLongOrNull() }.toSet()
    }

    private fun getBoolWithFallback(key: String, fallbackKey: String): Boolean =
        if (prefs.contains(key)) prefs.getBoolean(key, false) else prefs.getBoolean(fallbackKey, false)

    var tmdbCoverOnlySelected: Boolean
        get() = getBoolWithFallback("tmdb_cover_only_selected", "tmdb_only_selected_chats")
        set(value) = prefs.edit().putBoolean("tmdb_cover_only_selected", value).apply()

    var tmdbCoverExcludedChatIds: Set<Long>
        get() = getChatIdSet("tmdb_cover_excluded_chats", "tmdb_excluded_chats")
        set(value) = prefs.edit().putString("tmdb_cover_excluded_chats", value.joinToString(",")).apply()

    var tmdbCoverIncludedChatIds: Set<Long>
        get() = getChatIdSet("tmdb_cover_included_chats", "tmdb_included_chats")
        set(value) = prefs.edit().putString("tmdb_cover_included_chats", value.joinToString(",")).apply()

    var tmdbThumbOnlySelected: Boolean
        get() = getBoolWithFallback("tmdb_thumb_only_selected", "tmdb_only_selected_chats")
        set(value) = prefs.edit().putBoolean("tmdb_thumb_only_selected", value).apply()

    var tmdbThumbExcludedChatIds: Set<Long>
        get() = getChatIdSet("tmdb_thumb_excluded_chats", "tmdb_excluded_chats")
        set(value) = prefs.edit().putString("tmdb_thumb_excluded_chats", value.joinToString(",")).apply()

    var tmdbThumbIncludedChatIds: Set<Long>
        get() = getChatIdSet("tmdb_thumb_included_chats", "tmdb_included_chats")
        set(value) = prefs.edit().putString("tmdb_thumb_included_chats", value.joinToString(",")).apply()

    var tmdbTitleOnlySelected: Boolean
        get() = getBoolWithFallback("tmdb_title_only_selected", "tmdb_only_selected_chats")
        set(value) = prefs.edit().putBoolean("tmdb_title_only_selected", value).apply()

    var tmdbTitleExcludedChatIds: Set<Long>
        get() = getChatIdSet("tmdb_title_excluded_chats", "tmdb_excluded_chats")
        set(value) = prefs.edit().putString("tmdb_title_excluded_chats", value.joinToString(",")).apply()

    var tmdbTitleIncludedChatIds: Set<Long>
        get() = getChatIdSet("tmdb_title_included_chats", "tmdb_included_chats")
        set(value) = prefs.edit().putString("tmdb_title_included_chats", value.joinToString(",")).apply()

    var pinCode: String
        get() = prefs.getString("pin_code", "").orEmpty()
        set(value) = prefs.edit().putString("pin_code", value.trim()).apply()

    fun getLockedScreens(): Set<String> = prefs.getStringSet("locked_screens", emptySet()).orEmpty()
    fun setLockedScreens(screens: Set<String>) = prefs.edit().putStringSet("locked_screens", screens).apply()

    fun getLockedChannelIds(): Set<Long> =
        prefs.getStringSet("locked_channels", emptySet()).orEmpty().mapNotNull { it.toLongOrNull() }.toSet()

    fun setLockedChannelIds(ids: Set<Long>) =
        prefs.edit().putStringSet("locked_channels", ids.map { it.toString() }.toSet()).apply()

    fun getLockedFolderIds(): Set<Int> =
        prefs.getStringSet("locked_folders", emptySet()).orEmpty().mapNotNull { it.toIntOrNull() }.toSet()

    fun setLockedFolderIds(ids: Set<Int>) =
        prefs.edit().putStringSet("locked_folders", ids.map { it.toString() }.toSet()).apply()

    fun getHiddenChannelIds(): Set<Long> =
        prefs.getStringSet("hidden_channels", emptySet()).orEmpty().mapNotNull { it.toLongOrNull() }.toSet()

    fun setHiddenChannelIds(ids: Set<Long>) =
        prefs.edit().putStringSet("hidden_channels", ids.map { it.toString() }.toSet()).apply()

    fun getHiddenFolderIds(): Set<Int> =
        prefs.getStringSet("hidden_folders", emptySet()).orEmpty().mapNotNull { it.toIntOrNull() }.toSet()

    fun setHiddenFolderIds(ids: Set<Int>) =
        prefs.edit().putStringSet("hidden_folders", ids.map { it.toString() }.toSet()).apply()

    var hwDecode: Boolean
        get() = prefs.getBoolean("hw_decode", true)
        set(value) = prefs.edit().putBoolean("hw_decode", value).apply()

    var autoPlayNext: Boolean
        get() = prefs.getBoolean("auto_play_next", false)
        set(value) = prefs.edit().putBoolean("auto_play_next", value).apply()

    var rememberLoop: Boolean
        get() = prefs.getBoolean("remember_loop", false)
        set(value) = prefs.edit().putBoolean("remember_loop", value).apply()

    var doubleTapSeek: Boolean
        get() = prefs.getBoolean("gesture_dtap", false)
        set(value) = prefs.edit().putBoolean("gesture_dtap", value).apply()

    var swipeBrightness: Boolean
        get() = prefs.getBoolean("gesture_bright", false)
        set(value) = prefs.edit().putBoolean("gesture_bright", value).apply()

    var swipeVolume: Boolean
        get() = prefs.getBoolean("gesture_vol", false)
        set(value) = prefs.edit().putBoolean("gesture_vol", value).apply()

    var doubleBackToExit: Boolean
        get() = prefs.getBoolean("double_back_exit", false)
        set(value) = prefs.edit().putBoolean("double_back_exit", value).apply()

    var subTextSizeSp: Int
        get() = prefs.getInt("sub_text_size_sp", 18).coerceIn(12, 36)
        set(value) = prefs.edit().putInt("sub_text_size_sp", value.coerceIn(12, 36)).apply()

    var subFontFamily: String
        get() = prefs.getString("sub_font_family", "Default").orEmpty().ifBlank { "Default" }
        set(value) = prefs.edit().putString("sub_font_family", value).apply()

    var subBold: Boolean
        get() = prefs.getBoolean("sub_bold", false)
        set(value) = prefs.edit().putBoolean("sub_bold", value).apply()

    var subBgBox: Boolean
        get() = prefs.getBoolean("sub_bg_box", false)
        set(value) = prefs.edit().putBoolean("sub_bg_box", value).apply()

    fun getPinnedChannelIds(): Set<Long> =
        prefs.getStringSet("pinned_channels", emptySet()).orEmpty().mapNotNull { it.toLongOrNull() }.toSet()

    fun setPinnedChannelIds(ids: Set<Long>) {
        prefs.edit().putStringSet("pinned_channels", ids.map { it.toString() }.toSet()).apply()
    }

    fun getCollections(): List<SavedCollection> {
        val raw = prefs.getString("collections_json", null) ?: return emptyList()
        return runCatching { json.decodeFromString<List<SavedCollection>>(raw) }.getOrDefault(emptyList())
    }

    fun saveCollections(list: List<SavedCollection>) {
        prefs.edit().putString("collections_json", json.encodeToString(list)).apply()
    }

    fun getWatchProgressList(): List<WatchProgress> {
        val raw = prefs.getString("watch_progress_json", null) ?: return emptyList()
        return runCatching { json.decodeFromString<List<WatchProgress>>(raw) }.getOrDefault(emptyList())
            .sortedByDescending { it.updatedAtMs }
    }

    fun saveWatchProgress(entry: WatchProgress) {
        val list = getWatchProgressList().filterNot { it.key == entry.key }.toMutableList()
        if (entry.durationSec > 10.0 && entry.positionSec / entry.durationSec < 0.95) {
            list.add(0, entry)
        }
        prefs.edit().putString("watch_progress_json", json.encodeToString(list.take(30))).apply()
    }

    fun clearWatchProgress() {
        prefs.edit().remove("watch_progress_json").apply()
    }

    fun removeWatchProgressKeys(keys: Set<String>) {
        if (keys.isEmpty()) return
        val remaining = getWatchProgressList().filterNot { it.key in keys }
        prefs.edit().putString("watch_progress_json", json.encodeToString(remaining)).apply()
    }

    fun getProgressFor(key: String): WatchProgress? = getWatchProgressList().firstOrNull { it.key == key }

    fun getChannelSortMode(chatId: Long): String =
        prefs.getString("ch_sort_$chatId", "AUTO").orEmpty().ifBlank { "AUTO" }

    fun setChannelSortMode(chatId: Long, mode: String) {
        prefs.edit().putString("ch_sort_$chatId", mode).apply()
    }

    fun getAllChannelSortModes(): Map<String, String> {
        val out = linkedMapOf<String, String>()
        for ((k, v) in prefs.all) {
            if (k.startsWith("ch_sort_") && v is String) {
                out[k.removePrefix("ch_sort_")] = v
            }
        }
        return out
    }

    fun exportBackupJson(): String {
        val data = AetherBackupData(
            version = 1,
            exportedAtMs = System.currentTimeMillis(),
            movieTemplate = movieTemplate,
            showTemplate = showTemplate,
            episodeTemplate = episodeTemplate,
            mediaCardDesign = mediaCardDesign.name,
            channelCardDesign = channelCardDesign.name,
            showSeeAllCards = showSeeAllCards,
            badgesMode = badgesMode,
            contentControlsEnabled = contentControlsEnabled,
            pinCode = pinCode,
            lockedScreens = getLockedScreens().toList(),
            lockedChannelIds = getLockedChannelIds().toList(),
            lockedFolderIds = getLockedFolderIds().toList(),
            hiddenChannelIds = getHiddenChannelIds().toList(),
            hiddenFolderIds = getHiddenFolderIds().toList(),
            hwDecode = hwDecode,
            autoPlayNext = autoPlayNext,
            rememberLoop = rememberLoop,
            doubleTapSeek = doubleTapSeek,
            swipeBrightness = swipeBrightness,
            swipeVolume = swipeVolume,
            doubleBackToExit = doubleBackToExit,
            subTextSizeSp = subTextSizeSp,
            subFontFamily = subFontFamily,
            subBold = subBold,
            subBgBox = subBgBox,
            pinnedChannelIds = getPinnedChannelIds().toList(),
            collections = getCollections(),
            watchProgress = getWatchProgressList(),
            channelSortModes = getAllChannelSortModes(),
        )
        val plain = backupJson.encodeToString(data)
        return encryptBackupEnvelope(plain)
    }

    private fun backupAesKey(): SecretKeySpec {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest("com.aetherstream.app::backup::aes256gcm::v2".toByteArray(Charsets.UTF_8))
        return SecretKeySpec(digest, "AES")
    }

    private fun encryptBackupEnvelope(plainJson: String): String {
        val iv = ByteArray(12).also { SecureRandom().nextBytes(it) }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, backupAesKey(), GCMParameterSpec(128, iv))
        val cipherBytes = cipher.doFinal(plainJson.toByteArray(Charsets.UTF_8))
        return JSONObject().apply {
            put("app", "AetherStream")
            put("version", 2)
            put("enc", "AES-256-GCM")
            put("iv", Base64.encodeToString(iv, Base64.NO_WRAP))
            put("payload", Base64.encodeToString(cipherBytes, Base64.NO_WRAP))
        }.toString(2)
    }

    private fun decryptBackupEnvelope(raw: String): String {
        val obj = JSONObject(raw)
        val iv = Base64.decode(obj.getString("iv"), Base64.NO_WRAP)
        val cipherBytes = Base64.decode(obj.getString("payload"), Base64.NO_WRAP)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, backupAesKey(), GCMParameterSpec(128, iv))
        val plainBytes = cipher.doFinal(cipherBytes)
        return String(plainBytes, Charsets.UTF_8)
    }

    fun importBackupJson(raw: String): AetherBackupData {
        val trimmed = raw.trim()
        val plain = if (trimmed.startsWith("{") && trimmed.contains("\"enc\"") && trimmed.contains("\"payload\"")) {
            decryptBackupEnvelope(trimmed)
        } else {
            trimmed
        }
        val data = backupJson.decodeFromString<AetherBackupData>(plain)
        val ed = prefs.edit()
        for (k in prefs.all.keys) {
            if (k.startsWith("ch_sort_")) ed.remove(k)
        }
        ed.putString("tpl_movie", data.movieTemplate.trim().ifBlank { "T Y" })
        ed.putString("tpl_show", data.showTemplate.trim().ifBlank { "T Y" })
        ed.putString("tpl_episode", data.episodeTemplate.trim().ifBlank { "S E" })
        val mediaDesign = CardDesign.entries.firstOrNull { it.name == data.mediaCardDesign } ?: CardDesign.WIDE
        val channelDesign = CardDesign.entries.firstOrNull { it.name == data.channelCardDesign } ?: CardDesign.PORTRAIT
        ed.putString("card_media", mediaDesign.name)
        ed.putString("card_channel", channelDesign.name)
        ed.putBoolean("show_see_all", data.showSeeAllCards)
        ed.putString("badges_mode", data.badgesMode.ifBlank { "Search only" })
        ed.putBoolean("cc_enabled", data.contentControlsEnabled)
        ed.putString("pin_code", data.pinCode.trim())
        ed.putStringSet("locked_screens", data.lockedScreens.toSet())
        ed.putStringSet("locked_channels", data.lockedChannelIds.map { it.toString() }.toSet())
        ed.putStringSet("locked_folders", data.lockedFolderIds.map { it.toString() }.toSet())
        ed.putStringSet("hidden_channels", data.hiddenChannelIds.map { it.toString() }.toSet())
        ed.putStringSet("hidden_folders", data.hiddenFolderIds.map { it.toString() }.toSet())
        ed.putBoolean("hw_decode", data.hwDecode)
        ed.putBoolean("auto_play_next", data.autoPlayNext)
        ed.putBoolean("remember_loop", data.rememberLoop)
        ed.putBoolean("gesture_dtap", data.doubleTapSeek)
        ed.putBoolean("gesture_bright", data.swipeBrightness)
        ed.putBoolean("gesture_vol", data.swipeVolume)
        ed.putBoolean("double_back_exit", data.doubleBackToExit)
        ed.putInt("sub_text_size_sp", data.subTextSizeSp.coerceIn(12, 36))
        ed.putString("sub_font_family", data.subFontFamily.ifBlank { "Default" })
        ed.putBoolean("sub_bold", data.subBold)
        ed.putBoolean("sub_bg_box", data.subBgBox)
        ed.putStringSet("pinned_channels", data.pinnedChannelIds.map { it.toString() }.toSet())
        ed.putString("collections_json", json.encodeToString(data.collections))
        ed.putString("watch_progress_json", json.encodeToString(data.watchProgress.take(30)))
        data.channelSortModes.forEach { (idStr, mode) ->
            if (idStr.toLongOrNull() != null && mode.isNotBlank()) {
                ed.putString("ch_sort_$idStr", mode)
            }
        }
        ed.apply()
        return data
    }
}
