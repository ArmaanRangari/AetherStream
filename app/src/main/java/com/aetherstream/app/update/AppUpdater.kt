package com.aetherstream.app.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.aetherstream.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream

@Serializable
data class GitHubAsset(
    val name: String = "",
    @SerialName("browser_download_url") val downloadUrl: String = "",
    val size: Long = 0L,
)

@Serializable
data class GitHubRelease(
    @SerialName("tag_name") val tagName: String = "",
    val name: String = "",
    val body: String = "",
    @SerialName("html_url") val htmlUrl: String = "",
    val assets: List<GitHubAsset> = emptyList(),
)

data class UpdateInfo(
    val version: String,
    val tagName: String,
    val notes: String,
    val apkUrl: String,
    val apkName: String,
    val apkSizeBytes: Long,
    val releaseUrl: String,
)

object AppUpdater {
    private const val LATEST_RELEASE_API = "https://api.github.com/repos/ArmaanRangari/AetherStream/releases/latest"
    private val http = OkHttpClient()
    private val json = Json { ignoreUnknownKeys = true; coerceInputValues = true }

    @Volatile
    var autoCheckDone: Boolean = false

    suspend fun checkLatestRelease(currentVersion: String = BuildConfig.VERSION_NAME): Result<UpdateInfo?> =
        withContext(Dispatchers.IO) {
            runCatching {
                val req = Request.Builder()
                    .url(LATEST_RELEASE_API)
                    .header("Accept", "application/vnd.github+json")
                    .header("User-Agent", "AetherStream-Android/$currentVersion")
                    .build()
                val body = http.newCall(req).execute().use { resp ->
                    if (resp.code == 404) return@runCatching null
                    if (!resp.isSuccessful) error("GitHub API HTTP ${resp.code}")
                    resp.body?.string().orEmpty()
                }
                val release = json.decodeFromString<GitHubRelease>(body)
                val remoteVer = release.tagName.trim().removePrefix("v").removePrefix("V")
                if (remoteVer.isBlank() || !isNewer(remoteVer, currentVersion)) return@runCatching null
                val asset = pickBestApk(release.assets) ?: return@runCatching null
                UpdateInfo(
                    version = remoteVer,
                    tagName = release.tagName.trim(),
                    notes = release.body.trim(),
                    apkUrl = asset.downloadUrl,
                    apkName = asset.name,
                    apkSizeBytes = asset.size,
                    releaseUrl = release.htmlUrl,
                )
            }
        }

    suspend fun downloadApk(
        context: Context,
        info: UpdateInfo,
        onProgress: (Float) -> Unit,
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.cacheDir, "updates").apply { mkdirs() }
            dir.listFiles()?.forEach { old -> if (old.name != info.apkName) old.delete() }
            val outFile = File(dir, info.apkName)
            val tmpFile = File(dir, "${info.apkName}.part")

            val req = Request.Builder()
                .url(info.apkUrl)
                .header("User-Agent", "AetherStream-Android")
                .build()
            http.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) error("Download failed (HTTP ${resp.code})")
                val respBody = resp.body ?: error("Empty APK response")
                val total = respBody.contentLength().takeIf { it > 0 } ?: info.apkSizeBytes
                respBody.byteStream().use { input ->
                    FileOutputStream(tmpFile).use { output ->
                        val buf = ByteArray(16 * 1024)
                        var copied = 0L
                        var lastPct = -1
                        while (true) {
                            val read = input.read(buf)
                            if (read <= 0) break
                            output.write(buf, 0, read)
                            copied += read
                            if (total > 0) {
                                val pct = ((copied * 100) / total).toInt().coerceIn(0, 100)
                                if (pct != lastPct) {
                                    lastPct = pct
                                    onProgress(pct / 100f)
                                }
                            }
                        }
                    }
                }
            }
            if (outFile.exists()) outFile.delete()
            if (!tmpFile.renameTo(outFile)) {
                tmpFile.copyTo(outFile, overwrite = true)
                tmpFile.delete()
            }
            onProgress(1f)
            outFile
        }
    }

    /** Returns true if installer intent was launched, false if user was sent to Unknown Sources settings. */
    fun installApk(context: Context, apkFile: File): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !context.packageManager.canRequestPackageInstalls()) {
            val permIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}"),
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(permIntent)
            return false
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", apkFile)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        return true
    }

    private fun pickBestApk(assets: List<GitHubAsset>): GitHubAsset? {
        val apks = assets.filter { it.name.endsWith(".apk", ignoreCase = true) }
        if (apks.isEmpty()) return null
        val abis = Build.SUPPORTED_ABIS.map { it.lowercase() }
        for (abi in abis) {
            apks.firstOrNull { it.name.lowercase().contains(abi) }?.let { return it }
        }
        return apks.firstOrNull { it.name.lowercase().contains("universal") } ?: apks.first()
    }

    fun isNewer(remote: String, local: String): Boolean {
        val r = remote.split(".", "-", "+").mapNotNull { it.toIntOrNull() }
        val l = local.split(".", "-", "+").mapNotNull { it.toIntOrNull() }
        val max = maxOf(r.size, l.size)
        for (i in 0 until max) {
            val rv = r.getOrElse(i) { 0 }
            val lv = l.getOrElse(i) { 0 }
            if (rv != lv) return rv > lv
        }
        return false
    }
}