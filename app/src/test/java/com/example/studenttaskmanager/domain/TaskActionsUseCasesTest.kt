package com.example.studenttaskmanager.domain

import com.example.studenttaskmanager.FakeAnalyticsRepository
import com.example.studenttaskmanager.FakeReminderScheduler
import com.example.studenttaskmanager.FakeTaskRepository
import com.example.studenttaskmanager.domain.model.Task
import com.example.studenttaskmanager.domain.usecase.ClearCompletedTasksUseCase
import com.example.studenttaskmanager.domain.usecase.DuplicateTaskUseCase
import com.example.studenttaskmanager.domain.usecase.ToggleTaskCompletionUseCase
import com.example.studenttaskmanager.testClock
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class TaskActionsUseCasesTest {

    private val task = Task("1", "Essay", dueDate = LocalDate.of(2026, 12, 20), reminderEnabled = true, createdAt = 0)
    private val repository = FakeTaskRepository(listOf(task))
    private val reminders = FakeReminderScheduler().apply { schedule(task) }

    @Test
    fun completingTask_setsCompletedTime_andCancelsReminder_reopeningPlansItAgain() = runTest {
        val toggle = ToggleTaskCompletionUseCase(repository, reminders, FakeAnalyticsRepository(), testClock)

        val done = toggle(task)
        assertTrue(done.isCompleted)
        assertEquals(testClock.millis(), done.completedAt)
        assertFalse(task.id in reminders.scheduled)

        val reopened = toggle(done)
        assertFalse(reopened.isCompleted)
        assertNull(reopened.completedAt)
        assertTrue(task.id in reminders.scheduled)
    }

    @Test
    fun duplicate_createsNewOpenTaskWithNewId() = runTest {
        val duplicate = DuplicateTaskUseCase(repository, reminders, testClock)

        val copy = duplicate(task.copy(isCompleted = true))

        assertNotEquals(task.id, copy.id)
        assertFalse(copy.isCompleted)
        assertEquals(task.title, copy.title)
        assertEquals(2, repository.tasks.value.size)
    }

    @Test
    fun clearCompleted_deletesOnlyCompletedTasks() = runTest {
        repository.saveTask(Task("2", "Done", isCompleted = true, createdAt = 0))
        val clear = ClearCompletedTasksUseCase(repository, reminders)

        assertEquals(1, clear())
        assertEquals(listOf("1"), repository.tasks.value.map { it.id })
    }
}
