package com.example.studenttaskmanager.presentation.screens.add

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel

@Composable
fun AddTaskRoute(
    onBackClick: () -> Unit,
    viewModel: AddTaskViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Analytics: this screen was opened
    LaunchedEffect(Unit) { viewModel.onScreenShown() }

    // When the repository has saved the task, go back to the list
    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) onBackClick()
    }

    AddTaskScreen(
        uiState = uiState,
        onTitleChange = viewModel::onTitleChange,
        onDescriptionChange = viewModel::onDescriptionChange,
        onCategorySelected = viewModel::onCategorySelected,
        onSaveClick = viewModel::onSaveClick,
        onBackClick = onBackClick
    )
}
