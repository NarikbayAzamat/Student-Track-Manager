package com.example.studenttaskmanager.presentation.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.studenttaskmanager.R
import com.example.studenttaskmanager.presentation.screens.calendar.CalendarRoute
import com.example.studenttaskmanager.presentation.screens.detail.TaskDetailRoute
import com.example.studenttaskmanager.presentation.screens.edit.AddEditTaskRoute
import com.example.studenttaskmanager.presentation.screens.home.HomeRoute
import com.example.studenttaskmanager.presentation.screens.ideas.IdeasRoute
import com.example.studenttaskmanager.presentation.screens.login.LoginRoute
import com.example.studenttaskmanager.presentation.screens.progress.ProgressRoute
import com.example.studenttaskmanager.presentation.screens.settings.SettingsRoute
import com.example.studenttaskmanager.presentation.screens.tasks.TasksRoute
import java.time.LocalDate

// Names (routes) of all screens
object Routes {
    const val LOGIN = "login"
    const val HOME = "home"
    const val TASKS = "tasks"
    const val CALENDAR = "calendar"
    const val PROGRESS = "progress"
    const val SETTINGS = "settings"
    const val IDEAS = "ideas"

    const val ARG_TASK_ID = "taskId"
    const val ARG_DATE = "date"

    // Required argument: the id of the task to show
    const val TASK_DETAIL = "task/{$ARG_TASK_ID}"
    // Optional arguments: taskId (edit mode) and date (new task from the Calendar)
    const val TASK_EDIT = "task_edit?$ARG_TASK_ID={$ARG_TASK_ID}&$ARG_DATE={$ARG_DATE}"

    fun taskDetail(taskId: String) = "task/$taskId"
    fun editTask(taskId: String) = "task_edit?$ARG_TASK_ID=$taskId"
    fun addTask(date: LocalDate? = null) = if (date == null) "task_edit" else "task_edit?$ARG_DATE=$date"
}

// The 4 screens of the bottom navigation bar
enum class MainTab(val route: String, @param:StringRes val labelRes: Int, @param:DrawableRes val iconRes: Int) {
    HOME(Routes.HOME, R.string.tab_home, R.drawable.ic_home),
    TASKS(Routes.TASKS, R.string.tab_tasks, R.drawable.ic_tasks),
    CALENDAR(Routes.CALENDAR, R.string.tab_calendar, R.drawable.ic_calendar),
    PROGRESS(Routes.PROGRESS, R.string.tab_progress, R.drawable.ic_progress)
}

// Bottom-bar navigation: one copy of each tab on the back stack, and each tab keeps its scroll state
fun NavHostController.navigateToTab(tab: MainTab) {
    navigate(tab.route) {
        popUpTo(Routes.HOME) { saveState = true }   // Home is always the root after sign in
        launchSingleTop = true
        restoreState = true
    }
}

// The NavHost connects routes to screens. No business logic here:
// every screen gets its data from its own ViewModel.
@Composable
fun AppNavigation(navController: NavHostController, startDestination: String) {
    // Go back only from a fully shown screen: a fast double tap must not pop two screens
    val back: () -> Unit = {
        if (navController.currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED) {
            navController.popBackStack()
        }
    }
    val openTask: (String) -> Unit = { id -> navController.navigate(Routes.taskDetail(id)) }
    val editTask: (String) -> Unit = { id -> navController.navigate(Routes.editTask(id)) }
    val addTask: (LocalDate?) -> Unit = { date -> navController.navigate(Routes.addTask(date)) }
    val selectTab: (MainTab) -> Unit = { tab -> navController.navigateToTab(tab) }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = { fadeIn(tween(ANIMATION_MS)) },
        exitTransition = { fadeOut(tween(ANIMATION_MS)) },
        popEnterTransition = { fadeIn(tween(ANIMATION_MS)) },
        popExitTransition = { fadeOut(tween(ANIMATION_MS)) }
    ) {
        composable(Routes.LOGIN) {
            LoginRoute(
                onSignedIn = {
                    // Remove Login from the back stack, so Back does not return to it
                    navController.navigate(Routes.HOME) { popUpTo(Routes.LOGIN) { inclusive = true } }
                }
            )
        }
        composable(Routes.HOME) {
            HomeRoute(
                onTabSelected = selectTab,
                onTaskClick = openTask,
                onAddTask = { addTask(null) },
                onSettingsClick = { navController.navigate(Routes.SETTINGS) },
                onIdeasClick = { navController.navigate(Routes.IDEAS) }
            )
        }
        composable(Routes.TASKS) {
            TasksRoute(
                onTabSelected = selectTab,
                onTaskClick = openTask,
                onEditTask = editTask,
                onAddTask = { addTask(null) }
            )
        }
        composable(Routes.CALENDAR) {
            CalendarRoute(
                onTabSelected = selectTab,
                onTaskClick = openTask,
                onAddTask = { date -> addTask(date) }
            )
        }
        composable(Routes.PROGRESS) {
            ProgressRoute(onTabSelected = selectTab)
        }
        composable(
            route = Routes.TASK_DETAIL,
            arguments = listOf(navArgument(Routes.ARG_TASK_ID) { type = NavType.StringType })
        ) { backStackEntry ->
            // The argument is read here and passed to the ViewModel
            val taskId = backStackEntry.arguments?.getString(Routes.ARG_TASK_ID).orEmpty()
            TaskDetailRoute(taskId = taskId, onBack = back, onEdit = editTask, onOpenTask = { id ->
                navController.navigate(Routes.taskDetail(id)) { popUpTo(Routes.TASK_DETAIL) { inclusive = true } }
            })
        }
        composable(
            route = Routes.TASK_EDIT,
            arguments = listOf(
                navArgument(Routes.ARG_TASK_ID) { type = NavType.StringType; nullable = true; defaultValue = null },
                navArgument(Routes.ARG_DATE) { type = NavType.StringType; nullable = true; defaultValue = null }
            )
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getString(Routes.ARG_TASK_ID)
            val date = backStackEntry.arguments?.getString(Routes.ARG_DATE)
            AddEditTaskRoute(taskId = taskId, initialDate = date, onBack = back)
        }
        composable(Routes.SETTINGS) {
            SettingsRoute(
                onBack = back,
                onSignedOut = {
                    // Clear the whole back stack: after sign out only Login is left
                    navController.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } }
                }
            )
        }
        composable(Routes.IDEAS) {
            IdeasRoute(onBack = back)
        }
    }
}

private const val ANIMATION_MS = 250
