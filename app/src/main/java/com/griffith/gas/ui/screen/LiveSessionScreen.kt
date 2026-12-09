package com.griffith.gas.ui.screen

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Location
import android.os.Build
import android.os.Looper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.griffith.gas.ui.theme.GasTheme
import kotlinx.coroutines.delay
import kotlin.math.sqrt
import kotlin.time.Duration.Companion.milliseconds

// Records a session with a timer, GPS speed and distance, steps and direction changes
@Composable
fun LiveSessionScreen(
    sessionViewModel: SessionViewModel,
    onFinish: (Int, Float, Float) -> Unit
) {
    // SETUP

    // Clear any data left over from a previous session.
    LaunchedEffect(Unit) { sessionViewModel.reset() }

    val context = LocalContext.current
    // High speed threshold from Settings
    val highSpeedThreshold = remember {
        context.getSharedPreferences("gas_settings", Context.MODE_PRIVATE).getInt("threshold", 20)
    }
    val useMph = remember {
        context.getSharedPreferences("gas_settings", Context.MODE_PRIVATE).getBoolean("useMph", false)
    }

    // Phone's sensor service.
    val sensorManager =
        remember { context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager }
    // SESSION STATE
    var seconds by remember { mutableIntStateOf(0) }            // elapsed time
    var running by remember { mutableStateOf(false) }           // true = recording
    var showStopDialog by remember { mutableStateOf(false) }    // "End session?" dialog

    // Timer colour:
    //   red   -> stop dialog is open
    //   green -> running
    //   amber -> paused (session has started)
    //   white(default) -> not started yet
    val statusColor by animateColorAsState(
        targetValue = when {
            showStopDialog -> MaterialTheme.colorScheme.error
            running -> MaterialTheme.colorScheme.primary
            seconds > 0 -> MaterialTheme.colorScheme.tertiary
            else -> MaterialTheme.colorScheme.onBackground
        },
        label = "status colour"
    )
    // Format the timer as "MM:SS".
    val minutes = seconds / 60
    val secs = seconds % 60
    val timeText = "%02d:%02d".format(minutes, secs)
    //  PERMISSIONS
    // ACTIVITY_RECOGNITION (needed for the step counter)
    val neededPermissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACTIVITY_RECOGNITION)
    } else {
        arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    // Shows the system permission popup. Starts the session if location was granted.
    val permissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { results ->
            if (results[Manifest.permission.ACCESS_FINE_LOCATION] == true) {
                running = true
            }
        }
    //  GPS: speed, peak speed, distance
    val client = remember { LocationServices.getFusedLocationProviderClient(context) }
    var speedMs by remember { mutableFloatStateOf(0f) }     // current speed (m/s)
    var distanceM by remember { mutableFloatStateOf(0f) }   // total distance (m)
    var peakMs by remember { mutableFloatStateOf(0f) }      // highest speed (m/s)

    DisposableEffect(running) {
        // Last accurate location, used to measure the distance moved since then.
        var previous: Location? = null

        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val latest = result.lastLocation ?: return

                // Skip inaccurate fixes.
                if (latest.accuracy > 20f) {
                    return
                }

                // Update current and peak speed.
                speedMs = latest.speed
                if (latest.speed > peakMs) {
                    peakMs = latest.speed
                }

                // Add the distance from the previous fix.
                previous?.let { distanceM += it.distanceTo(latest) }
                previous = latest
            }
        }

        if (running) {
            val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 1000L).build()
            client.requestLocationUpdates(request, callback, Looper.getMainLooper())
        }

        // Called when paused, stopped or leaving the screen.
        onDispose {
            client.removeLocationUpdates(callback)
            speedMs = 0f
        }
    }
    // STEP COUNTER
    val stepSensor = remember { sensorManager?.getDefaultSensor(Sensor.TYPE_STEP_COUNTER) }
    var steps by remember { mutableIntStateOf(0) }

    // TYPE_STEP_COUNTER gives the total steps since the phone rebooted, calculate difference.
    DisposableEffect(running) {
        // -1 means "no reading yet". The first reading only sets the starting point.
        var last = -1f

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val total = event.values[0]
                if (last >= 0f) {
                    steps += (total - last).toInt()
                    sessionViewModel.steps = steps
                }
                last = total
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        if (running && stepSensor != null) {
            sensorManager?.registerListener(listener, stepSensor, SensorManager.SENSOR_DELAY_NORMAL)
        }

        onDispose { sensorManager?.unregisterListener(listener) }
    }
    // GYROSCOPE: changes of direction
    val gyroscope = remember { sensorManager?.getDefaultSensor(Sensor.TYPE_GYROSCOPE) }
    var turns by remember { mutableIntStateOf(0) }

    // Rotation faster than this (radians per second) counts as a turn.
    val rotationLimit = 2f
    // Minimum time between two turns.
    val gapBetweenTurns = 1_000_000_000L

    DisposableEffect(running) {
        // Timestamp of the last counted turn (0 = none counted yet).
        var lastTurn = 0L

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                // Total rotation speed across all three axes.
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]
                val strength = sqrt(x * x + y * y + z * z)

                val now = event.timestamp
                if (strength > rotationLimit && now - lastTurn > gapBetweenTurns) {
                    turns++
                    sessionViewModel.changeOfDirection = turns
                    lastTurn = now
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        if (running && gyroscope != null) {
            sensorManager?.registerListener(listener, gyroscope, SensorManager.SENSOR_DELAY_GAME)
        }

        onDispose { sensorManager?.unregisterListener(listener) }
    }

    // TIMER ticks every second and records a sample
    // Restarts whenever running changes
    LaunchedEffect(running) {
        while (running) {
            delay(1000.milliseconds)
            seconds++
            sessionViewModel.addSample(Sample(seconds, speedMs, distanceM))
        }
    }

    // UI Implementation

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
    ) {
        TimerDisplay(timeText = timeText, color = statusColor)

        StatsSection(
            useMph = useMph,
            speedMs = speedMs,
            distanceM = distanceM,
            peakMs = peakMs,
            highSpeedThreshold = highSpeedThreshold
        )


        SessionControls(
            running = running,
            onStartPauseClick = {
                val hasPermission = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
                val hasActivityPermission =
                    Build.VERSION.SDK_INT < Build.VERSION_CODES.Q || ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACTIVITY_RECOGNITION
                    ) == PackageManager.PERMISSION_GRANTED

                when {
                    // Running = pause.
                    running -> running = false
                    // Paused, permissions granted = start.
                    hasPermission && hasActivityPermission -> running = true
                    // Ask Permission
                    else -> permissionLauncher.launch(neededPermissions)
                }
            },
            onStopClick = {
                // Pause first, then ask the user to confirm.
                running = false
                showStopDialog = true
            }
        )

        if (showStopDialog) {
            StopDialog(
                onConfirm = {
                    showStopDialog = false
                    onFinish(seconds, distanceM, peakMs)
                },
                onDismiss = { showStopDialog = false }
            )
        }
    }
}

