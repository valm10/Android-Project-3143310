package com.griffith.gas.ui.screen

import android.R.attr.onClick
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
    var showStopDialog by remember { mutableStateOf(false) }
    val statusColor by animateColorAsState(
        targetValue = when {
                showStopDialog -> MaterialTheme.colorScheme.error
                running -> MaterialTheme.colorScheme.primary
                seconds > 0 -> MaterialTheme.colorScheme.tertiary
                else -> MaterialTheme.colorScheme.onBackground
        },
        label = "status colour"
    )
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
        Text(text = timeText, color = statusColor, style = MaterialTheme.typography.displayLarge)
        Text(text = "0 Km/h")
        Text(text = "0 Km")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            //Start and Stop Buttons
            Button(
                modifier = Modifier.weight(1f),
                onClick = { running = !running }) {
                if (running) {
                    Icon(imageVector = Icons.Default.Pause, contentDescription = "Pause icon")
                } else {
                    Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Play icon")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (running) "Pause" else "Start")
            }
            Button(
                modifier = Modifier.weight(1f),
                onClick = {
                running = false
                showStopDialog = true
            }) {
                Icon(imageVector = Icons.Default.Stop, contentDescription = "Stop icon")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Stop")
            }
        }
        if (showStopDialog) {
            AlertDialog(
                onDismissRequest = { showStopDialog = false },
                title = {
                    Text(text = "Stop Session")
                },
                text = {
                    Text(text = "End session?")
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showStopDialog = false
                            onFinish(seconds)
                        }
                    ) {
                        Text(text = "End")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showStopDialog = false }
                    ) {
                        Text(text = "Cancel")
                    }
                }
            )
        }
    }
}

//Preview of LiveSessionScreen
@Preview(showBackground = true)
@Composable
fun LiveSessionScreenPreview() {
    GasTheme { LiveSessionScreen(onFinish = { }) }
}