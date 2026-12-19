package com.example.studenttaskmanager.domain.repository

// What we want to know about how the app is used.
// Only things about tasks, never personal data (no email, no task titles).
interface AnalyticsRepository {

    // A screen was opened ("home", "tasks", "calendar", ...)
    fun logScreenView(screenName: String)

    // The user saved a new task
    fun logTaskCreated(category: String)

    // The user marked a task as done
    fun logTaskCompleted(category: String)

    // The user added a task idea from the DummyJSON API
    fun logIdeaAdded()
}
