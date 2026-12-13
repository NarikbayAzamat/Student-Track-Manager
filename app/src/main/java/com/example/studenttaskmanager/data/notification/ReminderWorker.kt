package com.example.studenttaskmanager.data.notification

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.studenttaskmanager.R
import com.example.studenttaskmanager.data.local.settingsDataStore
import com.example.studenttaskmanager.data.repository.SettingsRepositoryImpl
import kotlinx.coroutines.flow.first

// Runs (approximately) at the task's deadline, planned by WorkManagerReminderScheduler.
// WorkManager may run it a bit later than planned (battery saving), so it is a reminder, not an exact alarm.
class ReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val taskId = inputData.getString(KEY_TASK_ID) ?: return Result.failure()
        val title = inputData.getString(KEY_TASK_TITLE).orEmpty()

        // The user can turn reminders off in Settings (saved in DataStore)
        val enabled = applicationContext.settingsDataStore.data.first()[SettingsRepositoryImpl.NOTIFICATIONS_ENABLED] ?: true
        if (enabled) {
            NotificationHelper.showNotification(
                context = applicationContext,
                notificationId = taskId.hashCode(),
                title = applicationContext.getString(R.string.reminder_notification_title),
                body = title
            )
        }
        return Result.success()
    }

    companion object {
        const val KEY_TASK_ID = "task_id"
        const val KEY_TASK_TITLE = "task_title"
    }
}
