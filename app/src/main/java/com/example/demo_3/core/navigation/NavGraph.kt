package com.example.demo_3.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable

import com.example.demo_3.features.bmi.presentation.InputScreen
import com.example.demo_3.features.history.presentation.HistoryScreen
import com.example.demo_3.features.settings.presentation.SettingsScreen

@Composable
fun SetupNavGraph(
    navController: NavHostController
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Input.route
    ) {
        composable(route = Screen.Input.route) {
            InputScreen()
        }
        composable(route = Screen.History.route) {
            HistoryScreen()
        }
        composable(route = Screen.Settings.route) {
            SettingsScreen()
        }
    }
}
