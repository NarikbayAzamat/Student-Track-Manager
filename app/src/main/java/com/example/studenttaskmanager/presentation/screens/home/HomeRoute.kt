package com.example.studenttaskmanager.presentation.screens.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studenttaskmanager.presentation.common.CollectUiEvents
import com.example.studenttaskmanager.presentation.navigation.MainTab
import org.koin.androidx.compose.koinViewModel

@Composable
fun HomeRoute(
    onTabSelected: (MainTab) -> Unit,
    onTaskClick: (String) -> Unit,
    onAddTask: () -> Unit,
    onSettingsClick: () -> Unit,
    onIdeasClick: () -> Unit,
    viewModel: HomeViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    CollectUiEvents(events = viewModel.events, onUndo = viewModel::onUndo)
    HomeScreen(
        uiState = uiState,
        onTabSelected = onTabSelected,
        onTaskClick = onTaskClick,
        onToggleComplete = viewModel::onToggleComplete,
        onAddTask = onAddTask,
        onSettingsClick = onSettingsClick,
        onIdeasClick = onIdeasClick,
        onSeeAllClick = { onTabSelected(MainTab.TASKS) },
        onRetry = viewModel::onRetry
    )
}
