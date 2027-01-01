package com.aetherstream.app.player
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.rounded.FormatBold
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.SubtitlesOff
import androidx.compose.material3.Surface
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.focusable
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.aetherstream.app.ui.tvFocusRing

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.Bundle
import android.view.KeyEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.Audiotrack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.aetherstream.app.AetherApp
import com.aetherstream.app.data.MediaItem
import com.aetherstream.app.data.WatchProgress
import `is`.xyz.mpv.MPVLib
import `is`.xyz.mpv.MPVNode
import kotlinx.coroutines.delay
import java.io.File
import kotlin.math.roundToInt

data class MpvTrack(val id: Int, val type: String, val label: String, val selected: Boolean, val codec: String = "")

class PlayerActivity : ComponentActivity(), MPVLib.EventObserver {

    private val app get() = AetherApp.instance

    private var mpvInitialized = false
    private var surfaceBound = false
    private var pendingUrl: String? = null
    private var pendingResumeSec: Double = 0.0

    private var currentTitle by mutableStateOf("")
    private var currentSubtitle by mutableStateOf("")
    private var isPaused by mutableStateOf(false)
    private var isBuffering by mutableStateOf(true)
    private var positionSec by mutableDoubleStateOf(0.0)
    private var durationSec by mutableDoubleStateOf(0.0)
    private var speed by mutableFloatStateOf(1f)
    private var aspectMode by mutableStateOf("Fit")
    private var repeatMode by mutableIntStateOf(0) // 0 = Off, 1 = Repeat 1, 2 = Repeat All
    private var isLocked by mutableStateOf(false)
    private val isTv: Boolean by lazy { packageManager.hasSystemFeature("android.software.leanback") }
    private var showControls by mutableStateOf(true)
    private var interactionTick by mutableIntStateOf(0)
    private var showAudioDialog by mutableStateOf(false)
    private var showSubDialog by mutableStateOf(false)
    private var showRemainingTime by mutableStateOf(false)
    private var hudHint by mutableStateOf<String?>(null)
    private var tracks by mutableStateOf<List<MpvTrack>>(emptyList())
    private var lastBackPressMs by mutableLongStateOf(0L)

    private var subTextSizeSp by mutableIntStateOf(20)
    private var subFontFamily by mutableStateOf("Default")
    private var subBold by mutableStateOf(false)
    private var subBgBox by mutableStateOf(false)
    private var subDelayMs by mutableIntStateOf(0)
    private var subSpeedRatio by mutableFloatStateOf(1.0f)
    private var currentSubText by mutableStateOf("")
    private var isBitmapSubSelected by mutableStateOf(false)

