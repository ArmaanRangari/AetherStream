package com.aetherstream.app.tdlib

import android.content.Context
import android.os.Build
import android.util.Log
import com.aetherstream.app.data.ChannelInfo
import com.aetherstream.app.data.FilenameParser
import com.aetherstream.app.data.MediaItem
import com.aetherstream.app.data.MediaKind
import com.aetherstream.app.data.TelegramFolder
import com.aetherstream.app.data.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.drinkless.tdlib.Client
import org.drinkless.tdlib.TdApi
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.coroutines.resume

sealed class TgAuthState {
    object Idle : TgAuthState()
    object Connecting : TgAuthState()
    object WaitPhone : TgAuthState()
    data class WaitQr(val link: String) : TgAuthState()
    object WaitCode : TgAuthState()
    data class WaitPassword(val hint: String) : TgAuthState()
    object Ready : TgAuthState()
    data class Error(val message: String) : TgAuthState()
}

class TdlibClient(private val context: Context) {
    companion object {
        private const val TAG = "AetherTDLib"
    }

    private var client: Client? = null
    private var activeApiId: Int = 0
    private var activeApiHash: String = ""

    private val _authState = MutableStateFlow<TgAuthState>(TgAuthState.Idle)
    val authState: StateFlow<TgAuthState> = _authState.asStateFlow()

    private val _chatFolders = MutableStateFlow<List<TelegramFolder>>(emptyList())
    val chatFolders: StateFlow<List<TelegramFolder>> = _chatFolders.asStateFlow()

    val cachedFiles = ConcurrentHashMap<Int, TdApi.File>()
    private val fileListeners = ConcurrentHashMap<Int, CopyOnWriteArrayList<(TdApi.File) -> Unit>>()

    @Synchronized
    fun start(apiId: Int, apiHash: String) {
        val cleanHash = apiHash.trim()
        if (apiId <= 0 || cleanHash.isBlank()) {
            _authState.value = TgAuthState.Error("Missing Telegram API credentials")
            return
        }
        if (client != null && activeApiId == apiId && activeApiHash == cleanHash) return
        activeApiId = apiId
        activeApiHash = cleanHash
        _authState.value = TgAuthState.Connecting

        try {
            Client.execute(TdApi.SetLogVerbosityLevel(0))
            client = Client.create(
                { update -> handleUpdate(update) },
                { e ->
                    Log.e(TAG, "TDLib update error", e)
                    _authState.value = TgAuthState.Error(e.message ?: "TDLib error")
                },
                { e -> Log.w(TAG, "TDLib default error: ${e.message}") },
            )
        } catch (t: Throwable) {
            _authState.value = TgAuthState.Error("Native TDLib error: ${t.message}")
        }
    }

    private fun handleUpdate(obj: TdApi.Object) {
        when (obj) {
            is TdApi.UpdateAuthorizationState -> handleAuth(obj.authorizationState)
            is TdApi.UpdateFile -> {
                val f = obj.file
                cachedFiles[f.id] = f
                fileListeners[f.id]?.forEach { it(f) }
            }
            is TdApi.UpdateChatFolders -> {
                val parsed = obj.chatFolders.mapNotNull { info ->
                    val title = extractFolderTitle(info)
                    if (title.isBlank()) null else TelegramFolder(id = info.id, title = title)
                }
                _chatFolders.value = parsed
            }
        }
    }

    private fun extractBestVideoCoverId(msgVideo: TdApi.MessageVideo): Int? {
        return runCatching {
            val coverObj = msgVideo.javaClass.getField("cover").get(msgVideo) as? TdApi.Photo ?: return@runCatching null
            coverObj.sizes?.maxByOrNull { it.width * it.height }?.photo?.id
        }.getOrNull()
    }

    private fun extractFolderTitle(info: Any): String {
        return runCatching {
            val cls = info.javaClass
            runCatching {
                val f = cls.getField("title")
                (f.get(info) as? String).orEmpty()
            }.getOrDefault("").ifBlank {
                val nameObj = cls.getField("name").get(info)
                val textObj = nameObj?.javaClass?.getField("text")?.get(nameObj)
                (textObj?.javaClass?.getField("text")?.get(textObj) as? String).orEmpty()
            }
        }.getOrDefault("")
    }

