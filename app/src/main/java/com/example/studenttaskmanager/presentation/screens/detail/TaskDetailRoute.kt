package com.example.studenttaskmanager.presentation.screens.detail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel

@Composable
fun TaskDetailRoute(
    onBackClick: () -> Unit,
    viewModel: TaskDetailViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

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
