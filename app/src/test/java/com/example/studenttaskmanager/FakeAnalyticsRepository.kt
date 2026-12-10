package com.example.studenttaskmanager

import com.example.studenttaskmanager.domain.repository.AnalyticsRepository

// Remembers the logged events instead of sending them to Firebase
class FakeAnalyticsRepository : AnalyticsRepository {

    val events = mutableListOf<String>()

    override fun logScreenView(screenName: String) {
        events += "screen_view:$screenName"
    }

    override fun logTaskCreated(category: String) {
        events += "task_created:$category"
    }

    override fun logTaskCompleted(category: String) {
        events += "task_completed:$category"
    }

    override fun logExampleTasksImported(count: Int) {
        events += "example_tasks_imported:$count"
    }
}
