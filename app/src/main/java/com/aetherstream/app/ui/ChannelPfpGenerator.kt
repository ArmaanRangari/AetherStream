package com.aetherstream.app.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

enum class PfpEdgeStyle(val label: String) {
    FEATHERED("Feathered"),
    CRISP("Crisp"),
}

object ChannelPfpGenerator {
    private const val OUT_SIZE = 1080

    private val http: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(18, TimeUnit.SECONDS)
            .build()
    }

    suspend fun fetchPosterBitmap(posterPath: String): Bitmap? = withContext(Dispatchers.IO) {
        val url = if (posterPath.startsWith("http")) posterPath else "https://image.tmdb.org/t/p/w780$posterPath"
        runCatching {
            val req = Request.Builder().url(url).build()
            http.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@runCatching null
                val bytes = resp.body?.bytes() ?: return@runCatching null
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            }
        }.getOrNull()
    }

    suspend fun buildSquarePfp(poster: Bitmap, style: PfpEdgeStyle): Bitmap = withContext(Dispatchers.Default) {
        val out = Bitmap.createBitmap(OUT_SIZE, OUT_SIZE, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

        // 1. Blurred 1:1 background fill
        val bg = createBlurredSquareBackground(poster, OUT_SIZE)
        canvas.drawBitmap(bg, 0f, 0f, paint)
        bg.recycle()

        // Subtle darkening on blurred background so center poster pops
        canvas.drawColor(0x28000000)

        // 2. Compute exact 2:3 centered rect (720x1080 inside 1080x1080)
        val targetH = OUT_SIZE.toFloat()
        val targetW = (OUT_SIZE * 2f / 3f) // 720f
        val left = (OUT_SIZE - targetW) / 2f // 180f

        // Center-crop source poster to exact 2:3 if its aspect differs slightly
        val srcRatio = poster.width.toFloat() / poster.height.toFloat().coerceAtLeast(1f)
        val dstRatio = 2f / 3f
        val srcRect = if (srcRatio > dstRatio) {
            val cropW = (poster.height * dstRatio).roundToInt().coerceIn(1, poster.width)
            val x = (poster.width - cropW) / 2
            Rect(x, 0, x + cropW, poster.height)
        } else {
            val cropH = (poster.width / dstRatio).roundToInt().coerceIn(1, poster.height)
            Rect(0, 0, poster.width, cropH)
        }
        val dstRect = RectF(left, 0f, left + targetW, targetH)

        when (style) {
            PfpEdgeStyle.CRISP -> {
                // Soft side shadows for depth
                val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        left - 28f, 0f, left, 0f,
                        0x00000000, 0x55000000,
                        Shader.TileMode.CLAMP,
                    )
                }
                canvas.drawRect(left - 28f, 0f, left, targetH, shadowPaint)
                val rightShadow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        left + targetW, 0f, left + targetW + 28f, 0f,
                        0x55000000, 0x00000000,
                        Shader.TileMode.CLAMP,
                    )
                }
                canvas.drawRect(left + targetW, 0f, left + targetW + 28f, targetH, rightShadow)
                canvas.drawBitmap(poster, srcRect, dstRect, paint)
            }
            PfpEdgeStyle.FEATHERED -> {
                // Draw centered poster into an isolated layer and feather its left/right edges into the blur
                val saveCount = canvas.saveLayer(dstRect, null)
                canvas.drawBitmap(poster, srcRect, dstRect, paint)
                val featherFrac = 0.085f // ~61px on each side of the 720px poster
                val maskPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_IN)
                    shader = LinearGradient(
                        left, 0f, left + targetW, 0f,
                        intArrayOf(0x00FFFFFF, 0xFFFFFFFF.toInt(), 0xFFFFFFFF.toInt(), 0x00FFFFFF),
                        floatArrayOf(0f, featherFrac, 1f - featherFrac, 1f),
                        Shader.TileMode.CLAMP,
                    )
                }
                canvas.drawRect(dstRect, maskPaint)
                canvas.restoreToCount(saveCount)
            }
        }
        out
    }

    suspend fun savePfpToCache(context: Context, chatId: Long, bmp: Bitmap): File = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "channel_pfps").apply { mkdirs() }
        val outFile = File(dir, "pfp_${chatId}_${System.currentTimeMillis()}.jpg")
        FileOutputStream(outFile).use { fos ->
            bmp.compress(Bitmap.CompressFormat.JPEG, 92, fos)
        }
        outFile
    }

    private fun createBlurredSquareBackground(src: Bitmap, outSize: Int): Bitmap {
        // Center-crop source to 1:1 square at small resolution (96x96), blur, then smoothly upscale
        val small = 96
        val minSide = minOf(src.width, src.height)
        val sx = (src.width - minSide) / 2
        val sy = (src.height - minSide) / 2
        val cropped = Bitmap.createBitmap(src, sx, sy, minSide, minSide)
        val tiny = Bitmap.createScaledBitmap(cropped, small, small, true)
        if (cropped !== src) cropped.recycle()

        val blurred = fastBoxBlur(tiny, radius = 6, passes = 3)
        tiny.recycle()

        val upscaled = Bitmap.createScaledBitmap(blurred, outSize, outSize, true)
        blurred.recycle()
        return upscaled
    }

    private fun fastBoxBlur(src: Bitmap, radius: Int, passes: Int): Bitmap {
        val w = src.width
        val h = src.height
        var cur = IntArray(w * h)
        var tmp = IntArray(w * h)
        src.getPixels(cur, 0, w, 0, 0, w, h)
        val div = radius * 2 + 1

        repeat(passes) {
            // Horizontal pass
            for (y in 0 until h) {
                val row = y * w
                var rSum = 0; var gSum = 0; var bSum = 0
                for (i in -radius..radius) {
                    val px = cur[row + i.coerceIn(0, w - 1)]
                    rSum += (px shr 16) and 0xFF
                    gSum += (px shr 8) and 0xFF
                    bSum += px and 0xFF
                }
                for (x in 0 until w) {
                    tmp[row + x] = (0xFF shl 24) or ((rSum / div) shl 16) or ((gSum / div) shl 8) or (bSum / div)
                    val addPx = cur[row + (x + radius + 1).coerceIn(0, w - 1)]
                    val remPx = cur[row + (x - radius).coerceIn(0, w - 1)]
                    rSum += ((addPx shr 16) and 0xFF) - ((remPx shr 16) and 0xFF)
                    gSum += ((addPx shr 8) and 0xFF) - ((remPx shr 8) and 0xFF)
                    bSum += (addPx and 0xFF) - (remPx and 0xFF)
                }
            }
            // Vertical pass
            for (x in 0 until w) {
                var rSum = 0; var gSum = 0; var bSum = 0
                for (i in -radius..radius) {
                    val px = tmp[i.coerceIn(0, h - 1) * w + x]
                    rSum += (px shr 16) and 0xFF
                    gSum += (px shr 8) and 0xFF
                    bSum += px and 0xFF
                }
                for (y in 0 until h) {
                    cur[y * w + x] = (0xFF shl 24) or ((rSum / div) shl 16) or ((gSum / div) shl 8) or (bSum / div)
                    val addPx = tmp[(y + radius + 1).coerceIn(0, h - 1) * w + x]
                    val remPx = tmp[(y - radius).coerceIn(0, h - 1) * w + x]
                    rSum += ((addPx shr 16) and 0xFF) - ((remPx shr 16) and 0xFF)
                    gSum += ((addPx shr 8) and 0xFF) - ((remPx shr 8) and 0xFF)
                    bSum += (addPx and 0xFF) - (remPx and 0xFF)
                }
            }
        }
        return Bitmap.createBitmap(cur, w, h, Bitmap.Config.ARGB_8888)
    }
}