package com.example.studenttaskmanager.domain.repository

import com.example.studenttaskmanager.domain.model.Task

// Plans a local reminder notification for a task's deadline (WorkManager in the data layer).
// WorkManager runs it approximately at that time, not at an exact second.
interface ReminderScheduler {
    fun schedule(task: Task)
    fun cancel(taskId: String)
    fun cancelAll()
}
