package com.example.studenttaskmanager.data.local

import com.example.studenttaskmanager.domain.model.Task
import com.example.studenttaskmanager.domain.model.TaskCategory
import com.example.studenttaskmanager.domain.model.TaskIdea
import com.example.studenttaskmanager.domain.model.TaskPriority
import java.time.LocalDate
import java.time.LocalTime

// Room entity <-> domain model. The UI only ever sees the domain Task.

fun TaskEntity.toDomain(): Task = Task(
    id = id,
    title = title,
    description = description,
    category = TaskCategory.fromStored(category),
    priority = TaskPriority.fromStored(priority),
    dueDate = dueDateEpochDay?.let { LocalDate.ofEpochDay(it) },
    dueTime = dueTimeMinutes?.let { LocalTime.of(it / 60, it % 60) },
    isCompleted = isCompleted,
    isFavourite = isFavourite,
    reminderEnabled = reminderEnabled,
    createdAt = createdAt,
    completedAt = completedAt
)

fun Task.toEntity(userId: String): TaskEntity = TaskEntity(
    id = id,
    userId = userId,
    title = title,
    description = description,
    category = category.name,
    priority = priority.name,
    dueDateEpochDay = dueDate?.toEpochDay(),
    dueTimeMinutes = dueTime?.let { it.hour * 60 + it.minute },
    isCompleted = isCompleted,
    isFavourite = isFavourite,
    reminderEnabled = reminderEnabled,
    createdAt = createdAt,
    completedAt = completedAt
)

fun TaskIdeaEntity.toDomain(): TaskIdea = TaskIdea(id = id, title = title)
