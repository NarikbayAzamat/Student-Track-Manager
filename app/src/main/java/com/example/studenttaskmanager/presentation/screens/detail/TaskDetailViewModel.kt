package com.example.studenttaskmanager.presentation.screens.detail

import androidx.lifecycle.viewModelScope
import com.example.studenttaskmanager.R
import com.example.studenttaskmanager.domain.model.Task
import com.example.studenttaskmanager.domain.repository.AnalyticsRepository
import com.example.studenttaskmanager.domain.usecase.ObserveTaskUseCase
import com.example.studenttaskmanager.presentation.common.ScreenState
import com.example.studenttaskmanager.presentation.common.TaskActions
import com.example.studenttaskmanager.presentation.common.TaskActionsViewModel
import com.example.studenttaskmanager.presentation.common.UiEvent
import com.example.studenttaskmanager.presentation.common.toMessageRes
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.Clock
import java.time.LocalDateTime

data class TaskDetailUiState(
    val now: LocalDateTime,
    // Empty = there is no task with this id (for example it was deleted on another phone)
    val content: ScreenState<Task> = ScreenState.Loading
)

// taskId is the navigation argument; the Route passes it to Koin with parametersOf(taskId)
@OptIn(ExperimentalCoroutinesApi::class)
class TaskDetailViewModel(
    private val taskId: String,
    observeTask: ObserveTaskUseCase,
    analytics: AnalyticsRepository,
    taskActions: TaskActions,
    private val clock: Clock
) : TaskActionsViewModel(taskActions) {

    private val retryTrigger = MutableStateFlow(0)

    // Live: if the task changes (on this or another phone), the screen updates
    val uiState: StateFlow<TaskDetailUiState> = retryTrigger
        .flatMapLatest { observeTask(taskId) }
        .map { task ->
            TaskDetailUiState(
                now = LocalDateTime.now(clock),
                content = if (task == null) ScreenState.Empty else ScreenState.Content(task)
            )
        }
        .catch { e -> emit(TaskDetailUiState(LocalDateTime.now(clock), ScreenState.Error(e.toMessageRes()))) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TaskDetailUiState(now = LocalDateTime.now(clock))
        )

    init {
        analytics.logScreenView("task_detail")
    }

    fun onRetry() {
        retryTrigger.value++
    }

    // Called after the user confirmed the dialog. No "Undo" here, because the screen closes.
    fun onDeleteConfirmed() {
        val task = (uiState.value.content as? ScreenState.Content)?.data ?: return
        launchAction {
            actions.delete(task)
            sendEvent(UiEvent.ShowMessage(R.string.message_task_deleted))
            sendEvent(UiEvent.NavigateBack)
        }
    }

    // After "Duplicate" the new copy is opened
    override fun onDuplicated(copy: Task) {
        sendEvent(UiEvent.OpenTask(copy.id))
    }
}
