package com.zakir786lrk.etfileexplorer.core.storage

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.zakir786lrk.etfileexplorer.MainActivity
import com.zakir786lrk.etfileexplorer.R
import com.zakir786lrk.etfileexplorer.core.model.ConflictAction
import com.zakir786lrk.etfileexplorer.core.model.TransferProgress
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Foreground data-sync service so large copy/move operations stay alive when leaving the app,
 * with live notification progress and a Cancel action.
 */
class FileTransferService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var activeJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        ensureChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_CANCEL -> {
                activeJob?.cancel()
                _progress.value = null
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_TRANSFER -> {
                val sources = intent.getStringArrayListExtra(EXTRA_SOURCES) ?: return START_NOT_STICKY
                val dest = intent.getStringExtra(EXTRA_DEST) ?: return START_NOT_STICKY
                val move = intent.getBooleanExtra(EXTRA_MOVE, false)
                val conflictName = intent.getStringExtra(EXTRA_CONFLICT) ?: ConflictAction.RENAME.name
                val conflict = runCatching { ConflictAction.valueOf(conflictName) }.getOrDefault(ConflictAction.RENAME)

                startForegroundSafe(buildNotification(if (move) "Moving…" else "Copying…", "Preparing…", 0, true))

                activeJob?.cancel()
                activeJob = serviceScope.launch {
                    val engine = StorageEngine(applicationContext)
                    val res = engine.copyOrMove(
                        sourcePaths = sources,
                        destDirPath = dest,
                        move = move,
                        conflictAction = conflict,
                        onProgress = { prog ->
                            _progress.value = prog
                            val pct = if (prog.totalBytes > 0L) {
                                ((prog.processedBytes * 100L) / prog.totalBytes).toInt().coerceIn(0, 100)
                            } else 0
                            notifyProgress("${prog.title} (${prog.processedItems}/${prog.totalItems})", prog.currentFile, pct)
                        }
                    )
                    _progress.value = null
                    val label = if (move) "Move" else "Copy"
                    val summary = res.fold(
                        onSuccess = { "$label completed ($it item(s))" },
                        onFailure = { "$label failed: ${it.message ?: "unknown error"}" }
                    )
                    _lastResult.value = TransferResultEvent(
                        message = summary,
                        timestamp = System.currentTimeMillis(),
                        success = res.isSuccess
                    )
                    notifyDone(summary)
                    stopForeground(STOP_FOREGROUND_DETACH)
                    stopSelf()
                }
            }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    private fun startForegroundSafe(notification: android.app.Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIF_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            startForeground(NOTIF_ID, notification)
        }
    }

    private fun ensureChannel() {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(CHANNEL_ID, "File transfers", NotificationManager.IMPORTANCE_LOW).apply {
            description = "Progress notifications for copy and move operations"
        }
        nm.createNotificationChannel(channel)
    }

    private fun buildNotification(title: String, text: String, percent: Int, indeterminate: Boolean): android.app.Notification {
        val openIntent = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val cancelIntent = PendingIntent.getService(
            this, 1, Intent(this, FileTransferService::class.java).apply { action = ACTION_CANCEL },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(openIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setProgress(100, percent, indeterminate)
            .addAction(0, "Cancel", cancelIntent)
            .build()
    }

    private fun notifyProgress(title: String, text: String, percent: Int) {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIF_ID, buildNotification(title, text, percent, percent == 0))
    }

    private fun notifyDone(summary: String) {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val openIntent = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val n = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("ET File Explorer")
            .setContentText(summary)
            .setContentIntent(openIntent)
            .setAutoCancel(true)
            .build()
        nm.notify(NOTIF_DONE_ID, n)
    }

    data class TransferResultEvent(val message: String, val timestamp: Long, val success: Boolean)

    companion object {
        const val CHANNEL_ID = "et_transfers"
        private const val NOTIF_ID = 4101
        private const val NOTIF_DONE_ID = 4102
        const val ACTION_TRANSFER = "com.zakir786lrk.etfileexplorer.ACTION_TRANSFER"
        const val ACTION_CANCEL = "com.zakir786lrk.etfileexplorer.ACTION_CANCEL"
        const val EXTRA_SOURCES = "sources"
        const val EXTRA_DEST = "dest"
        const val EXTRA_MOVE = "move"
        const val EXTRA_CONFLICT = "conflict"

        private val _progress = MutableStateFlow<TransferProgress?>(null)
        val progress: StateFlow<TransferProgress?> = _progress.asStateFlow()

        private val _lastResult = MutableStateFlow<TransferResultEvent?>(null)
        val lastResult: StateFlow<TransferResultEvent?> = _lastResult.asStateFlow()

        fun start(context: Context, sources: List<String>, dest: String, move: Boolean, conflict: ConflictAction) {
            val intent = Intent(context, FileTransferService::class.java).apply {
                action = ACTION_TRANSFER
                putStringArrayListExtra(EXTRA_SOURCES, ArrayList(sources))
                putExtra(EXTRA_DEST, dest)
                putExtra(EXTRA_MOVE, move)
                putExtra(EXTRA_CONFLICT, conflict.name)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun cancel(context: Context) {
            val intent = Intent(context, FileTransferService::class.java).apply { action = ACTION_CANCEL }
            context.startService(intent)
        }
    }
}
