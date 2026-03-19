package com.sudokukids.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.sudokukids.data.Difficulty
import com.sudokukids.ui.screens.GameScreen
import com.sudokukids.ui.screens.HomeScreen
import com.sudokukids.ui.screens.SettingsScreen
import com.sudokukids.ui.screens.SplashScreen
import com.sudokukids.viewmodel.GameViewModel

object Routes {
    const val SPLASH = "splash"
    const val HOME = "home"
    const val GAME = "game/{difficulty}"
    const val SETTINGS = "settings"

    fun game(difficulty: Difficulty) = "game/${difficulty.name}"
}

@Composable
fun SudokuNavHost() {
    val navController = rememberNavController()
    val gameViewModel: GameViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(
                onSplashComplete = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.HOME) {
            HomeScreen(
                onPlayClicked = { difficulty ->
                    navController.navigate(Routes.game(difficulty))
                },
                onSettingsClicked = {
                    navController.navigate(Routes.SETTINGS)
                }
            )
        }

        composable(
            route = Routes.GAME,
            arguments = listOf(navArgument("difficulty") { type = NavType.StringType })
        ) { backStackEntry ->
            val difficultyName = backStackEntry.arguments?.getString("difficulty") ?: "EASY"
            val difficulty = Difficulty.valueOf(difficultyName)
            GameScreen(
                difficulty = difficulty,
                viewModel = gameViewModel,
                onNavigateHome = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                viewModel = gameViewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
