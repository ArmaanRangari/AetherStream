package com.aetherstream.app.tdlib

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.aetherstream.app.AetherApp
import com.aetherstream.app.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class AetherDownloadService : Service() {

    companion object {
        private const val CHANNEL_ID = "aether_stream_downloads"
        private const val NOTIF_ID = 4201
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createChannel()
        val initial = buildNotification("Aether Stream", "Preparing download...", 0, true)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIF_ID, initial, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            startForeground(NOTIF_ID, initial)
        }

        val mgr = AetherApp.instance.downloadManager
        val nm = getSystemService(NotificationManager::class.java)
        scope.launch {
            mgr.records.collectLatest { list ->
                val active = list.firstOrNull { it.status == DownloadStatus.DOWNLOADING }
                val queuedCount = list.count { it.status == DownloadStatus.QUEUED }
                if (active == null && queuedCount == 0) {
                    stopForeground(STOP_FOREGROUND_REMOVE)
                    stopSelf()
                    return@collectLatest
                }
                val title = active?.title ?: "Queued downloads ($queuedCount)"
                val pct = ((active?.progressFraction ?: 0f) * 100f).toInt().coerceIn(0, 100)
                val body = if (active != null) {
                    val dlStr = mgr.formatBytes(active.downloadedBytes)
                    val totStr = if (active.totalBytes > 0L) mgr.formatBytes(active.totalBytes) else "..."
                    val qSuffix = if (queuedCount > 0) " • $queuedCount queued" else ""
                    "$pct% ($dlStr / $totStr)$qSuffix"
                } else {
                    "$queuedCount waiting in queue"
                }
                val notif = buildNotification(title, body, pct, active == null || active.totalBytes <= 0L)
                nm?.notify(NOTIF_ID, notif)
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(
                CHANNEL_ID,
                "Aether Stream Downloads",
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                description = "Background movie download progress"
                setShowBadge(false)
            }
            getSystemService(NotificationManager::class.java)?.createNotificationChannel(ch)
        }
    }

    private fun buildNotification(title: String, text: String, progress: Int, indeterminate: Boolean): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pi = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle(title)
            .setContentText(text)
            .setOnlyAlertOnce(true)
            .setOngoing(true)
            .setContentIntent(pi)
            .setProgress(100, progress, indeterminate)
            .build()
    }
}