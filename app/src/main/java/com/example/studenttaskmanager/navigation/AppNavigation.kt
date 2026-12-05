package com.example.studenttaskmanager.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.studenttaskmanager.data.Task
import com.example.studenttaskmanager.data.sampleTasks
import com.example.studenttaskmanager.ui.screens.AddTaskScreen
import com.example.studenttaskmanager.ui.screens.TaskDetailScreen
import com.example.studenttaskmanager.ui.screens.TaskListScreen

// Names of the screens (routes)
object Routes {
    const val TASK_LIST = "task_list"
    const val ADD_TASK = "add_task"
    const val TASK_DETAIL = "task_detail/{taskId}"

    fun taskDetail(taskId: Int) = "task_detail/$taskId"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    // The list of tasks lives here so all screens share it.
    // For now it is only in memory (local storage comes later in the semester).
    val tasks = remember { mutableStateListOf<Task>().apply { addAll(sampleTasks) } }

    NavHost(navController = navController, startDestination = Routes.TASK_LIST) {

        composable(Routes.TASK_LIST) {
            TaskListScreen(
                tasks = tasks,
                onTaskClick = { taskId -> navController.navigate(Routes.taskDetail(taskId)) },
                onAddClick = { navController.navigate(Routes.ADD_TASK) }
            )
        }

        composable(
            route = Routes.TASK_DETAIL,
            arguments = listOf(navArgument("taskId") { type = NavType.IntType })
        ) { backStackEntry ->
            // Read the id from the route and find the task with this id
            val taskId = backStackEntry.arguments?.getInt("taskId") ?: -1
            val task = tasks.find { it.id == taskId }

            TaskDetailScreen(
                task = task,
                onBackClick = { navController.navigateUp() },
                onCompletedChange = { checked ->
                    val index = tasks.indexOfFirst { it.id == taskId }
                    if (index != -1) {
                        tasks[index] = tasks[index].copy(isCompleted = checked)
                    }
                },
                onDeleteClick = {
                    tasks.removeAll { it.id == taskId }
                    navController.navigateUp()
                }
            )
        }

        composable(Routes.ADD_TASK) {
            AddTaskScreen(
                onBackClick = { navController.navigateUp() },
                onSaveClick = { title, description, category ->
                    val newId = (tasks.maxOfOrNull { it.id } ?: 0) + 1
                    // New task goes to the top of the list
                    tasks.add(0, Task(newId, title, description, category, isCompleted = false))
                    navController.navigateUp()
                }
            )
        }
    }
}
