package com.griffith.gas.ui.screen

import android.content.Context.MODE_PRIVATE
import android.content.Intent
import android.content.SharedPreferences
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.griffith.gas.SettingsActivity
import com.griffith.gas.data.SessionDao
import com.griffith.gas.data.SessionEntity

@Composable
fun AppNavigation(sessionDao: SessionDao) {
    val context = LocalContext.current
    val navControl = rememberNavController()
    val sessionViewModel: SessionViewModel = viewModel()
    NavHost(navController = navControl, startDestination = "home") {
        //Navigation button
        composable("home") {
            val sessions by remember { sessionDao.getAll() }.collectAsState(initial = emptyList())
            val prefs = context.getSharedPreferences("gas_settings", MODE_PRIVATE)
            var useMph by remember { mutableStateOf(prefs.getBoolean("useMph", false)) }
            DisposableEffect(Unit) {
                val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
                    if (key == "useMph") {
                        useMph = prefs.getBoolean("useMph", false)
                    }
                }
                prefs.registerOnSharedPreferenceChangeListener(listener)
                onDispose {prefs.unregisterOnSharedPreferenceChangeListener(listener)}
            }
            HomeScreen(
                sessions = sessions,
                useMph = useMph,
                onStartClick = { navControl.navigate("liveSession") },
                onRecordsClick = { navControl.navigate("records") },
                // Settings button carries value to next screen (threshold)
                onSettingsClick = {
                    val saved = prefs.getInt("threshold", 20)
                    val miles = prefs.getBoolean("useMph", false)
                    val i = Intent(context, SettingsActivity::class.java)
                    i.putExtra("threshold", saved)
                    i.putExtra("useMph", miles)
                    context.startActivity(i)
                }
            )
        }
        // Records page best values from saved sessions
        composable("records") {
            val sessions by remember { sessionDao.getAll() }.collectAsState(initial = emptyList())
            val prefs = context.getSharedPreferences("gas_settings", MODE_PRIVATE)
            val useMph = prefs.getBoolean("useMph", false)
            RecordsPage(sessions = sessions, useMph = useMph, onBackClick = { navControl.popBackStack() })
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
            // switch value
            val useMph = settingsStore.getBoolean("useMph", false)
            // High Speed Running in meters
            val highSpeedDistanceM = highSpeedDistance(sessionViewModel.samples, highSpeedThreshold)
            // Sprint
            val sprintCount = countSprints(sessionViewModel.samples, highSpeedThreshold)
            // Fatigue
            // block length in seconds, 10 for testing, 5 minutes for real sessions
            val blockSeconds = 300
            val blockDistancesM =
                highSpeedPerBlock(sessionViewModel.samples, blockSeconds, highSpeedThreshold)
            val completeBlockDistancesM = blockDistancesM.take(durationSeconds / blockSeconds)
            // Calculate fatigue block number
            val fatigueBlockNumber = fatigueBlockIndex(completeBlockDistancesM)
            // Calculate fatigue point in seconds
            val fatigueSecond =
                if (fatigueBlockNumber >= 0) fatigueBlockNumber * blockSeconds else -1
            // Format fatigue point
            val fatiguePointCalc = if (fatigueSecond >= 0) {
                "%02d:%02d".format(fatigueSecond / 60, fatigueSecond % 60)
            } else {
                "None"
            }
            // Save Data in a block, only save sessions that lasted longer than 0 seconds
            LaunchedEffect(Unit) {
                if (!sessionViewModel.savedThisSession && durationSeconds > 0) {
                    sessionViewModel.savedThisSession = true
                    sessionDao.insert(
                        SessionEntity(
                            startedAt = System.currentTimeMillis() - durationSeconds * 1000L,
                            durationSeconds = durationSeconds,
                            distanceMeters = totalDistanceM,
                            peakSpeedMs = peakSpeedMs,
                            averageSpeedMs = averageSpeedKmh / 3.6f,
                            sprints = sprintCount,
                            highSpeedDistanceMeters = highSpeedDistanceM,
                            fatigueSecond = fatigueSecond,
                            steps = sessionViewModel.steps,
                            directionChanges = sessionViewModel.changeOfDirection
                        )
                    )
                }
            }
            // Display Metrics
            SummaryScreen(
                samples = sessionViewModel.samples,
                highSpeedThreshold = highSpeedThreshold,
                duration = durationSeconds,
                distance = distanceText(totalDistanceM, useMph),
                peakSpeed = speedText(peakSpeedMs, useMph),
                average = speedText(averageSpeedKmh / 3.6f, useMph),
                highSpeedRunning = "%.0f m".format(highSpeedDistanceM),
                sprints = sprintCount,
                fatiguePoint = fatiguePointCalc,
                steps = sessionViewModel.steps,
                changeOfDirection = sessionViewModel.changeOfDirection,
                onBackClick = { navControl.popBackStack() })
        }
    }
}
