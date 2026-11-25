package com.griffith.gas.ui.screen

import android.content.Context.MODE_PRIVATE
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.griffith.gas.SettingsActivity

@Composable
fun AppNavigation() {
    val context = LocalContext.current
    val navControl = rememberNavController()
    val sessionViewModel: SessionViewModel = viewModel()
    NavHost(navController = navControl, startDestination = "home") {
        //Navigation button
        composable("home") {
            HomeScreen(
                onStartClick = { navControl.navigate("liveSession") },
                // Settings button carries value to next screen (threshold)
                onSettingsClick = {
                    val prefs = context.getSharedPreferences("gas_settings", MODE_PRIVATE)
                    val saved = prefs.getInt("threshold", 20)
                    val i = Intent(context, SettingsActivity::class.java)
                    i.putExtra("threshold", saved)
                    context.startActivity(i)
                }
            )
        }
        //Navigation button carries value to next screen
        composable("liveSession") {
            LiveSessionScreen(
                sessionViewModel = sessionViewModel,
                onFinish = { seconds, distance, peak ->
                    navControl.navigate("summary/$seconds/$distance/$peak") {
                        popUpTo("liveSession") { inclusive = true }
                    }
                })
        }
        //Receives value from previous screen (Raw Data)
        composable(
            route = "summary/{seconds}/{distance}/{peak}",
            arguments = listOf(
                navArgument("seconds") { type = NavType.IntType },
                navArgument("distance") { type = NavType.FloatType },
                navArgument("peak") { type = NavType.FloatType }
            )
        ) { entry ->
            // Calculate Metrics
            val seconds = entry.arguments?.getInt("seconds") ?: 0
            val distance = entry.arguments?.getFloat("distance") ?: 0f
            val peak = entry.arguments?.getFloat("peak") ?: 0f
            val averageKmh = if (seconds > 0) distance / seconds * 3.6f else 0f
            // Values from Settings threshold
            val settingsData = context.getSharedPreferences("gas_settings", MODE_PRIVATE)
            // threshold value
            val limit = settingsData.getInt("threshold", 20)
            // High Speed Running in meters
            val highSpeedData = highSpeedDistance(sessionViewModel.samples, limit)
            // Sprint
            val sprintsData = countSprints(sessionViewModel.samples, limit)
            // Fatigue
            // block length in seconds, 10 for testing, 5 minutes for real sessions
            val blockSeconds = 10
            val blockDistance = highSpeedPerBlock(sessionViewModel.samples, blockSeconds, limit)
            val completeBlocks = blockDistance.take(seconds/ blockSeconds)
            val blockDrops = blockDropCalculation(completeBlocks)
            val fatigueFinal = fatiguePercentage(blockDrops)

            // Display Metrics
            SummaryScreen(
                peakSpeed = "%.1f km/h".format(peak * 3.6f),
                distance = "%.2f km".format(distance / 1000),
                sprints = sprintsData,
                fatiguePoint = "%.0f%%".format(fatigueFinal),
                duration = seconds,
                average = "%.1f km/h".format(averageKmh),
                steps = 0,
                sprintLog = 0,
                highSpeedRunning = "%.0f m".format(highSpeedData),
                changeOfDirection = 0,
                playerLoad = 0,
                onBackClick = { navControl.popBackStack() })
        }
    }
}