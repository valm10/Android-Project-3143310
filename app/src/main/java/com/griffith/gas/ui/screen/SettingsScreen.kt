package com.griffith.gas.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.griffith.gas.ui.theme.GasTheme

//Settings function calculating miles and km/h, slider and a close button
@Composable
fun SettingsScreen(threshold: Int, onCloseClick: () -> Unit) {
    var useMiles by remember { mutableStateOf(false) }
    var sprintThreshold by remember { mutableStateOf(threshold.toFloat()) }
    val shownValue = if (useMiles) sprintThreshold / 1.609 else sprintThreshold.toDouble()
    val unit = if (useMiles) "mph" else "km/h"
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(text = "Settings", style = MaterialTheme.typography.headlineLarge)
        InfoRow(label = "Minimum Sprint speed", value = "${"%.1f".format(shownValue)} $unit")
        Slider(
            value = sprintThreshold,
            onValueChange = { sprintThreshold = it },
            valueRange = 10f..35f,
            steps = 24,
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "Use Miles")
            Switch(
                checked = useMiles,
                onCheckedChange = { useMiles = it }
            )
        }
        Button(
            onClick = onCloseClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(imageVector = Icons.Default.Close, contentDescription = "Share icon")
            Spacer(modifier = Modifier.width(8.dp))
            Text("Close")
        }
    }
}

//Preview of settings
@Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    GasTheme {
        SettingsScreen(threshold = 20, onCloseClick = {})
    }
}
