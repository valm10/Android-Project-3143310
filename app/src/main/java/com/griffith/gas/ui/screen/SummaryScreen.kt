package com.griffith.gas.ui.screen

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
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
    samples: List<Sample>,
    highSpeedThreshold: Int,
    peakSpeed: String,
    distance: String,
    sprints: Int,
    fatiguePoint: String,
    duration: Int,
    average: String,
    steps: Int,
    highSpeedRunning: String,
    changeOfDirection: Int,
    onBackClick: () -> Unit
) {
    // Convert the duration from total seconds into minutes and remaining seconds.
    val mins = duration / 60
    val secs = duration % 60
    val durationString = "%02d:%02d".format(mins, secs)
    val context = LocalContext.current
    val message = "Share your session metrics"
    var showConfirm by remember { mutableStateOf(false) }
    val scroll = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Screen heading at the top
        Text(
            text = "Summary", style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        // Distance, Duration and Average Speed cards
        HighlightFirst(distance = distance, durationText = durationString, average = average)
        // peak, Fatigue Point (Amber Colour) Grids
        HighlightSecond(peakSpeed = peakSpeed, fatiguePoint = fatiguePoint)
        // Sprints, High Speed Running, Steps, Direction Changes grids
        // Canvas Speed Graph
        SpeedGraphCard(samples = samples, highSpeedThreshold = highSpeedThreshold)
        StatsGrid(
            sprints = sprints,
            highSpeedRunning = highSpeedRunning,
            steps = steps,
            changeOfDirection = changeOfDirection
        )
        //Share button, intent to share data with other apps and Back home button
        SummaryButtons(
            onShareClick = {
                val share = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, message)
                }
                context.startActivity(Intent.createChooser(share, "Share with"))
            },
            onBackClick = { showConfirm = true }
        )
        // Only create the dialog when the user has requested to leave the summary screen.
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

// Card containing the three most important metrics: total distance, duration, and average speed.
@Composable
private fun HighlightFirst(distance: String, durationText: String, average: String) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Total distance as the primary value in this card.
            Text(
                "Total distance",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium
            )
            Text(
                text = distance,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.displayMedium,
                modifier = Modifier.fillMaxWidth(),
            )
            // Place duration and average speed side by side, giving each tile equal width.
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                StatTile(
                    label = "Duration",
                    value = durationText,
                    modifier = Modifier.weight(0.5f)
                )
                StatTile(
                    label = "Avg Speed",
                    value = average,
                    modifier = Modifier.weight(0.5f)
                )
            }
        }
    }
}

// Display peak speed and fatigue point in statistic tiles.
@Composable
private fun HighlightSecond(peakSpeed: String, fatiguePoint: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        StatTile(
            label = "Peak Speed",
            value = peakSpeed,
            modifier = Modifier.weight(1f)
        )
        StatTile(
            label = "Fatigue Point",
            value = fatiguePoint,
            valueColor = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.weight(1f)
        )
    }
}

// Card draws recorded speed samples and the high speed threshold line.
@Composable
private fun SpeedGraphCard(samples: List<Sample>, highSpeedThreshold: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Speed over time", fontWeight = FontWeight.Bold)
            val lineColor = MaterialTheme.colorScheme.primary
            val thresholdColor = MaterialTheme.colorScheme.tertiary
            val gridColor = MaterialTheme.colorScheme.outline
            // Drawing area for the speed graph using Canvas.
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
            ) {
                // Graph needs at least 2 samples
                if (samples.size < 2) return@Canvas
                // Drawn three horizontal guide lines
                repeat(3) { n ->
                    val gy = size.height * (n + 1) / 4
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, gy),
                        end = Offset(size.height, gy),
                        strokeWidth = 1f
                    )
                }
                // Convert the threshold from kilometres per hour to metres per second.
                val thresholdMs = highSpeedThreshold / 3.6f
                // Highest recorded speed as the graph scale
                val maxSpeedMs = samples.maxOf { it.speedMs }.coerceAtLeast(thresholdMs)
                // Samples index to an x and its speed to y.
                val path = Path()
                samples.forEachIndexed { i, sample ->
                    val x = size.width * i / (samples.size - 1)
                    val y = size.height - (sample.speedMs / maxSpeedMs) * size.height
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                // // Calculate the position of the high speed threshold.
                val h = size.height - (thresholdMs / maxSpeedMs) * size.height
                // Draw the threshold line horizontally
                drawLine(
                    color = thresholdColor,
                    start = Offset(0f, h),
                    end = Offset(size.width, h),
                    strokeWidth = 2f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
                )
                // Draw the speed values as a continuous line over the graph.
                drawPath(
                    path,
                    color = lineColor,
                    style = Stroke(width = 4f)
                )
            }
        }
    }
}

// Arrange sprint, high speed distance, step, and direction change metrics in a row grid. (Reuse StatTile)
@Composable
private fun StatsGrid(sprints: Int, highSpeedRunning: String, steps: Int, changeOfDirection: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            StatTile(
                label = "Sprints",
                value = "$sprints",
                modifier = Modifier.weight(1f)
            )
            StatTile(
                label = "High speed distance",
                value = highSpeedRunning,
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            StatTile(
                label = "Steps",
                value = "$steps",
                modifier = Modifier.weight(1f)
            )
            StatTile(
                label = "Direction changes",
                value = "$changeOfDirection",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

// Share and Back Home buttons
@Composable
private fun SummaryButtons(onShareClick: () -> Unit, onBackClick: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        //Share button, intent to share data with other apps
        Button(
            onClick = onShareClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(18.dp)
        )
        {
            Icon(imageVector = Icons.Default.Share, contentDescription = "Share icon")
            Spacer(modifier = Modifier.width(8.dp))
            Text("Share")
        }
        // Back Home action handled by main function
        OutlinedButton(
            onClick = onBackClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onBackground)
        ) {
            Icon(imageVector = Icons.Default.Home, contentDescription = "Home Button")
            Spacer(modifier = Modifier.width(8.dp))
            Text("Back Home")
        }
    }
}


//Preview of Summary
@Composable
@Preview(showBackground = true)
fun SummaryScreenPreview() {
    GasTheme {
        SummaryScreen(
            samples = List(60) { Sample(it, (it % 20).toFloat(), it * 3f) },
            highSpeedThreshold = 20,
            peakSpeed = "0 km/h",
            distance = "0 m",
            sprints = 0,
            fatiguePoint = "00:00",
            duration = 0,
            average = "0 km/h",
            steps = 0,
            highSpeedRunning = "0 m",
            changeOfDirection = 0,
            onBackClick = { }
        )
    }
}

