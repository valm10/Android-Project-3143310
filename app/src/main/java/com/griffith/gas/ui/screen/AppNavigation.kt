package com.griffith.gas.ui.screen

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

@Composable
fun AppNavigation() {
    val navControl = rememberNavController()
    NavHost(navController = navControl, startDestination = "home") {
        //Navigation button
        composable("home") {
            HomeScreen(onStartClick = { navControl.navigate("liveSession") })
        }
        //Navigation button carries value to next screen
        composable("liveSession") {
            LiveSessionScreen(onFinish = { seconds ->
                navControl.navigate("summary/$seconds") {
                    popUpTo("liveSession") { inclusive = true }
                }
            })
        }
        //Receives value from previous screen
        composable(
            route = "summary/{seconds}",
            arguments = listOf(navArgument("seconds") { type = NavType.IntType })
        ) { entry ->
            val seconds = entry.arguments?.getInt("seconds") ?: 0
            SummaryScreen(
                peakSpeed = "24 km/h",
                distance = "100 m",
                sprints = 6,
                fatiguePoint = "12:30",
                duration = seconds,
                onBackClick = { navControl.popBackStack() })
        }
    }
}