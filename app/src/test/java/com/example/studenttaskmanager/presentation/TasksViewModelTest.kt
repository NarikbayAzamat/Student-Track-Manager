package com.example.studenttaskmanager.presentation

import com.example.studenttaskmanager.FakeAnalyticsRepository
import com.example.studenttaskmanager.FakeReminderScheduler
import com.example.studenttaskmanager.FakeSettingsRepository
import com.example.studenttaskmanager.FakeTaskRepository
import com.example.studenttaskmanager.domain.model.AppSettings
import com.example.studenttaskmanager.domain.model.SortOrder
import com.example.studenttaskmanager.domain.model.Task
import com.example.studenttaskmanager.domain.model.TaskPriority
import com.example.studenttaskmanager.domain.usecase.DeleteTaskUseCase
import com.example.studenttaskmanager.domain.usecase.DuplicateTaskUseCase
import com.example.studenttaskmanager.domain.usecase.FilterAndSortTasksUseCase
import com.example.studenttaskmanager.domain.usecase.ObserveTasksUseCase
import com.example.studenttaskmanager.domain.usecase.RefreshTasksUseCase
import com.example.studenttaskmanager.domain.usecase.RestoreTaskUseCase
import com.example.studenttaskmanager.domain.usecase.ToggleFavouriteUseCase
import com.example.studenttaskmanager.domain.usecase.ToggleTaskCompletionUseCase
import com.example.studenttaskmanager.presentation.common.ScreenState
import com.example.studenttaskmanager.presentation.common.TaskActions
import com.example.studenttaskmanager.presentation.screens.tasks.TasksViewModel
import com.example.studenttaskmanager.testClock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TasksViewModelTest {

    // viewModelScope uses Dispatchers.Main, which does not exist in unit tests
    private val testDispatcher = UnconfinedTestDispatcher()

    private val essay = Task("1", "Essay", priority = TaskPriority.LOW, createdAt = 1)
    private val exam = Task("2", "Exam", priority = TaskPriority.HIGH, createdAt = 2)

    @Before
    fun setUp() = Dispatchers.setMain(testDispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun createViewModel(
        repository: FakeTaskRepository,
        settings: AppSettings = AppSettings()
    ): TasksViewModel {
        val reminders = FakeReminderScheduler()
        val analytics = FakeAnalyticsRepository()
        return TasksViewModel(
            observeTasks = ObserveTasksUseCase(repository),
            refreshTasks = RefreshTasksUseCase(repository),
            filterAndSort = FilterAndSortTasksUseCase(testClock),
            settingsRepository = FakeSettingsRepository(settings),
            analytics = analytics,
            taskActions = TaskActions(
                toggleCompletion = ToggleTaskCompletionUseCase(repository, reminders, analytics, testClock),
                toggleFavourite = ToggleFavouriteUseCase(repository),
                duplicate = DuplicateTaskUseCase(repository, reminders, testClock),
                delete = DeleteTaskUseCase(repository, reminders),
                restore = RestoreTaskUseCase(repository, reminders)
            ),
            clock = testClock
        )
    }

    // uiState uses stateIn(WhileSubscribed): it only works while someone collects it, like the screen
    private fun TestScope.collect(viewModel: TasksViewModel) {
        backgroundScope.launch(testDispatcher) { viewModel.uiState.collect {} }
    }

    private fun TasksViewModel.visibleIds(): List<String> {
        val content = uiState.value.content
        assertTrue("Expected Content but was $content", content is ScreenState.Content)
        return (content as ScreenState.Content).data.map { it.id }
    }

    @Test
    fun noTasks_showsEmptyState() = runTest(testDispatcher) {
        val viewModel = createViewModel(FakeTaskRepository())
        collect(viewModel)
        advanceUntilIdle()
        assertEquals(ScreenState.Empty, viewModel.uiState.value.content)
    }

    @Test
    fun defaultSortOrder_comesFromSettings_andCanBeChanged() = runTest(testDispatcher) {
        val viewModel = createViewModel(
            FakeTaskRepository(listOf(essay, exam)),
            AppSettings(defaultSortOrder = SortOrder.ALPHABETICAL)
        )
        collect(viewModel)
        advanceUntilIdle()
        assertEquals(listOf("1", "2"), viewModel.visibleIds())              // Essay, Exam

        viewModel.onSortOrderChange(SortOrder.PRIORITY)
        advanceUntilIdle()
        assertEquals(SortOrder.PRIORITY, viewModel.uiState.value.sortOrder)
        assertEquals(listOf("2", "1"), viewModel.visibleIds())              // High first
    }

    @Test
    fun search_withoutMatches_showsEmptyList_andResetBringsTasksBack() = runTest(testDispatcher) {
        val viewModel = createViewModel(FakeTaskRepository(listOf(essay, exam)))
        collect(viewModel)

        viewModel.onQueryChange("zzz")
        advanceUntilIdle()
        assertEquals(emptyList<String>(), viewModel.visibleIds())

        viewModel.onResetFilters()
        advanceUntilIdle()
        assertEquals(2, viewModel.visibleIds().size)
    }

    @Test
    fun delete_thenUndo_restoresTheTask() = runTest(testDispatcher) {
        val repository = FakeTaskRepository(listOf(essay, exam))
        val viewModel = createViewModel(repository)
        collect(viewModel)

        viewModel.onDelete(essay)
        advanceUntilIdle()
        assertEquals(listOf("2"), viewModel.visibleIds())

        viewModel.onUndo()
        advanceUntilIdle()
        assertEquals(setOf("1", "2"), viewModel.visibleIds().toSet())
    }

    @Test
    fun retry_downloadsTasksAgain() = runTest(testDispatcher) {
        val repository = FakeTaskRepository(listOf(essay))
        val viewModel = createViewModel(repository)
        collect(viewModel)

        viewModel.onRetry()
        advanceUntilIdle()

        assertEquals(1, repository.refreshCalls)
    }
}