    private fun handleAuth(state: TdApi.AuthorizationState) {
        when (state) {
            is TdApi.AuthorizationStateWaitTdlibParameters -> {
                val dbDir = File(context.filesDir, "tdlib_db").apply { mkdirs() }
                val filesDir = File(context.cacheDir, "tdlib_files").apply { mkdirs() }
                val params = TdApi.SetTdlibParameters().apply {
                    databaseDirectory = dbDir.absolutePath
                    filesDirectory = filesDir.absolutePath
                    useFileDatabase = true
                    useChatInfoDatabase = true
                    useMessageDatabase = true
                    useSecretChats = false
                    apiId = activeApiId
                    apiHash = activeApiHash
                    systemLanguageCode = "en"
                    deviceModel = "${Build.MANUFACTURER} ${Build.MODEL}"
                    systemVersion = Build.VERSION.RELEASE
                    applicationVersion = "1.0.0"
                }
                client?.send(params) { res ->
                    if (res is TdApi.Error) _authState.value = TgAuthState.Error("Init failed: ${res.message}")
                }
            }
            is TdApi.AuthorizationStateWaitPhoneNumber -> _authState.value = TgAuthState.WaitPhone
            is TdApi.AuthorizationStateWaitOtherDeviceConfirmation -> _authState.value = TgAuthState.WaitQr(state.link.orEmpty())
            is TdApi.AuthorizationStateWaitCode -> _authState.value = TgAuthState.WaitCode
            is TdApi.AuthorizationStateWaitPassword -> _authState.value = TgAuthState.WaitPassword(state.passwordHint.orEmpty())
            is TdApi.AuthorizationStateReady -> {
                _authState.value = TgAuthState.Ready
                client?.send(TdApi.SetNetworkType(TdApi.NetworkTypeWiFi()), null)
                client?.send(TdApi.SetOption("use_storage_optimizer", TdApi.OptionValueBoolean(true)), null)
                client?.send(TdApi.SetOption("storage_max_files_size", TdApi.OptionValueInteger(250L * 1024 * 1024L)), null)
                client?.send(TdApi.SetOption("storage_max_time_from_last_access", TdApi.OptionValueInteger(3600L)), null)
                client?.send(TdApi.LoadChats(TdApi.ChatListMain(), 100), null)
            }
            is TdApi.AuthorizationStateClosed -> {
                client = null
                _authState.value = TgAuthState.Idle
            }
        }
    }

    fun submitPhone(phone: String) {
        client?.send(TdApi.SetAuthenticationPhoneNumber(phone.trim(), null)) { res ->
            if (res is TdApi.Error) _authState.value = TgAuthState.Error(res.message ?: "Phone error")
        }
    }

    fun requestQr() {
        client?.send(TdApi.RequestQrCodeAuthentication(longArrayOf())) { res ->
            if (res is TdApi.Error) _authState.value = TgAuthState.Error(res.message ?: "QR error")
        }
    }

    fun submitCode(code: String) {
        client?.send(TdApi.CheckAuthenticationCode(code.trim())) { res ->
            if (res is TdApi.Error) _authState.value = TgAuthState.Error(res.message ?: "Invalid code")
        }
    }

    fun submitPassword(password: String) {
        client?.send(TdApi.CheckAuthenticationPassword(password)) { res ->
            if (res is TdApi.Error) _authState.value = TgAuthState.Error(res.message ?: "Wrong password")
        }
    }

    fun logOut() {
        client?.send(TdApi.LogOut()) { _authState.value = TgAuthState.Idle }
    }

    fun isReady(): Boolean = _authState.value is TgAuthState.Ready

    suspend fun <T : TdApi.Object> send(query: TdApi.Function<T>, timeoutMs: Long = 12_000L): TdApi.Object? {
        val c = client ?: return null
        return withTimeoutOrNull(timeoutMs) {
            suspendCancellableCoroutine { cont ->
                c.send(query) { obj -> if (cont.isActive) cont.resume(obj) }
            }
        }
    }

    fun sendAsync(query: TdApi.Function<*>, cb: ((TdApi.Object) -> Unit)? = null) {
        client?.send(query) { cb?.invoke(it) }
    }

