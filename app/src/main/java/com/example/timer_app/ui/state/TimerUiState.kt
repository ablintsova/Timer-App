package com.example.timer_app.ui.state

data class TimerUiState(
    val timerText: String = "00:00:00",
    val inputValue: String = "",
    val wasStarted: Boolean = false,
    val isTimerPaused: Boolean = false
)