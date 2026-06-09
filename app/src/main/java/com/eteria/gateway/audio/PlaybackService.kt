package com.eteria.gateway.audio

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.eteria.gateway.MainActivity
import com.eteria.gateway.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import java.util.Locale

/**
 * Servicio en primer plano que mantiene viva la sesión de audio en segundo plano
 * y muestra una notificación persistente con controles (play/pausa y stop) y el
 * tiempo restante. Observa [PlaybackController] para reflejar el estado actual.
 */
class PlaybackService : Service() {

    companion object {
        const val ACTION_START = "com.eteria.gateway.action.START"
        const val ACTION_TOGGLE = "com.eteria.gateway.action.TOGGLE"
        const val ACTION_STOP = "com.eteria.gateway.action.STOP"

        private const val CHANNEL_ID = "eteria_playback"
        private const val NOTIFICATION_ID = 1001
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createChannel()
        // Reflejar cambios de estado en la notificación mientras el servicio vive.
        PlaybackController.state
            .onEach { state ->
                if (state.isActive) {
                    notificationManager().notify(NOTIFICATION_ID, buildNotification(state))
                } else {
                    stopSelfSafely()
                }
            }
            .launchIn(scope)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_TOGGLE -> PlaybackController.togglePlayPause()
            ACTION_STOP -> {
                PlaybackController.stop(applicationContext)
                stopSelfSafely()
            }
            else -> {
                // ACTION_START o arranque inicial: pasar a primer plano de inmediato.
                startForeground(NOTIFICATION_ID, buildNotification(PlaybackController.state.value))
            }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private fun stopSelfSafely() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(true)
        }
        stopSelf()
    }

    private fun buildNotification(state: PlaybackState): Notification {
        val contentIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val toggleIcon = if (state.isPaused) {
            android.R.drawable.ic_media_play
        } else {
            android.R.drawable.ic_media_pause
        }
        val toggleLabel = if (state.isPaused) "Reanudar" else "Pausa"

        val title = state.preset?.name ?: "Sesión"
        val text = buildString {
            append("Batido ")
            append(formatHz(state.preset?.beatHz ?: 0.0))
            append(" · ")
            append(if (state.mode == AudioEngine.Mode.BINAURAL) "Binaural" else "Isocrónico")
            if (state.totalMs > 0) {
                append(" · ")
                append(formatTime(state.remainingMs))
                append(" rest.")
            }
        }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(contentIntent)
            .setOngoing(state.isActive && !state.isPaused)
            .setOnlyAlertOnce(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .addAction(toggleIcon, toggleLabel, servicePendingIntent(ACTION_TOGGLE, 1))
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Detener", servicePendingIntent(ACTION_STOP, 2))
            .setStyle(
                androidx.media.app.NotificationCompat.MediaStyle()
                    .setShowActionsInCompactView(0, 1)
            )
            .build()
    }

    private fun servicePendingIntent(action: String, requestCode: Int): PendingIntent {
        val intent = Intent(this, PlaybackService::class.java).apply { this.action = action }
        return PendingIntent.getService(
            this,
            requestCode,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.notification_channel_desc)
                setShowBadge(false)
            }
            notificationManager().createNotificationChannel(channel)
        }
    }

    private fun notificationManager(): NotificationManager =
        getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    private fun formatHz(hz: Double): String =
        if (hz % 1.0 == 0.0) "${hz.toInt()} Hz" else String.format(Locale.US, "%.2f Hz", hz)

    private fun formatTime(ms: Long): String {
        val totalSec = ms / 1000
        val m = totalSec / 60
        val s = totalSec % 60
        return String.format(Locale.US, "%d:%02d", m, s)
    }
}
