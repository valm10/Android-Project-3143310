package com.griffith.gas.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.griffith.gas.data.SessionEntity
import com.griffith.gas.ui.theme.GasTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

//Records Screen function
@Composable
fun RecordsScreen(sessions: List<SessionEntity>, useMph: Boolean, modifier: Modifier = Modifier) {
    if (sessions.isEmpty()) {
        Box(
            modifier = modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "No records yet")
        }
    } else {
        Column(
            modifier, verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val fastestRecord = sessions.maxBy { it.peakSpeedMs }
            val distanceRecord = sessions.maxBy { it.distanceMeters }
            val sprintRecord = sessions.maxBy { it.sprints }
            val highDistanceRecord = sessions.maxBy { it.highSpeedDistanceMeters }
            RecordCard(
                title = "Fastest speed",
                value = speedText(fastestRecord.peakSpeedMs, useMph),
                startedAt = fastestRecord.startedAt
            )
            RecordCard(
                title = "Longest distance",
                value = distanceText(distanceRecord.distanceMeters, useMph),
                startedAt = distanceRecord.startedAt
            )
            RecordCard(
                title = "Most sprints",
                value = sprintRecord.sprints.toString(),
                startedAt = sprintRecord.startedAt
            )
            RecordCard(
                title = "High speed distance",
                value = "%.0f m".format(highDistanceRecord.highSpeedDistanceMeters),
                startedAt = highDistanceRecord.startedAt
            )
        }
    }
}

// Records Page function that displays records and back button
@Composable
fun RecordsPage(sessions : List<SessionEntity>, useMph : Boolean, onBackClick : () -> Unit) {
    Column(Modifier
        .fillMaxSize()
        .padding(16.dp),
        ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Records", style = MaterialTheme.typography.headlineLarge)
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = onBackClick) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        RecordsScreen(sessions = sessions, useMph = useMph)
    }
}

// Card for each record
@Composable
private fun RecordCard(title: String, value: String, startedAt: Long) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()).format(
                        Date(
                            startedAt
                        )
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = value,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}
// Records Screen Preview
@Preview(showBackground = true)
@Composable
fun RecordsScreenPreview() {
    GasTheme {
        RecordsScreen(
            useMph = false,
            sessions = listOf(
                SessionEntity(
                    startedAt = System.currentTimeMillis(),
                    durationSeconds = 1800,
                    distanceMeters = 5000f,
                    peakSpeedMs = 6.5f,
                    averageSpeedMs = 2.3f,
                    sprints = 3,
                    highSpeedDistanceMeters = 3000f,
                    fatigueSecond = 1,
                    steps = 1,
                    directionChanges = 1
                )
            )
        )
    }
}