package com.example.studenttaskmanager.presentation

import com.example.studenttaskmanager.domain.model.Task
import com.example.studenttaskmanager.domain.model.TaskCategory
import com.example.studenttaskmanager.domain.model.TaskPriority
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

// Fake data, only for @Preview functions (the real tasks come from Room / Firestore)
object PreviewData {
    val today: LocalDate = LocalDate.of(2026, 12, 14)
    val now: LocalDateTime = LocalDateTime.of(today, LocalTime.of(10, 0))
    private const val CREATED = 1_765_000_000_000L

    val tasks = listOf(
        Task("1", "Finish the Android final project", "Room, Firebase, Koin and a new design", TaskCategory.UNIVERSITY, TaskPriority.HIGH, today, LocalTime.of(18, 0), isFavourite = true, reminderEnabled = true, createdAt = CREATED),
        Task("2", "Prepare for the Database exam", "Normalisation, SQL joins and transactions", TaskCategory.EXAMS, TaskPriority.HIGH, today.plusDays(2), createdAt = CREATED + 1),
        Task("3", "Calculus homework: integrals and very long title to check the ellipsis works", "Exercises 4.1 - 4.8", TaskCategory.HOMEWORK, TaskPriority.MEDIUM, today.minusDays(1), createdAt = CREATED + 2),
        Task("4", "Read chapter 5 of Clean Architecture", "", TaskCategory.UNIVERSITY, TaskPriority.LOW, today.plusDays(5), createdAt = CREATED + 3),
        Task("5", "Gym workout", "Legs and core", TaskCategory.PERSONAL, TaskPriority.LOW, today, isCompleted = true, completedAt = CREATED + 10, createdAt = CREATED + 4),
        Task("6", "Buy a new notebook", "", TaskCategory.OTHER, TaskPriority.MEDIUM, null, createdAt = CREATED + 5)
    )
}
