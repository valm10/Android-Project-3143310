package com.griffith.gas.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.griffith.gas.R
import com.griffith.gas.data.SessionEntity
import com.griffith.gas.ui.theme.GasTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

//Home Screen function
@Composable
fun HomeScreen(
    useMph: Boolean,
    sessions: List<SessionEntity>,
    onStartClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onRecordsClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
    ) {
        LogoHeader()
        HomeButtons(
            onStartClick = { onStartClick() },
            onSettingsClick = { onSettingsClick() },
            onRecordsClick = { onRecordsClick() }
        )
        SavedSessionsList(sessions = sessions, modifier = Modifier.weight(1f), useMph = useMph)
    }
}

// App Title, Logo and Subtitle
@Composable
private fun LogoHeader() {
    Image(
        painter = painterResource(id = R.drawable.gas_logo),
        contentDescription = "Gas Logo",
        modifier = Modifier
            .size(120.dp)
            .clip(CircleShape)
            .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
    )
    Text(
        text = "GAS",
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.ExtraBold,
        style = MaterialTheme.typography.headlineLarge,
        letterSpacing = 2.sp
    )
    Text(
        text = "Football Performance, Powered By Data",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

// App Buttons
@Composable
private fun HomeButtons(
    onStartClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onRecordsClick: () -> Unit
) {

    Button(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp),
        onClick = onStartClick,
        shape = RoundedCornerShape(18.dp),
    ) {
        Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Play button")
        Spacer(modifier = Modifier.width(8.dp))
        Text("Start Session")
    }
    // Records and Settings Row
    Row(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedButton(
            modifier = Modifier
                .height(52.dp)
                .weight(1f),
            onClick = onRecordsClick,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onBackground)
        ) {
            Icon(imageVector = Icons.Default.EmojiEvents, contentDescription = "Records icon")
            Spacer(modifier = Modifier.width(8.dp))
            Text("Records")
        }
        OutlinedButton(
            modifier = Modifier
                .weight(1f)
                .height(52.dp),
            onClick = onSettingsClick,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onBackground)
        ) {
            Icon(imageVector = Icons.Default.Settings, contentDescription = "Settings icon")
            Spacer(modifier = Modifier.width(8.dp))
            Text("Settings")
        }
    }
}

// Card from past sessions
@Composable
private fun SavedSessionsList(
    sessions: List<SessionEntity>,
    modifier: Modifier = Modifier,
    useMph: Boolean
) {
    if (sessions.isEmpty()) {
        Box(
            modifier = modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "No saved sessions")
        }
    } else {
        LazyColumn(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            itemsIndexed(sessions, key = { _, s -> s.id }) { index, session ->
                SessionCard(session, previous = sessions.getOrNull(index + 1), useMph = useMph)
            }
        }
    }
}

// Card for each Saved session
@Composable
private fun SessionCard(session: SessionEntity, previous: SessionEntity?, useMph: Boolean) {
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
                    fontWeight = FontWeight.Bold,
                    text = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()).format(
                        Date(session.startedAt)
                    )
                )
                Text(
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    text = "${distanceText(session.distanceMeters, useMph)} · ${
                        "%02d:%02d".format(
                            session.durationSeconds / 60,
                            session.durationSeconds % 60
                        )
                    }"
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PerformanceArrow("Dist", session.distanceMeters, previous?.distanceMeters)
                    PerformanceArrow("Peak", session.peakSpeedMs, previous?.peakSpeedMs)
                    PerformanceArrow(
                        "Sprints",
                        session.sprints.toFloat(),
                        previous?.sprints?.toFloat()
                    )
                }
            }
            Text(
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.ExtraBold,
                text = speedText(session.peakSpeedMs, useMph)
            )
        }
    }
}

// Performance Arrows (Up and Down)
@Composable
private fun PerformanceArrow(label: String, current: Float, previous: Float?) {
    if (previous == null || previous == current) {
        return
    } else {
        Row(
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val isUp = current > previous
            Icon(
                imageVector = if (isUp) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                tint = if (isUp) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                contentDescription = "Arrow performance",
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

//Home Screen Preview
@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    GasTheme {
        HomeScreen(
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
                ),
                SessionEntity(
                    startedAt = System.currentTimeMillis() - 86_400_000L,
                    durationSeconds = 1800,
                    distanceMeters = 4200f,
                    peakSpeedMs = 7.5f,
                    averageSpeedMs = 2.3f,
                    sprints = 2,
                    highSpeedDistanceMeters = 3000f,
                    fatigueSecond = 1,
                    steps = 1,
                    directionChanges = 1
                )
            ),
            onStartClick = { },
            onSettingsClick = { },
            onRecordsClick = { }
        )
    }
}