package com.example.studenttaskmanager.data.reminder

import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.studenttaskmanager.data.notification.ReminderWorker
import com.example.studenttaskmanager.domain.model.Task
import com.example.studenttaskmanager.domain.repository.ReminderScheduler
import java.time.Clock
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit

// Plans reminders with WorkManager: one unique job per task ("reminder_<id>").
// Scheduling again REPLACEs the old job, so an edited deadline moves the reminder.
class WorkManagerReminderScheduler(
    private val workManager: WorkManager,
    private val clock: Clock
) : ReminderScheduler {

    override fun schedule(task: Task) {
        val dueDate = task.dueDate ?: return cancel(task.id)
        // Without a time, remind at 09:00 on the due day
        val remindAt = LocalDateTime.of(dueDate, task.dueTime ?: DEFAULT_TIME)
        val delay = Duration.between(LocalDateTime.now(clock), remindAt)
        if (delay.isNegative) return cancel(task.id)     // the deadline is already in the past

        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delay.toMillis(), TimeUnit.MILLISECONDS)
            .setInputData(
                workDataOf(
                    ReminderWorker.KEY_TASK_ID to task.id,
                    ReminderWorker.KEY_TASK_TITLE to task.title
                )
            )
            .addTag(TAG_REMINDER)
            .build()
        workManager.enqueueUniqueWork(workName(task.id), ExistingWorkPolicy.REPLACE, request)
    }

    override fun cancel(taskId: String) {
        workManager.cancelUniqueWork(workName(taskId))
    }

    // After sign out: the next user must not get the previous user's reminders
    override fun cancelAll() {
        workManager.cancelAllWorkByTag(TAG_REMINDER)
    }

    private fun workName(taskId: String) = "reminder_$taskId"

    companion object {
        private const val TAG_REMINDER = "task_reminder"
        private val DEFAULT_TIME: LocalTime = LocalTime.of(9, 0)
    }
}
