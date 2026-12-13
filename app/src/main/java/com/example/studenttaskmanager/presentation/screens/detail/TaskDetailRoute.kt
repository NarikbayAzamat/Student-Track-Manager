package com.example.studenttaskmanager.presentation.screens.detail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studenttaskmanager.presentation.common.CollectUiEvents
import com.example.studenttaskmanager.presentation.common.UiEvent
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun TaskDetailRoute(
    taskId: String,
    onBack: () -> Unit,
    onEdit: (String) -> Unit,
    onOpenTask: (String) -> Unit,
    // The navigation argument goes to the ViewModel's constructor
    viewModel: TaskDetailViewModel = koinViewModel { parametersOf(taskId) }
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    CollectUiEvents(
        events = viewModel.events,
        onUndo = viewModel::onUndo,
        onEvent = { event ->
            when (event) {
                UiEvent.NavigateBack -> onBack()
                is UiEvent.OpenTask -> onOpenTask(event.taskId)
                is UiEvent.ShowMessage -> Unit   // already shown by CollectUiEvents
            }
        }
    )
    TaskDetailScreen(
        uiState = uiState,
        onBack = onBack,
        onEdit = onEdit,
        onToggleComplete = viewModel::onToggleComplete,
        onToggleFavourite = viewModel::onToggleFavourite,
        onDuplicate = viewModel::onDuplicate,
        onDeleteConfirmed = viewModel::onDeleteConfirmed,
        onRetry = viewModel::onRetry
    )
}
