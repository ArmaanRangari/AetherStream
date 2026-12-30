package com.aetherstream.app.tdlib

import android.util.Log
import fi.iki.elonen.NanoHTTPD
import kotlinx.coroutines.runBlocking
import org.drinkless.tdlib.TdApi
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.RandomAccessFile
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

class TdlibStreamProxy(
    private val tdlib: TdlibClient,
) : NanoHTTPD("127.0.0.1", 0) {

    companion object {
        private const val TAG = "TdlibStreamProxy"
        private const val ALIGN = 4096L
        private const val WINDOW_BYTES_MOBILE = 16L * 1024L * 1024L
        private const val WINDOW_BYTES_TV = 6L * 1024L * 1024L
        private const val CHUNK_TIMEOUT_MS = 30_000L
        private const val REREQUEST_COOLDOWN_MS = 1_500L
        private val WINDOW_BYTES: Long
            get() = if (com.aetherstream.app.ui.isTvRuntime) WINDOW_BYTES_TV else WINDOW_BYTES_MOBILE
    }

    private val activeStreams = ConcurrentHashMap.newKeySet<TdlibChunkInputStream>()

    @Synchronized
    fun ensureStarted(): Int {
        if (!isAlive) {
            start(SOCKET_READ_TIMEOUT, false)
            Log.i(TAG, "Started stream proxy on 127.0.0.1:$listeningPort")
        }
        return listeningPort
    }

    fun buildStreamUrl(fileId: Int, fileName: String): String {
        val port = ensureStarted()
        val safeName = fileName.replace(Regex("[^A-Za-z0-9._-]"), "_").ifBlank { "video.mkv" }
        return "http://127.0.0.1:$port/stream/$fileId/$safeName"
    }

    fun abortFile(fileId: Int) {
        activeStreams.filter { it.fileId == fileId }.forEach { it.close() }
    }

    fun hasActiveStreams(): Boolean = activeStreams.isNotEmpty()

    override fun serve(session: IHTTPSession): Response {
        val parts = session.uri.trim('/').split('/')
        if (parts.size < 2 || parts[0] != "stream") {
            return newFixedLengthResponse(Response.Status.NOT_FOUND, MIME_PLAINTEXT, "Not found")
        }
        val fileId = parts[1].toIntOrNull()
            ?: return newFixedLengthResponse(Response.Status.BAD_REQUEST, MIME_PLAINTEXT, "Bad fileId")

        val cached = tdlib.cachedFiles[fileId]
        val fileInfo = if (cached != null && (cached.size > 0L || cached.expectedSize > 0L)) {
            cached
        } else {
            runBlocking { tdlib.getFile(fileId) }
        } ?: return newFixedLengthResponse(Response.Status.NOT_FOUND, MIME_PLAINTEXT, "File unavailable")

        val totalSize = if (fileInfo.size > 0L) fileInfo.size else fileInfo.expectedSize
        if (totalSize <= 0L) {
            return newFixedLengthResponse(Response.Status.INTERNAL_ERROR, MIME_PLAINTEXT, "Unknown size")
        }

        val rangeHeader = session.headers["range"]
        var start = 0L
        var end = totalSize - 1L
        var partial = false

        if (!rangeHeader.isNullOrBlank() && rangeHeader.startsWith("bytes=")) {
            val spec = rangeHeader.removePrefix("bytes=").substringBefore(",")
            val bounds = spec.split("-")
            start = bounds.getOrNull(0)?.toLongOrNull() ?: 0L
            end = bounds.getOrNull(1)?.toLongOrNull()?.coerceAtMost(totalSize - 1L) ?: (totalSize - 1L)
            if (start < 0L || start > end || start >= totalSize) {
                return newFixedLengthResponse(Response.Status.RANGE_NOT_SATISFIABLE, MIME_PLAINTEXT, "")
            }
            partial = true
        }

        val contentLen = (end - start) + 1L
        val mime = guessMime(parts.lastOrNull().orEmpty())
        val status = if (partial) Response.Status.PARTIAL_CONTENT else Response.Status.OK

        if (session.method == Method.HEAD) {
            val headResp = newFixedLengthResponse(status, mime, "")
            headResp.addHeader("Accept-Ranges", "bytes")
            headResp.addHeader("Content-Length", contentLen.toString())
            if (partial) headResp.addHeader("Content-Range", "bytes $start-$end/$totalSize")
            return headResp
        }

        // Stop any stale/previous Range stream for this fileId so it cannot steal TDLib's downloadOffset
        abortFile(fileId)

        val stream = TdlibChunkInputStream(tdlib, fileId, start, end, totalSize) {
            activeStreams.remove(it)
        }
        activeStreams.add(stream)
        stream.kickstart()

        val resp = newFixedLengthResponse(status, mime, stream, contentLen)
        resp.addHeader("Accept-Ranges", "bytes")
        resp.addHeader("Content-Length", contentLen.toString())
        if (partial) {
            resp.addHeader("Content-Range", "bytes $start-$end/$totalSize")
        }
        return resp
    }

    private fun guessMime(name: String): String = when {
        name.endsWith(".mp4", true) -> "video/mp4"
        name.endsWith(".mkv", true) -> "video/x-matroska"
        name.endsWith(".webm", true) -> "video/webm"
        name.endsWith(".mp3", true) -> "audio/mpeg"
        else -> "application/octet-stream"
    }

    private class TdlibChunkInputStream(
        private val tdlib: TdlibClient,
        val fileId: Int,
        startOffset: Long,
        private val endOffset: Long,
        private val totalSize: Long,
        private val onClosed: (TdlibChunkInputStream) -> Unit,
    ) : InputStream() {
        private var pos = startOffset
        private var raf: RandomAccessFile? = null
        private var rafPath: String? = null
        private var lastRequestMs = 0L
        private var lastRequestedAligned = -1L
        @Volatile private var closed = false
        @Volatile private var activeLatch: CountDownLatch? = null

        fun kickstart() {
            val f = tdlib.cachedFiles[fileId]
            val loc = f?.local
            if (loc != null && loc.isDownloadingCompleted) return
            val win = WINDOW_BYTES
            val aligned = (pos / ALIGN) * ALIGN
            val alreadyReadyOrFetching = loc != null && (
                (pos >= loc.downloadOffset && pos < loc.downloadOffset + loc.downloadedPrefixSize) ||
                (loc.isDownloadingActive && pos >= loc.downloadOffset && pos < loc.downloadOffset + win)
            )
            if (!alreadyReadyOrFetching) {
                requestChunk(aligned, win)
            }
        }

        override fun read(): Int {
            val one = ByteArray(1)
            val r = read(one, 0, 1)
            return if (r == -1) -1 else (one[0].toInt() and 0xFF)
        }

        override fun read(b: ByteArray, off: Int, len: Int): Int {
            if (closed || pos > endOffset) return -1
            val toRead = minOf(len.toLong(), (endOffset - pos) + 1L).toInt()
            val ready = waitForBytes(pos)
                ?: throw IOException("TDLib chunk timeout for fileId=$fileId at offset=$pos")
            if (closed) return -1

            val (localFile, availEnd) = ready
            val avail = (availEnd - pos).coerceAtLeast(0L)
            if (avail <= 0L) return 0

            val path = localFile.absolutePath
            if (raf == null || rafPath != path) {
                runCatching { raf?.close() }
                raf = RandomAccessFile(localFile, "r")
                rafPath = path
            }
            val r = raf ?: return -1
            r.seek(pos)
            val safeLen = minOf(toRead.toLong(), avail).toInt().coerceAtLeast(1)
            val n = r.read(b, off, safeLen)
            if (n > 0) {
                pos += n
                maybePrefetchAhead(availEnd)
            }
            return n
        }

        private fun availablePrefixEnd(file: TdApi.File?, offset: Long): Long {
            val loc = file?.local ?: return offset
            if (loc.isDownloadingCompleted) return totalSize
            if (offset >= loc.downloadOffset && offset < loc.downloadOffset + loc.downloadedPrefixSize) {
                return (loc.downloadOffset + loc.downloadedPrefixSize).coerceAtMost(totalSize)
            }
            return offset
        }

        private fun maybePrefetchAhead(currentAvailEnd: Long) {
            if (closed || currentAvailEnd >= endOffset + 1L) return
            val win = WINDOW_BYTES
            val f = tdlib.cachedFiles[fileId]
            val loc = f?.local
            if (loc != null && loc.isDownloadingCompleted) return

            // Only advance the sliding window once playback has crossed halfway into the last requested window
            if (lastRequestedAligned >= 0L && pos < lastRequestedAligned + (win / 2)) return
            val now = System.currentTimeMillis()
            if (now - lastRequestMs < REREQUEST_COOLDOWN_MS) return

            val nextAligned = (pos / ALIGN) * ALIGN
            if (nextAligned != lastRequestedAligned) {
                requestChunk(nextAligned, win)
            }
        }

        private fun requestChunk(alignedOffset: Long, windowBytes: Long) {
            if (closed) return
            lastRequestMs = System.currentTimeMillis()
            lastRequestedAligned = alignedOffset
            val limit = minOf(windowBytes, (totalSize - alignedOffset).coerceAtLeast(ALIGN))
            tdlib.sendAsync(TdApi.DownloadFile(fileId, 32, alignedOffset, limit, false)) { res ->
                when (res) {
                    is TdApi.File -> {
                        tdlib.cachedFiles[res.id] = res
                        activeLatch?.countDown()
                    }
                    is TdApi.Error -> {
                        Log.w(TAG, "DownloadFile error fileId=$fileId off=$alignedOffset: ${res.code} ${res.message}")
                    }
                }
            }
        }

        private fun waitForBytes(offset: Long): Pair<File, Long>? {
            val deadline = System.currentTimeMillis() + CHUNK_TIMEOUT_MS
            val win = WINDOW_BYTES
            while (!closed && System.currentTimeMillis() < deadline) {
                val f = tdlib.cachedFiles[fileId]
                val loc = f?.local
                if (loc != null && loc.path.isNotBlank()) {
                    val availEnd = availablePrefixEnd(f, offset)
                    if (availEnd > offset) {
                        val disk = File(loc.path)
                        if (disk.exists()) {
                            return disk to availEnd
                        }
                    }
                }

                val aligned = (offset / ALIGN) * ALIGN
                val now = System.currentTimeMillis()
                val tdlibCoversOffset = loc != null &&
                    loc.isDownloadingActive &&
                    offset >= loc.downloadOffset &&
                    offset < loc.downloadOffset + win

                if (!tdlibCoversOffset && (lastRequestedAligned != aligned || now - lastRequestMs >= REREQUEST_COOLDOWN_MS)) {
                    requestChunk(aligned, win)
                }

                val latch = CountDownLatch(1)
                activeLatch = latch
                val listener: (TdApi.File) -> Unit = { latch.countDown() }
                tdlib.addFileListener(fileId, listener)
                try {
                    if (!closed) latch.await(100, TimeUnit.MILLISECONDS)
                } finally {
                    tdlib.removeFileListener(fileId, listener)
                    if (activeLatch === latch) activeLatch = null
                }
            }
            if (!closed) {
                Log.w(TAG, "Chunk timeout fileId=$fileId offset=$offset (total=$totalSize)")
            }
            return null
        }

        override fun close() {
            if (closed) return
            closed = true
            activeLatch?.countDown()
            runCatching { raf?.close() }
            raf = null
            rafPath = null
            onClosed(this)
        }
    }
}