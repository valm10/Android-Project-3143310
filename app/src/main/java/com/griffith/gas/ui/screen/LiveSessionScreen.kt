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
//Shows timer, speed, distance, records samples, steps, gyroscope, and asks for permissions, Start and Stop Buttons
@Composable
fun LiveSessionScreen(
    sessionViewModel: SessionViewModel,
    onFinish: (Int, Float, Float) -> Unit
) {
    // Reset view model on start
    LaunchedEffect(Unit) { sessionViewModel.reset() }
    // Session State
    var seconds by remember { mutableIntStateOf(0) }
    var running by remember { mutableStateOf(false) }
    var showStopDialog by remember { mutableStateOf(false) }
    // Red when the stop dialog is open, green while running, amber when paused,
    val statusColor by animateColorAsState(
        targetValue = when {
            showStopDialog -> MaterialTheme.colorScheme.error
            running -> MaterialTheme.colorScheme.primary
            seconds > 0 -> MaterialTheme.colorScheme.tertiary
            else -> MaterialTheme.colorScheme.onBackground
        },
        label = "status colour"
    )
    //Time Formatting
    val minutes = seconds / 60
    val secs = seconds % 60
    val timeText = "%02d:%02d".format(minutes, secs)
    // Permissions
    val permissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { results ->
            if (results[Manifest.permission.ACCESS_FINE_LOCATION] == true) {
                running = true
            }
        }
    val neededPermissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACTIVITY_RECOGNITION)
    } else {
        arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
    }
    // SENSORS access phone's sensor service
    val context = LocalContext.current
    val sensorManager =
        remember { context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager }
    // ---- GPS ----
    // Location reads the GPS every second and updates speed, peak and distance
    val client = remember { LocationServices.getFusedLocationProviderClient(context) }
    var speedMs by remember { mutableFloatStateOf(0f) }
    var distanceM by remember { mutableFloatStateOf(0f) }
    var peakMs by remember { mutableFloatStateOf(0f) }
    // Gps Event Listener
    DisposableEffect(running) {
        var previous: Location? = null
        // Stores speed, peak and distance from each accurate location.
        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val latest = result.lastLocation ?: return
                if (latest.accuracy > 20f) {
                    return
                }
                speedMs = latest.speed
                if (latest.speed > peakMs) {
                    peakMs = latest.speed
                }
                previous?.let { distanceM += it.distanceTo(latest) }
                previous = latest
            }
        }
        // Start location updates
        if (running) {
            val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 1000L).build()
            client.requestLocationUpdates(request, callback, Looper.getMainLooper())
        }
        // Stop location updates
        onDispose {
            client.removeLocationUpdates(callback)
            speedMs = 0f
        }
    }
    // ---- STEP SENSOR ----
    val stepSensor = remember { sensorManager?.getDefaultSensor(Sensor.TYPE_STEP_COUNTER) }
    var steps by remember { mutableIntStateOf(0) }
    // Step Event Listener
    DisposableEffect(running) {
        // -1 means "nothing yet", no readings yet.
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
    // ---- GYROSCOPE ----
    val gyroscope = remember { sensorManager?.getDefaultSensor(Sensor.TYPE_GYROSCOPE) }
    var turns by remember { mutableIntStateOf(0) }
    // Rotation limit in radians per second
    val rotationLimit = 2f
    // Gap between turns in nanoseconds
    val gapBetweenTurns = 1_000_000_000L
    // Gyroscope Event Listener
    DisposableEffect(running) {
        // lastTurn start at 0 because no turn has been counted yet
        var lastTurn = 0L
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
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
    //Timer Loop
    LaunchedEffect(running) {
        while (running) {
            delay(1000.milliseconds)
            seconds++
            // Add sample to view model
            sessionViewModel.addSample(Sample(seconds, speedMs, distanceM))
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
    ) {
        TimerDisplay(timeText = timeText, color = statusColor)
        StatsSection(speedMs = speedMs, distanceM = distanceM, peakMs = peakMs)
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
                if (running) {
                    // pause timer
                    running = false
                } else if (hasPermission && hasActivityPermission) {
                    // has permission so start
                    running = true
                } else {
                    // ask for permissions for sensors
                    permissionLauncher.launch(neededPermissions)
                }
            },
            onStopClick = {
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

@Composable
private fun TimerDisplay(timeText: String, color: Color) {
    Text(text = timeText, color = color, style = MaterialTheme.typography.displayLarge)
}

@Composable
private fun StatsSection(speedMs: Float, distanceM: Float, peakMs: Float) {
    Column {
        Text(text = "%.1f km/h".format(speedMs * 3.6f))
        Text(text = "%.2f km".format(distanceM / 1000f))
        Text(text = "Peak speed: %.1f km/h".format(peakMs * 3.6f))
    }
}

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
        //Start/Pause and Stop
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

@Composable
private fun StopDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = "Stop Session")
        },
        text = {
            Text(text = "End session?")
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm
            ) {
                Text(text = "End")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text(text = "Cancel")
            }
        }
    )
}

//Preview of LiveSessionScreen
@Preview(showBackground = true)
@Composable
fun LiveSessionScreenPreview() {
    GasTheme {
        LiveSessionScreen(
            sessionViewModel = SessionViewModel(),
            onFinish = { _, _, _ -> })
    }
}