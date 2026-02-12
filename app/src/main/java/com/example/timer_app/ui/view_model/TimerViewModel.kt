package com.example.timer_app.ui.view_model

import android.app.Application
import android.content.Intent
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.timer_app.services.TimerRepository
import com.example.timer_app.services.TimerNotificationsService
import com.example.timer_app.ui.state.TimerUiState
import com.example.timer_app.utils.Constants
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

/** Отвечает за работу с UI */
class TimerViewModel(private val application: Application) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(TimerUiState())

    /** Производное состояние: зависит сразу от [_uiState], от времени и от статуса паузы в репозитории */
    val fullUiState: StateFlow<TimerUiState> = combine(
        _uiState,
        TimerRepository.secondsRemaining,
        TimerRepository.isPaused
    ) { state, seconds, isPaused ->
        state.copy(
            timerText = TimerNotificationsService.formatTime(seconds),
            // Таймер считается запущенным, если секунд > 0 (даже если он на паузе)
            wasStarted = seconds > 0,
            // Передаем статус паузы в UI, чтобы менять иконку
            isTimerPaused = isPaused
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TimerUiState()
    )
    /** Производное состояние: автоматически обновляется при изменении [_uiState] */
    val isStartBtnEnabled: StateFlow<Boolean> = _uiState
        .map { it.inputValue.isNotEmpty() && !it.wasStarted }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun onStartButtonTap() {
        val seconds = _uiState.value.inputValue.toLongOrNull() ?: 0L
        if (seconds <= 0) return

        // Запускаем сервис
        val intent = Intent(application, TimerNotificationsService::class.java).apply {
            // Передаём количество секунд в сервис
            putExtra(Constants.SECONDS_EXTRA_ID, seconds)
            putExtra(Constants.PAUSE_STATUS_EXTRA_ID, fullUiState.value.isTimerPaused)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            application.startForegroundService(intent)
        } else {
            application.startService(intent)
        }
    }

    fun onPauseButtonTap() {
        try {
            val state = fullUiState.value
            if (!state.wasStarted) return

            val intent = Intent(application, TimerNotificationsService::class.java).apply {
                action = Constants.PAUSE
            }

            // Для команд "Пауза"/"Сброс" всегда используем startService
            // startForegroundService нужен только для самого первого холодного запуска
            application.startService(intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun onInputChanged(newValue: String) {
        if (newValue.all { it.isDigit() }) {
            _uiState.update { it.copy(inputValue = newValue) }
        }
    }

    fun onResetButtonTap() {
        val intent = Intent(application, TimerNotificationsService::class.java).apply {
            action = Constants.RESET
        }
        application.startService(intent)
        TimerRepository.updateTime(0)
    }
}