package com.example.taskmate.navigation

/**
 * Type-safe destinations for the Navigation Compose graph.
 */
sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object Home : Screen("home")
    data object AddTask : Screen("add_task")

    data object DetailTask : Screen("detail_task/{taskId}") {
        const val ARG_TASK_ID = "taskId"
        fun createRoute(taskId: String) = "detail_task/$taskId"
    }

    data object EditTask : Screen("edit_task/{taskId}") {
        const val ARG_TASK_ID = "taskId"
        fun createRoute(taskId: String) = "edit_task/$taskId"
    }
}
