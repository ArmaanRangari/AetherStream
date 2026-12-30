package com.aetherstream.app.ui

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aetherstream.app.BuildConfig
import com.aetherstream.app.update.AppUpdater
import com.aetherstream.app.update.UpdateInfo
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun UpdateDialog(
    info: UpdateInfo,
    onDismiss: () -> Unit,
) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var progress by remember { mutableFloatStateOf(0f) }
    var isDownloading by remember { mutableStateOf(false) }
    var downloadedApk by remember { mutableStateOf<File?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = { if (!isDownloading) onDismiss() },
        containerColor = Palette.CardElevated,
        shape = RoundedCornerShape(22.dp),
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Update Available", color = Palette.Text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(
                    "v${BuildConfig.VERSION_NAME} -> ${info.tagName} (${info.apkName})",
                    color = Palette.Muted,
                    fontSize = 12.sp,
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (info.notes.isNotBlank()) {
                    Text(info.notes.take(800), color = Palette.Text, fontSize = 12.5.sp)
                }
                if (isDownloading) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth(),
                        color = Palette.PillWhite,
                        trackColor = Palette.Card,
                    )
                    Text("Downloading... ${(progress * 100).toInt()}%", color = Palette.Muted, fontSize = 12.sp)
                }
                if (errorMsg != null) {
                    Text(errorMsg.orEmpty(), color = Color(0xFFFCA5A5), fontSize = 12.sp)
                }
            }
        },
        dismissButton = {
            TextButton(enabled = !isDownloading, onClick = onDismiss) {
                Text("Later", color = Palette.Muted)
            }
        },
        confirmButton = {
            Button(
                enabled = !isDownloading,
                colors = ButtonDefaults.buttonColors(containerColor = Palette.PillWhite),
                shape = RoundedCornerShape(16.dp),
                onClick = {
                    val ready = downloadedApk
                    if (ready != null && ready.exists()) {
                        val launched = AppUpdater.installApk(ctx, ready)
                        if (!launched) {
                            Toast.makeText(ctx, "Allow 'Install unknown apps', then tap Install again", Toast.LENGTH_LONG).show()
                        }
                        return@Button
                    }
                    scope.launch {
                        isDownloading = true
                        errorMsg = null
                        progress = 0f
                        val res = AppUpdater.downloadApk(ctx, info) { p -> progress = p }
                        isDownloading = false
                        res.onSuccess { file ->
                            downloadedApk = file
                            val launched = AppUpdater.installApk(ctx, file)
                            if (!launched) {
                                Toast.makeText(ctx, "Allow 'Install unknown apps', then tap Install again", Toast.LENGTH_LONG).show()
                            }
                        }.onFailure { e ->
                            errorMsg = e.message ?: "Download failed"
                        }
                    }
                },
            ) {
                Text(
                    if (downloadedApk != null) "Install APK" else "Update Now",
                    color = Palette.PillDarkText,
                    fontWeight = FontWeight.Bold,
                )
            }
        },
    )
}

@Composable
fun AutoUpdatePrompt() {
    var available by remember { mutableStateOf<UpdateInfo?>(null) }

    LaunchedEffect(Unit) {
        if (AppUpdater.autoCheckDone) return@LaunchedEffect
        AppUpdater.autoCheckDone = true
        AppUpdater.checkLatestRelease().onSuccess { info ->
            if (info != null) available = info
        }
    }

    val info = available ?: return
    UpdateDialog(info = info, onDismiss = { available = null })
}

class UpdateCheckerHandle(
    val subtitle: String,
    val checkNow: () -> Unit,
)

@Composable
fun rememberUpdateChecker(): UpdateCheckerHandle {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var isChecking by remember { mutableStateOf(false) }
    var available by remember { mutableStateOf<UpdateInfo?>(null) }

    available?.let { info ->
        UpdateDialog(info = info, onDismiss = { available = null })
    }

    return UpdateCheckerHandle(
        subtitle = if (isChecking) "Checking..." else "v${BuildConfig.VERSION_NAME}",
        checkNow = {
            if (isChecking) return@UpdateCheckerHandle
            scope.launch {
                isChecking = true
                val res = AppUpdater.checkLatestRelease()
                isChecking = false
                res.onSuccess { found ->
                    if (found != null) {
                        available = found
                    } else {
                        Toast.makeText(ctx, "You're on the latest version (v${BuildConfig.VERSION_NAME})", Toast.LENGTH_SHORT).show()
                    }
                }.onFailure { e ->
                    Toast.makeText(ctx, "Update check failed: ${e.message ?: "Network error"}", Toast.LENGTH_SHORT).show()
                }
            }
        },
    )
}