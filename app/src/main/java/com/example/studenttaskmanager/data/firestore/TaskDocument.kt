package com.example.studenttaskmanager.data.firestore

import com.example.studenttaskmanager.data.local.TaskEntity
import com.example.studenttaskmanager.domain.model.Task
import com.example.studenttaskmanager.domain.model.TaskCategory
import com.example.studenttaskmanager.domain.model.TaskPriority
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp
import java.time.LocalDate
import java.time.LocalTime

// One task exactly as it is stored in Firestore at users/{uid}/tasks/{id}.
// Every field has a default value: Firestore needs an empty constructor to read it.
// Boolean names have no "is" prefix: Firestore would save a Kotlin "isXxx" field as "xxx".
data class TaskDocument(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "",
    val priority: String = "",
    val dueDate: String? = null,             // "2026-12-20"
    val dueTime: String? = null,             // "14:30"
    val done: Boolean = false,
    val favourite: Boolean = false,
    val reminderEnabled: Boolean = false,
    val createdAtMillis: Long = 0,
    val completedAtMillis: Long? = null,
    @ServerTimestamp val createdAt: Timestamp? = null   // set by the server (tasks from SIS 7 only have this)
)

// Firestore -> Room (the sync writes Firestore tasks into the local database)
fun TaskDocument.toEntity(userId: String): TaskEntity = TaskEntity(
    id = id,
    userId = userId,
    title = title,
    description = description,
    category = TaskCategory.fromStored(category).name,
    priority = TaskPriority.fromStored(priority).name,
    dueDateEpochDay = dueDate?.let { runCatching { LocalDate.parse(it).toEpochDay() }.getOrNull() },
    dueTimeMinutes = dueTime?.let { text ->
        runCatching { LocalTime.parse(text) }.getOrNull()?.let { it.hour * 60 + it.minute }
    },
    isCompleted = done,
    isFavourite = favourite,
    reminderEnabled = reminderEnabled,
    createdAt = if (createdAtMillis > 0) createdAtMillis else createdAt?.toDate()?.time ?: 0L,
    completedAt = completedAtMillis
)

// Domain -> Firestore
fun Task.toDocument(): TaskDocument = TaskDocument(
    title = title,
    description = description,
    category = category.name,
    priority = priority.name,
    dueDate = dueDate?.toString(),
    dueTime = dueTime?.toString(),
    done = isCompleted,
    favourite = isFavourite,
    reminderEnabled = reminderEnabled,
    createdAtMillis = createdAt,
    completedAtMillis = completedAt
)
