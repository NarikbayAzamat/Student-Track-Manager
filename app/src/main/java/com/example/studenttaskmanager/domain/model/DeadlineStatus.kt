package com.example.studenttaskmanager.domain.model

import java.time.LocalDateTime

// Where a task stands compared to "now". A completed task is never overdue.
enum class DeadlineStatus { COMPLETED, OVERDUE, DUE_TODAY, UPCOMING, NO_DEADLINE }

fun Task.deadlineStatus(now: LocalDateTime): DeadlineStatus {
    if (isCompleted) return DeadlineStatus.COMPLETED
    val date = dueDate ?: return DeadlineStatus.NO_DEADLINE
    val today = now.toLocalDate()
    return when {
        date.isBefore(today) -> DeadlineStatus.OVERDUE
        date.isAfter(today) -> DeadlineStatus.UPCOMING
        // Due today: overdue only if it has a time and that time has passed
        dueTime != null && dueTime.isBefore(now.toLocalTime()) -> DeadlineStatus.OVERDUE
        else -> DeadlineStatus.DUE_TODAY
    }
}

fun Task.isOverdue(now: LocalDateTime): Boolean = deadlineStatus(now) == DeadlineStatus.OVERDUE
