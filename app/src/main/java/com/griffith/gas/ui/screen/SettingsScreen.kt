package com.griffith.gas.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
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

//Settings function calculating miles and km/h
@Composable
fun SettingsScreen(threshold: Int, onCloseClick: () -> Unit) {
    var useMiles by remember { mutableStateOf(false) }
    val shownValue = if (useMiles) threshold / 1.609 else threshold.toDouble()
    val unit = if (useMiles) "mph" else "km/h"
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(text = "Settings", style = MaterialTheme.typography.headlineLarge)
        InfoRow(label = "Change Metrics", value = "${"%.1f".format(shownValue)} $unit")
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
            Text("Close")
        }
    }
}

//Preview of settings
@Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    GasTheme() {
        SettingsScreen(threshold = 20, onCloseClick = {})
    }
}
