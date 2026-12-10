package com.example.studenttaskmanager

import androidx.lifecycle.SavedStateHandle
import com.example.studenttaskmanager.presentation.screens.list.TaskListViewModel
import com.example.studenttaskmanager.presentation.screens.list.TasksState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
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
class TaskListViewModelTest {

    // viewModelScope uses Dispatchers.Main, which does not exist in unit tests,
    // so we replace it with a test dispatcher.
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun stateStartsAsLoading_thenSuccess() = runTest(testDispatcher) {
        val viewModel = TaskListViewModel(SavedStateHandle(), FakeTaskRepository(), FakeAuthRepository())

        assertTrue(viewModel.uiState.value.tasksState is TasksState.Loading)

        advanceUntilIdle()

        val state = viewModel.uiState.value.tasksState
        assertTrue(state is TasksState.Success)
        assertEquals(12, (state as TasksState.Success).tasks.size)
    }

    @Test
    fun onCategorySelected_showsOnlyTasksOfThatCategory() = runTest(testDispatcher) {
        val viewModel = TaskListViewModel(SavedStateHandle(), FakeTaskRepository(), FakeAuthRepository())
        advanceUntilIdle()

        viewModel.onCategorySelected("Exam")

        val state = viewModel.uiState.value.tasksState as TasksState.Success
        assertTrue(state.tasks.isNotEmpty())
        assertTrue(state.tasks.all { it.category == "Exam" })
    }

    @Test
    fun onSearchChange_findsTasksByTitle() = runTest(testDispatcher) {
        val viewModel = TaskListViewModel(SavedStateHandle(), FakeTaskRepository(), FakeAuthRepository())
        advanceUntilIdle()

        viewModel.onSearchChange("database")

        val state = viewModel.uiState.value.tasksState as TasksState.Success
        assertEquals(listOf("Prepare for Database Exam"), state.tasks.map { it.title })
    }

    @Test
    fun noInternet_showsError_andRetryShowsTasks() = runTest(testDispatcher) {
        val repository = FakeTaskRepository().apply { noInternet = true }
        val viewModel = TaskListViewModel(SavedStateHandle(), repository, FakeAuthRepository())
        advanceUntilIdle()

        val error = viewModel.uiState.value.tasksState
        assertTrue(error is TasksState.Error)
        assertTrue((error as TasksState.Error).message.contains("No internet"))

        // Wi-Fi is back, the user presses Retry
        repository.noInternet = false
        viewModel.onRetry()
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.tasksState is TasksState.Success)
    }
}
