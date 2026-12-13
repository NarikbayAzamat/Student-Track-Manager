package com.example.studenttaskmanager.presentation.app

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.example.studenttaskmanager.domain.model.ThemeMode
import com.example.studenttaskmanager.presentation.common.LocalSnackbarController
import com.example.studenttaskmanager.presentation.common.SnackbarController
import com.example.studenttaskmanager.presentation.navigation.AppNavigation
import com.example.studenttaskmanager.presentation.theme.StudentTaskManagerTheme
import org.koin.androidx.compose.koinViewModel

// Root of the UI: theme (from Settings) + one Snackbar host for all screens + the NavHost
@Composable
fun StudentTaskManagerApp(viewModel: MainViewModel = koinViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val darkTheme = when (uiState.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val snackbarHostState = remember { SnackbarHostState() }
    val appScope = rememberCoroutineScope()
    val snackbarController = remember { SnackbarController(snackbarHostState, appScope) }
    val navController = rememberNavController()

    StudentTaskManagerTheme(darkTheme = darkTheme) {
        CompositionLocalProvider(LocalSnackbarController provides snackbarController) {
            AppNavigation(navController = navController, startDestination = uiState.startDestination)
        }
    }
}