    private var currentItem: MediaItem? = null
    private var activeStreamFileId: Int = 0
    private var suppressAutoNextUntilLoaded: Boolean = true
    private var skipSegments by mutableStateOf<List<SkipSegment>>(emptyList())
    private var isHoldSpeedActive by mutableStateOf(false)
    private var holdSpeedValue by mutableFloatStateOf(2.0f)
    private var preHoldSpeed: Float = 1.0f
    private var appendedNextQueueIndex: Int = -1
    private var prewarmedNextQueueIndex: Int = -1
    private val prewarmedSkipIds = mutableSetOf<String>()
    private var prepareStreamJob: kotlinx.coroutines.Job? = null
    private var hydrateQueueJob: kotlinx.coroutines.Job? = null
    private var skipJob: kotlinx.coroutines.Job? = null
    private var prewarmNextJob: kotlinx.coroutines.Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (com.aetherstream.app.ui.isTvRuntime) {
            runCatching { coil3.SingletonImageLoader.get(applicationContext).memoryCache?.clear() }
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        hideSystemBars()

        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (showAudioDialog) {
                        showAudioDialog = false
                        interactionTick++
                        return
                    }
                    if (showSubDialog) {
                        showSubDialog = false
                        interactionTick++
                        return
                    }
                    if (isLocked) {
                        hudHint = "Screen is locked"
                        showControls = true
                        interactionTick++
                        return
                    }
                    if (isTv && showControls) {
                        showControls = false
                        return
                    }
                    if (app.prefs.doubleBackToExit) {
                        val now = System.currentTimeMillis()
                        if (now - lastBackPressMs < 2000L) {
                            finish()
                        } else {
                            lastBackPressMs = now
                            hudHint = "Press back again to exit"
                        }
                    } else {
                        finish()
                    }
                }
            },
        )

        val idx = intent.getIntExtra("queue_index", 0)
        PlayerQueue.currentIndex = idx.coerceIn(0, (PlayerQueue.items.size - 1).coerceAtLeast(0))
        currentItem = PlayerQueue.items.getOrNull(PlayerQueue.currentIndex)
        currentTitle = currentItem?.let { formatPlayerTitle(it) } ?: intent.getStringExtra("title").orEmpty()
        currentSubtitle = currentItem?.channelTitle.orEmpty()
        hydrateChannelQueueIfSingle()
        repeatMode = if (app.prefs.rememberLoop) 1 else 0
        subTextSizeSp = app.prefs.subTextSizeSp
        subFontFamily = app.prefs.subFontFamily
        subBold = app.prefs.subBold
        subBgBox = app.prefs.subBgBox

        initMpv()
        prepareCurrentItem()

        setContent {
            PlayerOverlayScreen()
        }
    }

    private fun hideSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    private fun prepareMpvConfigDir(): File {
        val dir = File(filesDir, "mpv_config").apply { mkdirs() }
        val fontsDir = File(dir, "fonts").apply { mkdirs() }
        val subFont = File(dir, "subfont.ttf")
        val marker = File(dir, "subfont_asset_v3.txt")

        val assetBytes = runCatching { assets.open("subfont.ttf").use { it.readBytes() } }.getOrNull()
        if (assetBytes != null && assetBytes.isNotEmpty()) {
            val expectedTag = "asset_${assetBytes.size}"
            if (!marker.exists() || marker.readText().trim() != expectedTag || subFont.length() != assetBytes.size.toLong()) {
                runCatching { subFont.delete() }
                runCatching { fontsDir.listFiles()?.forEach { it.delete() } }
                subFont.writeBytes(assetBytes)
                File(fontsDir, "subfont.ttf").writeBytes(assetBytes)
                marker.writeText(expectedTag)
                android.util.Log.i("AetherPlayer", "Extracted bundled assets/subfont.ttf (${assetBytes.size} bytes)")
            }
        }
        return dir
    }

    private fun initMpv() {
        if (mpvInitialized) return
        val mpvConfigDir = prepareMpvConfigDir()
        MPVLib.create(applicationContext)
        MPVLib.setOptionString("config", "yes")
        MPVLib.setOptionString("config-dir", mpvConfigDir.absolutePath)
        val am = getSystemService(android.content.Context.ACTIVITY_SERVICE) as? android.app.ActivityManager
        val isConstrainedRam = (am?.isLowRamDevice == true) ||
            packageManager.hasSystemFeature("android.software.leanback")
        MPVLib.setOptionString("vo", "gpu")
        MPVLib.setOptionString("gpu-context", "android")
        MPVLib.setOptionString("opengl-es", "yes")
        MPVLib.setOptionString("hwdec", if (app.prefs.hwDecode) "mediacodec,mediacodec-copy,auto-copy" else "no")
        MPVLib.setOptionString("ao", "audiotrack,opensles")
        MPVLib.setOptionString("demuxer-max-bytes", if (isConstrainedRam) "12MiB" else "64MiB")
        MPVLib.setOptionString("demuxer-max-back-bytes", if (isConstrainedRam) "3MiB" else "16MiB")
        if (isConstrainedRam) {
            MPVLib.setOptionString("scale", "bilinear")
            MPVLib.setOptionString("cscale", "bilinear")
            MPVLib.setOptionString("dscale", "bilinear")
            MPVLib.setOptionString("dither-depth", "no")
            MPVLib.setOptionString("deband", "no")
            MPVLib.setOptionString("correct-downscaling", "no")
            MPVLib.setOptionString("linear-downscaling", "no")
            MPVLib.setOptionString("sigmoid-upscaling", "no")
            MPVLib.setOptionString("framedrop", "vo")
            MPVLib.setOptionString("vd-lavc-fast", "yes")
            MPVLib.setOptionString("vd-lavc-threads", "2")
            MPVLib.setOptionString("demuxer-readahead-secs", "8")
            MPVLib.setOptionString("cache-pause-wait", "1")
            MPVLib.setOptionString("network-timeout", "15")
        }
        MPVLib.setOptionString("cache", "yes")
        if (!isConstrainedRam) {
            MPVLib.setOptionString("cache-pause-wait", "1")
            MPVLib.setOptionString("network-timeout", "20")
        }
        MPVLib.setOptionString("keep-open", "no")
        MPVLib.setOptionString("loop-file", if (repeatMode == 1) "inf" else "no")
        MPVLib.setOptionString("sub-auto", "fuzzy")
        MPVLib.setOptionString("sub-visibility", "no")
        MPVLib.setOptionString("sub-ass", "yes")
        MPVLib.setOptionString("embeddedfonts", if (isConstrainedRam) "no" else "yes")
        MPVLib.setOptionString("sub-font-provider", if (isConstrainedRam) "none" else "auto")
        MPVLib.setOptionString("sub-font", "sans-serif")
        MPVLib.setOptionString("sub-font-size", "42")
        MPVLib.setOptionString("sub-border-size", "2.5")
        MPVLib.setOptionString("sub-color", "#FFFFFFFF")
        MPVLib.setOptionString("sub-border-color", "#CC000000")
        MPVLib.setOptionString("sub-scale-by-window", "yes")
        MPVLib.setOptionString("sub-scale-with-window", "yes")
        MPVLib.setOptionString("sub-ass-scale-with-window", "yes")
        MPVLib.setOptionString("sub-use-margins", "yes")
        MPVLib.setOptionString("sub-ass-force-margins", "yes")
        MPVLib.setOptionString("sub-ass-vsfilter-aspect-compat", "no")
        MPVLib.setOptionString("sub-pos", "94")
        MPVLib.setOptionString("sub-margin-y", "26")
        MPVLib.setOptionString("sub-fix-timing", "yes")
        MPVLib.setOptionString("slang", "en,eng,hi,hin")
        MPVLib.setOptionString("sub-ass-override", "yes")
        MPVLib.init()
        mpvInitialized = true
        applySubtitleStyle()

        MPVLib.observeProperty("time-pos", MPVLib.MpvFormat.MPV_FORMAT_DOUBLE)
        MPVLib.observeProperty("duration", MPVLib.MpvFormat.MPV_FORMAT_DOUBLE)
        MPVLib.observeProperty("pause", MPVLib.MpvFormat.MPV_FORMAT_FLAG)
        MPVLib.observeProperty("paused-for-cache", MPVLib.MpvFormat.MPV_FORMAT_FLAG)
        MPVLib.observeProperty("sub-text", MPVLib.MpvFormat.MPV_FORMAT_STRING)
        MPVLib.observeProperty("sid", MPVLib.MpvFormat.MPV_FORMAT_STRING)
        MPVLib.observeProperty("playlist-pos", MPVLib.MpvFormat.MPV_FORMAT_INT64)
        MPVLib.addObserver(this)
    }

    private fun formatPlayerTitle(item: MediaItem): String {
        val fallback = item.meta.displayTitle.ifBlank { item.rawFileName }.trim()
        val useTmdbTitle = app.prefs.tmdbEpisodeTitles && if (app.prefs.tmdbTitleOnlySelected) {
            item.chatId in app.prefs.tmdbTitleIncludedChatIds
        } else {
            item.chatId !in app.prefs.tmdbTitleExcludedChatIds
        }
        if (!useTmdbTitle) return fallback

        val raw = item.rawFileName.ifBlank { item.meta.displayTitle }.trim()
        if (raw.isBlank()) return fallback

        val noExt = raw.replace(Regex("""(?i)\.(mkv|mp4|webm|avi|mov|m4v|ts|m2ts)$"""), "")
        val releaseTagRegex = Regex(
            """(?i)(?:^|[\s._\-\(\[])(?:2160p|1080p|720p|576p|480p|360p|4k|uhd|web[\s._-]?dl|webrip|bluray|bdrip|brrip|hdrip|dvdrip|hdtv|remux|nf|amzn|dsnp|hmax|atvp|hulu|ddp\d|dd\d|eac3|ac3|aac|dts|truehd|atmos|flac|x264|x265|h[\s._-]?264|h[\s._-]?265|hevc|av1|xvid|10bit|8bit|hdr\d*|dv|dolby[\s._-]?vision|dual[\s._-]?audio|multi[\s._-]?audio|esubs?|msubs?|hc[\s._-]?sub)(?:\b|[\s._\-\)\]]|$)""",
        )

        fun stripNoise(s: String): String {
            val spaced = s.replace(Regex("""[._]+"""), " ")
            val cut = releaseTagRegex.find(spaced)?.let { spaced.substring(0, it.range.first) } ?: spaced
            return cut.replace(Regex("""\s+"""), " ")
                .trim(' ', '-', '–', '—', ':', '|', '.', ',', '(', '[')
        }

        val sxeRegex = Regex("""(?i)\bS(\d{1,2})\s*[._-]?\s*E(\d{1,3})\b""")
        val epOnlyRegex = Regex("""(?i)\b(?:ep?|episode)[\s._-]*0?(\d{1,3})\b""")
        val chSeasonRegex = Regex("""(?i)\b(?:season\s*0?(\d{1,2})|s0?(\d{1,2}))\b""")

        val tmdbRaw = PlayerQueue.episodeTitlesByKey[item.key]
        val tmdbTag = tmdbRaw?.takeIf { '\t' in it }?.substringBefore('\t')?.trim()?.takeIf { it.isNotBlank() }
        val tmdbTitle = (if (tmdbRaw != null && '\t' in tmdbRaw) tmdbRaw.substringAfter('\t') else tmdbRaw)
            ?.replace(Regex("""(?i)^(?:S\d{1,2}E\d{1,3}|E\d{1,3})\s*[\u00B7\-–—:|]?\s*"""), "")
            ?.trim()
            ?.takeIf { it.isNotBlank() }

        val sxeMatch = tmdbTag?.let { sxeRegex.find(it) }
            ?: sxeRegex.find(noExt)
            ?: sxeRegex.find(item.meta.displayTitle)
            ?: sxeRegex.find(item.caption)

        val epTag: String? = when {
            sxeMatch != null -> {
                val s = sxeMatch.groupValues[1].padStart(2, '0')
                val e = sxeMatch.groupValues[2].padStart(2, '0')
                "S${s}E${e}"
            }
            else -> {
                val epM = epOnlyRegex.find(noExt) ?: epOnlyRegex.find(item.meta.displayTitle)
                if (epM != null) {
                    val e = epM.groupValues[1].padStart(2, '0')
                    val chS = chSeasonRegex.find(item.channelTitle)?.let { m ->
                        (m.groupValues[1].ifBlank { m.groupValues[2] }).padStart(2, '0')
                    }
                    if (chS != null) "S${chS}E${e}" else "E${e}"
                } else {
                    null
                }
            }
        }

        val partRegex = Regex("""(?i)(?:^|[\s._\-\(\[])(?:part|pt|cd|disc|disk)[\s._-]*0?(\d{1,2})(?:\b|[\s._\-\)\]/]|$)""")
        val shortPartRegex = Regex("""(?i)(?:[\s._\-\(\[])p0?(\d{1,2})(?:$|[\s._\-\)\]/])""")
        val partSources = listOf(noExt, item.meta.displayTitle, item.caption)
        val partNum = (
            partSources.firstNotNullOfOrNull { src -> partRegex.find(src)?.groupValues?.get(1)?.toIntOrNull() }
                ?: partSources.firstNotNullOfOrNull { src -> shortPartRegex.find(src)?.groupValues?.get(1)?.toIntOrNull() }
            )?.takeIf { it in 1..99 }

        fun appendPart(title: String): String {
            if (partNum == null) return title
            val alreadyHasPart = Regex("""(?i)\b(?:part|pt|cd|disc|disk)[\s._-]*0?$partNum\b""").containsMatchIn(title)
            return if (alreadyHasPart) title else "$title \u00B7 Part $partNum"
        }

        if (epTag != null) {
            if (tmdbTitle != null) return appendPart("$epTag \u00B7 $tmdbTitle")

            val inFileMatch = sxeRegex.find(noExt) ?: epOnlyRegex.find(noExt)
            val afterEp = inFileMatch?.let { stripNoise(noExt.substring(it.range.last + 1)) }.orEmpty()
            if (afterEp.isNotBlank()) return appendPart("$epTag \u00B7 $afterEp")

            val beforeEp = inFileMatch?.let { stripNoise(noExt.substring(0, it.range.first)) }.orEmpty()
            return appendPart(if (beforeEp.isNotBlank()) "$epTag \u00B7 $beforeEp" else epTag)
        }

        if (tmdbTitle != null) return appendPart(tmdbTitle)
        return appendPart(stripNoise(noExt).ifBlank { fallback })
    }
    private fun hydrateChannelQueueIfSingle() {
        val item = currentItem ?: return
        if (PlayerQueue.items.size != 1 || item.chatId == 0L) return
        hydrateQueueJob?.cancel()
        val itemKey = item.key
        hydrateQueueJob = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
            val loaded = runCatching {
                app.tdlib.loadChannelMedia(
                    chatId = item.chatId,
                    channelTitle = item.channelTitle,
                    limit = 100,
                )
            }.getOrDefault(emptyList())
            val sameKind = loaded.filter { it.kind == item.kind }
            if (sameKind.size <= 1) return@launch
            val savedSort = app.prefs.getChannelSortMode(item.chatId)
            val sortMode = com.aetherstream.app.data.ChannelSortMode.entries.firstOrNull { it.name == savedSort }
                ?: com.aetherstream.app.data.ChannelSortMode.AUTO
            val sorted = com.aetherstream.app.data.MediaSequenceSorter.sort(sameKind, sortMode, item.channelTitle)
            val foundIdx = sorted.indexOfFirst { it.key == itemKey }
            if (foundIdx < 0) return@launch
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                if (currentItem?.key != itemKey || PlayerQueue.items.size != 1) return@runOnUiThread
                PlayerQueue.items = sorted
                PlayerQueue.currentIndex = foundIdx
            }
        }
    }

    private fun loadSkipSegmentsForCurrentItem() {
        val item = currentItem ?: return
        skipJob?.cancel()
        val itemKey = item.key
        val dur = if (durationSec > 10.0) durationSec else item.durationSec.toDouble()
        val embedded = if (mpvInitialized) SkipSegmentResolver.extractEmbeddedChapters(dur) else emptyList()
        skipSegments = embedded
        if (embedded.any { it.type == SkipSegmentType.INTRO } && embedded.any { it.type == SkipSegmentType.CREDITS }) {
            return
        }
        val apiKey = app.prefs.tmdbApiKey
        skipJob = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
            val online = runCatching { SkipSegmentResolver.fetchOnlineSegments(item, apiKey, dur) }.getOrDefault(emptyList())
            if (online.isEmpty()) return@launch
            val merged = linkedMapOf<SkipSegmentType, SkipSegment>()
            embedded.forEach { merged[it.type] = it }
            online.forEach { merged.putIfAbsent(it.type, it) }
            val finalList = merged.values.sortedBy { it.startSec }
            runOnUiThread {
                if (!isFinishing && !isDestroyed && currentItem?.key == itemKey) {
                    skipSegments = finalList
                }
            }
        }
    }

    private fun maybePrewarmSkipTargets() {
        if (skipSegments.isEmpty() || durationSec <= 10.0) return
        for (seg in skipSegments) {
            if (seg.id in prewarmedSkipIds) continue
            if (positionSec < seg.startSec - 15.0 || positionSec > seg.endSec) continue
            when (seg.type) {
                SkipSegmentType.RECAP, SkipSegmentType.INTRO -> {
                    prewarmedSkipIds.add(seg.id)
                    val fid = activeStreamFileId
                    if (fid > 0) {
                        val fileSize = runCatching { MPVLib.getPropertyDouble("file-size") }.getOrNull() ?: 0.0
                        if (fileSize > 0.0) {
                            val offset = ((seg.endSec / durationSec).coerceIn(0.0, 0.98) * fileSize).toLong()
                            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                                runCatching { app.tdlib.prewarmRange(fid, offset) }
                            }
                        }
                    }
                }
                SkipSegmentType.CREDITS -> {
                    prewarmedSkipIds.add(seg.id)
                    val nextIdx = PlayerQueue.currentIndex + 1
                    if (nextIdx >= PlayerQueue.items.size) continue
                    val nextItem = PlayerQueue.items[nextIdx]
                    if (app.downloadManager.getCompletedFilePath(nextItem.key) != null) continue
                    kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                        runCatching {
                            val freshId = app.tdlib.resolveFreshFileId(nextItem.chatId, nextItem.messageId, nextItem.fileId)
                            app.tdlib.prewarmFile(freshId)
                        }
                    }
                }
            }
        }
    }

    private fun maybePrewarmAndQueueNext() {
        if (suppressAutoNextUntilLoaded || repeatMode == 1 || !app.prefs.autoPlayNext || !app.prefs.seamlessNext) return
        val nextIdx = PlayerQueue.currentIndex + 1
        if (nextIdx >= PlayerQueue.items.size) return
        if (durationSec <= 20.0) return
        val remaining = durationSec - positionSec
        if (remaining > 35.0 || remaining <= 1.0) return
        if (prewarmedNextQueueIndex == nextIdx) return
        prewarmedNextQueueIndex = nextIdx

        val nextItem = PlayerQueue.items[nextIdx]
        val offlinePath = app.downloadManager.getCompletedFilePath(nextItem.key)
        prewarmNextJob?.cancel()
        prewarmNextJob = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
            val url = if (offlinePath != null) {
                offlinePath
            } else {
                val freshId = runCatching {
                    app.tdlib.resolveFreshFileId(nextItem.chatId, nextItem.messageId, nextItem.fileId)
                }.getOrDefault(nextItem.fileId)
                runCatching { app.tdlib.prewarmFile(freshId) }
                app.streamProxy.buildStreamUrl(freshId, nextItem.rawFileName)
            }
            runOnUiThread {
                if (isFinishing || isDestroyed || !mpvInitialized) return@runOnUiThread
                if (PlayerQueue.currentIndex + 1 != nextIdx || appendedNextQueueIndex == nextIdx) return@runOnUiThread
                appendedNextQueueIndex = nextIdx
                MPVLib.command("loadfile", url, "append")
            }
        }
    }

    private fun onSeamlessAdvanceTo(nextIdx: Int) {
        if (nextIdx !in PlayerQueue.items.indices) return
        saveCurrentProgress()
        val prevFileId = activeStreamFileId
        PlayerQueue.currentIndex = nextIdx
        val nextItem = PlayerQueue.items[nextIdx]
        currentItem = nextItem
        appendedNextQueueIndex = -1
        prewarmedNextQueueIndex = -1
        skipSegments = emptyList()
        prewarmedSkipIds.clear()
        skipJob?.cancel()
        val localOfflinePath = app.downloadManager.getCompletedFilePath(nextItem.key)
        activeStreamFileId = if (localOfflinePath != null) 0 else nextItem.fileId
        app.downloadManager.setStreamingActive(localOfflinePath == null)
        currentTitle = formatPlayerTitle(nextItem)
        currentSubtitle = if (localOfflinePath != null) "Offline Download" else nextItem.channelTitle
        subDelayMs = 0
        subSpeedRatio = 1.0f
        currentSubText = ""
        isBitmapSubSelected = false
        positionSec = 0.0
        durationSec = nextItem.durationSec.toDouble()
        if (prevFileId != 0 && prevFileId != activeStreamFileId) {
            app.streamProxy.abortFile(prevFileId)
            app.cacheManager.enforceStreamCachePolicyAsync(cancelFileId = prevFileId)
        }
    }

    private fun prepareCurrentItem() {
        val item = currentItem ?: return
        prepareStreamJob?.cancel()
        skipJob?.cancel()
        prewarmNextJob?.cancel()
        skipSegments = emptyList()
        prewarmedSkipIds.clear()
        appendedNextQueueIndex = -1
        prewarmedNextQueueIndex = -1
        suppressAutoNextUntilLoaded = true
        val prevFileId = activeStreamFileId
        if (prevFileId != 0 && prevFileId != item.fileId) {
            app.streamProxy.abortFile(prevFileId)
            app.cacheManager.enforceStreamCachePolicyAsync(cancelFileId = prevFileId)
        }
        val localOfflinePath = app.downloadManager.getCompletedFilePath(item.key)
        activeStreamFileId = if (localOfflinePath != null) 0 else item.fileId
        app.downloadManager.setStreamingActive(localOfflinePath == null)
        currentTitle = formatPlayerTitle(item)
        currentSubtitle = if (localOfflinePath != null) "Offline Download" else item.channelTitle
        isBuffering = localOfflinePath == null
        positionSec = 0.0
        durationSec = item.durationSec.toDouble()
        subDelayMs = 0
        subSpeedRatio = 1.0f
        currentSubText = ""
        isBitmapSubSelected = false
        if (mpvInitialized) {
            MPVLib.setPropertyDouble("sub-delay", 0.0)
            MPVLib.setPropertyDouble("sub-speed", 1.0)
        }
        val saved = app.prefs.getProgressFor(item.key)
        pendingResumeSec = saved?.positionSec ?: 0.0
        if (localOfflinePath != null && pendingResumeSec <= 5.0) {
            hudHint = "Playing offline"
        }
        if (localOfflinePath != null) {
            pendingUrl = localOfflinePath
            if (surfaceBound) loadPendingUrl()
            return
        }
        val targetKey = item.key
        prepareStreamJob = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
            val freshId = runCatching {
                app.tdlib.resolveFreshFileId(item.chatId, item.messageId, item.fileId)
            }.getOrDefault(item.fileId)
            val url = app.streamProxy.buildStreamUrl(freshId, item.rawFileName)
            runOnUiThread {
                if (isFinishing || isDestroyed || currentItem?.key != targetKey) return@runOnUiThread
                activeStreamFileId = freshId
                pendingUrl = url
                if (surfaceBound) loadPendingUrl()
            }
        }
    }

    private fun loadPendingUrl() {
        val url = pendingUrl ?: return
        pendingUrl = null
        MPVLib.command("loadfile", url, "replace")
    }

    private fun refreshTracks() {
        val count = MPVLib.getPropertyInt("track-list/count") ?: 0
        val out = mutableListOf<MpvTrack>()
        for (i in 0 until count) {
            val type = MPVLib.getPropertyString("track-list/$i/type") ?: continue
            if (type != "audio" && type != "sub") continue
            val id = MPVLib.getPropertyInt("track-list/$i/id") ?: continue
            val lang = MPVLib.getPropertyString("track-list/$i/lang").orEmpty()
            val title = MPVLib.getPropertyString("track-list/$i/title").orEmpty()
            val codec = MPVLib.getPropertyString("track-list/$i/codec").orEmpty()
            val selected = MPVLib.getPropertyBoolean("track-list/$i/selected") == true
            val label = listOf(title, formatLanguageName(lang))
                .filter { it.isNotBlank() }
                .joinToString(" \u2022 ")
                .ifBlank { "Track $id" }
            out.add(MpvTrack(id, type, label, selected, codec))
        }
        tracks = out
        syncSubtitleRenderMode(out)
    }

    private fun syncSubtitleRenderMode(trackList: List<MpvTrack> = tracks) {
        val activeSub = trackList.firstOrNull { it.type == "sub" && it.selected }
        if (activeSub == null) {
            isBitmapSubSelected = false
            currentSubText = ""
            if (mpvInitialized) MPVLib.setPropertyBoolean("sub-visibility", false)
            return
        }
        val c = activeSub.codec.lowercase()
        val isBitmap = c.contains("pgs") || c.contains("dvd") || c.contains("dvb") || c.contains("xsub") || c.contains("vobsub")
        isBitmapSubSelected = isBitmap
        if (isBitmap) {
            currentSubText = ""
            if (mpvInitialized) MPVLib.setPropertyBoolean("sub-visibility", true)
        } else {
            if (mpvInitialized) {
                MPVLib.setPropertyBoolean("sub-visibility", false)
                currentSubText = MPVLib.getPropertyString("sub-text").orEmpty().trim()
            }
        }
    }

    private fun seekBy(deltaSec: Double) {
        if (!mpvInitialized) return
        MPVLib.command("seek", deltaSec.toString(), "relative")
        hudHint = if (deltaSec > 0) "+${deltaSec.toInt()}s" else "${deltaSec.toInt()}s"
    }

    private fun togglePlayPause() {
        if (!mpvInitialized) return
        val next = !isPaused
        MPVLib.setPropertyBoolean("pause", next)
        isPaused = next
    }

    private fun formatLanguageName(raw: String): String {
        val code = raw.trim().lowercase().substringBefore('-').substringBefore('_')
        if (code.isBlank() || code == "und" || code == "unknown") return ""
        val map = mapOf(
            "en" to "English", "eng" to "English",
            "hi" to "Hindi", "hin" to "Hindi",
            "es" to "Spanish", "spa" to "Spanish",
            "fr" to "French", "fre" to "French", "fra" to "French",
            "de" to "German", "ger" to "German", "deu" to "German",
            "ja" to "Japanese", "jpn" to "Japanese",
            "ko" to "Korean", "kor" to "Korean",
            "zh" to "Chinese", "chi" to "Chinese", "zho" to "Chinese",
            "ta" to "Tamil", "tam" to "Tamil",
            "te" to "Telugu", "tel" to "Telugu",
            "ml" to "Malayalam", "mal" to "Malayalam",
            "kn" to "Kannada", "kan" to "Kannada",
            "bn" to "Bengali", "ben" to "Bengali",
            "mr" to "Marathi", "mar" to "Marathi",
            "gu" to "Gujarati", "guj" to "Gujarati",
            "pa" to "Punjabi", "pan" to "Punjabi",
            "ur" to "Urdu", "urd" to "Urdu",
            "pt" to "Portuguese", "por" to "Portuguese",
            "ru" to "Russian", "rus" to "Russian",
            "it" to "Italian", "ita" to "Italian",
            "ar" to "Arabic", "ara" to "Arabic",
            "tr" to "Turkish", "tur" to "Turkish",
            "id" to "Indonesian", "ind" to "Indonesian",
            "th" to "Thai", "tha" to "Thai",
            "vi" to "Vietnamese", "vie" to "Vietnamese",
            "pl" to "Polish", "pol" to "Polish",
            "nl" to "Dutch", "dut" to "Dutch", "nld" to "Dutch",
            "sv" to "Swedish", "swe" to "Swedish",
            "da" to "Danish", "dan" to "Danish",
            "no" to "Norwegian", "nor" to "Norwegian",
            "fi" to "Finnish", "fin" to "Finnish",
            "cs" to "Czech", "cze" to "Czech", "ces" to "Czech",
            "el" to "Greek", "gre" to "Greek", "ell" to "Greek",
            "he" to "Hebrew", "heb" to "Hebrew",
            "fa" to "Persian", "per" to "Persian", "fas" to "Persian",
            "uk" to "Ukrainian", "ukr" to "Ukrainian",
            "ro" to "Romanian", "rum" to "Romanian", "ron" to "Romanian",
            "hu" to "Hungarian", "hun" to "Hungarian",
            "ms" to "Malay", "may" to "Malay", "msa" to "Malay",
            "tl" to "Tagalog", "tgl" to "Tagalog", "fil" to "Filipino",
        )
        map[code]?.let { return it }
        val loc = java.util.Locale.forLanguageTag(code)
        val name = loc.getDisplayLanguage(java.util.Locale.ENGLISH)
        return if (name.isNotBlank() && !name.equals(code, ignoreCase = true)) {
            name.replaceFirstChar { it.uppercase() }
        } else {
            raw.uppercase()
        }
    }

    private fun toggleLoop() {
        if (!mpvInitialized) return
        val next = (repeatMode + 1) % 3
        repeatMode = next
        MPVLib.setPropertyString("loop-file", if (next == 1) "inf" else "no")
        if (app.prefs.rememberLoop) {
            app.prefs.rememberLoop = next == 1
        }
        hudHint = when (next) {
            1 -> "Repeat: One"
            2 -> "Repeat: All"
            else -> "Repeat: Off"
        }
    }

    private fun playPrev() {
        if (PlayerQueue.currentIndex > 0) {
            saveCurrentProgress()
            PlayerQueue.currentIndex -= 1
            currentItem = PlayerQueue.items[PlayerQueue.currentIndex]
            prepareCurrentItem()
        }
    }

    private fun playNext() {
        if (PlayerQueue.currentIndex + 1 < PlayerQueue.items.size) {
            saveCurrentProgress()
            PlayerQueue.currentIndex += 1
            currentItem = PlayerQueue.items[PlayerQueue.currentIndex]
            prepareCurrentItem()
        }
    }

    private fun cycleAspect() {
        aspectMode = when (aspectMode) {
            "Fit" -> {
                MPVLib.setPropertyString("keepaspect", "yes")
                MPVLib.setPropertyDouble("panscan", 1.0)
                MPVLib.setPropertyString("video-aspect-override", "-1")
                "Zoom"
            }
            "Zoom" -> {
                MPVLib.setPropertyDouble("panscan", 0.0)
                MPVLib.setPropertyString("video-aspect-override", "-1")
                MPVLib.setPropertyString("keepaspect", "no")
                "Fill"
            }
            "Fill" -> {
                MPVLib.setPropertyString("keepaspect", "yes")
                MPVLib.setPropertyDouble("panscan", 0.0)
                MPVLib.setPropertyString("video-aspect-override", "16:9")
                "16:9"
            }
            else -> {
                MPVLib.setPropertyString("keepaspect", "yes")
                MPVLib.setPropertyDouble("panscan", 0.0)
                MPVLib.setPropertyString("video-aspect-override", "-1")
                "Fit"
            }
        }
        hudHint = "Aspect: $aspectMode"
    }

    private fun cycleSpeed() {
        val speeds = listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f)
        val next = speeds[(speeds.indexOf(speed) + 1) % speeds.size]
        speed = next
        MPVLib.setPropertyDouble("speed", next.toDouble())
        hudHint = "Speed: ${formatSpeed(next)}"
    }

    private fun formatSpeed(v: Float): String {
        return if (v == v.toInt().toFloat()) "${v.toInt()}x" else "${v}x"
    }

    private fun applySubtitleStyle() {
        if (!mpvInitialized) return
        val mpvSize = (subTextSizeSp * 2.1).coerceIn(22.0, 76.0)
        MPVLib.setPropertyDouble("sub-font-size", mpvSize)
        val mpvFont = when (subFontFamily) {
            "Monospace" -> "monospace"
            "Serif" -> "serif"
            else -> "sans-serif"
        }
        MPVLib.setPropertyString("sub-font", mpvFont)
        MPVLib.setPropertyBoolean("sub-bold", subBold)
        MPVLib.setPropertyDouble("sub-border-size", if (subBold) 3.0 else 2.5)
        if (subBgBox) {
            MPVLib.setPropertyString("sub-border-style", "opaque-box")
            MPVLib.setPropertyString("sub-back-color", "#99000000")
            MPVLib.setPropertyString("sub-border-color", "#99000000")
        } else {
            MPVLib.setPropertyString("sub-border-style", "outline-and-shadow")
            MPVLib.setPropertyString("sub-back-color", "#00000000")
            MPVLib.setPropertyString("sub-border-color", "#CC000000")
        }
    }

    private fun updateSubTextSize(sp: Int) {
        val clamped = sp.coerceIn(12, 36)
        subTextSizeSp = clamped
        app.prefs.subTextSizeSp = clamped
        applySubtitleStyle()
    }

    private fun updateSubFontFamily(family: String) {
        subFontFamily = family
        app.prefs.subFontFamily = family
        applySubtitleStyle()
    }

    private fun updateSubBold(enabled: Boolean) {
        subBold = enabled
        app.prefs.subBold = enabled
        applySubtitleStyle()
    }

    private fun updateSubBgBox(enabled: Boolean) {
        subBgBox = enabled
        app.prefs.subBgBox = enabled
        applySubtitleStyle()
    }

    private fun adjustSubDelay(deltaMs: Int?, reset: Boolean = false) {
        subDelayMs = if (reset) 0 else (subDelayMs + (deltaMs ?: 0)).coerceIn(-30_000, 30_000)
        if (mpvInitialized) {
            MPVLib.setPropertyDouble("sub-delay", subDelayMs / 1000.0)
        }
    }

    private fun adjustSubSpeed(delta: Float?, reset: Boolean = false) {
        val next = if (reset) 1.0f else ((subSpeedRatio + (delta ?: 0f)) * 100f).roundToInt() / 100f
        subSpeedRatio = next.coerceIn(0.50f, 2.00f)
        if (mpvInitialized) {
            MPVLib.setPropertyDouble("sub-speed", subSpeedRatio.toDouble())
        }
    }

    private fun saveCurrentProgress() {
        val item = currentItem ?: return
        if (positionSec > 5.0 && durationSec > 15.0) {
            app.prefs.saveWatchProgress(
                WatchProgress(
                    key = item.key,
                    chatId = item.chatId,
                    messageId = item.messageId,
                    fileId = item.fileId,
                    title = item.meta.displayTitle,
                    channelTitle = item.channelTitle,
                    positionSec = positionSec,
                    durationSec = durationSec,
                    updatedAtMs = System.currentTimeMillis(),
                    thumbFileId = item.thumbFileId,
                    rawFileName = item.rawFileName,
                ),
            )
        }
    }

    override fun eventProperty(property: String) {
        if (property == "sub-text") {
            runOnUiThread { currentSubText = "" }
        }
    }
    override fun eventProperty(property: String, value: Long) {
        if (property == "playlist-pos" && value > 0L) {
            runOnUiThread {
                val targetIdx = appendedNextQueueIndex
                if (targetIdx == PlayerQueue.currentIndex + 1) {
                    onSeamlessAdvanceTo(targetIdx)
                }
            }
        }
    }
    override fun eventProperty(property: String, value: String) {
        runOnUiThread {
            when (property) {
                "sub-text" -> if (!isBitmapSubSelected) currentSubText = value.trim()
                "sid" -> refreshTracks()
            }
        }
    }
    override fun eventProperty(property: String, value: MPVNode) {}

    override fun eventProperty(property: String, value: Boolean) {
        runOnUiThread {
            when (property) {
                "pause" -> isPaused = value
                "paused-for-cache" -> isBuffering = value
            }
        }
    }

    override fun eventProperty(property: String, value: Double) {
        runOnUiThread {
            when (property) {
                "time-pos" -> {
                    positionSec = value
                    maybePrewarmSkipTargets()
                    maybePrewarmAndQueueNext()
                }
                "duration" -> durationSec = value
            }
        }
    }

    override fun event(eventId: Int, data: MPVNode) {
        runOnUiThread {
            when (eventId) {
                MPVLib.MpvEvent.MPV_EVENT_FILE_LOADED -> {
                    suppressAutoNextUntilLoaded = false
                    isBuffering = false
                    refreshTracks()
                    loadSkipSegmentsForCurrentItem()
                    if (pendingResumeSec > 5.0) {
                        MPVLib.command("seek", pendingResumeSec.toString(), "absolute")
                        hudHint = "Resumed at ${formatTime(pendingResumeSec)}"
                        pendingResumeSec = 0.0
                    }
                }
                MPVLib.MpvEvent.MPV_EVENT_END_FILE -> {
                    val reachedEof = MPVLib.getPropertyBoolean("eof-reached") == true ||
                        (durationSec > 5.0 && positionSec >= durationSec - 3.0)
                    if (!suppressAutoNextUntilLoaded && reachedEof && repeatMode != 1) {
                        if (repeatMode == 2) {
                            if (PlayerQueue.currentIndex + 1 < PlayerQueue.items.size) {
                                if (appendedNextQueueIndex != PlayerQueue.currentIndex + 1) {
                                    playNext()
                                }
                            } else if (PlayerQueue.items.size > 1) {
                                saveCurrentProgress()
                                PlayerQueue.currentIndex = 0
                                currentItem = PlayerQueue.items[0]
                                prepareCurrentItem()
                            } else {
                                MPVLib.command("seek", "0", "absolute")
                                MPVLib.setPropertyBoolean("pause", false)
                            }
                        } else if (app.prefs.autoPlayNext &&
                            appendedNextQueueIndex != PlayerQueue.currentIndex + 1 &&
                            PlayerQueue.currentIndex + 1 < PlayerQueue.items.size
                        ) {
                            playNext()
                        }
                    }
                }
            }
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN) {
            when (event.keyCode) {
                KeyEvent.KEYCODE_DPAD_UP,
                KeyEvent.KEYCODE_DPAD_DOWN,
                KeyEvent.KEYCODE_DPAD_LEFT,
                KeyEvent.KEYCODE_DPAD_RIGHT,
                KeyEvent.KEYCODE_DPAD_CENTER,
                KeyEvent.KEYCODE_ENTER,
                -> {
                    if (showControls || showAudioDialog || showSubDialog) {
                        interactionTick++
                    }
                }
            }
        }
        return super.dispatchKeyEvent(event)
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        // Dedicated remote media keys always work
        when (keyCode) {
            KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE -> {
                togglePlayPause()
                showControls = true
                interactionTick++
                return true
            }
            KeyEvent.KEYCODE_MEDIA_PLAY -> {
                if (isPaused) togglePlayPause()
                showControls = true
                interactionTick++
                return true
            }
            KeyEvent.KEYCODE_MEDIA_PAUSE -> {
                if (!isPaused) togglePlayPause()
                showControls = true
                interactionTick++
                return true
            }
            KeyEvent.KEYCODE_MEDIA_FAST_FORWARD -> {
                seekBy(10.0)
                interactionTick++
                return true
            }
            KeyEvent.KEYCODE_MEDIA_REWIND -> {
                seekBy(-10.0)
                interactionTick++
                return true
            }
        }

        // Let active Dialog sheets handle all D-pad navigation
        if (showAudioDialog || showSubDialog) {
            return super.onKeyDown(keyCode, event)
        }

        if (isLocked) {
            if (!showControls && keyCode in setOf(
                    KeyEvent.KEYCODE_DPAD_UP,
                    KeyEvent.KEYCODE_DPAD_DOWN,
                    KeyEvent.KEYCODE_DPAD_LEFT,
                    KeyEvent.KEYCODE_DPAD_RIGHT,
                    KeyEvent.KEYCODE_DPAD_CENTER,
                    KeyEvent.KEYCODE_ENTER,
                )
            ) {
                showControls = true
                interactionTick++
                return true
            }
            return super.onKeyDown(keyCode, event)
        }

        // Fullscreen playback (HUD hidden): quick seek on LEFT/RIGHT, wake HUD on UP/DOWN/CENTER
        if (!showControls) {
            when (keyCode) {
                KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER -> {
                    togglePlayPause()
                    showControls = true
                    interactionTick++
                    return true
                }
                KeyEvent.KEYCODE_DPAD_RIGHT -> {
                    seekBy(10.0)
                    return true
                }
                KeyEvent.KEYCODE_DPAD_LEFT -> {
                    seekBy(-10.0)
                    return true
                }
                KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_DPAD_DOWN -> {
                    showControls = true
                    interactionTick++
                    return true
                }
            }
            return super.onKeyDown(keyCode, event)
        }

        // HUD visible: Compose handles D-pad focus; swallow unhandled edge keys without hiding HUD or seeking
        when (keyCode) {
            KeyEvent.KEYCODE_DPAD_UP,
            KeyEvent.KEYCODE_DPAD_DOWN,
            KeyEvent.KEYCODE_DPAD_LEFT,
            KeyEvent.KEYCODE_DPAD_RIGHT,
            -> return true
            KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER -> {
                togglePlayPause()
                interactionTick++
                return true
            }
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onPause() {
        super.onPause()
        saveCurrentProgress()
        if (mpvInitialized) MPVLib.setPropertyBoolean("pause", true)
    }

    override fun onDestroy() {
        prepareStreamJob?.cancel()
        hydrateQueueJob?.cancel()
        skipJob?.cancel()
        prewarmNextJob?.cancel()
        app.downloadManager.setStreamingActive(false)
        saveCurrentProgress()
        val fid = activeStreamFileId
        val shouldEvict = fid != 0 && !isChangingConfigurations
        if (shouldEvict) {
            activeStreamFileId = 0
            app.streamProxy.abortFile(fid)
        }
        if (mpvInitialized) {
            MPVLib.removeObserver(this)
            MPVLib.detachSurface()
            MPVLib.destroy()
            mpvInitialized = false
        }
        if (shouldEvict) {
            app.cacheManager.enforceStreamCachePolicyAsync(cancelFileId = fid)
        }
        super.onDestroy()
    }

    @Composable
    private fun PlayerOverlayScreen() {
        var isScrubbing by remember { mutableStateOf(false) }
        var scrubFraction by remember { mutableFloatStateOf(0f) }
        val playPauseFocus = remember { FocusRequester() }
        val unlockFocus = remember { FocusRequester() }

        val allowDoubleTap = remember { app.prefs.doubleTapSeek }
        val allowBrightness = remember { app.prefs.swipeBrightness }
        val allowVolume = remember { app.prefs.swipeVolume }
        val audioManager = remember { getSystemService(Context.AUDIO_SERVICE) as AudioManager }

        LaunchedEffect(hudHint) {
            if (hudHint != null) {
                delay(1200)
                hudHint = null
            }
        }

        LaunchedEffect(showControls, isPaused, isScrubbing, isLocked, showAudioDialog, showSubDialog, interactionTick) {
            if (showControls && !isPaused && !isScrubbing && !showAudioDialog && !showSubDialog) {
                delay(if (isLocked) 2500L else if (isTv) 4500L else 3600L)
                showControls = false
            }
        }

        LaunchedEffect(isTv, showControls, isLocked, showAudioDialog, showSubDialog) {
            if (!isTv || !showControls || showAudioDialog || showSubDialog) return@LaunchedEffect
            androidx.compose.runtime.withFrameNanos { }
            delay(40)
            if (isLocked) {
                runCatching { unlockFocus.requestFocus() }
            } else {
                runCatching { playPauseFocus.requestFocus() }
            }
        }

        val safeDur = durationSec.coerceAtLeast(1.0)
        val liveFrac = (positionSec / safeDur).toFloat().coerceIn(0f, 1f)
        val displaySec = if (isScrubbing) scrubFraction * safeDur else positionSec

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
        ) {
            AndroidView(
                factory = { ctx ->
                    SurfaceView(ctx).apply {
                        holder.addCallback(object : SurfaceHolder.Callback {
                            override fun surfaceCreated(holder: SurfaceHolder) {
                                if (mpvInitialized) {
                                    MPVLib.attachSurface(holder.surface)
                                    MPVLib.setOptionString("force-window", "yes")
                                    MPVLib.setOptionString("vo", "gpu")
                                    surfaceBound = true
                                    loadPendingUrl()
                                }
                            }
                            override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
                                if (mpvInitialized) {
                                    MPVLib.setPropertyString("android-surface-size", "${width}x$height")
                                }
                            }
                            override fun surfaceDestroyed(holder: SurfaceHolder) {
                                surfaceBound = false
                                if (mpvInitialized) {
                                    MPVLib.setOptionString("vo", "null")
                                    MPVLib.detachSurface()
                                }
                            }
                        })
                    }
                },
                modifier = Modifier.fillMaxSize(),
            )

            // Gesture layer (touch)
            val allowHoldSpeed = remember { app.prefs.holdForSpeed }
            val holdSpeedStepPx = with(LocalDensity.current) { 30.dp.toPx() }
            var gestureMod = Modifier.fillMaxSize()

            if (!isLocked && allowHoldSpeed) {
                gestureMod = gestureMod.pointerInput(isLocked, allowHoldSpeed) {
                    var accumDx = 0f
                    fun endHoldSpeed() {
                        if (isHoldSpeedActive) {
                            isHoldSpeedActive = false
                            if (mpvInitialized) {
                                MPVLib.setPropertyDouble("speed", preHoldSpeed.toDouble())
                            }
                        }
                    }
                    detectDragGesturesAfterLongPress(
                        onDragStart = {
                            preHoldSpeed = speed
                            holdSpeedValue = 2.0f
                            accumDx = 0f
                            isHoldSpeedActive = true
                            if (mpvInitialized) {
                                MPVLib.setPropertyDouble("speed", holdSpeedValue.toDouble())
                            }
                            runCatching { window.decorView.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS) }
                        },
                        onDragEnd = { endHoldSpeed() },
                        onDragCancel = { endHoldSpeed() },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            if (!isHoldSpeedActive) return@detectDragGesturesAfterLongPress
                            accumDx += dragAmount.x
                            val steps = (accumDx / holdSpeedStepPx).toInt()
                            if (steps != 0) {
                                accumDx -= steps * holdSpeedStepPx
                                val next = ((holdSpeedValue + steps * 0.25f) * 4f).roundToInt() / 4f
                                val clamped = next.coerceIn(0.25f, 4.0f)
                                if (clamped != holdSpeedValue) {
                                    holdSpeedValue = clamped
                                    if (mpvInitialized) {
                                        MPVLib.setPropertyDouble("speed", clamped.toDouble())
                                    }
                                    runCatching { window.decorView.performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK) }
                                }
                            }
                        },
                    )
                }
            }

            gestureMod = gestureMod.pointerInput(isLocked, allowDoubleTap) {
                detectTapGestures(
                    onTap = {
                        showControls = !showControls
                        interactionTick++
                    },
                    onDoubleTap = if (!isLocked && allowDoubleTap) {
                        { offset ->
                            if (offset.x < size.width / 2f) seekBy(-10.0) else seekBy(10.0)
                            interactionTick++
                        }
                    } else {
                        null
                    },
                )
            }

            if (!isLocked && (allowBrightness || allowVolume)) {
                gestureMod = gestureMod.pointerInput(allowBrightness, allowVolume) {
                    detectVerticalDragGestures { change, dragAmount ->
                        val isLeft = change.position.x < size.width / 2f
                        if (isLeft && allowBrightness) {
                            change.consume()
                            val lp = window.attributes
                            val cur = if (lp.screenBrightness < 0f) 0.5f else lp.screenBrightness
                            val next = (cur - dragAmount / 600f).coerceIn(0.05f, 1f)
                            lp.screenBrightness = next
                            window.attributes = lp
                            hudHint = "Brightness ${(next * 100).toInt()}%"
                        } else if (!isLeft && allowVolume) {
                            change.consume()
                            val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                            val curVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                            val step = if (dragAmount < -18f) 1 else if (dragAmount > 18f) -1 else 0
                            if (step != 0) {
                                val nextVol = (curVol + step).coerceIn(0, maxVol)
                                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, nextVol, 0)
                                hudHint = "Volume ${(nextVol * 100 / maxVol.coerceAtLeast(1))}%"
                            }
                        }
                    }
                }
            }

            Box(modifier = gestureMod)

            // Native Android Compose subtitle overlay: supports all scripts & stays locked across aspect ratios
            val subBottomPad by animateDpAsState(
                targetValue = if (showControls && !isLocked) 104.dp else 26.dp,
                animationSpec = tween(180),
                label = "subBottomPad",
            )
            if (!isBitmapSubSelected && currentSubText.isNotBlank()) {
                val activeFontFamily = when (subFontFamily) {
                    "Monospace" -> FontFamily.Monospace
                    "Sans-serif" -> FontFamily.SansSerif
                    "Serif" -> FontFamily.Serif
                    else -> FontFamily.Default
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .zIndex(1f)
                        .fillMaxWidth()
                        .displayCutoutPadding()
                        .padding(start = 28.dp, end = 28.dp, bottom = subBottomPad),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = if (subBgBox) {
                            Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xC8000000))
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        } else {
                            Modifier
                        },
                    ) {
                        Text(
                            text = currentSubText,
                            color = Color.White,
                            fontSize = (if (isTv) (subTextSizeSp * 1.15f) else subTextSizeSp.toFloat()).sp,
                            lineHeight = (if (isTv) (subTextSizeSp * 1.48f) else (subTextSizeSp * 1.32f)).sp,
                            fontFamily = activeFontFamily,
                            fontWeight = if (subBold) FontWeight.Bold else FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            style = TextStyle(
                                shadow = if (subBgBox) null else Shadow(
                                    color = Color(0xF2000000),
                                    offset = Offset(0f, 2f),
                                    blurRadius = 6f,
                                ),
                            ),
                        )
                    }
                }
            }

            if (isBuffering && !showControls) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(52.dp)
                        .playerGlass(CircleShape, tint = Color(0x880B101D)),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }

            val hudTopPad by animateDpAsState(
                targetValue = if (showControls && !isLocked) 68.dp else 24.dp,
                label = "hudTopPad",
            )
            AnimatedVisibility(
                visible = hudHint != null || isScrubbing,
                enter = fadeIn(tween(120)),
                exit = fadeOut(tween(180)),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .zIndex(2f)
                    .displayCutoutPadding()
                    .padding(top = hudTopPad),
            ) {
                val pillText = if (isScrubbing) {
                    "${formatTime(displaySec)} / ${formatTime(durationSec)}"
                } else {
                    hudHint.orEmpty()
                }
                Text(
                    text = pillText,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .playerGlass(RoundedCornerShape(20.dp), tint = Color(0xB80E1424))
                        .padding(horizontal = 16.dp, vertical = 7.dp),
                )
            }

            // Locked-screen unlock pill
            AnimatedVisibility(
                visible = isLocked && showControls,
                enter = fadeIn(tween(150)),
                exit = fadeOut(tween(180)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .displayCutoutPadding()
                    .padding(bottom = 28.dp),
            ) {
                var unlockFocused by remember { mutableStateOf(false) }
                val unlockBg by animateColorAsState(
                    if (isTv && unlockFocused) Color.White else Color(0xB8101729),
                    tween(140),
                    label = "unlockBg",
                )
                val unlockFg by animateColorAsState(
                    if (isTv && unlockFocused) Color(0xFF0A0F1C) else Color.White,
                    tween(140),
                    label = "unlockFg",
                )
                val unlockScale by animateFloatAsState(
                    if (isTv && unlockFocused) 1.06f else 1f,
                    tween(140, easing = FastOutSlowInEasing),
                    label = "unlockScale",
                )
                Row(
                    modifier = Modifier
                        .graphicsLayer { scaleX = unlockScale; scaleY = unlockScale }
                        .playerGlass(RoundedCornerShape(24.dp), tint = unlockBg, borderAlpha = if (unlockFocused) 0f else 0.22f)
                        .onFocusChanged { unlockFocused = it.isFocused }
                        .focusRequester(unlockFocus)
                        .clickable {
                            isLocked = false
                            showControls = true
                            interactionTick++
                            hudHint = "Unlocked"
                        }
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Rounded.LockOpen, contentDescription = "Unlock", tint = unlockFg, modifier = Modifier.size(18.dp))
                    Text(if (isTv) "Press OK to Unlock" else "Tap to Unlock", color = unlockFg, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            // Floating Skip Intro / Recap / Credits pill
            val activeSkipSegment = if (app.prefs.showSkipButtons && !isLocked && !isScrubbing) {
                skipSegments.firstOrNull { seg ->
                    positionSec >= seg.startSec && positionSec < (seg.endSec - 1.0)
                }
            } else {
                null
            }
            val skipBottomPad by animateDpAsState(if (showControls) 112.dp else 28.dp, tween(180), label = "skipPad")
            AnimatedVisibility(
                visible = activeSkipSegment != null,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(180)),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    
                    .displayCutoutPadding()
                    .padding(end = 24.dp, bottom = skipBottomPad),
            ) {
                activeSkipSegment?.let { seg ->
                    val hasNextInQueue = PlayerQueue.currentIndex + 1 < PlayerQueue.items.size
                    val isEndCreditsToNext = seg.type == SkipSegmentType.CREDITS && hasNextInQueue && app.prefs.autoPlayNext
                    val label = if (isEndCreditsToNext) "Next Episode" else "Skip ${seg.type.label}"
                    var skipFocused by remember { mutableStateOf(false) }
                    val skipBg = if (skipFocused) Color.White else Color(0xCC111827)
                    val skipFg = if (skipFocused) Color(0xFF0A0D14) else Color.White
                    Row(
                        modifier = Modifier
                            .playerGlass(RoundedCornerShape(24.dp), tint = skipBg, borderAlpha = if (skipFocused) 0f else 0.35f)
                            .onFocusChanged { skipFocused = it.isFocused }
                            .clickable {
                                if (isEndCreditsToNext) {
                                    if (appendedNextQueueIndex == PlayerQueue.currentIndex + 1 && mpvInitialized) {
                                        MPVLib.command("playlist-next")
                                    } else {
                                        playNext()
                                    }
                                } else {
                                    MPVLib.command("seek", seg.endSec.toString(), "absolute")
                                    positionSec = seg.endSec
                                    hudHint = "Skipped ${seg.type.label}"
                                }
                                interactionTick++
                            }
                            .padding(horizontal = 18.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(label, color = skipFg, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Icon(Icons.Rounded.SkipNext, contentDescription = label, tint = skipFg, modifier = Modifier.size(18.dp))
                    }
                }
            }

            // Floating Morphe-style 2x Hold Speed pill (slide left/right to adjust)
            AnimatedVisibility(
                visible = isHoldSpeedActive,
                enter = fadeIn(tween(120)),
                exit = fadeOut(tween(140)),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .zIndex(6f)
                    .displayCutoutPadding()
                    .padding(top = 20.dp),
            ) {
                Row(
                    modifier = Modifier
                        .playerGlass(RoundedCornerShape(24.dp), tint = Color(0xCC0D121F), borderAlpha = 0.28f)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text("\u2039", color = Color(0x99FFFFFF), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text(
                        formatSpeed(holdSpeedValue),
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text("\u203A", color = Color(0x99FFFFFF), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Full modern glass overlay (when unlocked)
            AnimatedVisibility(
                visible = showControls && !isLocked,
                enter = fadeIn(tween(160)),
                exit = fadeOut(tween(200)),
                modifier = Modifier.fillMaxSize(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color(0xBD050811),
                                0.28f to Color.Transparent,
                                0.68f to Color.Transparent,
                                1.0f to Color(0xD9050811),
                            ),
                        )
                        .displayCutoutPadding()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                ) {
                    // Top Bar: Back + Title + Lock
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .focusGroup(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        GlassCircleButton(
                            icon = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            size = 40.dp,
                            iconSize = 20.dp,
                            onClick = { finish() },
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = currentTitle,
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (currentSubtitle.isNotBlank()) {
                                Text(
                                    text = currentSubtitle,
                                    color = Color(0xB3E2E8F0),
                                    fontSize = 11.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        GlassCircleButton(
                            icon = Icons.Rounded.Lock,
                            contentDescription = "Lock screen",
                            size = 40.dp,
                            iconSize = 18.dp,
                            onClick = {
                                isLocked = true
                                showControls = true
                                interactionTick++
                            },
                        )
                    }

                    // Center Transport: Prev, -10s, Play/Pause, +10s, Next
                    Row(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .focusGroup(),
                        horizontalArrangement = Arrangement.spacedBy(22.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (PlayerQueue.currentIndex > 0) {
                            GlassCircleButton(
                                icon = Icons.Rounded.SkipPrevious,
                                contentDescription = "Previous",
                                size = 44.dp,
                                iconSize = 24.dp,
                                onClick = {
                                    playPrev()
                                    interactionTick++
                                },
                            )
                        }
                        GlassCircleButton(
                            icon = Icons.Rounded.Replay10,
                            contentDescription = "-10s",
                            size = 48.dp,
                            iconSize = 25.dp,
                            onClick = {
                                seekBy(-10.0)
                                interactionTick++
                            },
                        )
                        var playFocused by remember { mutableStateOf(false) }
                        val playScale by animateFloatAsState(
                            targetValue = if (isTv && playFocused) 1.12f else 1f,
                            animationSpec = tween(150, easing = FastOutSlowInEasing),
                            label = "playScale",
                        )
                        val haloColor by animateColorAsState(
                            targetValue = if (isTv && playFocused) Color(0x3DFFFFFF) else Color.Transparent,
                            animationSpec = tween(150),
                            label = "playHalo",
                        )
                        val playBg by animateColorAsState(
                            targetValue = if (!isTv || playFocused) Color.White else Color(0xCCFFFFFF),
                            animationSpec = tween(150),
                            label = "playBg",
                        )
                        Box(
                            modifier = Modifier
                                .size(74.dp)
                                .graphicsLayer {
                                    scaleX = playScale
                                    scaleY = playScale
                                }
                                .clip(CircleShape)
                                .background(haloColor),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(CircleShape)
                                    .background(playBg)
                                    .onFocusChanged { playFocused = it.isFocused }
                                    .focusRequester(playPauseFocus)
                                    .clickable {
                                        togglePlayPause()
                                        interactionTick++
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                if (isBuffering) {
                                    CircularProgressIndicator(
                                        color = Color(0xFF0A0F1C),
                                        strokeWidth = 2.6.dp,
                                        modifier = Modifier.size(26.dp),
                                    )
                                } else {
                                    Icon(
                                        if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                        contentDescription = "Play/Pause",
                                        tint = Color(0xFF0A0F1C),
                                        modifier = Modifier.size(34.dp),
                                    )
                                }
                            }
                        }
                        GlassCircleButton(
                            icon = Icons.Rounded.Forward10,
                            contentDescription = "+10s",
                            size = 48.dp,
                            iconSize = 25.dp,
                            onClick = {
                                seekBy(10.0)
                                interactionTick++
                            },
                        )
                        if (PlayerQueue.currentIndex + 1 < PlayerQueue.items.size) {
                            GlassCircleButton(
                                icon = Icons.Rounded.SkipNext,
                                contentDescription = "Next",
                                size = 44.dp,
                                iconSize = 24.dp,
                                onClick = {
                                    playNext()
                                    interactionTick++
                                },
                            )
                        }
                    }

                    // Bottom Scrubber + Time + Glass Control Pills
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SlimVideoScrubber(
                            fraction = if (isScrubbing) scrubFraction else liveFrac,
                            isScrubbing = isScrubbing,
                            skipSegments = skipSegments,
                            durationSec = safeDur,
                            onScrubStart = { frac ->
                                isScrubbing = true
                                scrubFraction = frac
                                interactionTick++
                            },
                            onScrubMove = { frac ->
                                scrubFraction = frac
                            },
                            onScrubEnd = { frac ->
                                val target = frac * safeDur
                                positionSec = target
                                isScrubbing = false
                                MPVLib.command("seek", target.toString(), "absolute")
                                interactionTick++
                            },
                            onStepSeek = { delta ->
                                seekBy(delta)
                                interactionTick++
                            },
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusGroup(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            val rightTime = if (showRemainingTime && durationSec > 0.0) {
                                "-${formatTime((durationSec - displaySec).coerceAtLeast(0.0))}"
                            } else {
                                formatTime(durationSec)
                            }
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .then(
                                        if (!isTv) {
                                            Modifier.clickable {
                                                showRemainingTime = !showRemainingTime
                                                interactionTick++
                                            }
                                        } else {
                                            Modifier
                                        },
                                    )
                                    .padding(horizontal = 6.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Text(
                                    formatTime(displaySec),
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text("/", color = Color(0x66FFFFFF), fontSize = 11.sp)
                                Text(
                                    rightTime,
                                    color = Color(0xB3CBD5E1),
                                    fontSize = 12.sp,
                                )
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                GlassPillChip(
                                    icon = Icons.Rounded.Speed,
                                    label = formatSpeed(speed),
                                    active = speed != 1.0f,
                                    onClick = {
                                        cycleSpeed()
                                        interactionTick++
                                    },
                                )
                                GlassPillChip(
                                    icon = Icons.Rounded.Audiotrack,
                                    label = "Audio",
                                    active = false,
                                    onClick = {
                                        refreshTracks()
                                        showAudioDialog = true
                                        interactionTick++
                                    },
                                )
                                GlassPillChip(
                                    icon = Icons.Rounded.Subtitles,
                                    label = "Subs",
                                    active = tracks.any { it.type == "sub" && it.selected },
                                    onClick = {
                                        refreshTracks()
                                        showSubDialog = true
                                        interactionTick++
                                    },
                                )
                                GlassPillChip(
                                    icon = if (repeatMode == 1) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                                    label = when (repeatMode) {
                                        1 -> "1"
                                        2 -> "All"
                                        else -> null
                                    },
                                    active = repeatMode != 0,
                                    onClick = {
                                        toggleLoop()
                                        interactionTick++
                                    },
                                )
                                GlassPillChip(
                                    icon = Icons.Rounded.AspectRatio,
                                    label = aspectMode,
                                    active = aspectMode != "Fit",
                                    onClick = {
                                        cycleAspect()
                                        interactionTick++
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }

        if (showAudioDialog) {
            val audioTracks = tracks.filter { it.type == "audio" }
            AudioSettingsSheet(
                audioTracks = audioTracks,
                onSelectTrack = { tr ->
                    MPVLib.setPropertyInt("aid", tr.id)
                    refreshTracks()
                    hudHint = "Audio: ${tr.label}"
                },
                onDismiss = { showAudioDialog = false },
            )
        }

        if (showSubDialog) {
            val subTracks = tracks.filter { it.type == "sub" }
            SubtitleSettingsSheet(
                subTracks = subTracks,
                onSelectOff = {
                    MPVLib.setPropertyString("sid", "no")
                    refreshTracks()
                    hudHint = "Subtitles: Off"
                },
                onSelectTrack = { tr ->
                    MPVLib.setPropertyString("sid", tr.id.toString())
                    refreshTracks()
                    hudHint = "Subtitles: ${tr.label}"
                },
                onDismiss = { showSubDialog = false },
            )
        }
    }

    @Composable
    private fun SlimVideoScrubber(
        fraction: Float,
        isScrubbing: Boolean,
        skipSegments: List<SkipSegment> = emptyList(),
        durationSec: Double = 0.0,
        onScrubStart: (Float) -> Unit,
        onScrubMove: (Float) -> Unit,
        onScrubEnd: (Float) -> Unit,
        onStepSeek: (Double) -> Unit = {},
    ) {
        val density = LocalDensity.current
        var widthPx by remember { mutableFloatStateOf(1f) }
        var scrubberFocused by remember { mutableStateOf(false) }
        val clamped = fraction.coerceIn(0f, 1f)
        var lastDragFrac by remember { mutableFloatStateOf(clamped) }
        val latestOnScrubStart by rememberUpdatedState(onScrubStart)
        val latestOnScrubMove by rememberUpdatedState(onScrubMove)
        val latestOnScrubEnd by rememberUpdatedState(onScrubEnd)
        val activeState = isScrubbing || scrubberFocused
        val trackHeight by animateDpAsState(if (activeState) 6.dp else 3.5.dp, tween(140), label = "trackH")
        val thumbSize by animateDpAsState(if (activeState) 16.dp else 10.dp, tween(140), label = "thumbS")
        val haloSize by animateDpAsState(if (activeState) 30.dp else 0.dp, tween(140), label = "haloS")
        val trackBg by animateColorAsState(if (activeState) Color(0x66FFFFFF) else Color(0x38FFFFFF), tween(140), label = "trackBg")

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp)
                .then(
                    if (isTv) {
                        Modifier
                            .onFocusChanged { scrubberFocused = it.isFocused }
                            .onPreviewKeyEvent { ev ->
                                if (ev.type == KeyEventType.KeyDown) {
                                    when (ev.key) {
                                        Key.DirectionLeft -> { onStepSeek(-10.0); true }
                                        Key.DirectionRight -> { onStepSeek(10.0); true }
                                        else -> false
                                    }
                                } else {
                                    false
                                }
                            }
                            .focusable()
                    } else {
                        Modifier
                    },
                )
                .onSizeChanged { widthPx = it.width.toFloat().coerceAtLeast(1f) }
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val f = (offset.x / widthPx).coerceIn(0f, 1f)
                        latestOnScrubEnd(f)
                    }
                }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            val f = (offset.x / widthPx).coerceIn(0f, 1f)
                            lastDragFrac = f
                            latestOnScrubStart(f)
                        },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            val f = (change.position.x / widthPx).coerceIn(0f, 1f)
                            lastDragFrac = f
                            latestOnScrubMove(f)
                        },
                        onDragEnd = {
                            latestOnScrubEnd(lastDragFrac)
                        },
                        onDragCancel = {
                            latestOnScrubEnd(lastDragFrac)
                        },
                    )
                },
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(trackHeight)
                    .clip(RoundedCornerShape(50))
                    .background(trackBg),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(clamped)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(50))
                        .background(Color.White),
                )
                if (skipSegments.isNotEmpty() && durationSec > 1.0) {
                    androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                        skipSegments.forEach { seg ->
                            val sFrac = (seg.startSec / durationSec).toFloat().coerceIn(0f, 1f)
                            val eFrac = (seg.endSec / durationSec).toFloat().coerceIn(sFrac, 1f)
                            val segX = sFrac * size.width
                            val segW = ((eFrac - sFrac) * size.width).coerceAtLeast(4f)
                            val segColor = when (seg.type) {
                                SkipSegmentType.CREDITS -> Color(0xFFFBBF24)
                                else -> Color(0xFF38BDF8)
                            }
                            drawRect(
                                color = segColor,
                                topLeft = Offset(segX, 0f),
                                size = androidx.compose.ui.geometry.Size(segW, size.height),
                            )
                        }
                    }
                }
            }

            if (haloSize > 0.dp) {
                val haloPx = with(density) { haloSize.toPx() }
                val haloOffsetX = ((clamped * widthPx) - haloPx / 2f)
                    .coerceIn(0f, (widthPx - haloPx).coerceAtLeast(0f))
                Box(
                    modifier = Modifier
                        .offset { IntOffset(haloOffsetX.roundToInt(), 0) }
                        .size(haloSize)
                        .clip(CircleShape)
                        .background(Color(0x42FFFFFF)),
                )
            }

            val thumbPx = with(density) { thumbSize.toPx() }
            val thumbOffsetX = ((clamped * widthPx) - thumbPx / 2f)
                .coerceIn(0f, (widthPx - thumbPx).coerceAtLeast(0f))
            Box(
                modifier = Modifier
                    .offset { IntOffset(thumbOffsetX.roundToInt(), 0) }
                    .size(thumbSize)
                    .clip(CircleShape)
                    .background(Color.White),
            )
        }
    }

    @Composable
    private fun GlassCircleButton(
        icon: ImageVector,
        contentDescription: String,
        size: Dp,
        iconSize: Dp,
        onClick: () -> Unit,
    ) {
        var focused by remember { mutableStateOf(false) }
        val isHighlighted = isTv && focused
        val scale by animateFloatAsState(
            targetValue = if (isHighlighted) 1.12f else 1f,
            animationSpec = tween(140, easing = FastOutSlowInEasing),
            label = "circleScale",
        )
        val bg by animateColorAsState(
            targetValue = if (isHighlighted) Color.White else Color(0x660E1525),
            animationSpec = tween(140),
            label = "circleBg",
        )
        val fg by animateColorAsState(
            targetValue = if (isHighlighted) Color(0xFF0A0F1C) else Color.White,
            animationSpec = tween(140),
            label = "circleFg",
        )
        Box(
            modifier = Modifier
                .size(size)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .playerGlass(CircleShape, tint = bg, borderAlpha = if (isHighlighted) 0f else 0.18f)
                .onFocusChanged { focused = it.isFocused }
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = contentDescription, tint = fg, modifier = Modifier.size(iconSize))
        }
    }

    @Composable
    private fun GlassPillChip(
        icon: ImageVector,
        label: String?,
        active: Boolean,
        onClick: () -> Unit,
    ) {
        var focused by remember { mutableStateOf(false) }
        val isHighlighted = isTv && focused
        val scale by animateFloatAsState(
            targetValue = if (isHighlighted) 1.07f else 1f,
            animationSpec = tween(140, easing = FastOutSlowInEasing),
            label = "pillScale",
        )
        val bg by animateColorAsState(
            targetValue = when {
                isHighlighted -> Color.White
                active -> Color(0x33FFFFFF)
                else -> Color(0x660E1525)
            },
            animationSpec = tween(140),
            label = "pillBg",
        )
        val fg by animateColorAsState(
            targetValue = if (isHighlighted) Color(0xFF0A0F1C) else Color.White,
            animationSpec = tween(140),
            label = "pillFg",
        )
        val borderAlpha = when {
            isHighlighted -> 0f
            active -> 0.32f
            else -> 0.14f
        }
        Row(
            modifier = Modifier
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .playerGlass(RoundedCornerShape(18.dp), tint = bg, borderAlpha = borderAlpha)
                .onFocusChanged { focused = it.isFocused }
                .clickable(onClick = onClick)
                .padding(horizontal = if (label != null) 12.dp else 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(icon, contentDescription = label, tint = fg, modifier = Modifier.size(15.dp))
            if (label != null) {
                Text(
                    text = label,
                    color = fg,
                    fontSize = 11.5.sp,
                    fontWeight = if (isHighlighted || active) FontWeight.SemiBold else FontWeight.Medium,
                    maxLines = 1,
                )
            }
        }
    }

    @Composable
    private fun PlayerGlassSheet(
        title: String,
        onDismiss: () -> Unit,
        content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
    ) {
        val cfg = LocalConfiguration.current
        val isLandscape = cfg.screenWidthDp > cfg.screenHeightDp
        val sheetShape = if (isLandscape) {
            RoundedCornerShape(22.dp)
        } else {
            RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        }

        val panelModifier = if (isLandscape) {
            Modifier
                .displayCutoutPadding()
                .padding(14.dp)
                .width(356.dp)
                .fillMaxHeight()
        } else {
            Modifier
                .fillMaxWidth()
                .heightIn(max = (cfg.screenHeightDp * 0.68f).dp)
        }

        val glassBgBrush = Brush.verticalGradient(
            colors = listOf(
                Color(0xE0161E30),
                Color(0xD90C111E),
                Color(0xE0090D18),
            ),
        )
        val glassBorderBrush = Brush.verticalGradient(
            colors = listOf(
                Color(0x4DFFFFFF),
                Color(0x1FFFFFFF),
                Color(0x14FFFFFF),
            ),
        )

        Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                dismissOnBackPress = true,
                dismissOnClickOutside = true,
            ),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x66000000))
                    .pointerInput(Unit) {
                        detectTapGestures { onDismiss() }
                    },
                contentAlignment = if (isLandscape) Alignment.CenterEnd else Alignment.BottomCenter,
            ) {
                Column(
                    modifier = panelModifier
                        .clip(sheetShape)
                        .background(glassBgBrush)
                        .border(1.dp, glassBorderBrush, sheetShape)
                        .pointerInput(Unit) {
                            detectTapGestures { }
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = title,
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        var closeFocused by remember { mutableStateOf(false) }
                        val closeBg by animateColorAsState(
                            if (isTv && closeFocused) Color.White else Color(0x26FFFFFF),
                            tween(130),
                            label = "closeBg",
                        )
                        val closeFg by animateColorAsState(
                            if (isTv && closeFocused) Color(0xFF0A0F1C) else Color.White,
                            tween(130),
                            label = "closeFg",
                        )
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(closeBg)
                                .border(0.7.dp, if (closeFocused) Color.Transparent else Color(0x33FFFFFF), CircleShape)
                                .onFocusChanged { closeFocused = it.isFocused }
                                .clickable(onClick = onDismiss),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = "Close",
                                tint = closeFg,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                    content()
                }
            }
        }
    }

    @Composable
    private fun AudioSettingsSheet(
        audioTracks: List<MpvTrack>,
        onSelectTrack: (MpvTrack) -> Unit,
        onDismiss: () -> Unit,
    ) {
        val activeTrack = audioTracks.firstOrNull { it.selected }
        val cardBg = Color(0x1CFFFFFF)
        val borderCol = Color(0x26FFFFFF)
        val initialFocus = remember { FocusRequester() }
        val focusTargetId = activeTrack?.id ?: audioTracks.firstOrNull()?.id

        LaunchedEffect(isTv, focusTargetId) {
            if (isTv && focusTargetId != null) {
                androidx.compose.runtime.withFrameNanos { }
                delay(50)
                runCatching { initialFocus.requestFocus() }
            }
        }

        PlayerGlassSheet(title = "Audio Settings", onDismiss = onDismiss) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(cardBg)
                    .border(0.8.dp, borderCol, RoundedCornerShape(14.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xE6FFFFFF)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Rounded.Audiotrack,
                        contentDescription = null,
                        tint = Color(0xFF0E1424),
                        modifier = Modifier.size(17.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = activeTrack?.label ?: "Default",
                        color = Color.White,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${audioTracks.size} tracks available",
                        color = Color(0xFFB8C4D8),
                        fontSize = 11.sp,
                        maxLines = 1,
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(cardBg)
                        .border(0.8.dp, borderCol, RoundedCornerShape(14.dp))
                        .padding(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (audioTracks.isEmpty()) {
                        Text(
                            "No audio tracks found",
                            color = Color(0xFFB8C4D8),
                            fontSize = 12.5.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        )
                    }
                    audioTracks.forEach { tr ->
                        var focused by remember { mutableStateOf(false) }
                        val hi = isTv && focused
                        val rowBg by animateColorAsState(
                            when {
                                hi -> Color.White
                                tr.selected -> Color(0x2EFFFFFF)
                                else -> Color.Transparent
                            },
                            tween(120),
                            label = "audRowBg_${tr.id}",
                        )
                        val rowFg by animateColorAsState(
                            when {
                                hi -> Color(0xFF0A0F1C)
                                tr.selected -> Color.White
                                else -> Color(0xFFE2E8F0)
                            },
                            tween(120),
                            label = "audRowFg_${tr.id}",
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(rowBg)
                                .onFocusChanged { focused = it.isFocused }
                                .then(if (tr.id == focusTargetId) Modifier.focusRequester(initialFocus) else Modifier)
                                .clickable { onSelectTrack(tr) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = tr.label,
                                color = rowFg,
                                fontSize = 13.sp,
                                fontWeight = if (hi || tr.selected) FontWeight.SemiBold else FontWeight.Normal,
                                modifier = Modifier.weight(1f),
                            )
                            if (tr.selected) {
                                Spacer(Modifier.width(8.dp))
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = rowFg, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun OnlineSubtitleDownloaderPanel(
        surface2: Color,
        surface3: Color,
        borderSubtle: Color,
        mutedText: Color,
        silverText: Color,
        inkOnWhite: Color,
        onBackToTracks: () -> Unit,
        onSubtitleDownloaded: (File, String) -> Unit,
    ) {
        val parsed = remember(currentTitle, currentItem?.rawFileName) {
            OnlineSubtitleClient.parseQueryFromMedia(
                displayTitle = currentTitle,
                rawFileName = currentItem?.rawFileName.orEmpty(),
            )
        }
        var queryText by remember(parsed) { mutableStateOf(parsed.title) }
        var isSeriesMode by remember(parsed) { mutableStateOf(parsed.season != null && parsed.episode != null) }
        var seasonText by remember(parsed) { mutableStateOf(parsed.season?.toString().orEmpty()) }
        var episodeText by remember(parsed) { mutableStateOf(parsed.episode?.toString().orEmpty()) }
        var langFilter by remember { mutableStateOf("All") } // All, English, Hindi
        var isSearching by remember { mutableStateOf(false) }
        var downloadingId by remember { mutableStateOf<String?>(null) }
        var errorMsg by remember { mutableStateOf<String?>(null) }
        var searchResult by remember { mutableStateOf<OnlineSubtitleSearchResult?>(null) }
        val scope = rememberCoroutineScope()

        fun triggerSearch() {
            val q = queryText.trim()
            if (q.isBlank()) {
                errorMsg = "Enter a title to search"
                return
            }
            scope.launch {
                isSearching = true
                errorMsg = null
                val s = if (isSeriesMode) seasonText.toIntOrNull() else null
                val e = if (isSeriesMode) episodeText.toIntOrNull() else null
                val res = OnlineSubtitleClient.searchSubtitles(
                    query = q,
                    year = parsed.year,
                    season = s,
                    episode = e,
                    tmdbApiKey = app.prefs.tmdbApiKey,
                )
                isSearching = false
                res.onSuccess {
                    searchResult = it
                    errorMsg = null
                }.onFailure { err ->
                    searchResult = null
                    errorMsg = err.message ?: "Subtitle search failed"
                }
            }
        }

        LaunchedEffect(Unit) {
            if (queryText.isNotBlank()) triggerSearch()
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Back to Tracks header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                var backFocused by remember { mutableStateOf(false) }
                val backHi = isTv && backFocused
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (backHi) Color.White else surface2)
                        .border(1.dp, borderSubtle, CircleShape)
                        .onFocusChanged { backFocused = it.isFocused }
                        .clickable(onClick = onBackToTracks)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back to Tracks",
                        tint = if (backHi) inkOnWhite else Color.White,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        "Tracks",
                        color = if (backHi) inkOnWhite else Color.White,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                // Movie / Episode toggle pill
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(surface2)
                        .border(1.dp, borderSubtle, CircleShape)
                        .padding(2.dp),
                ) {
                    listOf(false to "Movie", true to "Episode").forEach { (seriesFlag, lbl) ->
                        val active = isSeriesMode == seriesFlag
                        var f by remember { mutableStateOf(false) }
                        val hi = isTv && f
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (hi || active) Color.White else Color.Transparent)
                                .onFocusChanged { f = it.isFocused }
                                .clickable { isSeriesMode = seriesFlag }
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Text(
                                lbl,
                                color = if (hi || active) inkOnWhite else mutedText,
                                fontSize = 10.5.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            )
                        }
                    }
                }
            }

            // Search bar + Go button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = queryText,
                    onValueChange = { queryText = it },
                    placeholder = { Text("Movie or show title...", color = mutedText, fontSize = 12.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    textStyle = TextStyle(color = Color.White, fontSize = 13.sp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { triggerSearch() }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = surface2,
                        unfocusedContainerColor = surface2,
                        focusedBorderColor = Color.White,
                        unfocusedBorderColor = borderSubtle,
                        cursorColor = Color.White,
                    ),
                    modifier = Modifier.weight(1f),
                )
                var goFocused by remember { mutableStateOf(false) }
                val goHi = isTv && goFocused
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (goHi) Color.White else surface3)
                        .border(1.dp, if (goHi) Color.White else borderSubtle, RoundedCornerShape(14.dp))
                        .onFocusChanged { goFocused = it.isFocused }
                        .clickable { triggerSearch() },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Rounded.Search,
                        contentDescription = "Search subtitles",
                        tint = if (goHi) inkOnWhite else Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            if (isSeriesMode) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = seasonText,
                        onValueChange = { seasonText = it.filter(Char::isDigit).take(3) },
                        placeholder = { Text("Season", color = mutedText, fontSize = 11.5.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        textStyle = TextStyle(color = Color.White, fontSize = 12.5.sp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = surface2,
                            unfocusedContainerColor = surface2,
                            focusedBorderColor = Color.White,
                            unfocusedBorderColor = borderSubtle,
                            cursorColor = Color.White,
                        ),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = episodeText,
                        onValueChange = { episodeText = it.filter(Char::isDigit).take(4) },
                        placeholder = { Text("Episode", color = mutedText, fontSize = 11.5.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        textStyle = TextStyle(color = Color.White, fontSize = 12.5.sp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = surface2,
                            unfocusedContainerColor = surface2,
                            focusedBorderColor = Color.White,
                            unfocusedBorderColor = borderSubtle,
                            cursorColor = Color.White,
                        ),
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Language Filter Pills
            Row(
                modifier = Modifier.fillMaxWidth().focusGroup(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                listOf("All", "English", "Hindi").forEach { lang ->
                    val sel = langFilter == lang
                    var lfFocused by remember { mutableStateOf(false) }
                    val hi = isTv && lfFocused
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (hi || sel) Color.White else surface2)
                            .border(1.dp, if (hi || sel) Color.Transparent else borderSubtle, CircleShape)
                            .onFocusChanged { lfFocused = it.isFocused }
                            .clickable { langFilter = lang }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = lang,
                            color = if (hi || sel) inkOnWhite else silverText,
                            fontSize = 11.5.sp,
                            fontWeight = if (sel || hi) FontWeight.Bold else FontWeight.Medium,
                        )
                    }
                }
            }

            // Results / Status
            when {
                isSearching -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(surface2)
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp),
                        )
                        Text("Searching OpenSubtitles...", color = silverText, fontSize = 12.5.sp)
                    }
                }
                errorMsg != null -> {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = surface2,
                        border = BorderStroke(1.dp, borderSubtle),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = errorMsg.orEmpty(),
                            color = Color(0xFFFCA5A5),
                            fontSize = 12.sp,
                            modifier = Modifier.padding(14.dp),
                        )
                    }
                }
                searchResult != null -> {
                    val res = searchResult!!
                    val filtered = remember(res.items, langFilter) {
                        when (langFilter) {
                            "English" -> res.items.filter { it.langName.equals("English", true) }
                            "Hindi" -> res.items.filter { it.langName.equals("Hindi", true) }
                            else -> res.items
                        }
                    }
                    Text(
                        text = "${res.matchedLabel}  \u2022  ${filtered.size} subtitle${if (filtered.size == 1) "" else "s"}",
                        color = mutedText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )
                    if (filtered.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = surface2,
                            border = BorderStroke(1.dp, borderSubtle),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "No $langFilter subtitles found. Try switching to All.",
                                color = mutedText,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(14.dp),
                            )
                        }
                    } else {
                        filtered.take(25).forEach { subItem ->
                            val isBusy = downloadingId == subItem.id
                            var rowFocused by remember { mutableStateOf(false) }
                            val hi = isTv && rowFocused
                            val bg by animateColorAsState(
                                if (hi) Color.White else surface2,
                                tween(120),
                                label = "olSubBg_${subItem.id}",
                            )
                            val fg by animateColorAsState(
                                if (hi) inkOnWhite else Color.White,
                                tween(120),
                                label = "olSubFg_${subItem.id}",
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(bg)
                                    .border(1.dp, borderSubtle, RoundedCornerShape(14.dp))
                                    .onFocusChanged { rowFocused = it.isFocused }
                                    .clickable(enabled = downloadingId == null) {
                                        scope.launch {
                                            downloadingId = subItem.id
                                            errorMsg = null
                                            val dl = OnlineSubtitleClient.downloadSubtitle(this@PlayerActivity, subItem)
                                            downloadingId = null
                                            dl.onSuccess { file ->
                                                val label = "${subItem.langName} #${subItem.indexInLang} (Online)"
                                                onSubtitleDownloaded(file, label)
                                            }.onFailure { err ->
                                                errorMsg = err.message ?: "Failed to download subtitle"
                                            }
                                        }
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(if (hi) Color(0x18000000) else surface3),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (isBusy) {
                                        CircularProgressIndicator(
                                            color = fg,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    } else {
                                        Icon(
                                            Icons.Rounded.Download,
                                            contentDescription = null,
                                            tint = if (hi) inkOnWhite else silverText,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${subItem.langName} #${subItem.indexInLang}",
                                        color = fg,
                                        fontSize = 13.sp,
                                        fontWeight = if (hi) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "OpenSubtitles \u2022 SRT (UTF-8)",
                                        color = if (hi) Color(0xFF475569) else mutedText,
                                        fontSize = 10.5.sp,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun SubtitleSettingsSheet(
        subTracks: List<MpvTrack>,
        onSelectOff: () -> Unit,
        onSelectTrack: (MpvTrack) -> Unit,
        onDismiss: () -> Unit,
    ) {
        var activeTab by remember { mutableIntStateOf(0) } // 0=Tracks, 1=Style, 2=Sync
        var showOnlineDownloader by remember { mutableStateOf(false) }
        var sheetToast by remember { mutableStateOf<String?>(null) }
        val sheetScope = rememberCoroutineScope()
        LaunchedEffect(activeTab) {
            if (activeTab != 0) showOnlineDownloader = false
        }
        val activeTrack = subTracks.firstOrNull { it.selected }
        val firstTabFocus = remember { FocusRequester() }

        val surface2 = Color(0xFF17181D)
        val surface3 = Color(0xFF23252D)
        val borderSubtle = Color(0x22FFFFFF)
        val mutedText = Color(0xFFA0A6B4)
        val silverText = Color(0xFFD6DAE4)
        val inkOnWhite = Color(0xFF0A0B0F)

        LaunchedEffect(isTv) {
            if (isTv) {
                androidx.compose.runtime.withFrameNanos { }
                delay(50)
                runCatching { firstTabFocus.requestFocus() }
            }
        }
        LaunchedEffect(sheetToast) {
            if (sheetToast != null) {
                delay(1600)
                sheetToast = null
            }
        }

        PlayerGlassSheet(title = "Subtitle Settings", onDismiss = onDismiss) {
            // Krypton-style Header Summary Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = surface2,
                border = BorderStroke(1.dp, borderSubtle),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(Color.White),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Subtitles,
                            contentDescription = null,
                            tint = inkOnWhite,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = "Subtitles",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = activeTrack?.label ?: "No Subtitles Active",
                            color = mutedText,
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (activeTrack != null) Color.White else surface3)
                            .padding(horizontal = 9.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = "${subTracks.size} tracks",
                            color = if (activeTrack != null) inkOnWhite else silverText,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            // Krypton-style Monochrome Pill Tabs: Tracks, Style, Sync
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(surface2)
                    .border(1.dp, borderSubtle, CircleShape)
                    .padding(4.dp)
                    .focusGroup(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                val tabs = listOf(
                    Triple(0, "Tracks", Icons.Rounded.Menu),
                    Triple(1, "Style", Icons.Rounded.Style),
                    Triple(2, "Sync", Icons.Rounded.Sync),
                )
                tabs.forEach { (idx, label, icon) ->
                    val selected = activeTab == idx
                    var focused by remember { mutableStateOf(false) }
                    val hi = isTv && focused
                    val tabBg by animateColorAsState(
                        when {
                            hi -> Color.White
                            selected -> if (isTv) Color(0x38FFFFFF) else Color.White
                            else -> Color.Transparent
                        },
                        tween(130),
                        label = "kSubTabBg_$idx",
                    )
                    val tabFg by animateColorAsState(
                        when {
                            hi -> inkOnWhite
                            selected -> if (isTv) Color.White else inkOnWhite
                            else -> silverText
                        },
                        tween(130),
                        label = "kSubTabFg_$idx",
                    )
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .background(tabBg)
                            .onFocusChanged { focused = it.isFocused }
                            .then(if (idx == 0) Modifier.focusRequester(firstTabFocus) else Modifier)
                            .clickable { activeTab = idx }
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(icon, contentDescription = label, tint = tabFg, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = label,
                            color = tabFg,
                            fontSize = 12.sp,
                            fontWeight = if (hi || selected) FontWeight.Bold else FontWeight.Medium,
                        )
                    }
                }
            }

            // Animated horizontal tab switcher (matches Krypton-Player)
            AnimatedContent(
                targetState = activeTab,
                modifier = Modifier.weight(1f, fill = false),
                transitionSpec = {
                    val forward = targetState >= initialState
                    (
                        slideInHorizontally(tween(200, easing = FastOutSlowInEasing)) { w ->
                            if (forward) w / 5 else -w / 5
                        } + fadeIn(tween(160))
                    ) togetherWith (
                        slideOutHorizontally(tween(160)) { w ->
                            if (forward) -w / 5 else w / 5
                        } + fadeOut(tween(130))
                    ) using SizeTransform(clip = false)
                },
                label = "kryptonSubTabAnim",
            ) { currentTab ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    when (currentTab) {
                        0 -> if (showOnlineDownloader) {
                            OnlineSubtitleDownloaderPanel(
                                surface2 = surface2,
                                surface3 = surface3,
                                borderSubtle = borderSubtle,
                                mutedText = mutedText,
                                silverText = silverText,
                                inkOnWhite = inkOnWhite,
                                onBackToTracks = { showOnlineDownloader = false },
                                onSubtitleDownloaded = { file, label ->
                                    sheetScope.launch {
                                        if (mpvInitialized) {
                                            MPVLib.command("sub-add", file.absolutePath, "select", label)
                                            delay(150)
                                            refreshTracks()
                                        }
                                        hudHint = "Subtitle loaded: $label"
                                        onDismiss()
                                    }
                                },
                            )
                        } else {
                            Text(
                                text = "AVAILABLE TRACKS (${subTracks.size})",
                                color = mutedText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                            )

                            if (subTracks.isEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = surface2,
                                    border = BorderStroke(1.dp, borderSubtle),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        text = "No embedded subtitle tracks found in this video.",
                                        color = mutedText,
                                        fontSize = 12.5.sp,
                                        modifier = Modifier.padding(14.dp),
                                    )
                                }
                            } else {
                                subTracks.forEach { tr ->
                                    var focused by remember { mutableStateOf(false) }
                                    val hi = isTv && focused
                                    val rowBg by animateColorAsState(
                                        when {
                                            hi -> Color.White
                                            tr.selected -> surface3
                                            else -> surface2
                                        },
                                        tween(120),
                                        label = "kSubRowBg_${tr.id}",
                                    )
                                    val rowFg by animateColorAsState(
                                        if (hi) inkOnWhite else Color.White,
                                        tween(120),
                                        label = "kSubRowFg_${tr.id}",
                                    )
                                    val codecBadge = tr.codec.ifBlank { "TEXT" }.uppercase()
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(rowBg)
                                            .border(
                                                1.dp,
                                                when {
                                                    hi -> Color.Transparent
                                                    tr.selected -> Color(0x55FFFFFF)
                                                    else -> borderSubtle
                                                },
                                                RoundedCornerShape(16.dp),
                                            )
                                            .onFocusChanged { focused = it.isFocused }
                                            .clickable {
                                                onSelectTrack(tr)
                                                onDismiss()
                                            }
                                            .padding(horizontal = 12.dp, vertical = 11.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(RoundedCornerShape(9.dp))
                                                .background(if (hi) Color(0x18000000) else surface3),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                Icons.Rounded.Subtitles,
                                                contentDescription = null,
                                                tint = if (hi) inkOnWhite else silverText,
                                                modifier = Modifier.size(17.dp),
                                            )
                                        }
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(3.dp),
                                        ) {
                                            Text(
                                                text = tr.label,
                                                color = rowFg,
                                                fontSize = 13.sp,
                                                fontWeight = if (hi || tr.selected) FontWeight.Bold else FontWeight.Medium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(5.dp))
                                                    .background(if (hi) Color(0x1A000000) else Color(0x1EFFFFFF))
                                                    .padding(horizontal = 6.dp, vertical = 1.dp),
                                            ) {
                                                Text(
                                                    text = codecBadge,
                                                    color = if (hi) Color(0xFF334155) else mutedText,
                                                    fontSize = 9.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                )
                                            }
                                        }
                                        Box(
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clip(CircleShape)
                                                .border(
                                                    2.dp,
                                                    if (tr.selected) rowFg else (if (hi) Color(0xFF64748B) else mutedText),
                                                    CircleShape,
                                                ),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            if (tr.selected) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(10.dp)
                                                        .clip(CircleShape)
                                                        .background(rowFg),
                                                )
                                            }
                                        }
                                    }
                                }

                                // Disable Subtitles Row
                                val noneSelected = activeTrack == null
                                var offFocused by remember { mutableStateOf(false) }
                                val offHi = isTv && offFocused
                                val offBg by animateColorAsState(
                                    when {
                                        offHi -> Color.White
                                        noneSelected -> surface3
                                        else -> surface2
                                    },
                                    tween(120),
                                    label = "kSubOffBg",
                                )
                                val offFg by animateColorAsState(
                                    if (offHi) inkOnWhite else Color.White,
                                    tween(120),
                                    label = "kSubOffFg",
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(offBg)
                                        .border(
                                            1.dp,
                                            if (noneSelected && !offHi) Color(0x55FFFFFF) else borderSubtle,
                                            RoundedCornerShape(16.dp),
                                        )
                                        .onFocusChanged { offFocused = it.isFocused }
                                        .clickable {
                                            onSelectOff()
                                            onDismiss()
                                        }
                                        .padding(horizontal = 12.dp, vertical = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(RoundedCornerShape(9.dp))
                                            .background(if (offHi) Color(0x18000000) else surface3),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            Icons.Rounded.SubtitlesOff,
                                            contentDescription = null,
                                            tint = if (offHi) inkOnWhite else silverText,
                                            modifier = Modifier.size(17.dp),
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Disable",
                                            color = offFg,
                                            fontSize = 13.sp,
                                            fontWeight = if (offHi || noneSelected) FontWeight.Bold else FontWeight.Medium,
                                        )
                                        Text(
                                            text = "Hide subtitle overlay",
                                            color = if (offHi) Color(0xFF475569) else mutedText,
                                            fontSize = 11.sp,
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .border(
                                                2.dp,
                                                if (noneSelected) offFg else (if (offHi) Color(0xFF64748B) else mutedText),
                                                CircleShape,
                                            ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (noneSelected) {
                                            Box(
                                                modifier = Modifier
                                                    .size(10.dp)
                                                    .clip(CircleShape)
                                                    .background(offFg),
                                            )
                                        }
                                    }
                                }
                            }

                            // Download Online Subtitles Action Card
                            var dlFocused by remember { mutableStateOf(false) }
                            val dlHi = isTv && dlFocused
                            val dlBg by animateColorAsState(
                                if (dlHi) Color.White else surface2,
                                tween(120),
                                label = "kSubOnlineBg",
                            )
                            val dlFg by animateColorAsState(
                                if (dlHi) inkOnWhite else Color.White,
                                tween(120),
                                label = "kSubOnlineFg",
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(dlBg)
                                    .border(
                                        1.dp,
                                        if (dlHi) Color.Transparent else Color(0x44FFFFFF),
                                        RoundedCornerShape(16.dp),
                                    )
                                    .onFocusChanged { dlFocused = it.isFocused }
                                    .clickable { showOnlineDownloader = true }
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (dlHi) Color(0x18000000) else Color.White),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        Icons.Rounded.Download,
                                        contentDescription = null,
                                        tint = inkOnWhite,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Download Online Subtitles",
                                        color = dlFg,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = "Search OpenSubtitles (English, Hindi & more)",
                                        color = if (dlHi) Color(0xFF475569) else mutedText,
                                        fontSize = 11.sp,
                                    )
                                }
                            }
                        }

                        1 -> {
                            // Live Preview Card (matches actual Compose overlay)
                            val previewFont = when (subFontFamily) {
                                "Monospace" -> FontFamily.Monospace
                                "Sans-serif" -> FontFamily.SansSerif
                                "Serif" -> FontFamily.Serif
                                else -> FontFamily.Default
                            }
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = Color(0xFF0A0A0C),
                                border = BorderStroke(1.dp, borderSubtle),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(92.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(surface2.copy(alpha = 0.55f), Color(0xFF08080A)),
                                            ),
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Box(
                                        modifier = if (subBgBox) {
                                            Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(Color(0xC8000000))
                                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                        } else {
                                            Modifier.padding(horizontal = 12.dp)
                                        },
                                    ) {
                                        Text(
                                            text = "Sample Subtitle (Live Preview)",
                                            color = Color.White,
                                            fontSize = (subTextSizeSp * 0.85f).sp,
                                            fontFamily = previewFont,
                                            fontWeight = if (subBold) FontWeight.Bold else FontWeight.Medium,
                                            textAlign = TextAlign.Center,
                                        )
                                    }
                                }
                            }

                            // Text Size Card (12..36 sp)
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = surface2,
                                border = BorderStroke(1.dp, borderSubtle),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(30.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(surface3),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(Icons.Rounded.FormatSize, contentDescription = null, tint = silverText, modifier = Modifier.size(16.dp))
                                            }
                                            Text("Subtitle Text Size", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(Color.White)
                                                .padding(horizontal = 9.dp, vertical = 3.dp),
                                        ) {
                                            Text("$subTextSizeSp sp", color = inkOnWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    SlimRangeSlider(
                                        fraction = ((subTextSizeSp - 12f) / 24f).coerceIn(0f, 1f),
                                        onFractionChange = { frac ->
                                            updateSubTextSize((12f + frac * 24f).roundToInt())
                                        },
                                    )
                                }
                            }

                            // Font Family Card
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = surface2,
                                border = BorderStroke(1.dp, borderSubtle),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text("Font Family", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Row(
                                        modifier = Modifier.fillMaxWidth().focusGroup(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        val families = listOf(
                                            "Default" to "Default",
                                            "Monospace" to "Mono",
                                            "Sans-serif" to "Sans",
                                            "Serif" to "Serif",
                                        )
                                        families.forEach { (value, label) ->
                                            val selected = subFontFamily == value
                                            var focused by remember { mutableStateOf(false) }
                                            val hi = isTv && focused
                                            val fBg by animateColorAsState(
                                                when {
                                                    hi -> Color.White
                                                    selected -> if (isTv) Color(0x40FFFFFF) else Color.White
                                                    else -> surface3
                                                },
                                                tween(120),
                                                label = "kFontBg_$value",
                                            )
                                            val fFg by animateColorAsState(
                                                when {
                                                    hi -> inkOnWhite
                                                    selected -> if (isTv) Color.White else inkOnWhite
                                                    else -> silverText
                                                },
                                                tween(120),
                                                label = "kFontFg_$value",
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(CircleShape)
                                                    .background(fBg)
                                                    .onFocusChanged { focused = it.isFocused }
                                                    .clickable { updateSubFontFamily(value) }
                                                    .padding(vertical = 8.dp),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Text(
                                                    text = label,
                                                    color = fFg,
                                                    fontSize = 11.sp,
                                                    fontWeight = if (hi || selected) FontWeight.Bold else FontWeight.SemiBold,
                                                    maxLines = 1,
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Bold Text Toggle Row
                            var boldFocused by remember { mutableStateOf(false) }
                            val boldHi = isTv && boldFocused
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (boldHi) Color.White else surface2)
                                    .border(1.dp, if (boldHi) Color.Transparent else borderSubtle, RoundedCornerShape(16.dp))
                                    .onFocusChanged { boldFocused = it.isFocused }
                                    .clickable { updateSubBold(!subBold) }
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (boldHi) Color(0x18000000) else surface3),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Rounded.FormatBold, contentDescription = null, tint = if (boldHi) inkOnWhite else silverText, modifier = Modifier.size(16.dp))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Bold Subtitle Text", color = if (boldHi) inkOnWhite else Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Text("Higher stroke contrast on dark scenes", color = if (boldHi) Color(0xFF475569) else mutedText, fontSize = 11.sp)
                                }
                                Switch(
                                    checked = subBold,
                                    onCheckedChange = null,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = inkOnWhite,
                                        checkedTrackColor = if (boldHi) inkOnWhite else Color.White,
                                        uncheckedThumbColor = silverText,
                                        uncheckedTrackColor = if (boldHi) Color(0xFF94A3B8) else surface3,
                                    ),
                                )
                            }

                            // Background Box Toggle Row
                            var boxFocused by remember { mutableStateOf(false) }
                            val boxHi = isTv && boxFocused
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (boxHi) Color.White else surface2)
                                    .border(1.dp, if (boxHi) Color.Transparent else borderSubtle, RoundedCornerShape(16.dp))
                                    .onFocusChanged { boxFocused = it.isFocused }
                                    .clickable { updateSubBgBox(!subBgBox) }
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (boxHi) Color(0x18000000) else surface3),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Rounded.Style, contentDescription = null, tint = if (boxHi) inkOnWhite else silverText, modifier = Modifier.size(16.dp))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Subtitle Background Box", color = if (boxHi) inkOnWhite else Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Text("Dark translucent box behind captions", color = if (boxHi) Color(0xFF475569) else mutedText, fontSize = 11.sp)
                                }
                                Switch(
                                    checked = subBgBox,
                                    onCheckedChange = null,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = inkOnWhite,
                                        checkedTrackColor = if (boxHi) inkOnWhite else Color.White,
                                        uncheckedThumbColor = silverText,
                                        uncheckedTrackColor = if (boxHi) Color(0xFF94A3B8) else surface3,
                                    ),
                                )
                            }
                        }

                        else -> {
                            // Sync Tab: Delay Offset Card
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = surface2,
                                border = BorderStroke(1.dp, borderSubtle),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(30.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(surface3),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(Icons.Rounded.Sync, contentDescription = null, tint = silverText, modifier = Modifier.size(16.dp))
                                            }
                                            Text("Subtitle Delay Offset", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                        val delayLabel = if (subDelayMs >= 0) "+$subDelayMs ms" else "$subDelayMs ms"
                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(if (subDelayMs != 0) Color.White else surface3)
                                                .padding(horizontal = 9.dp, vertical = 3.dp),
                                        ) {
                                            Text(
                                                text = delayLabel,
                                                color = if (subDelayMs != 0) inkOnWhite else silverText,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                            )
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth().focusGroup(),
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    ) {
                                        val steps = listOf(
                                            "-500" to -500,
                                            "-50" to -50,
                                            "Reset" to null,
                                            "+50" to 50,
                                            "+500" to 500,
                                        )
                                        steps.forEach { (label, delta) ->
                                            val isResetActive = delta == null && subDelayMs != 0
                                            var focused by remember { mutableStateOf(false) }
                                            val hi = isTv && focused
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(CircleShape)
                                                    .background(
                                                        when {
                                                            hi -> Color.White
                                                            isResetActive -> Color(0x40FFFFFF)
                                                            else -> surface3
                                                        },
                                                    )
                                                    .onFocusChanged { focused = it.isFocused }
                                                    .clickable {
                                                        adjustSubDelay(delta, reset = delta == null)
                                                        if (delta == null) sheetToast = "Subtitle delay reset to 0 ms"
                                                    }
                                                    .padding(vertical = 9.dp),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Text(
                                                    text = label,
                                                    color = if (hi) inkOnWhite else Color.White,
                                                    fontSize = 11.sp,
                                                    fontWeight = if (hi || isResetActive) FontWeight.Bold else FontWeight.Medium,
                                                    maxLines = 1,
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Sync Tab: Speed Ratio Card
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = surface2,
                                border = BorderStroke(1.dp, borderSubtle),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(30.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(surface3),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(Icons.Rounded.Speed, contentDescription = null, tint = silverText, modifier = Modifier.size(16.dp))
                                            }
                                            Text("Subtitle Speed Ratio", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                        val isCustomSpeed = kotlin.math.abs(subSpeedRatio - 1f) > 0.001f
                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(if (isCustomSpeed) Color.White else surface3)
                                                .padding(horizontal = 9.dp, vertical = 3.dp),
                                        ) {
                                            Text(
                                                text = "%.2fx".format(subSpeedRatio),
                                                color = if (isCustomSpeed) inkOnWhite else silverText,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                            )
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth().focusGroup(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        val isCustomSpeed = kotlin.math.abs(subSpeedRatio - 1f) > 0.001f
                                        val speedBtns = listOf(
                                            "-0.05x" to -0.05f,
                                            "1.00x Reset" to null,
                                            "+0.05x" to 0.05f,
                                        )
                                        speedBtns.forEach { (label, delta) ->
                                            val isResetActive = delta == null && isCustomSpeed
                                            var focused by remember { mutableStateOf(false) }
                                            val hi = isTv && focused
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(CircleShape)
                                                    .background(
                                                        when {
                                                            hi -> Color.White
                                                            isResetActive -> Color(0x40FFFFFF)
                                                            else -> surface3
                                                        },
                                                    )
                                                    .onFocusChanged { focused = it.isFocused }
                                                    .clickable {
                                                        adjustSubSpeed(delta, reset = delta == null)
                                                        if (delta == null) sheetToast = "Subtitle speed reset to 1.00x"
                                                    }
                                                    .padding(vertical = 9.dp),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Text(
                                                    text = label,
                                                    color = if (hi) inkOnWhite else Color.White,
                                                    fontSize = 11.sp,
                                                    fontWeight = if (hi || isResetActive) FontWeight.Bold else FontWeight.Medium,
                                                    maxLines = 1,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (sheetToast != null) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .clip(CircleShape)
                                .background(Color.White)
                                .padding(horizontal = 12.dp, vertical = 5.dp),
                        ) {
                            Text(sheetToast.orEmpty(), color = inkOnWhite, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                }
            }
        }
    }

    @Composable
    private fun SlimRangeSlider(
        fraction: Float,
        onFractionChange: (Float) -> Unit,
    ) {
        val density = LocalDensity.current
        var widthPx by remember { mutableFloatStateOf(1f) }
        var sliderFocused by remember { mutableStateOf(false) }
        val clamped = fraction.coerceIn(0f, 1f)
        val thumbSize by animateDpAsState(if (sliderFocused) 16.dp else 12.dp, tween(130), label = "rangeThumb")
        val haloSize by animateDpAsState(if (sliderFocused) 28.dp else 0.dp, tween(130), label = "rangeHalo")

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(30.dp)
                .then(
                    if (isTv) {
                        Modifier
                            .onFocusChanged { sliderFocused = it.isFocused }
                            .onPreviewKeyEvent { ev ->
                                if (ev.type == KeyEventType.KeyDown) {
                                    when (ev.key) {
                                        Key.DirectionLeft -> { onFractionChange((clamped - 0.05f).coerceIn(0f, 1f)); true }
                                        Key.DirectionRight -> { onFractionChange((clamped + 0.05f).coerceIn(0f, 1f)); true }
                                        else -> false
                                    }
                                } else {
                                    false
                                }
                            }
                            .focusable()
                    } else {
                        Modifier
                    },
                )
                .onSizeChanged { widthPx = it.width.toFloat().coerceAtLeast(1f) }
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        onFractionChange((offset.x / widthPx).coerceIn(0f, 1f))
                    }
                }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures { change, _ ->
                        change.consume()
                        onFractionChange((change.position.x / widthPx).coerceIn(0f, 1f))
                    }
                },
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (sliderFocused) 6.dp else 4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (sliderFocused) Color(0x66FFFFFF) else Color(0x38FFFFFF)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(clamped)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(50))
                        .background(Color.White),
                )
            }
            if (haloSize > 0.dp) {
                val haloPx = with(density) { haloSize.toPx() }
                val haloX = ((clamped * widthPx) - haloPx / 2f).coerceIn(0f, (widthPx - haloPx).coerceAtLeast(0f))
                Box(
                    modifier = Modifier
                        .offset { IntOffset(haloX.roundToInt(), 0) }
                        .size(haloSize)
                        .clip(CircleShape)
                        .background(Color(0x42FFFFFF)),
                )
            }
            val thumbPx = with(density) { thumbSize.toPx() }
            val offsetX = ((clamped * widthPx) - thumbPx / 2f).coerceIn(0f, (widthPx - thumbPx).coerceAtLeast(0f))
            Box(
                modifier = Modifier
                    .offset { IntOffset(offsetX.roundToInt(), 0) }
                    .size(thumbSize)
                    .clip(CircleShape)
                    .background(Color.White),
            )
        }
    }
    private fun Modifier.playerGlass(
        shape: Shape,
        tint: Color = Color(0x660E1525),
        borderAlpha: Float = 0.18f,
    ): Modifier = this
        .clip(shape)
        .background(tint)
        .border(0.8.dp, Color.White.copy(alpha = borderAlpha), shape)

    private fun formatTime(sec: Double): String {
        val total = sec.toInt().coerceAtLeast(0)
        val h = total / 3600
        val m = (total % 3600) / 60
        val s = total % 60
        return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%d:%02d".format(m, s)
    }

    companion object {
        fun launch(context: Context, queue: List<MediaItem>, index: Int) {
            PlayerQueue.items = queue
            PlayerQueue.currentIndex = index
            val intent = Intent(context, PlayerActivity::class.java).apply {
                putExtra("queue_index", index)
                putExtra("title", queue.getOrNull(index)?.meta?.displayTitle.orEmpty())
            }
            context.startActivity(intent)
        }
    }
}
