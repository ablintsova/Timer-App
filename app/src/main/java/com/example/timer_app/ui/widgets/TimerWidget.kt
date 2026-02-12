package com.example.timer_app.ui.widgets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.timer_app.R
import com.example.timer_app.utils.UiText

@Composable
fun TimerWidget(
    displayTime: String,
    wasStarted: Boolean,
    isPaused: Boolean,
    onPauseClick: () -> Unit,
    onResetClick: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally

    ) {
        Text(
            text = displayTime,
            fontSize = 48.sp
        )
        Column {
            Spacer(Modifier.height(100.dp))
            Button(
                modifier = Modifier.width(200.dp).height(50.dp),
                enabled = wasStarted,
                onClick = onPauseClick
            ) {
                val res = if (isPaused) R.string.resume else R.string.pause
                Text(UiText.StringResource(res).asString())
            }
            Spacer(Modifier.height(20.dp))
            Button(
                modifier = Modifier.width(200.dp).height(50.dp),
                enabled = wasStarted,
                onClick = onResetClick
            ) {
                Text(UiText.StringResource(R.string.reset).asString())
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TimerWidgetPreview() {
    TimerWidget(
        "00:01:30",
        wasStarted = false,
        isPaused = false,
        onResetClick = {},
        onPauseClick = {}
    )
}