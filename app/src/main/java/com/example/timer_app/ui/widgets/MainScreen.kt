package com.example.timer_app.ui.widgets

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.timer_app.ui.view_model.TimerViewModel


@Composable
fun MainScreen(
    viewModel: TimerViewModel = viewModel()
) {
    val uiState by viewModel.fullUiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        SecondsInput(
            inputValue = uiState.inputValue,
            wasStarted = uiState.wasStarted,
            isStartEnabled = viewModel.isStartBtnEnabled.collectAsState().value,
            onInputChange = { viewModel.onInputChanged(it) },
            onStartClick = { viewModel.onStartButtonTap() },
        )

        TimerWidget(
            displayTime = uiState.timerText,
            wasStarted = uiState.wasStarted,
            isPaused = uiState.isTimerPaused,
            onPauseClick = { viewModel.onPauseButtonTap() },
            onResetClick = { viewModel.onResetButtonTap() },
        )
    }
}