    fun addFileListener(fileId: Int, listener: (TdApi.File) -> Unit) {
        fileListeners.computeIfAbsent(fileId) { CopyOnWriteArrayList() }.add(listener)
    }

    fun removeFileListener(fileId: Int, listener: (TdApi.File) -> Unit) {
        fileListeners[fileId]?.remove(listener)
    }

    suspend fun setChatPhoto(chatId: Long, localFilePath: String): Result<Unit> {
        val photo = TdApi.InputChatPhotoStatic(TdApi.InputFileLocal(localFilePath))
        return when (val res = send(TdApi.SetChatPhoto(chatId, photo), 20_000L)) {
            is TdApi.Ok -> Result.success(Unit)
            is TdApi.Error -> Result.failure(IllegalStateException(res.message ?: "Failed to update channel photo"))
            else -> Result.failure(IllegalStateException("Timed out updating channel photo"))
        }
    }

    suspend fun resolveFreshFileId(chatId: Long, messageId: Long, fallbackFileId: Int): Int {
        if (chatId == 0L || messageId == 0L) return fallbackFileId
        send(TdApi.GetChat(chatId), 4_000L)
        val msg = send(TdApi.GetMessage(chatId, messageId), 6_000L) as? TdApi.Message
            ?: return fallbackFileId
        val file: TdApi.File? = when (val c = msg.content) {
            is TdApi.MessageVideo -> c.video?.video
            is TdApi.MessageDocument -> c.document?.document
            is TdApi.MessageAudio -> c.audio?.audio
            is TdApi.MessageAnimation -> c.animation?.animation
            else -> null
        }
        if (file != null && file.id > 0) {
            cachedFiles[file.id] = file
            return file.id
        }
        return fallbackFileId
    }

    suspend fun getFile(fileId: Int): TdApi.File? {
        val res = send(TdApi.GetFile(fileId), 6_000L) as? TdApi.File
        if (res != null) cachedFiles[res.id] = res
        return res ?: cachedFiles[fileId]
    }

    suspend fun prewarmFile(fileId: Int, limitBytes: Long = 16L * 1024L * 1024L) {
        if (fileId <= 0) return
        val existing = cachedFiles[fileId]
        if (existing != null && existing.local.isDownloadingCompleted) return
        val res = send(TdApi.DownloadFile(fileId, 16, 0L, limitBytes, false), 4_000L) as? TdApi.File
        if (res != null) cachedFiles[res.id] = res
    }

    suspend fun prewarmRange(fileId: Int, offset: Long, limitBytes: Long = 5L * 1024L * 1024L) {
        if (fileId <= 0 || offset < 0L) return
        val existing = cachedFiles[fileId]
        if (existing != null && existing.local.isDownloadingCompleted) return
        val aligned = (offset / 4096L) * 4096L
        val res = send(TdApi.DownloadFile(fileId, 16, aligned, limitBytes, false), 4_000L) as? TdApi.File
        if (res != null) cachedFiles[res.id] = res
    }

    suspend fun downloadSmallFile(fileId: Int): String? {
        val existing = cachedFiles[fileId]
        if (existing != null && existing.local.isDownloadingCompleted && existing.local.path.isNotBlank()) {
            return existing.local.path
        }
        val res = send(TdApi.DownloadFile(fileId, 12, 0L, 0L, true), 12_000L) as? TdApi.File
        return res?.local?.path?.takeIf { it.isNotBlank() && File(it).exists() }
    }

    suspend fun getMe(): UserProfile = withContext(Dispatchers.IO) {
        val u = send(TdApi.GetMe(), 6_000L) as? TdApi.User ?: return@withContext UserProfile()
        val name = listOf(u.firstName, u.lastName).filter { !it.isNullOrBlank() }.joinToString(" ").ifBlank { "Streamer" }
        UserProfile(userId = u.id, displayName = name, photoFileId = u.profilePhoto?.big?.id ?: u.profilePhoto?.small?.id)
    }

