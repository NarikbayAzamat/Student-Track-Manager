package com.example.studenttaskmanager.domain.usecase

import com.example.studenttaskmanager.domain.model.DayCount
import com.example.studenttaskmanager.domain.model.Task
import com.example.studenttaskmanager.domain.model.TaskCategory
import com.example.studenttaskmanager.domain.model.TaskPriority
import com.example.studenttaskmanager.domain.model.TaskStatistics
import com.example.studenttaskmanager.domain.model.isOverdue
import java.time.Clock
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.TemporalAdjusters

// Calculates the numbers for the Home and Progress screens from the real tasks.
// Every division checks for zero, so an empty list gives 0 % and not a crash.
class GetTaskStatisticsUseCase(private val clock: Clock) {

    operator fun invoke(tasks: List<Task>): TaskStatistics {
        val now = LocalDateTime.now(clock)
        val today = now.toLocalDate()
        val weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

        val completed = tasks.filter { it.isCompleted }
        val dueTodayTasks = tasks.filter { it.dueDate == today }
        val completedDates = completed.mapNotNull { it.completedAt?.toLocalDate() }

        // Completed tasks per day for the last 7 days (oldest first)
        val lastSevenDays = (6 downTo 0).map { daysAgo ->
            val date = today.minusDays(daysAgo.toLong())
            DayCount(date, completedDates.count { it == date })
        }

        return TaskStatistics(
            total = tasks.size,
            completed = completed.size,
            pending = tasks.size - completed.size,
            overdue = tasks.count { it.isOverdue(now) },
            dueToday = dueTodayTasks.size,
            completedToday = completedDates.count { it == today },
            completedThisWeek = completedDates.count { !it.isBefore(weekStart) && !it.isAfter(today) },
            completionRate = ratio(completed.size, tasks.size),
            todayCompletionRate = ratio(dueTodayTasks.count { it.isCompleted }, dueTodayTasks.size),
            byCategory = TaskCategory.entries.associateWith { category -> tasks.count { it.category == category } },
            byPriority = TaskPriority.entries.associateWith { priority -> tasks.count { it.priority == priority } },
            lastSevenDays = lastSevenDays
        )
    }

    private fun ratio(part: Int, whole: Int): Float = if (whole == 0) 0f else part.toFloat() / whole

    private fun Long.toLocalDate(): LocalDate =
        Instant.ofEpochMilli(this).atZone(clock.zone).toLocalDate()
}
