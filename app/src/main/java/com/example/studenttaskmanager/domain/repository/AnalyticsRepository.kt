package com.example.studenttaskmanager.domain.repository

// What we want to know about how the app is used.
// Only things about tasks, never personal data (no email, no task titles).
interface AnalyticsRepository {

    // A screen was opened ("login", "task_list", "task_detail", "add_task")
    fun logScreenView(screenName: String)

    // The user saved a new task
    fun logTaskCreated(category: String)

    // The user marked a task as done
    fun logTaskCompleted(category: String)

    // The user imported example tasks from DummyJSON
    fun logExampleTasksImported(count: Int)
}
