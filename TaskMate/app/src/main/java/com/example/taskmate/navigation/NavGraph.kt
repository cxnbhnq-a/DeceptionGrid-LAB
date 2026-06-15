package com.example.taskmate.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.taskmate.ui.screen.AddTaskScreen
import com.example.taskmate.ui.screen.DetailTaskScreen
import com.example.taskmate.ui.screen.EditTaskScreen
import com.example.taskmate.ui.screen.HomeScreen
import com.example.taskmate.ui.screen.LoginScreen
import com.example.taskmate.ui.screen.RegisterScreen
import com.example.taskmate.ui.screen.SplashScreen
import com.example.taskmate.viewmodel.AuthViewModel
import com.example.taskmate.viewmodel.TaskViewModel

@Composable
fun NavGraph(
    navController: NavHostController = rememberNavController()
) {
    // Activity-scoped view models shared across all destinations.
    val authViewModel: AuthViewModel = viewModel()
    val taskViewModel: TaskViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(navController = navController, authViewModel = authViewModel)
        }

        composable(Screen.Login.route) {
            LoginScreen(navController = navController, authViewModel = authViewModel)
        }

        composable(Screen.Register.route) {
            RegisterScreen(navController = navController, authViewModel = authViewModel)
        }

        composable(Screen.Home.route) {
            HomeScreen(
                navController = navController,
                authViewModel = authViewModel,
                taskViewModel = taskViewModel
            )
        }

        composable(Screen.AddTask.route) {
            AddTaskScreen(
                navController = navController,
                authViewModel = authViewModel,
                taskViewModel = taskViewModel
            )
        }

        composable(
            route = Screen.DetailTask.route,
            arguments = listOf(navArgument(Screen.DetailTask.ARG_TASK_ID) { type = NavType.StringType })
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getString(Screen.DetailTask.ARG_TASK_ID).orEmpty()
            DetailTaskScreen(
                navController = navController,
                taskId = taskId,
                authViewModel = authViewModel,
                taskViewModel = taskViewModel
            )
        }

        composable(
            route = Screen.EditTask.route,
            arguments = listOf(navArgument(Screen.EditTask.ARG_TASK_ID) { type = NavType.StringType })
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getString(Screen.EditTask.ARG_TASK_ID).orEmpty()
            EditTaskScreen(
                navController = navController,
                taskId = taskId,
                authViewModel = authViewModel,
                taskViewModel = taskViewModel
            )
        }
    }
}