    suspend fun loadChannels(limit: Int = 120): List<ChannelInfo> = withContext(Dispatchers.IO) {
        send(TdApi.LoadChats(TdApi.ChatListMain(), limit), 8_000L)
        val allIds = LinkedHashSet<Long>()
        val lists = listOf(TdApi.ChatListMain(), TdApi.ChatListArchive())
        for (chatList in lists) {
            repeat(8) {
                val res = send(TdApi.LoadChats(chatList, 100), 6_000L)
                if (res == null || res is TdApi.Error) return@repeat
            }
            val listIds = (send(TdApi.GetChats(chatList, limit), 8_000L) as? TdApi.Chats)?.chatIds ?: longArrayOf()
            listIds.forEach { allIds.add(it) }
        }
        allIds.toList().mapNotNull { id ->
            val chat = send(TdApi.GetChat(id), 5_000L) as? TdApi.Chat ?: return@mapNotNull null
            val isCh = chat.type is TdApi.ChatTypeSupergroup || chat.type is TdApi.ChatTypeBasicGroup
            val sub = when (val t = chat.type) {
                is TdApi.ChatTypeSupergroup -> if (t.isChannel) "Channel" else "Supergroup"
                is TdApi.ChatTypeBasicGroup -> "Group"
                is TdApi.ChatTypePrivate -> "Direct"
                else -> "Chat"
            }
            ChannelInfo(
                chatId = chat.id,
                title = chat.title.ifBlank { "Chat ${chat.id}" },
                subtitle = sub,
                isChannel = isCh,
                photoFileId = chat.photo?.big?.id ?: chat.photo?.small?.id,
                unreadCount = chat.unreadCount,
            )
        }
    }

    suspend fun loadFolderChatIds(folderId: Int): List<Long> = withContext(Dispatchers.IO) {
        val list = TdApi.ChatListFolder(folderId)
        send(TdApi.LoadChats(list, 100), 6_000L)
        val ids = (send(TdApi.GetChats(list, 100), 6_000L) as? TdApi.Chats)?.chatIds ?: longArrayOf()
        ids.toList()
    }

    data class ChannelMediaPage(
        val items: List<MediaItem>,
        val nextFromMessageId: Long,
        val reachedEnd: Boolean,
    )

    suspend fun loadChannelMediaPage(
        chatId: Long,
        channelTitle: String,
        fromMessageId: Long = 0L,
        targetCount: Int = 30,
        maxRounds: Int = 8,
    ): ChannelMediaPage = withContext(Dispatchers.IO) {
        val collected = LinkedHashMap<String, MediaItem>()
        var cursor = fromMessageId
        var reachedEnd = false
        var rounds = 0

        while (collected.size < targetCount && rounds < maxRounds) {
            rounds++
            val req = TdApi.GetChatHistory().apply {
                this.chatId = chatId
                this.fromMessageId = cursor
                this.offset = 0
                this.limit = 50
                this.onlyLocal = false
            }
            val msgs = (send(req, 10_000L) as? TdApi.Messages)?.messages
            if (msgs == null || msgs.isEmpty()) {
                reachedEnd = true
                break
            }
            for (m in msgs) {
                mapMessage(m, channelTitle)?.let { collected[it.key] = it }
            }
            val oldestId = msgs.last().id
            if (oldestId == 0L || oldestId == cursor) {
                reachedEnd = true
                break
            }
            cursor = oldestId
        }
        ChannelMediaPage(
            items = collected.values.toList(),
            nextFromMessageId = cursor,
            reachedEnd = reachedEnd,
        )
    }

    suspend fun loadChannelMedia(
        chatId: Long,
        channelTitle: String,
        fromMessageId: Long = 0L,
        limit: Int = 50,
    ): List<MediaItem> = loadChannelMediaPage(chatId, channelTitle, fromMessageId, targetCount = limit).items

