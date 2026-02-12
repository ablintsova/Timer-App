package com.example.timer_app.services

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.lifecycleScope
import com.example.timer_app.R
import com.example.timer_app.utils.Constants
import com.example.timer_app.utils.CoroutineTimer
import com.example.timer_app.utils.UiText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Сервис для работы с уведомлениями */
class TimerNotificationsService : LifecycleService() {
    private var timer: CoroutineTimer? = null
    private val CHANNEL_ID = "TimerChannel"
    private val NOTIFICATION_ID = 1

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)

        val action = intent?.action

        when (action) {
            Constants.PAUSE -> updatePauseStatus(this)
            Constants.RESET -> resetTimer()
            else -> {
                val seconds = intent?.getLongExtra(Constants.SECONDS_EXTRA_ID, 0L) ?: 0L
                val pauseStatus = intent?.getBooleanExtra(Constants.PAUSE_STATUS_EXTRA_ID, false) ?: false

                TimerRepository.updatePauseState(pauseStatus)
                startForegroundService(seconds)
            }
        }

        return START_NOT_STICKY
    }

    private fun startForegroundService(seconds: Long) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel = NotificationChannel(CHANNEL_ID, "Timer Updates", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
        val notification = getNotificationBuilder().build()
        startForeground(NOTIFICATION_ID, notification)

        timer?.cancel()
        setTimer(seconds)
        timer?.start(lifecycleScope)

    }

    fun getNotificationBuilder(): NotificationCompat.Builder {
        val timerIsOnText = UiText.StringResource(R.string.timer_is_on).asString(this)
        val resetText = UiText.StringResource(R.string.reset).asString(this)

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm) // ОБЯЗАТЕЛЬНО: без иконки уведомления не будет
            .setContentTitle(timerIsOnText).setOnlyAlertOnce(true).setOngoing(true).addAction(createPauseResumeAction())
            .addAction(android.R.drawable.ic_menu_rotate, resetText, getResetIntent())
    }

    private fun createPauseResumeAction(): NotificationCompat.Action {
        val isPaused = TimerRepository.isPaused.value // Берем факт из репозитория
        val pauseText = UiText.StringResource(R.string.pause).asString(this)
        val resumeText = UiText.StringResource(R.string.resume).asString(this)
        val icon = if (isPaused) android.R.drawable.ic_media_play else android.R.drawable.ic_media_pause
        val text = if (isPaused) resumeText else pauseText

        return NotificationCompat.Action.Builder(
            icon,
            text,
            getPauseIntent(),
        ).build()
    }

    /** Настройка интента для кнопки Сброс в уведомлении */
    fun getResetIntent(): PendingIntent? {
        val resetIntent = Intent(this, TimerNotificationsService::class.java).apply { action = Constants.RESET }
        return PendingIntent.getService(
            this, 0, resetIntent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    /** Настройка интента для кнопки Пауза/Продолжить в уведомлении */
    fun getPauseIntent(): PendingIntent? {
        val pauseIntent = Intent(this, TimerNotificationsService::class.java).apply { action = Constants.PAUSE }
        return PendingIntent.getService(
            this, 1, pauseIntent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    private fun setTimer(seconds: Long) {
        val remainingText = UiText.StringResource(R.string.remaining).asString(this)

        timer = CoroutineTimer(seconds * 1000, 1000)
        timer?.onTick = { millisUntilFinished ->
            val remaining = millisUntilFinished / 1000
            TimerRepository.updateTime(remaining)

            val notification = getNotificationBuilder().setContentText("$remainingText ${formatTime(remaining)}").build()
            // Для обновления текста без вибрации/звука
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.notify(NOTIFICATION_ID, notification)
        }

        timer?.onFinish = {
            resetTimer()
        }
    }

    private fun updatePauseStatus(context: Context) {
        lifecycleScope.launch(Dispatchers.Main) {
            try {
                val newPauseState = !TimerRepository.isPaused.value

                // Это как перенос тяжелых вычислений в отдельный Isolate в Dart
                withContext(Dispatchers.Default) {
                    timer?.updatePauseStatus(newPauseState)
                    TimerRepository.updatePauseState(newPauseState)

                    // На паузе нужно зафиксировать текст, так как onTick больше не вызовется
                    val remainingText = UiText.StringResource(R.string.remaining).asString(context)
                    val notification =
                        getNotificationBuilder().setContentText("$remainingText ${formatTime(TimerRepository.secondsRemaining.value)}")
                            .build()

                    val notificationManager = getSystemService(NotificationManager::class.java)
                    notificationManager.notify(NOTIFICATION_ID, notification)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun resetTimer() {
        lifecycleScope.launch {
            timer?.cancel()
            TimerRepository.updateTime(0)
            TimerRepository.updatePauseState(false) // Сбрасываем статус паузы

            // Убираем статус Foreground (уведомление станет обычным)
            stopForeground(STOP_FOREGROUND_REMOVE)

            // Явно удаляем уведомление по ID
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.cancel(NOTIFICATION_ID)

            // Останавливаем сервис
            stopSelf()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        lifecycleScope.cancel()
    }

    companion object {
        fun formatTime(seconds: Long): String {
            val h = seconds / 3600
            val m = (seconds % 3600) / 60
            val s = seconds % 60
            return String.format("%02d:%02d:%02d", h, m, s)
        }
    }
}