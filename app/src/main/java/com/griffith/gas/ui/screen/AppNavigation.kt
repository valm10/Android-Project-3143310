package com.griffith.gas.ui.screen

import android.R.attr.duration
import android.content.Context.MODE_PRIVATE
import android.content.Intent
import android.service.autofill.Validators.and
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
            val durationSeconds = entry.arguments?.getInt("seconds") ?: 0
            val totalDistanceM = entry.arguments?.getFloat("distance") ?: 0f
            val peakSpeedMs = entry.arguments?.getFloat("peak") ?: 0f
            val averageSpeedKmh =
                if (durationSeconds > 0) totalDistanceM / durationSeconds * 3.6f else 0f
            // Values from Settings threshold
            val settingsStore = context.getSharedPreferences("gas_settings", MODE_PRIVATE)
            // threshold value
            val highSpeedThreshold = settingsStore.getInt("threshold", 20)
            // High Speed Running in meters
            val highSpeedDistanceM = highSpeedDistance(sessionViewModel.samples, highSpeedThreshold)
            // Sprint
            val sprintCount = countSprints(sessionViewModel.samples, highSpeedThreshold)
            // Fatigue
            // block length in seconds, 10 for testing, 5 minutes for real sessions
            val blockSeconds = 10
            val blockDistancesM = highSpeedPerBlock(sessionViewModel.samples, blockSeconds, highSpeedThreshold)
            val completeBlockDistancesM = blockDistancesM.take(durationSeconds / blockSeconds)
            // Calculate fatigue block number
            val fatigueBlockNumber = fatigueBlockIndex(completeBlockDistancesM)
            val fatiguePointCalc = if (fatigueBlockNumber >= 0) {
                val startSecond = fatigueBlockNumber * blockSeconds
                "%02d:%02d".format(startSecond / 60, startSecond % 60)
            } else {
                "None"
            }


            // Display Metrics
            SummaryScreen(
                samples = sessionViewModel.samples,
                highSpeedThreshold = highSpeedThreshold,
                duration = durationSeconds,
                distance = "%.2f km".format(totalDistanceM / 1000),
                peakSpeed = "%.1f km/h".format(peakSpeedMs * 3.6f),
                average = "%.1f km/h".format(averageSpeedKmh),
                highSpeedRunning = "%.0f m".format(highSpeedDistanceM),
                sprints = sprintCount,
                fatiguePoint = fatiguePointCalc,
                steps = sessionViewModel.steps,
                changeOfDirection = sessionViewModel.changeOfDirection,
                onBackClick = { navControl.popBackStack() })
        }
    }
}