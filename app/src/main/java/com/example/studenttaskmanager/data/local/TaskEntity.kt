package com.example.studenttaskmanager.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

// One row of the "tasks" table in the Room database.
// Dates are stored as simple numbers (Room cannot store LocalDate directly without a converter).
@Entity(tableName = "tasks", indices = [Index("userId")])
data class TaskEntity(
    @PrimaryKey val id: String,
    val userId: String,                 // Firebase uid of the owner: each account sees only its tasks
    val title: String,
    val description: String,
    val category: String,               // TaskCategory name, e.g. "EXAMS"
    val priority: String,               // TaskPriority name, e.g. "HIGH"
    val dueDateEpochDay: Long?,         // LocalDate.toEpochDay()
    val dueTimeMinutes: Int?,           // minutes after midnight, e.g. 14:30 -> 870
    val isCompleted: Boolean,
    val isFavourite: Boolean,
    val reminderEnabled: Boolean,
    val createdAt: Long,                // epoch milliseconds
    val completedAt: Long?
)
