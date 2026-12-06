package com.example.studenttaskmanager.presentation.screens.detail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun TaskDetailRoute(
    onBackClick: () -> Unit,
    viewModel: TaskDetailViewModel = viewModel(factory = TaskDetailViewModel.Factory)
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
