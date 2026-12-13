package com.example.studenttaskmanager.domain.model

import java.time.LocalDate

// Numbers shown on the Home and Progress screens. Calculated from the real tasks.
data class TaskStatistics(
    val total: Int = 0,
    val completed: Int = 0,
    val pending: Int = 0,
    val overdue: Int = 0,
    val dueToday: Int = 0,
    val completedToday: Int = 0,
    val completedThisWeek: Int = 0,
    val completionRate: Float = 0f,          // 0.0 .. 1.0 of all tasks
    val todayCompletionRate: Float = 0f,     // 0.0 .. 1.0 of today's tasks
    val byCategory: Map<TaskCategory, Int> = emptyMap(),
    val byPriority: Map<TaskPriority, Int> = emptyMap(),
    val lastSevenDays: List<DayCount> = emptyList()
)

// How many tasks were completed on one day (for the weekly bar chart)
data class DayCount(val date: LocalDate, val count: Int)
