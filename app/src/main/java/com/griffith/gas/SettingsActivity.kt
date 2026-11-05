package com.griffith.gas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.griffith.gas.ui.screen.SettingsScreen
import com.griffith.gas.ui.theme.GasTheme

class SettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val threshold = intent.getIntExtra("threshold", 20)
        setContent {
            GasTheme {
                SettingsScreen(threshold = threshold, onCloseClick = { finish() })
            }
        }
    }
}