package com.example.timer_app.ui.widgets

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.timer_app.R
import com.example.timer_app.utils.UiText

@Composable
fun SecondsInput(
    inputValue: String,
    isTimerRunning: Boolean,
    isStartEnabled: Boolean,
    onInputChange: (String) -> Unit,
    onStartClick: () -> Unit,
    onStopClick: () -> Unit
) {

    Column {
        Text(UiText.StringResource(R.string.enter_seconds).asString())
        Box(Modifier.size(20.dp))
        OutlinedTextField(
            value = inputValue,
            enabled = !isTimerRunning,
            onValueChange = onInputChange,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
            ),
        )
        Spacer(Modifier.height(20.dp))
        Row {
            Button(
                enabled = isStartEnabled,
                onClick = onStartClick
            ) {
                Text(UiText.StringResource(R.string.start).asString())
            }
            Spacer(Modifier.width(20.dp))
            Button(
                enabled = isTimerRunning,
                onClick = onStopClick
            ) {
                Text(UiText.StringResource(R.string.stop).asString())
            }
        }

    }
}

@Preview(showBackground = true)
@Composable
fun SecondsInputPreview() {
    SecondsInput(
        inputValue = "60",
        isTimerRunning = false,
        isStartEnabled = true,
        onInputChange = {},
        onStartClick = {},
        onStopClick = {}
    )
}