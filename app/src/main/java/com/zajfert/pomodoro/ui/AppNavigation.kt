package com.zajfert.pomodoro.ui

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.zajfert.pomodoro.ui.screens.PomodoroScreen
import com.zajfert.pomodoro.ui.screens.settings.SettingsScreen
import com.zajfert.pomodoro.ui.screens.tasks.TasksScreen

object Routes {
    const val POMODORO = "pomodoro"
    const val SETTINGS = "settings"
    const val TASKS = "tasks"
}

@Composable
fun AppNavigation(mainViewModel: MainViewModel = hiltViewModel()) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = Routes.POMODORO,
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None }
    ) {
        composable(Routes.POMODORO) {
            PomodoroScreen(
                mainViewModel = mainViewModel,
                onNavigateToSettings = { navController.navigate(Routes.SETTINGS) },
                onNavigateToTasks = { navController.navigate(Routes.TASKS) }
            )
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.TASKS) {
            TasksScreen(onBack = { navController.popBackStack() })
        }
    }
}
