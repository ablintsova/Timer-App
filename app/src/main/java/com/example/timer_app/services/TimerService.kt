package com.example.timer_app.services

import android.app.*
import android.content.Intent
import android.os.Build
import android.os.CountDownTimer
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.timer_app.R
import com.example.timer_app.utils.UiText

class TimerService : Service() {
    private var timer: CountDownTimer? = null
    private val CHANNEL_ID = "TimerChannel"
    private val NOTIFICATION_ID = 1

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val seconds = intent?.getLongExtra("SECONDS", 0L) ?: 0L
        val action = intent?.action

        if (action == "STOP") {
            stopTimer()
        } else if (seconds > 0) {
            startForegroundService(seconds)
        }

        return START_NOT_STICKY
    }

    private fun startForegroundService(seconds: Long) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel = NotificationChannel(CHANNEL_ID, "Timer Updates", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)

            val notificationBuilder = getNotificationBuilder()

            timer?.cancel()
            timer = setTimer(seconds, notificationBuilder).start()
        }
    }

    fun getNotificationBuilder(): NotificationCompat.Builder {
        val timerIsOnText = UiText.StringResource(R.string.timer_is_on).asString(this)
        val stopText = UiText.StringResource(R.string.stop).asString(this)

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info) // ОБЯЗАТЕЛЬНО: без иконки уведомления не будет
            .setContentTitle(timerIsOnText)
            .setOnlyAlertOnce(true)
            .setOngoing(true)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, stopText, getStopIntent())
    }

    /** Настройка интента для кнопки Стоп в уведомлении */
    fun getStopIntent(): PendingIntent? {
        val stopIntent = Intent(this, TimerService::class.java).apply { action = "STOP" }
        return PendingIntent.getService(
            this, 0, stopIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    private fun setTimer(seconds: Long, notificationBuilder: NotificationCompat.Builder): CountDownTimer {
        val remainingText = UiText.StringResource(R.string.remaining).asString(this)

        return object : CountDownTimer(seconds * 1000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val remaining = millisUntilFinished / 1000

                TimerRepository.updateTime(remaining)
                val notification = notificationBuilder
                    .setContentText("$remainingText ${formatTime(remaining)}")
                    .build()
                startForeground(NOTIFICATION_ID, notification)
            }

            override fun onFinish() {
                stopTimer()
            }
        }
    }

    private fun stopTimer() {
        timer?.cancel()
        TimerRepository.updateTime(0)
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        fun formatTime(seconds: Long): String {
            val h = seconds / 3600
            val m = (seconds % 3600) / 60
            val s = seconds % 60
            return String.format("%02d:%02d:%02d", h, m, s)
        }
    }
}