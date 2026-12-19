package com.example.studenttaskmanager.presentation.screens.calendar

import androidx.lifecycle.viewModelScope
import com.example.studenttaskmanager.domain.model.SortOrder
import com.example.studenttaskmanager.domain.model.Task
import com.example.studenttaskmanager.domain.repository.AnalyticsRepository
import com.example.studenttaskmanager.domain.usecase.FilterAndSortTasksUseCase
import com.example.studenttaskmanager.domain.usecase.ObserveTasksUseCase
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
import kotlinx.coroutines.flow.stateIn
import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth

data class CalendarUiState(
    val month: YearMonth,                          // the month shown in the grid
    val selectedDate: LocalDate,
    val now: LocalDateTime,
    val taskCountByDate: Map<LocalDate, Int> = emptyMap(),   // dots under the days
    val overdueDates: Set<LocalDate> = emptySet(),           // red dot: unfinished tasks in the past
    val selectedDayTasks: ScreenState<List<Task>> = ScreenState.Loading
) {
    val today: LocalDate get() = now.toLocalDate()
}

@OptIn(ExperimentalCoroutinesApi::class)
class CalendarViewModel(
    observeTasks: ObserveTasksUseCase,
    private val filterAndSort: FilterAndSortTasksUseCase,
    analytics: AnalyticsRepository,
    taskActions: TaskActions,
    private val clock: Clock
) : TaskActionsViewModel(taskActions) {

    private val today = LocalDate.now(clock)
    private val month = MutableStateFlow(YearMonth.from(today))
    private val selectedDate = MutableStateFlow(today)
    private val retryTrigger = MutableStateFlow(0)

    val uiState: StateFlow<CalendarUiState> = combine(
        retryTrigger.flatMapLatest { observeTasks() },
        month,
        selectedDate
    ) { tasks, month, selected ->
        val now = LocalDateTime.now(clock)
        val withDate = tasks.filter { it.dueDate != null }
        val dayTasks = filterAndSort.sort(tasks.filter { it.dueDate == selected }, SortOrder.DEADLINE)
        CalendarUiState(
            month = month,
            selectedDate = selected,
            now = now,
            taskCountByDate = withDate.groupingBy { it.dueDate ?: selected }.eachCount(),
            overdueDates = withDate.filter { !it.isCompleted && it.dueDate?.isBefore(now.toLocalDate()) == true }
                .mapNotNull { it.dueDate }
                .toSet(),
            selectedDayTasks = if (dayTasks.isEmpty()) ScreenState.Empty else ScreenState.Content(dayTasks)
        )
    }
        .catch { e -> emit(initialState().copy(selectedDayTasks = ScreenState.Error(e.toMessageRes()))) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = initialState()
        )

    init {
        analytics.logScreenView("calendar")
    }

    private fun initialState() = CalendarUiState(
        month = month.value,
        selectedDate = selectedDate.value,
        now = LocalDateTime.now(clock)
    )

    fun onDateSelected(date: LocalDate) {
        selectedDate.value = date
        month.value = YearMonth.from(date)
    }

    fun onPreviousMonth() {
        month.value = month.value.minusMonths(1)
    }

    fun onNextMonth() {
        month.value = month.value.plusMonths(1)
    }

    fun onTodayClick() = onDateSelected(LocalDate.now(clock))

    fun onRetry() {
        retryTrigger.value++
    }
}
