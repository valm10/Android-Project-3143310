package com.griffith.gas.ui.screen

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.griffith.gas.ui.theme.GasTheme

//Home Screen function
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
    ) {
        LogoHeader()
        HomeButtons(
            onStartClick = { onStartClick() },
            onSettingsClick = { onSettingsClick() }
        )
        SavedSessionsCard()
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
    onSettingsClick: () -> Unit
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
    OutlinedButton(
        modifier = Modifier
            .fillMaxWidth()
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

// Card from past sessions
@Composable
private fun SavedSessionsCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = "Saved Sessions Coming soon...")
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