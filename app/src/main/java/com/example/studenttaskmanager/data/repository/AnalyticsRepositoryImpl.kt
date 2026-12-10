package com.example.studenttaskmanager.data.repository

import android.os.Bundle
import com.example.studenttaskmanager.domain.repository.AnalyticsRepository
import com.google.firebase.analytics.FirebaseAnalytics

// Sends events to Google Analytics for Firebase.
// Event names: letters, digits and "_", start with a letter, max 40 characters.
// Each event has one parameter, put in a Bundle.
class AnalyticsRepositoryImpl(
    private val analytics: FirebaseAnalytics
) : AnalyticsRepository {

    override fun logScreenView(screenName: String) {
        analytics.logEvent(
            FirebaseAnalytics.Event.SCREEN_VIEW,
            Bundle().apply { putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName) }
        )
    }

    override fun logTaskCreated(category: String) {
        analytics.logEvent(
            EVENT_TASK_CREATED,
            Bundle().apply { putString(PARAM_CATEGORY, category) }
        )
    }

    override fun logTaskCompleted(category: String) {
        analytics.logEvent(
            EVENT_TASK_COMPLETED,
            Bundle().apply { putString(PARAM_CATEGORY, category) }
        )
    }

    override fun logExampleTasksImported(count: Int) {
        analytics.logEvent(
            EVENT_EXAMPLE_TASKS_IMPORTED,
            Bundle().apply { putLong(PARAM_COUNT, count.toLong()) }
        )
    }

    companion object {
        const val EVENT_TASK_CREATED = "task_created"
        const val EVENT_TASK_COMPLETED = "task_completed"
        const val EVENT_EXAMPLE_TASKS_IMPORTED = "example_tasks_imported"
        const val PARAM_CATEGORY = "category"   // e.g. "Exam", not personal
        const val PARAM_COUNT = "count"
    }
}
