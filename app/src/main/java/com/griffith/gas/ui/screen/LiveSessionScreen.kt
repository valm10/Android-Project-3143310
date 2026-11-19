package com.griffith.gas.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.griffith.gas.ui.theme.GasTheme
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

//Shows timer, speed and distance with a pause/start and stop button
@Composable
fun LiveSessionScreen(onFinish: (Int) -> Unit) {
    var seconds by remember { mutableStateOf(0) }
    var running by remember { mutableStateOf(false) }
    //Time Formatting
    val minutes = seconds / 60
    val secs = seconds % 60
    val timeText = "%02d:%02d".format(minutes, secs)
    //Timer Loop
    LaunchedEffect(running) {
        while (running) {
            delay(1000.milliseconds)
            seconds++
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
    ) {
        Text(text = timeText, style = MaterialTheme.typography.displayLarge)
        Text(text = "0 Km/h")
        Text(text = "0 Km")
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            //Start and Stop Buttons
            Button(onClick = { running = !running }) {
                Text(if (running) "Pause" else "Start")
            }
            Button(onClick = {
                running = false
                onFinish(seconds)
            }) {
                Text("Stop")
            }
        }
    }
}

//Preview of LiveSessionScreen
@Preview(showBackground = true)
@Composable
fun LiveSessionScreenPreview() {
    GasTheme { LiveSessionScreen(onFinish = { }) }
}