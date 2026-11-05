package com.griffith.gas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.griffith.gas.ui.screen.AppNavigation
import com.griffith.gas.ui.theme.GasTheme
import com.griffith.gas.ui.screen.HomeScreen
import com.griffith.gas.ui.screen.LiveSessionScreen
import com.griffith.gas.ui.screen.SummaryScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GasTheme {
                //HomeScreen()
                //LiveSessionScreen()
//                SummaryScreen(
//                    peakSpeed = "45 km/h",
//                    distance = "100 m",
//                    sprints = 6,
//                    fatiguePoint = "100",
//                    duration = 754,
//                    onBackClick = { }
                //)
                AppNavigation()
                }
            }
        }
    }
