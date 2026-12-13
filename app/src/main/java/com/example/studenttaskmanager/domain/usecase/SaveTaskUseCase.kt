package com.example.studenttaskmanager.domain.usecase

import com.example.studenttaskmanager.domain.model.Task
import com.example.studenttaskmanager.domain.model.TaskCategory
import com.example.studenttaskmanager.domain.model.TaskPriority
import com.example.studenttaskmanager.domain.repository.AnalyticsRepository
import com.example.studenttaskmanager.domain.repository.ReminderScheduler
import com.example.studenttaskmanager.domain.repository.TaskRepository
import java.time.Clock
import java.time.LocalDate
import java.time.LocalTime

// What the user typed in the Add/Edit form
data class TaskInput(
    val title: String,
    val description: String,
    val category: TaskCategory,
    val priority: TaskPriority,
    val dueDate: LocalDate?,
    val dueTime: LocalTime?,
    val reminderEnabled: Boolean,
    val isFavourite: Boolean
)

// Result of saving: either the saved task, or what is wrong with the input
sealed interface SaveTaskResult {
    data class Success(val task: Task, val isNew: Boolean) : SaveTaskResult
    data object EmptyTitle : SaveTaskResult
    data object TitleTooLong : SaveTaskResult
    data object ReminderNeedsDate : SaveTaskResult
}

// Business rules for creating and editing a task:
// validation, new id + creation time for new tasks, and the reminder.
class SaveTaskUseCase(
    private val repository: TaskRepository,
    private val reminderScheduler: ReminderScheduler,
    private val analytics: AnalyticsRepository,
    private val clock: Clock
) {
    // existingTask = null -> create a new task, otherwise update it
    suspend operator fun invoke(input: TaskInput, existingTask: Task? = null): SaveTaskResult {
        val title = input.title.trim()
        when {
            title.isEmpty() -> return SaveTaskResult.EmptyTitle
            title.length > MAX_TITLE_LENGTH -> return SaveTaskResult.TitleTooLong
            input.reminderEnabled && input.dueDate == null -> return SaveTaskResult.ReminderNeedsDate
        }

        val task = (existingTask ?: Task(
            id = repository.newTaskId(),
            title = title,
            createdAt = clock.millis()
        )).copy(
            title = title,
            description = input.description.trim(),
            category = input.category,
            priority = input.priority,
            dueDate = input.dueDate,
            dueTime = if (input.dueDate == null) null else input.dueTime,
            reminderEnabled = input.reminderEnabled,
            isFavourite = input.isFavourite
        )

        repository.saveTask(task)
        // Plan, move or remove the reminder so it always matches the saved task
        if (task.reminderEnabled && !task.isCompleted) {
            reminderScheduler.schedule(task)
        } else {
            reminderScheduler.cancel(task.id)
        }
        if (existingTask == null) analytics.logTaskCreated(task.category.name)
        return SaveTaskResult.Success(task, isNew = existingTask == null)
    }

    companion object {
        const val MAX_TITLE_LENGTH = 100
    }
}
