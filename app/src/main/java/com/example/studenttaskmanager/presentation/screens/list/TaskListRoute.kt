package com.example.studenttaskmanager.presentation.screens.list

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel

// Connects TaskListViewModel and the stateless TaskListScreen.
// State goes down (uiState), events go up (viewModel::onXxx).
@Composable
fun TaskListRoute(
    onTaskClick: (String) -> Unit,
    onAddClick: () -> Unit,
    onSignedOut: () -> Unit,
    viewModel: TaskListViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Analytics: this screen was opened
    LaunchedEffect(Unit) { viewModel.onScreenShown() }

    TaskListScreen(
        uiState = uiState,
        onSearchChange = viewModel::onSearchChange,
        onCategorySelected = viewModel::onCategorySelected,
        onRetry = viewModel::onRetry,
        onImportClick = viewModel::onImportClick,
        onMessageShown = viewModel::onMessageShown,
        onTaskClick = onTaskClick,
        onAddClick = onAddClick,
        onSignOutClick = {
            viewModel.onSignOutClick()
            onSignedOut()
        }
    )
}
