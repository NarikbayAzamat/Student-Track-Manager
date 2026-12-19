package com.example.studenttaskmanager.presentation.app

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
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
    // Status bar and navigation bar icons follow the APP theme, not the phone's theme.
    // Without this, choosing Light on a phone in dark mode gives white icons on a white bar.
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme       // true = dark icons
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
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