    suspend fun searchChannels(
        channels: List<ChannelInfo>,
        query: String,
        perChannelLimit: Int = 15,
    ): List<MediaItem> = withContext(Dispatchers.IO) {
        val clean = query.trim()
        if (clean.isBlank()) return@withContext emptyList()
        val out = LinkedHashMap<String, MediaItem>()
        val filters = listOf<TdApi.SearchMessagesFilter>(
            TdApi.SearchMessagesFilterVideo(),
            TdApi.SearchMessagesFilterDocument(),
            TdApi.SearchMessagesFilterAudio(),
            TdApi.SearchMessagesFilterPhoto(),
        )
        for (ch in channels) {
            for (flt in filters) {
                val req = TdApi.SearchChatMessages().apply {
                    this.chatId = ch.chatId
                    this.query = clean
                    this.fromMessageId = 0L
                    this.offset = 0
                    this.limit = perChannelLimit
                    this.filter = flt
                }
                val found = (send(req, 8_000L) as? TdApi.FoundChatMessages)?.messages ?: continue
                found.mapNotNull { mapMessage(it, ch.title) }.forEach { out[it.key] = it }
            }
        }
        out.values.sortedByDescending { it.dateEpochSec }
    }

    private fun extractMessagesArray(obj: TdApi.Object?): Array<TdApi.Message> {
        if (obj == null) return emptyArray()
        if (obj is TdApi.Messages) return obj.messages ?: emptyArray()
        return runCatching {
            val field = obj.javaClass.getField("messages")
            @Suppress("UNCHECKED_CAST")
            (field.get(obj) as? Array<TdApi.Message>) ?: emptyArray()
        }.getOrDefault(emptyArray())
    }

    suspend fun searchAllMedia(
        query: String,
        channelsById: Map<Long, ChannelInfo>,
        hiddenChannelIds: Set<Long>,
        limitPerFilter: Int = 40,
    ): List<MediaItem> = withContext(Dispatchers.IO) {
        val clean = query.trim()
        if (clean.isBlank()) return@withContext emptyList()

        val titleCache = HashMap<Long, String>(channelsById.size)
        channelsById.forEach { (id, ch) -> titleCache[id] = ch.title }

        val out = LinkedHashMap<String, MediaItem>()
        val filters = listOf<TdApi.SearchMessagesFilter>(
            TdApi.SearchMessagesFilterVideo(),
            TdApi.SearchMessagesFilterDocument(),
            TdApi.SearchMessagesFilterAudio(),
            TdApi.SearchMessagesFilterPhoto(),
        )

        for (flt in filters) {
            val req = TdApi.SearchMessages().apply {
                this.query = clean
                this.limit = limitPerFilter
                this.filter = flt
            }
            val msgs = extractMessagesArray(send(req, 10_000L))
            for (msg in msgs) {
                if (msg.chatId in hiddenChannelIds) continue
                val title = titleCache[msg.chatId] ?: run {
                    val chat = send(TdApi.GetChat(msg.chatId), 4_000L) as? TdApi.Chat
                    val resolved = chat?.title?.ifBlank { "Chat ${msg.chatId}" } ?: "Chat ${msg.chatId}"
                    titleCache[msg.chatId] = resolved
                    resolved
                }
                mapMessage(msg, title)?.let { out[it.key] = it }
            }
        }
        out.values.sortedByDescending { it.dateEpochSec }
    }

