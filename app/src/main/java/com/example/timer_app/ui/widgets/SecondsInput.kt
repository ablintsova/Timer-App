package com.example.timer_app.ui.widgets

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.unit.sp
import com.example.timer_app.R
import com.example.timer_app.utils.UiText

@Composable
fun SecondsInput(
    inputValue: String,
    wasStarted: Boolean,
    isStartEnabled: Boolean,
    onInputChange: (String) -> Unit,
    onStartClick: () -> Unit,
) {

    Column {
        Text(
            text = UiText.StringResource(R.string.enter_seconds).asString(),
            fontSize = 18.sp
        )
        Spacer(Modifier.height(20.dp))
        Row {
            OutlinedTextField(
                modifier = Modifier.width(200.dp),
                value = inputValue,
                enabled = !wasStarted,
                onValueChange = onInputChange,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                ),
            )
            Spacer(Modifier.width(20.dp))
            Button(
                modifier = Modifier
                    .width(100.dp)
                    .height(50.dp),
                enabled = isStartEnabled && !wasStarted,
                onClick = onStartClick
            ) {
                Text(UiText.StringResource(R.string.start).asString())
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SecondsInputPreview() {
    SecondsInput(
        inputValue = "60",
        wasStarted = false,
        isStartEnabled = true,
        onInputChange = {},
        onStartClick = {},
    )
}