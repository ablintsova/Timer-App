package com.example.timer_app.utils

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Кастомный таймер на корутине
 * Потому что у [android.os.CountDownTimer] нет паузы
 */
class CoroutineTimer(
    private val totalTimeMillis: Long,
    private val intervalMillis: Long
) {
    private var job: Job? = null
    private var remainingTime: Long = totalTimeMillis
    private var isPaused = false

    var onTick: ((Long) -> Unit)? = null
    var onFinish: (() -> Unit)? = null

    fun start(scope: CoroutineScope) {
        job = scope.launch {
            while (remainingTime > 0) {
                if (!isPaused) {
                    delay(intervalMillis)
                    remainingTime -= intervalMillis

                    if (remainingTime >= 0) {
                        onTick?.invoke(remainingTime)
                    }
                } else {
                    // Задержка при паузе, без неё приложение зависнет
                    delay(100)
                }
            }

            if (!isPaused) {
                onFinish?.invoke()
            }
        }
    }

    /** [remainingTime] не изменяем, т.к. пауза учитывается в цикле */
    fun updatePauseStatus(newPauseState: Boolean) {
        isPaused = newPauseState
    }

    fun cancel() {
        job?.cancel()
        job = null
    }
}