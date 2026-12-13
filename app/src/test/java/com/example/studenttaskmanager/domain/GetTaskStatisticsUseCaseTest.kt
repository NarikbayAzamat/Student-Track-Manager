package com.example.studenttaskmanager.domain

import com.example.studenttaskmanager.domain.model.Task
import com.example.studenttaskmanager.domain.model.TaskCategory
import com.example.studenttaskmanager.domain.usecase.GetTaskStatisticsUseCase
import com.example.studenttaskmanager.testClock
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class GetTaskStatisticsUseCaseTest {

    private val today = LocalDate.of(2026, 12, 14)
    private val getStatistics = GetTaskStatisticsUseCase(testClock)

    @Test
    fun emptyList_givesZeros_withoutDividingByZero() {
        val stats = getStatistics(emptyList())
        assertEquals(0, stats.total)
        assertEquals(0f, stats.completionRate)
        assertEquals(0f, stats.todayCompletionRate)
        assertEquals(7, stats.lastSevenDays.size)
    }

    @Test
    fun countsAndRates_areCalculatedFromTheTasks() {
        val now = testClock.millis()
        val tasks = listOf(
            Task("1", "Due today, done", dueDate = today, isCompleted = true, completedAt = now, createdAt = 0),
            Task("2", "Due today, open", dueDate = today, createdAt = 0),
            Task("3", "Overdue", category = TaskCategory.EXAMS, dueDate = today.minusDays(2), createdAt = 0),
            Task("4", "No date", createdAt = 0)
        )

        val stats = getStatistics(tasks)

        assertEquals(4, stats.total)
        assertEquals(1, stats.completed)
        assertEquals(3, stats.pending)
        assertEquals(1, stats.overdue)
        assertEquals(2, stats.dueToday)
        assertEquals(1, stats.completedToday)
        assertEquals(0.25f, stats.completionRate)
        assertEquals(0.5f, stats.todayCompletionRate)
        assertEquals(1, stats.byCategory[TaskCategory.EXAMS])
        assertEquals(1, stats.lastSevenDays.last().count)     // the last day is today
        assertEquals(today, stats.lastSevenDays.last().date)
    }
}
