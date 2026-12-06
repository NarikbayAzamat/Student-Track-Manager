package com.example.studenttaskmanager

import androidx.lifecycle.SavedStateHandle
import com.example.studenttaskmanager.data.TaskRepository
import com.example.studenttaskmanager.presentation.screens.list.TaskListViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TaskListViewModelTest {

    // viewModelScope uses Dispatchers.Main, which does not exist in unit tests,
    // so we replace it with a test dispatcher. It also skips delay() instantly.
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
    fun onCategorySelected_showsOnlyTasksOfThatCategory() = runTest(testDispatcher) {
        val viewModel = TaskListViewModel(SavedStateHandle(), TaskRepository())
        advanceUntilIdle() // wait for the fake server delay

        viewModel.onCategorySelected("Exam")

        val state = viewModel.uiState.value
        assertEquals("Exam", state.selectedCategory)
        assertTrue(state.tasks.isNotEmpty())
        assertTrue(state.tasks.all { it.category == "Exam" })
    }

    @Test
    fun onSearchChange_findsTasksByTitle() = runTest(testDispatcher) {
        val viewModel = TaskListViewModel(SavedStateHandle(), TaskRepository())
        advanceUntilIdle()

        viewModel.onSearchChange("database")

        val titles = viewModel.uiState.value.tasks.map { it.title }
        assertEquals(listOf("Prepare for Database Exam"), titles)
    }

    @Test
    fun failedLoad_showsError_andRetryShowsTasks() = runTest(testDispatcher) {
        val repository = TaskRepository().apply { shouldFail = true }
        val viewModel = TaskListViewModel(SavedStateHandle(), repository)
        advanceUntilIdle()

        assertNotNull(viewModel.uiState.value.errorMessage)
        assertFalse(viewModel.uiState.value.isLoading)

        viewModel.onRetry()
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.errorMessage)
        assertEquals(12, viewModel.uiState.value.tasks.size)
    }
}
