package com.example.timer_app.services

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

object TimerRepository {
    private val _secondsRemaining = MutableStateFlow(0L)
    val secondsRemaining = _secondsRemaining.asStateFlow()

    fun updateTime(seconds: Long) {
        _secondsRemaining.value = seconds
    }
}