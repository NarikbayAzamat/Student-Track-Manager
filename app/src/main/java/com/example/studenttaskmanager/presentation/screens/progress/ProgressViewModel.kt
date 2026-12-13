package com.example.studenttaskmanager.presentation.screens.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studenttaskmanager.domain.model.TaskStatistics
import com.example.studenttaskmanager.domain.repository.AnalyticsRepository
import com.example.studenttaskmanager.domain.usecase.GetTaskStatisticsUseCase
import com.example.studenttaskmanager.domain.usecase.ObserveTasksUseCase
import com.example.studenttaskmanager.presentation.common.ScreenState
import com.example.studenttaskmanager.presentation.common.toMessageRes
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class ProgressUiState(
    val content: ScreenState<TaskStatistics> = ScreenState.Loading
)

// Statistics are calculated from the real tasks every time they change
@OptIn(ExperimentalCoroutinesApi::class)
class ProgressViewModel(
    observeTasks: ObserveTasksUseCase,
    getStatistics: GetTaskStatisticsUseCase,
    analytics: AnalyticsRepository
) : ViewModel() {

    private val retryTrigger = MutableStateFlow(0)

    val uiState: StateFlow<ProgressUiState> = retryTrigger
        .flatMapLatest { observeTasks() }
        .map { tasks ->
            ProgressUiState(
                content = if (tasks.isEmpty()) ScreenState.Empty else ScreenState.Content(getStatistics(tasks))
            )
        }
        .catch { e -> emit(ProgressUiState(ScreenState.Error(e.toMessageRes()))) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ProgressUiState()
        )

    init {
        analytics.logScreenView("progress")
    }

    fun onRetry() {
        retryTrigger.value++
    }
}
