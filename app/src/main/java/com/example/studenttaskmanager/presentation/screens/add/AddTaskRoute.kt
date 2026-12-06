package com.example.studenttaskmanager.presentation.screens.add

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun AddTaskRoute(
    onBackClick: () -> Unit,
    viewModel: AddTaskViewModel = viewModel(factory = AddTaskViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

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
