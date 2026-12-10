package com.example.studenttaskmanager

import androidx.lifecycle.SavedStateHandle
import com.example.studenttaskmanager.domain.model.Task
import com.example.studenttaskmanager.presentation.screens.list.TaskListViewModel
import com.example.studenttaskmanager.presentation.screens.list.TasksState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TaskListViewModelTest {

    // viewModelScope uses Dispatchers.Main, which does not exist in unit tests,
    // so we replace it with a test dispatcher.
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // uiState is built with stateIn(WhileSubscribed), so it only works while someone collects it,
    // like the screen does. backgroundScope is cancelled at the end of the test.
    private fun TestScope.startCollecting(viewModel: TaskListViewModel) {
        backgroundScope.launch(testDispatcher) { viewModel.uiState.collect {} }
    }

    private fun successTasks(viewModel: TaskListViewModel): List<Task> {
        val state = viewModel.uiState.value.tasksState
        assertTrue("Expected Success but was $state", state is TasksState.Success)
        return (state as TasksState.Success).tasks
    }

    @Test
    fun stateStartsAsLoading_thenShowsTheLiveList() = runTest(testDispatcher) {
        val viewModel = TaskListViewModel(SavedStateHandle(), FakeTaskRepository(), FakeAuthRepository(), FakeAnalyticsRepository())
        assertTrue(viewModel.uiState.value.tasksState is TasksState.Loading)

        startCollecting(viewModel)
        advanceUntilIdle()

        assertEquals(12, successTasks(viewModel).size)
    }

    @Test
    fun listUpdatesLive_whenRepositoryChanges() = runTest(testDispatcher) {
        val repository = FakeTaskRepository()
        val viewModel = TaskListViewModel(SavedStateHandle(), repository, FakeAuthRepository(), FakeAnalyticsRepository())
        startCollecting(viewModel)
        advanceUntilIdle()

        // Like a change made in the Firebase console
        repository.tasks.update { it.drop(2) }
        advanceUntilIdle()

        assertEquals(10, successTasks(viewModel).size)
    }

    @Test
    fun onCategorySelected_showsOnlyTasksOfThatCategory() = runTest(testDispatcher) {
        val viewModel = TaskListViewModel(SavedStateHandle(), FakeTaskRepository(), FakeAuthRepository(), FakeAnalyticsRepository())
        startCollecting(viewModel)

        viewModel.onCategorySelected("Exam")
        advanceUntilIdle()

        val tasks = successTasks(viewModel)
        assertTrue(tasks.isNotEmpty())
        assertTrue(tasks.all { it.category == "Exam" })
    }

    @Test
    fun onSearchChange_findsTasksByTitle() = runTest(testDispatcher) {
        val viewModel = TaskListViewModel(SavedStateHandle(), FakeTaskRepository(), FakeAuthRepository(), FakeAnalyticsRepository())
        startCollecting(viewModel)

        viewModel.onSearchChange("database")
        advanceUntilIdle()

        assertEquals(listOf("Prepare for Database Exam"), successTasks(viewModel).map { it.title })
    }

    @Test
    fun errorInTheFlow_isShown_andRetryLoadsAgain() = runTest(testDispatcher) {
        val repository = FakeTaskRepository().apply { failToLoad = true }
        val viewModel = TaskListViewModel(SavedStateHandle(), repository, FakeAuthRepository(), FakeAnalyticsRepository())
        startCollecting(viewModel)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.tasksState is TasksState.Error)

        repository.failToLoad = false
        viewModel.onRetry()
        advanceUntilIdle()

        assertEquals(12, successTasks(viewModel).size)
    }

    @Test
    fun importWithoutInternet_showsMessage_andDoesNotCrash() = runTest(testDispatcher) {
        val repository = FakeTaskRepository().apply { noInternet = true }
        val viewModel = TaskListViewModel(SavedStateHandle(), repository, FakeAuthRepository(), FakeAnalyticsRepository())
        startCollecting(viewModel)

        viewModel.onImportClick()
        advanceUntilIdle()

        val message = viewModel.uiState.value.message
        assertNotNull(message)
        assertTrue(message!!.contains("No internet"))
    }

    @Test
    fun import_logsAnAnalyticsEvent() = runTest(testDispatcher) {
        val analytics = FakeAnalyticsRepository()
        val viewModel = TaskListViewModel(SavedStateHandle(), FakeTaskRepository(), FakeAuthRepository(), analytics)
        startCollecting(viewModel)

        viewModel.onScreenShown()
        viewModel.onImportClick()
        advanceUntilIdle()

        assertEquals(listOf("screen_view:task_list", "example_tasks_imported:1"), analytics.events)
    }
}
