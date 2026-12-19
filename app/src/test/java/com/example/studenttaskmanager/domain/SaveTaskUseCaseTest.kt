package com.example.studenttaskmanager.domain

import com.example.studenttaskmanager.FakeAnalyticsRepository
import com.example.studenttaskmanager.FakeReminderScheduler
import com.example.studenttaskmanager.FakeTaskRepository
import com.example.studenttaskmanager.domain.model.TaskCategory
import com.example.studenttaskmanager.domain.model.TaskPriority
import com.example.studenttaskmanager.domain.usecase.SaveTaskResult
import com.example.studenttaskmanager.domain.usecase.SaveTaskUseCase
import com.example.studenttaskmanager.domain.usecase.TaskInput
import com.example.studenttaskmanager.testClock
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class SaveTaskUseCaseTest {

    private val repository = FakeTaskRepository()
    private val reminders = FakeReminderScheduler()
    private val analytics = FakeAnalyticsRepository()
    private val saveTask = SaveTaskUseCase(repository, reminders, analytics, testClock)

    private fun input(
        title: String = "Lab 5",
        dueDate: LocalDate? = LocalDate.of(2026, 12, 20),
        reminder: Boolean = false
    ) = TaskInput(
        title = title,
        description = "  Room and DAO  ",
        category = TaskCategory.HOMEWORK,
        priority = TaskPriority.HIGH,
        dueDate = dueDate,
        dueTime = LocalTime.of(18, 0),
        reminderEnabled = reminder,
        isFavourite = false
    )

    @Test
    fun blankTitle_isRejected_andNothingIsSaved() = runTest {
        assertEquals(SaveTaskResult.EmptyTitle, saveTask(input(title = "   ")))
        assertTrue(repository.tasks.value.isEmpty())
    }

    @Test
    fun tooLongTitle_isRejected() = runTest {
        val result = saveTask(input(title = "a".repeat(SaveTaskUseCase.MAX_TITLE_LENGTH + 1)))
        assertEquals(SaveTaskResult.TitleTooLong, result)
    }

    @Test
    fun reminderWithoutDate_isRejected() = runTest {
        assertEquals(SaveTaskResult.ReminderNeedsDate, saveTask(input(dueDate = null, reminder = true)))
    }

    @Test
    fun newTask_getsIdAndTime_isTrimmed_andSchedulesReminder() = runTest {
        val result = saveTask(input(title = "  Lab 5  ", reminder = true))

        assertTrue(result is SaveTaskResult.Success)
        val task = (result as SaveTaskResult.Success).task
        assertTrue(result.isNew)
        assertEquals("new-1", task.id)
        assertEquals("Lab 5", task.title)
        assertEquals("Room and DAO", task.description)
        assertEquals(testClock.millis(), task.createdAt)
        assertEquals(listOf(task), repository.tasks.value)
        assertTrue(task.id in reminders.scheduled)
        assertEquals(listOf("task_created:HOMEWORK"), analytics.events)
    }

    @Test
    fun editingTask_keepsIdAndCreationTime_andRemovesReminderWhenTurnedOff() = runTest {
        val created = (saveTask(input(reminder = true)) as SaveTaskResult.Success).task

        val result = saveTask(input(title = "Lab 5 (final)", reminder = false), existingTask = created)

        val edited = (result as SaveTaskResult.Success).task
        assertEquals(false, result.isNew)
        assertEquals(created.id, edited.id)
        assertEquals(created.createdAt, edited.createdAt)
        assertEquals("Lab 5 (final)", repository.tasks.value.single().title)
        assertTrue(reminders.scheduled.isEmpty())
    }
}
