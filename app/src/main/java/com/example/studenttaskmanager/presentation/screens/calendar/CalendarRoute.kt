package com.example.studenttaskmanager.presentation.screens.calendar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studenttaskmanager.presentation.common.CollectUiEvents
import com.example.studenttaskmanager.presentation.navigation.MainTab
import org.koin.androidx.compose.koinViewModel
import java.time.LocalDate

@Composable
fun CalendarRoute(
    onTabSelected: (MainTab) -> Unit,
    onTaskClick: (String) -> Unit,
    onAddTask: (LocalDate) -> Unit,
    viewModel: CalendarViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    CollectUiEvents(events = viewModel.events, onUndo = viewModel::onUndo)
    CalendarScreen(
        uiState = uiState,
        actions = CalendarActions(
            onTabSelected = onTabSelected,
            onTaskClick = onTaskClick,
            onToggleComplete = viewModel::onToggleComplete,
            onAddTask = onAddTask,
            onDateSelected = viewModel::onDateSelected,
            onPreviousMonth = viewModel::onPreviousMonth,
            onNextMonth = viewModel::onNextMonth,
            onTodayClick = viewModel::onTodayClick,
            onRetry = viewModel::onRetry
        )
    )
}
