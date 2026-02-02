package com.example.timer_app.ui.view_model

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.timer_app.services.TimerRepository
import com.example.timer_app.services.TimerService
import com.example.timer_app.ui.state.TimerUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

class TimerViewModel(private val application: Application) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(TimerUiState())

    /** Производное состояние: зависит сразу и от [_uiState], и от [TimerRepository]*/
    val fullUiState: StateFlow<TimerUiState> = combine(
        _uiState,
        TimerRepository.secondsRemaining
    ) { state, seconds ->
        state.copy(
            timerText = TimerService.formatTime(seconds),
            isTimerRunning = seconds > 0
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TimerUiState())

    /** Производное состояние: автоматически обновляется при изменении [_uiState] */
    val isStartBtnEnabled: StateFlow<Boolean> = _uiState
        .map { it.inputValue.isNotEmpty() && !it.isTimerRunning }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun onStartButtonTap() {
        val seconds = _uiState.value.inputValue.toLongOrNull() ?: 0L
        if (seconds <= 0) return

        // Запускаем сервис
        val intent = Intent(application, TimerService::class.java).apply {
            putExtra("SECONDS", seconds)
        }
        application.startForegroundService(intent)
    }

    fun onInputChanged(newValue: String) {
        if (newValue.all { it.isDigit() }) {
            _uiState.update { it.copy(inputValue = newValue) }
        }
    }

    fun onStopButtonTap() {
        val intent = Intent(application, TimerService::class.java).apply {
            action = "STOP"
        }
        application.startService(intent)
        TimerRepository.updateTime(0)
    }
}