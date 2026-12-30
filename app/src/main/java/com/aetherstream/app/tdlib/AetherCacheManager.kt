package com.aetherstream.app.tdlib

import android.content.Context
import android.system.Os
import com.aetherstream.app.AetherApp
import com.aetherstream.app.data.StorageBreakdown
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.drinkless.tdlib.TdApi
import java.io.File

class AetherCacheManager(
    private val context: Context,
    private val tdlib: TdlibClient,
) {
    companion object {
        const val MAX_STREAM_CACHE_BYTES = 250L * 1024L * 1024L
        const val MAX_STREAM_AGE_SEC = 3600
        const val MAX_STREAM_AGE_MS = MAX_STREAM_AGE_SEC * 1000L
    }

    private val cleanupScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var expiryJob: Job? = null

    private val tdFilesDir: File get() = File(context.cacheDir, "tdlib_files")
    private val imageCacheNames = setOf("image_cache", "coil3_disk_cache", "coil_cache")
    private val streamDirNames = listOf("videos", "animations", "video_notes", "documents", "temp")

    fun enforceStreamCachePolicyAsync(cancelFileId: Int = 0) {
        cleanupScope.launch {
            enforceStreamCachePolicy(cancelFileId)
        }
    }

    suspend fun enforceStreamCachePolicy(cancelFileId: Int = 0) = withContext(Dispatchers.IO) {
        if (cancelFileId > 0 && tdlib.isReady()) {
            tdlib.send(TdApi.CancelDownloadFile(cancelFileId, false), 4_000L)
            delay(80L)
        }

        if (AetherApp.instance.streamProxy.hasActiveStreams()) return@withContext

        val streamTypes = arrayOf<TdApi.FileType>(
            TdApi.FileTypeVideo(),
            TdApi.FileTypeAnimation(),
            TdApi.FileTypeVideoNote(),
            TdApi.FileTypeDocument(),
        )

        if (tdlib.isReady()) {
            tdlib.send(
                TdApi.OptimizeStorage(
                    MAX_STREAM_CACHE_BYTES,
                    MAX_STREAM_AGE_SEC,
                    -1,
                    0,
                    streamTypes,
                    LongArray(0),
                    LongArray(0),
                    false,
                    1000,
                ),
                12_000L,
            )
        }

        // Enforce 1-hour TTL and strict 250 MB cap using real allocated disk blocks
        val now = System.currentTimeMillis()
        val files = streamDirNames
            .map { File(tdFilesDir, it) }
            .filter { it.exists() && it.isDirectory }
            .flatMap { dir -> dir.walkTopDown().filter { it.isFile }.toList() }

        val fresh = mutableListOf<File>()
        for (f in files) {
            val ageMs = now - f.lastModified()
            if (ageMs >= MAX_STREAM_AGE_MS) {
                runCatching { f.delete() }
            } else {
                fresh.add(f)
            }
        }

        fresh.sortByDescending { it.lastModified() }
        var keptBytes = 0L
        var oldestKeptMs = Long.MAX_VALUE
        for (f in fresh) {
            val sz = actualFileBytes(f)
            if (keptBytes + sz <= MAX_STREAM_CACHE_BYTES) {
                keptBytes += sz
                val lm = f.lastModified()
                if (lm > 0L && lm < oldestKeptMs) oldestKeptMs = lm
            } else {
                runCatching { f.delete() }
            }
        }

        scheduleNextExpiry(oldestKeptMs)
    }

    private fun scheduleNextExpiry(oldestKeptMs: Long) {
        expiryJob?.cancel()
        if (oldestKeptMs == Long.MAX_VALUE) {
            expiryJob = null
            return
        }
        val waitMs = ((oldestKeptMs + MAX_STREAM_AGE_MS) - System.currentTimeMillis()).coerceAtLeast(1_500L)
        expiryJob = cleanupScope.launch {
            delay(waitMs)
            enforceStreamCachePolicy()
        }
    }

    suspend fun pruneOrphanedStreamCache() {
        enforceStreamCachePolicy()
    }

    suspend fun getBreakdown(): StorageBreakdown = withContext(Dispatchers.IO) {
        var tdVid = 0L
        var tdDoc = 0L
        var tdThm = 0L
        var tdOth = 0L
        var cnt = 0

        if (tdlib.isReady()) {
            val full = tdlib.send(TdApi.GetStorageStatistics(1000), 10_000L) as? TdApi.StorageStatistics
            if (full != null) {
                cnt = full.count
                for (chatStat in full.byChat) {
                    for (t in chatStat.byFileType) {
                        when (t.fileType) {
                            is TdApi.FileTypeVideo, is TdApi.FileTypeAnimation, is TdApi.FileTypeVideoNote -> tdVid += t.size
                            is TdApi.FileTypeDocument -> tdDoc += t.size
                            is TdApi.FileTypeThumbnail, is TdApi.FileTypePhoto, is TdApi.FileTypeProfilePhoto -> tdThm += t.size
                            else -> tdOth += t.size
                        }
                    }
                }
            }
        }

        val diskTdVid = dirSize(File(tdFilesDir, "videos")) +
            dirSize(File(tdFilesDir, "animations")) +
            dirSize(File(tdFilesDir, "video_notes"))
        val diskTdDoc = dirSize(File(tdFilesDir, "documents"))
        val diskTdThm = dirSize(File(tdFilesDir, "thumbnails")) +
            dirSize(File(tdFilesDir, "photos")) +
            dirSize(File(tdFilesDir, "profile_photos"))
        val diskTdMisc = dirSize(File(tdFilesDir, "music")) +
            dirSize(File(tdFilesDir, "voice")) +
            dirSize(File(tdFilesDir, "stickers")) +
            dirSize(File(tdFilesDir, "wallpapers")) +
            dirSize(File(tdFilesDir, "secret")) +
            dirSize(File(tdFilesDir, "secret_thumbnails"))
        val diskTdTotal = dirSize(tdFilesDir)

        val appImageBytes = imageCacheNames.sumOf { dirSize(File(context.cacheDir, it)) }
        val appOtherBytes = context.cacheDir.listFiles().orEmpty()
            .filter { it.name != "tdlib_files" && it.name !in imageCacheNames }
            .sumOf { if (it.isDirectory) dirSize(it) else actualFileBytes(it) }

        val vid = maxOf(tdVid, diskTdVid)
        val doc = maxOf(tdDoc, diskTdDoc)
        val tdThumbMerged = maxOf(tdThm, diskTdThm)
        val thm = tdThumbMerged + appImageBytes
        val unaccountedTd = (diskTdTotal - (vid + doc + tdThumbMerged)).coerceAtLeast(0L)
        val oth = maxOf(tdOth, diskTdMisc, unaccountedTd) + appOtherBytes

        StorageBreakdown(
            videoBytes = vid,
            documentBytes = doc,
            thumbBytes = thm,
            otherBytes = oth,
            fileCount = cnt,
        )
    }

    suspend fun clearCategory(
        clearVideos: Boolean,
        clearDocuments: Boolean,
        clearThumbnails: Boolean,
        clearOther: Boolean,
    ): StorageBreakdown = withContext(Dispatchers.IO) {
        val types = mutableListOf<TdApi.FileType>()
        if (clearVideos) {
            types.add(TdApi.FileTypeVideo())
            types.add(TdApi.FileTypeAnimation())
            types.add(TdApi.FileTypeVideoNote())
        }
        if (clearDocuments) {
            types.add(TdApi.FileTypeDocument())
        }
        if (clearThumbnails) {
            types.add(TdApi.FileTypeThumbnail())
            types.add(TdApi.FileTypePhoto())
            types.add(TdApi.FileTypeProfilePhoto())
            types.add(TdApi.FileTypeSecretThumbnail())
        }
        if (clearOther) {
            types.add(TdApi.FileTypeAudio())
            types.add(TdApi.FileTypeVoiceNote())
            types.add(TdApi.FileTypeSticker())
            types.add(TdApi.FileTypeWallpaper())
            types.add(TdApi.FileTypeUnknown())
            types.add(TdApi.FileTypeSecret())
        }

        if (tdlib.isReady() && types.isNotEmpty()) {
            val req = TdApi.OptimizeStorage(
                0L,
                0,
                0,
                0,
                types.toTypedArray(),
                LongArray(0),
                LongArray(0),
                false,
                1000,
            )
            tdlib.send(req, 15_000L)
        }

        if (clearVideos) {
            clearDirContents(File(tdFilesDir, "videos"))
            clearDirContents(File(tdFilesDir, "animations"))
            clearDirContents(File(tdFilesDir, "video_notes"))
            clearDirContents(File(tdFilesDir, "temp"))
        }
        if (clearDocuments) {
            clearDirContents(File(tdFilesDir, "documents"))
            clearDirContents(File(tdFilesDir, "temp"))
        }
        if (clearThumbnails) {
            clearDirContents(File(tdFilesDir, "thumbnails"))
            clearDirContents(File(tdFilesDir, "photos"))
            clearDirContents(File(tdFilesDir, "profile_photos"))
            clearDirContents(File(tdFilesDir, "secret_thumbnails"))
            imageCacheNames.forEach { clearDirContents(File(context.cacheDir, it)) }
        }
        if (clearOther) {
            clearDirContents(File(tdFilesDir, "temp"))
            clearDirContents(File(tdFilesDir, "music"))
            clearDirContents(File(tdFilesDir, "voice"))
            clearDirContents(File(tdFilesDir, "stickers"))
            clearDirContents(File(tdFilesDir, "wallpapers"))
            clearDirContents(File(tdFilesDir, "secret"))
            context.cacheDir.listFiles().orEmpty()
                .filter { it.name != "tdlib_files" && it.name !in imageCacheNames }
                .forEach { entry ->
                    runCatching {
                        if (entry.isDirectory) entry.deleteRecursively() else entry.delete()
                    }
                }
        }

        if (tdlib.isReady() && types.isNotEmpty()) {
            tdlib.send(
                TdApi.OptimizeStorage(
                    0L,
                    0,
                    0,
                    0,
                    types.toTypedArray(),
                    LongArray(0),
                    LongArray(0),
                    false,
                    1000,
                ),
                10_000L,
            )
        }

        getBreakdown()
    }

    private fun clearDirContents(dir: File) {
        if (!dir.exists() || !dir.isDirectory) return
        dir.listFiles()?.forEach { child ->
            runCatching {
                if (child.isDirectory) child.deleteRecursively() else child.delete()
            }
        }
    }

    // Measure actual allocated disk blocks so TDLib sparse partial-stream files don't inflate size
    private fun actualFileBytes(file: File): Long {
        return runCatching {
            val st = Os.stat(file.absolutePath)
            if (st.st_size <= 0L) return@runCatching 0L
            val allocated = st.st_blocks * 512L
            when {
                allocated > 0L -> minOf(allocated, st.st_size)
                st.st_size <= 4096L -> st.st_size
                else -> 0L
            }
        }.getOrElse { file.length() }
    }

    private fun dirSize(dir: File): Long {
        if (!dir.exists()) return 0L
        return dir.walkTopDown().filter { it.isFile }.sumOf { actualFileBytes(it) }
    }
}
