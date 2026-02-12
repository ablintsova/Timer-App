package com.example.timer_app.services

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object TimerRepository {
    private val _secondsRemaining = MutableStateFlow(0L)
    val secondsRemaining: StateFlow<Long> = _secondsRemaining.asStateFlow()

    private val _isPaused = MutableStateFlow(false)
    val isPaused: StateFlow<Boolean> = _isPaused.asStateFlow()

    fun updateTime(seconds: Long) {
        _secondsRemaining.value = seconds
    }

    fun updatePauseState(paused: Boolean) {
        _isPaused.value = paused
    }
}