package com.griffith.gas.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.griffith.gas.R
import com.griffith.gas.ui.theme.GasTheme

//Home Screen function with a column layout and two buttons
@Composable
fun HomeScreen(
    onStartClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
    )
    {
        //App title, Subtitle, Buttons and Logos
        Text(
            text = "GAS",
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.headlineLarge
        )
        Image(
            painter = painterResource(id = R.drawable.gas_logo),
                contentDescription = "Gas Logo",
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
            )
        Text(
            text = "Football Performance, Powered By Data",
            style = MaterialTheme.typography.labelLarge,
        )
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = onStartClick
        ) {
            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Play button")
            Spacer(modifier = Modifier.width(8.dp))
            Text("Start Session")
        }
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = onSettingsClick
        ) {
            Icon(imageVector = Icons.Default.Settings, contentDescription = "Settings icon")
            Spacer(modifier = Modifier.width(8.dp))
            Text("Settings")
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "Saved Sessions Coming soon...")
        }
    }
}

//Home Screen Preview
@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    GasTheme {
        HomeScreen(
            onStartClick = { },
            onSettingsClick = { }
        )
    }
}