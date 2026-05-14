package com.example.demo_3.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.demo_3.features.bmi.presentation.InputScreen
import com.example.demo_3.features.history.presentation.HistoryScreen
import com.example.demo_3.features.charts.presentation.StatisticsScreen
import com.example.demo_3.features.result.presentation.ResultScreen
import com.example.demo_3.features.result.presentation.ResultViewModel
import com.example.demo_3.core.domain.model.Gender
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.demo_3.features.splash.presentation.SplashScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String = Screen.Splash.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(onNextScreen = {
                navController.navigate(Screen.Input.route) {
                    popUpTo(Screen.Splash.route) { inclusive = true }
                }
            })
        }

        composable(Screen.Input.route) {
            InputScreen(
                onNavigateToResult = { bmi, age, gender, height, weight, isNew ->
                    navController.navigate("result/$bmi/$age/$gender/$height/$weight/$isNew")
                }
            )
        }

        composable(
            route = "result/{bmi}/{age}/{gender}/{height}/{weight}/{isNew}",
            arguments = listOf(
                navArgument("bmi") { type = NavType.FloatType },
                navArgument("age") { type = NavType.IntType },
                navArgument("gender") { type = NavType.StringType },
                navArgument("height") { type = NavType.FloatType },
                navArgument("weight") { type = NavType.FloatType },
                navArgument("isNew") { type = NavType.BoolType }
            )
        ) { backStackEntry ->
            val bmi = backStackEntry.arguments?.getFloat("bmi") ?: 0f
            val age = backStackEntry.arguments?.getInt("age") ?: 25
            val genderStr = backStackEntry.arguments?.getString("gender") ?: "MALE"
            val gender = try { Gender.valueOf(genderStr) } catch(e: Exception) { Gender.MALE }
            val height = backStackEntry.arguments?.getFloat("height") ?: 170f
            val weight = backStackEntry.arguments?.getFloat("weight") ?: 60f
            val isNew = backStackEntry.arguments?.getBoolean("isNew") ?: false

            val viewModel: ResultViewModel = hiltViewModel()
            viewModel.init(bmi, age, gender, height, weight, isNew)

            ResultScreen(onBack = { navController.popBackStack() }, viewModel = viewModel)
        }

        composable(Screen.History.route) {
            HistoryScreen()
        }

        composable(Screen.Charts.route) {
            StatisticsScreen()
        }

        composable(Screen.Settings.route) {
            // SettingsScreen()
        }
    }
}
