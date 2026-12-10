package com.example.studenttaskmanager.domain.model

data class Task(
    val id: String,         // Firestore document id
    val title: String,
    val description: String,
    val category: String,
    val isCompleted: Boolean
) {
    // Text shown for the task status, e.g. "Exam · To do"
    val statusText: String
        get() = if (isCompleted) "Done" else "To do"
}