// UI COMPONENTS

// Large timer. The colour shows the session state.
@Composable
private fun TimerDisplay(timeText: String, color: Color) {
    Text(text = timeText, color = color, style = MaterialTheme.typography.displayLarge)
}

// Current speed, distance and peak speed. Takes m/s and metres, shows km/h and km.
@Composable
private fun StatsSection(speedMs: Float, distanceM: Float, peakMs: Float, highSpeedThreshold: Int, useMph: Boolean) {
// Green at or above the threshold, amber below
    val speedColor = if (speedMs * 3.6f >= highSpeedThreshold) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.tertiary
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        StatTile(
            label = "Speed",
            valueColor = speedColor,
            value = "%.1f".format(speedValue(speedMs, useMph)),
            unit = speedLabel(useMph),
            modifier = Modifier.weight(1f)
        )
        StatTile(
            label = "Distance",
            value = "%.2f".format(distanceValue(distanceM, useMph)),
            unit = distanceLabel(useMph),
            modifier = Modifier.weight(1f)
        )
        StatTile(
            label = "Peak",
            value = "%.1f".format(speedValue(peakMs, useMph)),
            speedLabel(useMph),
            modifier = Modifier.weight(1f)
        )
    }
}

// Reusable tile for the stats
@Composable
fun StatTile(
    label: String,
    value: String,
    unit: String = "",
    modifier: Modifier = Modifier,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = label,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall
            )
            Text(
                text = value,
                color = valueColor,
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = unit,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.headlineSmall
            )
        }
    }
}

// Start/Pause button (label and icon change with running)
@Composable
private fun SessionControls(
    running: Boolean,
    onStartPauseClick: () -> Unit,
    onStopClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Start / Pause
        Button(
            modifier = Modifier.weight(1f),
            onClick = onStartPauseClick
        ) {
            if (running) {
                Icon(imageVector = Icons.Default.Pause, contentDescription = "Pause icon")
            } else {
                Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Play icon")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(if (running) "Pause" else "Start")
        }

        // Stop
        Button(
            modifier = Modifier.weight(1f),
            onClick = onStopClick
        ) {
            Icon(imageVector = Icons.Default.Stop, contentDescription = "Stop icon")
            Spacer(modifier = Modifier.width(8.dp))
            Text("Stop")
        }
    }
}

// Confirmation dialog shown before ending the session.
@Composable
private fun StopDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Stop Session") },
        text = { Text(text = "End session?") },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(text = "End")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Cancel")
            }
        }
    )
}

// PREVIEW
@Preview(showBackground = true)
@Composable
fun LiveSessionScreenPreview() {
    GasTheme {
        LiveSessionScreen(
            sessionViewModel = SessionViewModel(),
            onFinish = { _, _, _ -> }
        )
    }
}