package com.griffith.gas.ui.screen

import android.content.Intent
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.griffith.gas.ui.theme.GasTheme

//Display values with designed labels to user
@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label)
        Text(text = value)
    }
}

//Arrange data and display in a column
@Composable
fun SummaryScreen(
    peakSpeed: String,
    distance: String,
    sprints: Int,
    fatiguePoint: String,
    duration: Int,
    average: String,
    steps: Int,
    sprintLog: Int,
    highSpeedRunning: String,
    changeOfDirection: Int,
    playerLoad: Int,
    onBackClick: () -> Unit
) {
    val mins = duration / 60
    val secs = duration % 60
    val durationString = "%02d:%02d".format(mins, secs)
    val context = LocalContext.current
    val message = "Share your session metrics"
    var showConfirm by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf(false) }
    val scroll = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Summary", style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .animateContentSize()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                //placeholders
                InfoRow(label = "Distance", value = distance)
                InfoRow(label = "Duration", value = durationString)
                InfoRow(label = "Peak Speed", value = peakSpeed)
                InfoRow(label = "Average Speed", value = average)
                InfoRow(label = "Fatigue Point", value = fatiguePoint)
                Text(
                    style = MaterialTheme.typography.labelSmall,
                    text = "Estimated drop"
                )
                InfoRow(label = "Sprints Count", value = "$sprints")
                Text(
                    style = MaterialTheme.typography.labelSmall,
                    text = "Above" + thresome + "for 2 seconds or more"
                )
                InfoRow(label = "Steps", value = "$steps")
                if (expanded) {
                    //placeholders
                    Text(
                        style = MaterialTheme.typography.labelSmall,
                        text = "Tap to close it"
                    )
                    InfoRow(label = "Distance on High Speed", value = highSpeedRunning)
                    InfoRow(label = "Changes Of Direction", value = "$changeOfDirection")
                    InfoRow(label = "Player Load", value = "$playerLoad")
                    InfoRow(label = "Sprint Log", value = "$sprintLog")
                } else {
                    Text(
                        style = MaterialTheme.typography.labelSmall,
                        text = "Tap for details"
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "Speed Graph Coming soon")
        }
        //Share button, intent to share data with other apps
        Button(
            onClick = {
                val share = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, message)
                }
                context.startActivity(Intent.createChooser(share, "Share with"))
            },
            modifier = Modifier.fillMaxWidth()
        )
        {
            Icon(imageVector = Icons.Default.Share, contentDescription = "Share icon")
            Spacer(modifier = Modifier.width(8.dp))
            Text("Share")
        }
        Button(
            onClick = { showConfirm = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(imageVector = Icons.Default.Home, contentDescription = "Home Button")
            Spacer(modifier = Modifier.width(8.dp))
            Text("Back Home")
        }
        if (showConfirm) {
            AlertDialog(
                onDismissRequest = { showConfirm = false },
                title = {
                    Text(text = "Confirm Exit")
                },
                text = {
                    Text(text = "Are you sure you want to exit?")
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showConfirm = false
                            onBackClick()
                        }
                    ) {
                        Text(text = "Back Home")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showConfirm = false }
                    ) {
                        Text(text = "Cancel")
                    }
                }
            )
        }
    }
}

//Preview of Summary
@Composable
@Preview(showBackground = true)
fun SummaryScreenPreview() {
    GasTheme {
        SummaryScreen(
            peakSpeed = "0 km/h",
            distance = "0 m",
            sprints = 0,
            fatiguePoint = "00:00",
            duration = 0,
            average = "0 km/h",
            steps = 0,
            sprintLog = 0,
            highSpeedRunning = "0 m",
            changeOfDirection = 0,
            playerLoad = 0,
            onBackClick = { }
        )
    }
}

