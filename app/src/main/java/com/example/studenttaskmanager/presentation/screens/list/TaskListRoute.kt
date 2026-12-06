package com.example.studenttaskmanager.presentation.screens.list

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

// Connects TaskListViewModel and the stateless TaskListScreen.
// State goes down (uiState), events go up (viewModel::onXxx).
@Composable
fun TaskListRoute(
    onTaskClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    viewModel: TaskListViewModel = viewModel(factory = TaskListViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    TaskListScreen(
        uiState = uiState,
        onSearchChange = viewModel::onSearchChange,
        onCategorySelected = viewModel::onCategorySelected,
        onRetry = viewModel::onRetry,
        onSimulateErrorClick = viewModel::onSimulateErrorClick,
        onTaskClick = onTaskClick,
        onAddClick = onAddClick
    )
}
