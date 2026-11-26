package com.griffith.gas.ui.theme

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

private val DarkColorScheme = darkColorScheme(
    primary = gasGreen,
    onPrimary = gasTextOnGreen,
    background = gasBackground,
    onBackground = gasText,
    surface = gasSurface,
    onSurface = gasText,
    tertiary = gasAmber,
    error = gasRed,
    outline = gasOutline,
    onSurfaceVariant = gasMutedText
)

@Composable
fun GasTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        typography = Typography,
        colorScheme = DarkColorScheme
    ) {
        //Add background to whole app
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            content()
        }
    }
}