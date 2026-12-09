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
        val miles = intent.getBooleanExtra("useMph", false)
        setContent {
            GasTheme {
                SettingsScreen(threshold = threshold, useMph = miles, onCloseClick = { newThreshold, newMiles ->
                    // Saving Settings to Shared Preferences
                    getSharedPreferences("gas_settings", MODE_PRIVATE).edit()
                        .putInt("threshold", newThreshold)
                        .putBoolean("useMph", newMiles).apply()
                    finish()
                })
            }
        }
    }
}