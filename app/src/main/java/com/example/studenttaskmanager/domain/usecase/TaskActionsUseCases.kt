package com.example.studenttaskmanager.domain.usecase

import com.example.studenttaskmanager.domain.model.Task
import com.example.studenttaskmanager.domain.repository.AnalyticsRepository
import com.example.studenttaskmanager.domain.repository.ReminderScheduler
import com.example.studenttaskmanager.domain.repository.TaskRepository
import java.time.Clock

// Marks a task as completed or opens it again
class ToggleTaskCompletionUseCase(
    private val repository: TaskRepository,
    private val reminderScheduler: ReminderScheduler,
    private val analytics: AnalyticsRepository,
    private val clock: Clock
) {
    suspend operator fun invoke(task: Task): Task {
        val completed = !task.isCompleted
        val updated = task.copy(
            isCompleted = completed,
            completedAt = if (completed) clock.millis() else null
        )
        repository.saveTask(updated)
        if (completed) {
            reminderScheduler.cancel(task.id)        // no reminder for a finished task
            analytics.logTaskCompleted(task.category.name)
        } else if (updated.reminderEnabled) {
            reminderScheduler.schedule(updated)      // reopened: plan the reminder again
        }
        return updated
    }
}

class ToggleFavouriteUseCase(private val repository: TaskRepository) {
    suspend operator fun invoke(task: Task): Task {
        val updated = task.copy(isFavourite = !task.isFavourite)
        repository.saveTask(updated)
        return updated
    }
}

// Copies a task with a new unique id. The copy starts as not completed.
class DuplicateTaskUseCase(
    private val repository: TaskRepository,
    private val reminderScheduler: ReminderScheduler,
    private val clock: Clock
) {
    suspend operator fun invoke(task: Task): Task {
        val copy = task.copy(
            id = repository.newTaskId(),
            isCompleted = false,
            completedAt = null,
            createdAt = clock.millis()
        )
        repository.saveTask(copy)
        if (copy.reminderEnabled) reminderScheduler.schedule(copy)
        return copy
    }
}

// Deletes a task and its reminder. Returns the deleted task, so the UI can offer "Undo".
class DeleteTaskUseCase(
    private val repository: TaskRepository,
    private val reminderScheduler: ReminderScheduler
) {
    suspend operator fun invoke(task: Task): Task {
        repository.deleteTask(task.id)
        reminderScheduler.cancel(task.id)
        return task
    }
}

// "Undo" after delete or complete: saves the task exactly as it was before
class RestoreTaskUseCase(
    private val repository: TaskRepository,
    private val reminderScheduler: ReminderScheduler
) {
    suspend operator fun invoke(task: Task) {
        repository.saveTask(task)
        if (task.reminderEnabled && !task.isCompleted) reminderScheduler.schedule(task)
    }
}

// Settings -> "Clear completed tasks"
class ClearCompletedTasksUseCase(
    private val repository: TaskRepository,
    private val reminderScheduler: ReminderScheduler
) {
    suspend operator fun invoke(): Int {
        val deleted = repository.deleteCompletedTasks()
        deleted.forEach { reminderScheduler.cancel(it.id) }
        return deleted.size
    }
}
