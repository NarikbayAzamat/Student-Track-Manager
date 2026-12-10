package com.example.studenttaskmanager.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.studenttaskmanager.presentation.screens.add.AddTaskRoute
import com.example.studenttaskmanager.presentation.screens.detail.TaskDetailRoute
import com.example.studenttaskmanager.presentation.screens.detail.TaskDetailViewModel
import com.example.studenttaskmanager.presentation.screens.list.TaskListRoute
import com.example.studenttaskmanager.presentation.screens.login.LoginRoute

// Names of the screens (routes)
object Routes {
    const val LOGIN = "login"
    const val TASK_LIST = "task_list"
    const val ADD_TASK = "add_task"
    const val TASK_DETAIL = "task_detail/{${TaskDetailViewModel.TASK_ID_ARG}}"

    fun taskDetail(taskId: String) = "task_detail/$taskId"
}

// Navigation only connects the Routes. The data lives in TaskRepository,
// and each screen gets its own ViewModel from its Route.
// startDestination is LOGIN or TASK_LIST: MainActivity decides it from the saved session.
@Composable
fun AppNavigation(startDestination: String) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = startDestination) {

        composable(Routes.LOGIN) {
            LoginRoute(
                onSignedIn = {
                    // Go to the list and remove Login from the back stack,
                    // so "Back" does not return to the login screen
                    navController.navigate(Routes.TASK_LIST) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.TASK_LIST) {
            TaskListRoute(
                onTaskClick = { taskId -> navController.navigate(Routes.taskDetail(taskId)) },
                onAddClick = { navController.navigate(Routes.ADD_TASK) },
                onSignedOut = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Routes.TASK_DETAIL,
            arguments = listOf(navArgument(TaskDetailViewModel.TASK_ID_ARG) { type = NavType.StringType })
        ) { backStackEntry ->
            // Read the id from the route and give it to the screen (-> Koin -> ViewModel)
            val taskId = backStackEntry.arguments?.getString(TaskDetailViewModel.TASK_ID_ARG).orEmpty()
            TaskDetailRoute(
                taskId = taskId,
                onBackClick = { navController.navigateUp() }
            )
        }

        composable(Routes.ADD_TASK) {
            AddTaskRoute(
                onBackClick = { navController.navigateUp() }
            )
        }
    }
}
