package com.example.studenttaskmanager.presentation.screens.detail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun TaskDetailRoute(
    taskId: String,
    onBackClick: () -> Unit,
    // Koin creates the ViewModel and passes taskId as its first constructor parameter
    viewModel: TaskDetailViewModel = koinViewModel { parametersOf(taskId) }
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Analytics: this screen was opened
    LaunchedEffect(Unit) { viewModel.onScreenShown() }

    // After the task is deleted, go back to the list
    LaunchedEffect(uiState.isDeleted) {
        if (uiState.isDeleted) onBackClick()
    }

    TaskDetailScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onCompletedChange = viewModel::onCompletedChange,
        onDeleteClick = viewModel::onDeleteClick
    )
}
