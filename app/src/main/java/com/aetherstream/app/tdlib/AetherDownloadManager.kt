package com.aetherstream.app.tdlib

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.MediaStore
import android.util.Log
import androidx.core.content.ContextCompat
import com.aetherstream.app.data.MediaItem
import com.aetherstream.app.data.MediaKind
import com.aetherstream.app.data.ParsedMeta
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.drinkless.tdlib.TdApi
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

enum class DownloadStatus {
    QUEUED,
    DOWNLOADING,
    PAUSED,
    PAUSED_FOR_STREAM,
    COMPLETED,
    FAILED,
}

data class DownloadRecord(
    val key: String,
    val chatId: Long,
    val messageId: Long,
    val fileId: Int,
    val thumbFileId: Int?,
    val title: String,
    val rawFileName: String,
    val channelTitle: String,
    val durationSec: Int,
    val totalBytes: Long,
    val downloadedBytes: Long = 0L,
    val status: DownloadStatus = DownloadStatus.QUEUED,
    val localPath: String? = null,
    val exportedPublicName: String? = null,
    val errorMessage: String? = null,
    val createdAtMs: Long = System.currentTimeMillis(),
    val completedAtMs: Long = 0L,
) {
    val progressFraction: Float
        get() = if (totalBytes > 0L) (downloadedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else 0f

    fun toMediaItem(): MediaItem = MediaItem(
        chatId = chatId,
        channelTitle = channelTitle,
        messageId = messageId,
        fileId = fileId,
        thumbFileId = thumbFileId,
        rawFileName = rawFileName,
        caption = "",
        durationSec = durationSec,
        sizeBytes = totalBytes,
        dateEpochSec = (createdAtMs / 1000L).toInt(),
        kind = MediaKind.VIDEO,
        meta = ParsedMeta(displayTitle = title),
    )
}

class AetherDownloadManager(
    private val context: Context,
    private val tdlib: TdlibClient,
) {
    companion object {
        private const val TAG = "AetherDownloads"
        const val STORAGE_SAFETY_MARGIN_BYTES = 500L * 1024L * 1024L // 500 MB free buffer
        private const val DOWNLOAD_PRIORITY = 16 // Lower than active streaming (32)
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val lock = Any()
    private val downloadsDir: File get() = File(context.filesDir, "downloads").apply { mkdirs() }
    private val manifestFile: File get() = File(downloadsDir, "manifest.json")

    private val _records = MutableStateFlow<List<DownloadRecord>>(emptyList())
    val records: StateFlow<List<DownloadRecord>> = _records.asStateFlow()

    @Volatile private var activeKey: String? = null
    @Volatile private var activeFileId: Int = 0
    @Volatile private var activeListener: ((TdApi.File) -> Unit)? = null
    @Volatile private var isRemoteStreaming: Boolean = false
    @Volatile private var lastPersistMs: Long = 0L

    init {
        loadManifest()
    }

    fun getFreeStorageBytes(): Long {
        return runCatching {
            val st = StatFs(downloadsDir.absolutePath)
            st.availableBytes
        }.getOrDefault(0L)
    }

    fun getTotalDownloadedBytes(): Long {
        return _records.value
            .filter { it.status == DownloadStatus.COMPLETED && !it.localPath.isNullOrBlank() }
            .sumOf { rec ->
                val f = File(rec.localPath!!)
                if (f.exists()) f.length() else rec.totalBytes
            }
    }

    fun getCompletedFilePath(key: String): String? {
        val rec = _records.value.firstOrNull { it.key == key && it.status == DownloadStatus.COMPLETED } ?: return null
        val path = rec.localPath ?: return null
        return path.takeIf { File(it).exists() && File(it).length() > 0L }
    }

    fun getRecord(key: String): DownloadRecord? = _records.value.firstOrNull { it.key == key }

    fun enqueue(item: MediaItem): Result<DownloadRecord> {
        synchronized(lock) {
            val existing = _records.value.firstOrNull { it.key == item.key }
            if (existing != null) {
                when (existing.status) {
                    DownloadStatus.COMPLETED -> {
                        if (!existing.localPath.isNullOrBlank() && File(existing.localPath).exists()) {
                            return Result.success(existing)
                        }
                    }
                    DownloadStatus.DOWNLOADING, DownloadStatus.QUEUED -> return Result.success(existing)
                    DownloadStatus.PAUSED, DownloadStatus.PAUSED_FOR_STREAM, DownloadStatus.FAILED -> {
                        resume(item.key)
                        return Result.success(_records.value.first { it.key == item.key })
                    }
                }
            }

            // Storage safety check: require fileSize + 500 MB free space
            val requiredBytes = item.sizeBytes.coerceAtLeast(0L) + STORAGE_SAFETY_MARGIN_BYTES
            val freeBytes = getFreeStorageBytes()
            if (freeBytes > 0L && freeBytes < requiredBytes) {
                return Result.failure(
                    IllegalStateException(
                        "Not enough storage: need ${formatBytes(requiredBytes)} free (including 500 MB safety buffer), only ${formatBytes(freeBytes)} available.",
                    ),
                )
            }

            val rec = DownloadRecord(
                key = item.key,
                chatId = item.chatId,
                messageId = item.messageId,
                fileId = item.fileId,
                thumbFileId = item.thumbFileId,
                title = item.meta.displayTitle.ifBlank { item.rawFileName },
                rawFileName = item.rawFileName.ifBlank { "video_${item.messageId}.mp4" },
                channelTitle = item.channelTitle,
                durationSec = item.durationSec,
                totalBytes = item.sizeBytes,
                downloadedBytes = 0L,
                status = if (isRemoteStreaming) DownloadStatus.PAUSED_FOR_STREAM else DownloadStatus.QUEUED,
            )
            val updated = listOf(rec) + _records.value.filterNot { it.key == item.key }
            _records.value = updated
            saveManifestLocked(updated)
        }
        pumpQueue()
        return Result.success(_records.value.first { it.key == item.key })
    }

    fun pause(key: String) {
        synchronized(lock) {
            val rec = _records.value.firstOrNull { it.key == key } ?: return
            if (rec.status == DownloadStatus.COMPLETED) return
            if (activeKey == key) {
                detachActiveListenerLocked()
                if (tdlib.isReady()) tdlib.sendAsync(TdApi.CancelDownloadFile(rec.fileId, false))
                activeKey = null
                activeFileId = 0
            }
            updateRecordLocked(key) { it.copy(status = DownloadStatus.PAUSED) }
        }
        pumpQueue()
    }

    fun resume(key: String) {
        synchronized(lock) {
            val rec = _records.value.firstOrNull { it.key == key } ?: return
            if (rec.status == DownloadStatus.COMPLETED) return
            val freeBytes = getFreeStorageBytes()
            val remaining = (rec.totalBytes - rec.downloadedBytes).coerceAtLeast(0L)
            if (freeBytes > 0L && freeBytes < remaining + STORAGE_SAFETY_MARGIN_BYTES) {
                updateRecordLocked(key) {
                    it.copy(
                        status = DownloadStatus.FAILED,
                        errorMessage = "Insufficient storage (${formatBytes(freeBytes)} free)",
                    )
                }
                return
            }
            updateRecordLocked(key) {
                it.copy(
                    status = if (isRemoteStreaming) DownloadStatus.PAUSED_FOR_STREAM else DownloadStatus.QUEUED,
                    errorMessage = null,
                )
            }
        }
        pumpQueue()
    }

    fun cancelAndDelete(key: String) {
        synchronized(lock) {
            val rec = _records.value.firstOrNull { it.key == key } ?: return
            if (activeKey == key) {
                detachActiveListenerLocked()
                activeKey = null
                activeFileId = 0
            }
            if (tdlib.isReady() && rec.status != DownloadStatus.COMPLETED) {
                tdlib.sendAsync(TdApi.CancelDownloadFile(rec.fileId, false))
            }
            rec.localPath?.let { p -> runCatching { File(p).delete() } }
            val updated = _records.value.filterNot { it.key == key }
            _records.value = updated
            saveManifestLocked(updated)
        }
        pumpQueue()
    }

    fun setStreamingActive(streaming: Boolean) {
        if (isRemoteStreaming == streaming) return
        isRemoteStreaming = streaming
        synchronized(lock) {
            if (streaming) {
                val curKey = activeKey
                val curFileId = activeFileId
                if (curKey != null && curFileId > 0) {
                    detachActiveListenerLocked()
                    if (tdlib.isReady()) tdlib.sendAsync(TdApi.CancelDownloadFile(curFileId, false))
                    activeKey = null
                    activeFileId = 0
                    updateRecordLocked(curKey) { it.copy(status = DownloadStatus.PAUSED_FOR_STREAM) }
                }
            } else {
                val updated = _records.value.map { rec ->
                    if (rec.status == DownloadStatus.PAUSED_FOR_STREAM) {
                        rec.copy(status = DownloadStatus.QUEUED)
                    } else rec
                }
                _records.value = updated
                saveManifestLocked(updated)
            }
        }
        pumpQueue()
    }

    suspend fun exportToPublicDownloads(key: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val rec = _records.value.firstOrNull { it.key == key && it.status == DownloadStatus.COMPLETED }
                ?: error("Download not completed")
            val srcPath = rec.localPath ?: error("Local file missing")
            val srcFile = File(srcPath)
            if (!srcFile.exists()) error("Local file no longer exists")

            val ext = srcFile.extension.ifBlank { "mkv" }
            val base = rec.title.replace(Regex("""[\\/:*?"<>|\r\n\t]"""), "_").trim().take(80).ifBlank { "video_${rec.messageId}" }
            val displayName = if (base.endsWith(".$ext", ignoreCase = true)) base else "$base.$ext"
            val mime = when (ext.lowercase()) {
                "mp4", "m4v" -> "video/mp4"
                "mkv" -> "video/x-matroska"
                "webm" -> "video/webm"
                "avi" -> "video/x-msvideo"
                else -> "video/*"
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, displayName)
                    put(MediaStore.Downloads.MIME_TYPE, mime)
                    put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/Aether Stream")
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    ?: error("Failed to create public Downloads entry")
                try {
                    resolver.openOutputStream(uri)?.use { out ->
                        FileInputStream(srcFile).use { inp -> inp.copyTo(out, 256 * 1024) }
                    } ?: error("Failed to open public Downloads stream")
                    values.clear()
                    values.put(MediaStore.Downloads.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                } catch (t: Throwable) {
                    runCatching { resolver.delete(uri, null, null) }
                    throw t
                }
            } else {
                @Suppress("DEPRECATION")
                val pubDir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "Aether Stream")
                pubDir.mkdirs()
                val dst = File(pubDir, displayName)
                FileInputStream(srcFile).use { inp ->
                    FileOutputStream(dst).use { out -> inp.copyTo(out, 256 * 1024) }
                }
            }

            synchronized(lock) {
                updateRecordLocked(key) { it.copy(exportedPublicName = displayName) }
            }
            "Downloads/Aether Stream/$displayName"
        }
    }

    fun pumpQueue() {
        var shouldRunService = false
        var startRec: DownloadRecord? = null

        synchronized(lock) {
            if (isRemoteStreaming) {
                shouldRunService = false
            } else if (activeKey != null) {
                shouldRunService = true
            } else {
                val next = _records.value.lastOrNull { it.status == DownloadStatus.QUEUED }
                if (next != null) {
                    activeKey = next.key
                    activeFileId = next.fileId
                    updateRecordLocked(next.key) { it.copy(status = DownloadStatus.DOWNLOADING, errorMessage = null) }
                    startRec = _records.value.firstOrNull { it.key == next.key }
                    shouldRunService = true
                }
            }
        }

        if (shouldRunService) {
            ensureServiceRunning()
        } else {
            stopServiceIfIdle()
        }

        startRec?.let { rec ->
            scope.launch { startTdlibDownload(rec) }
        }
    }

    private suspend fun startTdlibDownload(rec: DownloadRecord) {
        if (!tdlib.isReady()) {
            synchronized(lock) {
                if (activeKey == rec.key) {
                    activeKey = null
                    activeFileId = 0
                }
                updateRecordLocked(rec.key) {
                    it.copy(status = DownloadStatus.FAILED, errorMessage = "Telegram is not connected")
                }
            }
            pumpQueue()
            return
        }

        val listener: (TdApi.File) -> Unit = { f ->
            if (f.id == rec.fileId && activeKey == rec.key) {
                handleFileProgress(rec.key, f)
            }
        }
        synchronized(lock) {
            if (activeKey != rec.key) return
            detachActiveListenerLocked()
            activeListener = listener
            tdlib.addFileListener(rec.fileId, listener)
        }

        val existing = tdlib.getFile(rec.fileId)
        if (existing != null && existing.local.isDownloadingCompleted && existing.local.path.isNotBlank() && File(existing.local.path).exists()) {
            handleFileProgress(rec.key, existing)
            return
        }

        tdlib.sendAsync(TdApi.DownloadFile(rec.fileId, DOWNLOAD_PRIORITY, 0L, 0L, false)) { res ->
            if (res is TdApi.Error && activeKey == rec.key) {
                synchronized(lock) {
                    detachActiveListenerLocked()
                    activeKey = null
                    activeFileId = 0
                    updateRecordLocked(rec.key) {
                        it.copy(status = DownloadStatus.FAILED, errorMessage = res.message ?: "Download error")
                    }
                }
                pumpQueue()
            }
        }
    }

    private fun handleFileProgress(key: String, f: TdApi.File) {
        val loc = f.local
        val total = when {
            f.size > 0L -> f.size
            f.expectedSize > 0L -> f.expectedSize
            else -> _records.value.firstOrNull { it.key == key }?.totalBytes ?: 0L
        }
        val downloaded = loc.downloadedSize.coerceAtLeast(loc.downloadedPrefixSize)

        if (loc.isDownloadingCompleted && loc.path.isNotBlank()) {
            scope.launch { finalizeCompletedDownload(key, loc.path, total) }
            return
        }

        val now = System.currentTimeMillis()
        synchronized(lock) {
            if (activeKey != key) return
            val updated = _records.value.map { rec ->
                if (rec.key == key) {
                    rec.copy(
                        totalBytes = if (total > 0L) total else rec.totalBytes,
                        downloadedBytes = downloaded,
                        status = DownloadStatus.DOWNLOADING,
                    )
                } else rec
            }
            _records.value = updated
            if (now - lastPersistMs > 4_000L) {
                lastPersistMs = now
                saveManifestLocked(updated)
            }
        }
    }

    private fun finalizeCompletedDownload(key: String, tdPath: String, totalBytes: Long) {
        val recSnapshot = synchronized(lock) {
            if (activeKey != key) return
            detachActiveListenerLocked()
            _records.value.firstOrNull { it.key == key }
        } ?: return

        val src = File(tdPath)
        if (!src.exists()) {
            synchronized(lock) {
                activeKey = null
                activeFileId = 0
                updateRecordLocked(key) { it.copy(status = DownloadStatus.FAILED, errorMessage = "Downloaded file missing") }
            }
            pumpQueue()
            return
        }

        val safeKey = key.replace(Regex("[^A-Za-z0-9_-]"), "_")
        val ext = src.extension.ifBlank { File(recSnapshot.rawFileName).extension.ifBlank { "mkv" } }
        val dst = File(downloadsDir, "${safeKey}.$ext")
        runCatching { if (dst.exists()) dst.delete() }

        val moved = runCatching { src.renameTo(dst) }.getOrDefault(false)
        val ok = if (moved && dst.exists()) {
            true
        } else {
            runCatching {
                FileInputStream(src).use { inp -> FileOutputStream(dst).use { out -> inp.copyTo(out, 256 * 1024) } }
                runCatching { src.delete() }
                dst.exists() && dst.length() > 0L
            }.getOrDefault(false)
        }

        synchronized(lock) {
            activeKey = null
            activeFileId = 0
            if (ok) {
                val finalSize = dst.length().takeIf { it > 0L } ?: totalBytes
                updateRecordLocked(key) {
                    it.copy(
                        totalBytes = finalSize,
                        downloadedBytes = finalSize,
                        status = DownloadStatus.COMPLETED,
                        localPath = dst.absolutePath,
                        errorMessage = null,
                        completedAtMs = System.currentTimeMillis(),
                    )
                }
            } else {
                updateRecordLocked(key) {
                    it.copy(status = DownloadStatus.FAILED, errorMessage = "Could not save offline file")
                }
            }
        }
        pumpQueue()
    }

    private fun detachActiveListenerLocked() {
        val fid = activeFileId
        val l = activeListener
        if (fid > 0 && l != null) {
            tdlib.removeFileListener(fid, l)
        }
        activeListener = null
    }

    private fun updateRecordLocked(key: String, transform: (DownloadRecord) -> DownloadRecord) {
        val updated = _records.value.map { if (it.key == key) transform(it) else it }
        _records.value = updated
        saveManifestLocked(updated)
    }

    private fun ensureServiceRunning() {
        runCatching {
            val intent = Intent(context, AetherDownloadService::class.java)
            ContextCompat.startForegroundService(context, intent)
        }.onFailure { Log.w(TAG, "Could not start download service: ${it.message}") }
    }

    private fun stopServiceIfIdle() {
        val anyActive = _records.value.any { it.status == DownloadStatus.DOWNLOADING || it.status == DownloadStatus.QUEUED }
        if (!anyActive) {
            runCatching { context.stopService(Intent(context, AetherDownloadService::class.java)) }
        }
    }

    private fun loadManifest() {
        synchronized(lock) {
            if (!manifestFile.exists()) return
            runCatching {
                val arr = JSONArray(manifestFile.readText(Charsets.UTF_8))
                val out = mutableListOf<DownloadRecord>()
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val rawStatus = runCatching { DownloadStatus.valueOf(o.optString("status")) }.getOrDefault(DownloadStatus.PAUSED)
                    val localPath = o.optString("localPath").takeIf { it.isNotBlank() }
                    // Any previously active download restarts paused on cold launch; drop broken completed entries
                    val status = when (rawStatus) {
                        DownloadStatus.COMPLETED -> if (localPath != null && File(localPath).exists()) DownloadStatus.COMPLETED else continue
                        DownloadStatus.DOWNLOADING, DownloadStatus.QUEUED, DownloadStatus.PAUSED_FOR_STREAM -> DownloadStatus.PAUSED
                        else -> rawStatus
                    }
                    out.add(
                        DownloadRecord(
                            key = o.optString("key"),
                            chatId = o.optLong("chatId"),
                            messageId = o.optLong("messageId"),
                            fileId = o.optInt("fileId"),
                            thumbFileId = o.optInt("thumbFileId", -1).takeIf { it > 0 },
                            title = o.optString("title"),
                            rawFileName = o.optString("rawFileName"),
                            channelTitle = o.optString("channelTitle"),
                            durationSec = o.optInt("durationSec"),
                            totalBytes = o.optLong("totalBytes"),
                            downloadedBytes = o.optLong("downloadedBytes"),
                            status = status,
                            localPath = localPath,
                            exportedPublicName = o.optString("exportedPublicName").takeIf { it.isNotBlank() },
                            errorMessage = o.optString("errorMessage").takeIf { it.isNotBlank() },
                            createdAtMs = o.optLong("createdAtMs"),
                            completedAtMs = o.optLong("completedAtMs"),
                        ),
                    )
                }
                _records.value = out
            }.onFailure { Log.w(TAG, "Failed to read downloads manifest: ${it.message}") }
        }
    }

    private fun saveManifestLocked(list: List<DownloadRecord>) {
        runCatching {
            val arr = JSONArray()
            for (r in list) {
                arr.put(
                    JSONObject().apply {
                        put("key", r.key)
                        put("chatId", r.chatId)
                        put("messageId", r.messageId)
                        put("fileId", r.fileId)
                        put("thumbFileId", r.thumbFileId ?: -1)
                        put("title", r.title)
                        put("rawFileName", r.rawFileName)
                        put("channelTitle", r.channelTitle)
                        put("durationSec", r.durationSec)
                        put("totalBytes", r.totalBytes)
                        put("downloadedBytes", r.downloadedBytes)
                        put("status", r.status.name)
                        put("localPath", r.localPath.orEmpty())
                        put("exportedPublicName", r.exportedPublicName.orEmpty())
                        put("errorMessage", r.errorMessage.orEmpty())
                        put("createdAtMs", r.createdAtMs)
                        put("completedAtMs", r.completedAtMs)
                    },
                )
            }
            manifestFile.writeText(arr.toString(), Charsets.UTF_8)
        }.onFailure { Log.w(TAG, "Failed to save downloads manifest: ${it.message}") }
    }

    fun formatBytes(bytes: Long): String {
        val b = bytes.coerceAtLeast(0L)
        return when {
            b >= 1024L * 1024L * 1024L -> "%.2f GB".format(b / (1024.0 * 1024.0 * 1024.0))
            b >= 1024L * 1024L -> "%.1f MB".format(b / (1024.0 * 1024.0))
            b >= 1024L -> "${b / 1024L} KB"
            else -> "$b B"
        }
    }
}