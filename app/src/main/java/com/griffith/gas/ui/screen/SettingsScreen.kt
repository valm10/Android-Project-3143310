package com.griffith.gas.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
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

//Settings function setting threshold
@Composable
fun SettingsScreen(threshold: Int, onCloseClick: (Int) -> Unit) {
    var sprintThreshold by remember { mutableStateOf(threshold.toFloat()) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(text = "Settings", style = MaterialTheme.typography.headlineLarge)
        // Settings Card with slider, reusable for upcoming settings
        SettingCard(
            title = "High speed threshold",
            description = "Sprints count at the threshold plus ${sprintThreshold.toInt() + 5} km/h",
        ) {
            Column {
                Text(text = "${sprintThreshold.toInt()} km/h", style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.primary)
                Slider(
                    value = sprintThreshold,
                    onValueChange = { sprintThreshold = it },
                    valueRange = 10f..35f,
                    steps = 24,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        SettingCard(
            title = "More Settings",
            description = "Coming soon...",
        ) {
            Column {
            }
        }
        Button(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(18.dp),
            onClick = { onCloseClick(sprintThreshold.toInt()) }
        ) {
            Icon(imageVector = Icons.Default.Close, contentDescription = "Close icon")
            Spacer(modifier = Modifier
                .width(8.dp)
            )
            Text("Close")
        }
    }
}

//Preview of settings
@Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    GasTheme {
        SettingsScreen(threshold = 20, onCloseClick = { _ -> })
    }
}
