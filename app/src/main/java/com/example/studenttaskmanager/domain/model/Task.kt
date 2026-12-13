package com.example.studenttaskmanager.domain.model

import java.time.LocalDate
import java.time.LocalTime

// The main data of the app: one student task.
// Plain Kotlin (no Room, no Firebase annotations) - the data layer maps its own classes to this one.
data class Task(
    val id: String,
    val title: String,
    val description: String = "",
    val category: TaskCategory = TaskCategory.OTHER,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val dueDate: LocalDate? = null,
    val dueTime: LocalTime? = null,          // optional; only used together with dueDate
    val isCompleted: Boolean = false,
    val isFavourite: Boolean = false,
    val reminderEnabled: Boolean = false,
    val createdAt: Long,                     // epoch milliseconds
    val completedAt: Long? = null            // epoch milliseconds, null while not completed
)

enum class TaskCategory {
    UNIVERSITY, HOMEWORK, EXAMS, PERSONAL, OTHER;

    companion object {
        // Reads a stored value. Old SIS 7 values ("Exam", "Reading", ...) are mapped to the new categories.
        fun fromStored(value: String?): TaskCategory {
            if (value == null) return OTHER
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) }?.let { return it }
            return when (value.lowercase()) {
                "exam" -> EXAMS
                "project", "reading" -> UNIVERSITY
                else -> OTHER
            }
        }
    }
}

// weight is used to sort by priority (higher = more important)
enum class TaskPriority(val weight: Int) {
    LOW(1), MEDIUM(2), HIGH(3);

    companion object {
        fun fromStored(value: String?): TaskPriority =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: MEDIUM
    }
}
