package com.matrusneh.health.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.matrusneh.health.ui.screens.*
import com.matrusneh.health.viewmodel.HealthViewModel

@Composable
fun AppNavigation(viewModel: HealthViewModel) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "splash") {
        composable("splash") {
            SplashScreen(navController = navController, viewModel = viewModel)
        }
        composable("login") {
            LoginScreen(navController = navController, viewModel = viewModel)
        }
        composable("register") {
            RegisterScreen(navController = navController, viewModel = viewModel)
        }
        composable("profile_setup") {
            ProfileSetupScreen(navController = navController, viewModel = viewModel, isEditMode = false)
        }
        composable("profile_edit") {
            ProfileSetupScreen(navController = navController, viewModel = viewModel, isEditMode = true)
        }
        composable("home") {
            HomeScreen(navController = navController, viewModel = viewModel)
        }
        composable("kick_counter") {
            KickCounterScreen(navController = navController, viewModel = viewModel)
        }
        composable("nutrition") {
            NutritionScreen(navController = navController, viewModel = viewModel)
        }
        composable("baby_growth") {
            BabyGrowthScreen(navController = navController, viewModel = viewModel)
        }
        composable("danger_signs") {
            DangerSignsScreen(navController = navController, viewModel = viewModel)
        }
        composable("contraction_timer") {
            ContractionTimerScreen(navController = navController)
        }
        composable("checkup") {
            CheckupScreen(navController = navController, viewModel = viewModel)
        }
        composable("reports") {
            ReportsScreen(navController = navController, viewModel = viewModel)
        }
    }
}
