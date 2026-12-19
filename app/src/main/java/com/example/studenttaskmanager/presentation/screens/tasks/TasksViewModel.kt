package com.example.studenttaskmanager.presentation.screens.tasks

import androidx.lifecycle.viewModelScope
import com.example.studenttaskmanager.domain.model.SortOrder
import com.example.studenttaskmanager.domain.model.StatusFilter
import com.example.studenttaskmanager.domain.model.Task
import com.example.studenttaskmanager.domain.model.TaskCategory
import com.example.studenttaskmanager.domain.model.TaskFilter
import com.example.studenttaskmanager.domain.model.TaskPriority
import com.example.studenttaskmanager.domain.repository.AnalyticsRepository
import com.example.studenttaskmanager.domain.repository.SettingsRepository
import com.example.studenttaskmanager.domain.usecase.FilterAndSortTasksUseCase
import com.example.studenttaskmanager.domain.usecase.ObserveTasksUseCase
import com.example.studenttaskmanager.domain.usecase.RefreshTasksUseCase
import com.example.studenttaskmanager.presentation.common.ScreenState
import com.example.studenttaskmanager.presentation.common.TaskActions
import com.example.studenttaskmanager.presentation.common.TaskActionsViewModel
import com.example.studenttaskmanager.presentation.common.toMessageRes
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.time.Clock
import java.time.LocalDateTime

data class TasksUiState(
    val filter: TaskFilter = TaskFilter(),
    val sortOrder: SortOrder = SortOrder.DEADLINE,
    val now: LocalDateTime,
    val totalCount: Int = 0,
    // Empty = the user has no tasks at all; Content(emptyList()) = no task matches the search/filters
    val content: ScreenState<List<Task>> = ScreenState.Loading
)

@OptIn(ExperimentalCoroutinesApi::class)
class TasksViewModel(
    observeTasks: ObserveTasksUseCase,
    private val refreshTasks: RefreshTasksUseCase,
    private val filterAndSort: FilterAndSortTasksUseCase,
    settingsRepository: SettingsRepository,
    analytics: AnalyticsRepository,
    taskActions: TaskActions,
    private val clock: Clock
) : TaskActionsViewModel(taskActions) {

    private val filter = MutableStateFlow(TaskFilter())
    // null = the user has not picked a sort order here, so the default from Settings is used
    private val chosenSortOrder = MutableStateFlow<SortOrder?>(null)
    private val retryTrigger = MutableStateFlow(0)

    private val sortOrder = combine(chosenSortOrder, settingsRepository.settings) { chosen, settings ->
        chosen ?: settings.defaultSortOrder
    }

    val uiState: StateFlow<TasksUiState> = combine(
        retryTrigger.flatMapLatest { observeTasks() },
        filter,
        sortOrder
    ) { tasks, currentFilter, currentSortOrder ->
        val visible = filterAndSort(tasks, currentFilter, currentSortOrder)
        TasksUiState(
            filter = currentFilter,
            sortOrder = currentSortOrder,
            now = LocalDateTime.now(clock),
            totalCount = tasks.size,
            content = if (tasks.isEmpty()) ScreenState.Empty else ScreenState.Content(visible)
        )
    }
        .catch { e ->
            emit(TasksUiState(now = LocalDateTime.now(clock), content = ScreenState.Error(e.toMessageRes())))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TasksUiState(now = LocalDateTime.now(clock))
        )

    init {
        analytics.logScreenView("tasks")
    }

    fun onQueryChange(query: String) = filter.update { it.copy(query = query) }

    fun onCategoryToggle(category: TaskCategory) = filter.update { it.copy(categories = it.categories.toggle(category)) }

    fun onAllCategoriesClick() = filter.update { it.copy(categories = emptySet()) }

    fun onPriorityToggle(priority: TaskPriority) = filter.update { it.copy(priorities = it.priorities.toggle(priority)) }

    fun onStatusChange(status: StatusFilter) = filter.update { it.copy(status = status) }

    fun onFavouritesOnlyToggle() = filter.update { it.copy(favouritesOnly = !it.favouritesOnly) }

    fun onOverdueOnlyToggle() = filter.update { it.copy(overdueOnly = !it.overdueOnly) }

    // Clears the filters and the search text
    fun onResetFilters() {
        filter.value = TaskFilter()
    }

    fun onSortOrderChange(order: SortOrder) {
        chosenSortOrder.value = order
    }

    // Retry: observe the local database again and download the latest tasks from Firestore
    fun onRetry() {
        retryTrigger.value++
        launchAction { refreshTasks() }
    }

    private fun <T> Set<T>.toggle(item: T): Set<T> = if (item in this) this - item else this + item
}
