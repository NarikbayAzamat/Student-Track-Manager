package com.example.studenttaskmanager.presentation.screens.tasks

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studenttaskmanager.presentation.common.CollectUiEvents
import com.example.studenttaskmanager.presentation.navigation.MainTab
import org.koin.androidx.compose.koinViewModel

@Composable
fun TasksRoute(
    onTabSelected: (MainTab) -> Unit,
    onTaskClick: (String) -> Unit,
    onEditTask: (String) -> Unit,
    onAddTask: () -> Unit,
    viewModel: TasksViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    CollectUiEvents(events = viewModel.events, onUndo = viewModel::onUndo)
    TasksScreen(
        uiState = uiState,
        actions = TasksActions(
            onTabSelected = onTabSelected,
            onTaskClick = onTaskClick,
            onAddTask = onAddTask,
            onEditTask = onEditTask,
            onToggleComplete = viewModel::onToggleComplete,
            onToggleFavourite = viewModel::onToggleFavourite,
            onDuplicate = viewModel::onDuplicate,
            onDelete = viewModel::onDelete,
            onQueryChange = viewModel::onQueryChange,
            onCategoryToggle = viewModel::onCategoryToggle,
            onAllCategoriesClick = viewModel::onAllCategoriesClick,
            onPriorityToggle = viewModel::onPriorityToggle,
            onStatusChange = viewModel::onStatusChange,
            onFavouritesOnlyToggle = viewModel::onFavouritesOnlyToggle,
            onOverdueOnlyToggle = viewModel::onOverdueOnlyToggle,
            onResetFilters = viewModel::onResetFilters,
            onSortOrderChange = viewModel::onSortOrderChange,
            onRetry = viewModel::onRetry
        )
    )
}