    suspend fun searchChats(
        query: String,
        hiddenChannelIds: Set<Long>,
        limit: Int = 30,
    ): List<ChannelInfo> = withContext(Dispatchers.IO) {
        val clean = query.trim()
        if (clean.isBlank()) return@withContext emptyList()
        val ids = LinkedHashSet<Long>()
        (send(TdApi.SearchChats(clean, null, limit), 6_000L) as? TdApi.Chats)?.chatIds?.forEach { ids.add(it) }
        (send(TdApi.SearchChatsOnServer(clean, null, limit), 6_000L) as? TdApi.Chats)?.chatIds?.forEach { ids.add(it) }
        ids.filter { it !in hiddenChannelIds }.mapNotNull { id ->
            val chat = send(TdApi.GetChat(id), 4_000L) as? TdApi.Chat ?: return@mapNotNull null
            val isCh = chat.type is TdApi.ChatTypeSupergroup || chat.type is TdApi.ChatTypeBasicGroup
            val sub = when (val t = chat.type) {
                is TdApi.ChatTypeSupergroup -> if (t.isChannel) "Channel" else "Supergroup"
                is TdApi.ChatTypeBasicGroup -> "Group"
                is TdApi.ChatTypePrivate -> "Chat"
                else -> "Chat"
            }
            ChannelInfo(
                chatId = chat.id,
                title = chat.title.ifBlank { "Chat ${chat.id}" },
                subtitle = sub,
                isChannel = isCh,
                photoFileId = chat.photo?.big?.id ?: chat.photo?.small?.id,
                unreadCount = chat.unreadCount,
            )
        }
    }
    private fun mapMessage(msg: TdApi.Message, channelTitle: String): MediaItem? {
        return when (val c = msg.content) {
            is TdApi.MessageVideo -> {
                val v = c.video ?: return null
                val f = v.video ?: return null
                val raw = v.fileName.ifBlank { "video_${msg.id}.mp4" }
                val cap = c.caption?.text.orEmpty()
                val size = if (f.size > 0L) f.size else f.expectedSize
                MediaItem(
                    chatId = msg.chatId,
                    channelTitle = channelTitle,
                    messageId = msg.id,
                    fileId = f.id,
                    thumbFileId = extractBestVideoCoverId(c) ?: v.thumbnail?.file?.id,
                    rawFileName = raw,
                    caption = cap,
                    durationSec = v.duration,
                    sizeBytes = size,
                    dateEpochSec = msg.date,
                    kind = MediaKind.VIDEO,
                    meta = FilenameParser.parse(raw, cap, size),
                )
            }
            is TdApi.MessageDocument -> {
                val d = c.document ?: return null
                val f = d.document ?: return null
                val mime = d.mimeType.orEmpty()
                val name = d.fileName.orEmpty()
                val isVid = mime.startsWith("video/", true) ||
                    name.endsWith(".mkv", true) || name.endsWith(".mp4", true) ||
                    name.endsWith(".webm", true) || name.endsWith(".avi", true)
                val isAud = mime.startsWith("audio/", true) ||
                    name.endsWith(".mp3", true) || name.endsWith(".flac", true) || name.endsWith(".m4a", true)
                if (!isVid && !isAud) return null
                val cap = c.caption?.text.orEmpty()
                val size = if (f.size > 0L) f.size else f.expectedSize
                MediaItem(
                    chatId = msg.chatId,
                    channelTitle = channelTitle,
                    messageId = msg.id,
                    fileId = f.id,
                    thumbFileId = d.thumbnail?.file?.id,
                    rawFileName = name.ifBlank { "media_${msg.id}.mkv" },
                    caption = cap,
                    durationSec = 0,
                    sizeBytes = size,
                    dateEpochSec = msg.date,
                    kind = if (isVid) MediaKind.VIDEO else MediaKind.AUDIO,
                    meta = FilenameParser.parse(name, cap, size),
                )
            }
            is TdApi.MessageAudio -> {
                val a = c.audio ?: return null
                val f = a.audio ?: return null
                val raw = a.fileName.ifBlank { "${a.title}.mp3" }
                val cap = c.caption?.text.orEmpty()
                val size = if (f.size > 0L) f.size else f.expectedSize
                MediaItem(
                    chatId = msg.chatId,
                    channelTitle = channelTitle,
                    messageId = msg.id,
                    fileId = f.id,
                    thumbFileId = a.albumCoverThumbnail?.file?.id,
                    rawFileName = raw,
                    caption = cap,
                    durationSec = a.duration,
                    sizeBytes = size,
                    dateEpochSec = msg.date,
                    kind = MediaKind.AUDIO,
                    meta = FilenameParser.parse(raw, cap, size),
                )
            }
            is TdApi.MessagePhoto -> {
                val best = c.photo?.sizes?.maxByOrNull { it.width * it.height } ?: return null
                val f = best.photo ?: return null
                val cap = c.caption?.text.orEmpty()
                val size = if (f.size > 0L) f.size else f.expectedSize
                MediaItem(
                    chatId = msg.chatId,
                    channelTitle = channelTitle,
                    messageId = msg.id,
                    fileId = f.id,
                    thumbFileId = f.id,
                    rawFileName = "photo_${msg.id}.jpg",
                    caption = cap,
                    durationSec = 0,
                    sizeBytes = size,
                    dateEpochSec = msg.date,
                    kind = MediaKind.IMAGE,
                    meta = FilenameParser.parse("", cap.ifBlank { "Photo" }, size),
                )
            }
            else -> null
        }
    }
}
