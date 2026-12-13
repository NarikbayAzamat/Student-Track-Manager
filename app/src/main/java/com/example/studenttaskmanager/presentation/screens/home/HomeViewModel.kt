package com.example.studenttaskmanager.presentation.screens.home

import androidx.annotation.StringRes
import androidx.lifecycle.viewModelScope
import com.example.studenttaskmanager.R
import com.example.studenttaskmanager.domain.model.Task
import com.example.studenttaskmanager.domain.model.TaskPriority
import com.example.studenttaskmanager.domain.model.TaskStatistics
import com.example.studenttaskmanager.domain.model.SortOrder
import com.example.studenttaskmanager.domain.repository.AnalyticsRepository
import com.example.studenttaskmanager.domain.repository.AuthRepository
import com.example.studenttaskmanager.domain.usecase.FilterAndSortTasksUseCase
import com.example.studenttaskmanager.domain.usecase.GetTaskStatisticsUseCase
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
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.Clock
import java.time.LocalDateTime

// What the Home screen shows when there are tasks
data class HomeContent(
    val statistics: TaskStatistics,
    val todayTasks: List<Task>,         // due today (done ones too, so the progress makes sense)
    val highPriorityTasks: List<Task>,  // not done, high priority
    val upcomingTasks: List<Task>       // not done, due in the next 7 days (after today)
)

data class HomeUiState(
    @param:StringRes val greetingRes: Int,
    val userName: String,
    val now: LocalDateTime,
    val content: ScreenState<HomeContent> = ScreenState.Loading
)

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    observeTasks: ObserveTasksUseCase,
    private val refreshTasks: RefreshTasksUseCase,
    private val getStatistics: GetTaskStatisticsUseCase,
    private val filterAndSort: FilterAndSortTasksUseCase,
    authRepository: AuthRepository,
    analytics: AnalyticsRepository,
    taskActions: TaskActions,
    private val clock: Clock
) : TaskActionsViewModel(taskActions) {

    // "azamat@kbtu.kz" -> "Azamat"
    private val userName = authRepository.currentUserEmail
        ?.substringBefore('@')
        ?.replaceFirstChar { it.uppercase() }
        .orEmpty()

    // Retry increases this number; flatMapLatest then starts observing again
    private val retryTrigger = MutableStateFlow(0)

    val uiState: StateFlow<HomeUiState> = retryTrigger
        .flatMapLatest { observeTasks() }
        .map { tasks -> buildState(tasks) }
        .catch { e -> emit(baseState().copy(content = ScreenState.Error(e.toMessageRes()))) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = baseState()
        )

    init {
        analytics.logScreenView("home")
    }

    // Retry: observe the local database again and download the latest tasks from Firestore
    fun onRetry() {
        retryTrigger.value++
        launchAction { refreshTasks() }
    }

    private fun baseState(): HomeUiState {
        val now = LocalDateTime.now(clock)
        return HomeUiState(greetingRes = greetingFor(now.hour), userName = userName, now = now)
    }

    private fun buildState(tasks: List<Task>): HomeUiState {
        val state = baseState()
        if (tasks.isEmpty()) return state.copy(content = ScreenState.Empty)
        val today = state.now.toLocalDate()
        val pending = filterAndSort.sort(tasks.filter { !it.isCompleted }, SortOrder.DEADLINE)
        val content = HomeContent(
            statistics = getStatistics(tasks),
            todayTasks = filterAndSort.sort(tasks.filter { it.dueDate == today }, SortOrder.DEADLINE)
                .sortedBy { it.isCompleted },                     // not done first
            highPriorityTasks = pending.filter { it.priority == TaskPriority.HIGH }.take(MAX_ITEMS),
            upcomingTasks = pending.filter { task ->
                val date = task.dueDate
                date != null && date.isAfter(today) && !date.isAfter(today.plusDays(UPCOMING_DAYS))
            }.take(MAX_ITEMS)
        )
        return state.copy(content = ScreenState.Content(content))
    }

    @StringRes
    private fun greetingFor(hour: Int): Int = when (hour) {
        in 5..11 -> R.string.greeting_morning
        in 12..16 -> R.string.greeting_afternoon
        in 17..21 -> R.string.greeting_evening
        else -> R.string.greeting_night
    }

    private companion object {
        const val MAX_ITEMS = 3
        const val UPCOMING_DAYS = 7L
    }
}
