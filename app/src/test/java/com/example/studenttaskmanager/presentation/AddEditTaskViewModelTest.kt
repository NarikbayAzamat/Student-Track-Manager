package com.example.studenttaskmanager.presentation

import com.example.studenttaskmanager.FakeAnalyticsRepository
import com.example.studenttaskmanager.FakeReminderScheduler
import com.example.studenttaskmanager.FakeTaskRepository
import com.example.studenttaskmanager.domain.model.Task
import com.example.studenttaskmanager.domain.model.TaskPriority
import com.example.studenttaskmanager.domain.usecase.GetTaskUseCase
import com.example.studenttaskmanager.domain.usecase.SaveTaskUseCase
import com.example.studenttaskmanager.presentation.screens.edit.AddEditTaskViewModel
import com.example.studenttaskmanager.testClock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

// "Unsaved changes" decides if leaving the form asks "Discard changes?"
@OptIn(ExperimentalCoroutinesApi::class)
class AddEditTaskViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() = Dispatchers.setMain(testDispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun createViewModel(repository: FakeTaskRepository, taskId: String? = null) = AddEditTaskViewModel(
        taskId = taskId,
        initialDate = null,
        getTask = GetTaskUseCase(repository),
        saveTask = SaveTaskUseCase(repository, FakeReminderScheduler(), FakeAnalyticsRepository(), testClock),
        analytics = FakeAnalyticsRepository(),
        clock = testClock
    )

    @Test
    fun newTask_hasNoChangesUntilTheUserTypes_andTypingBackRemovesThem() = runTest(testDispatcher) {
        val viewModel = createViewModel(FakeTaskRepository())
        assertFalse(viewModel.uiState.value.hasUnsavedChanges)

        viewModel.onTitleChange("Lab 6")
        assertTrue(viewModel.uiState.value.hasUnsavedChanges)

        viewModel.onTitleChange("")
        assertFalse(viewModel.uiState.value.hasUnsavedChanges)
    }

    @Test
    fun editTask_startsWithoutChanges_andChangingPriorityIsAChange() = runTest(testDispatcher) {
        val task = Task("1", "Essay", priority = TaskPriority.LOW, createdAt = 0)
        val viewModel = createViewModel(FakeTaskRepository(listOf(task)), taskId = "1")
        advanceUntilIdle()
        assertEquals("Essay", viewModel.uiState.value.title)
        assertFalse(viewModel.uiState.value.hasUnsavedChanges)

        viewModel.onPriorityChange(TaskPriority.HIGH)
        assertTrue(viewModel.uiState.value.hasUnsavedChanges)
    }

    @Test
    fun afterSaving_thereAreNoUnsavedChanges() = runTest(testDispatcher) {
        val repository = FakeTaskRepository()
        val viewModel = createViewModel(repository)
        viewModel.onTitleChange("Lab 6")

        viewModel.onSave()
        advanceUntilIdle()

        assertEquals(1, repository.tasks.value.size)
        assertFalse(viewModel.uiState.value.hasUnsavedChanges)
    }
}
