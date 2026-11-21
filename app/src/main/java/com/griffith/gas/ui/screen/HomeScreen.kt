package com.griffith.gas.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.R
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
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
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    )
    {
        //App title, include logo in future COMING...
        Icon(
            //App Logo
        )
        Text(
            text = "Gas",
            style = MaterialTheme.typography.headlineLarge
        )
        Text(
            text = "Start Run",
            style = MaterialTheme.typography.headlineMedium,
        )
        Button(onClick = onStartClick) {
            Text("Start Session")
        }
        Button(onClick = onSettingsClick) {
            Text("Settings")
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