package com.example.studenttaskmanager.domain

import com.example.studenttaskmanager.domain.model.SortOrder
import com.example.studenttaskmanager.domain.model.StatusFilter
import com.example.studenttaskmanager.domain.model.Task
import com.example.studenttaskmanager.domain.model.TaskCategory
import com.example.studenttaskmanager.domain.model.TaskFilter
import com.example.studenttaskmanager.domain.model.TaskPriority
import com.example.studenttaskmanager.domain.usecase.FilterAndSortTasksUseCase
import com.example.studenttaskmanager.testClock
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class FilterAndSortTasksUseCaseTest {

    private val today = LocalDate.of(2026, 12, 14)
    private val filterAndSort = FilterAndSortTasksUseCase(testClock)

    private val exam = Task("exam", "Database exam", "SQL joins", TaskCategory.EXAMS, TaskPriority.HIGH, today.plusDays(3), createdAt = 3)
    private val homework = Task("hw", "Calculus homework", "", TaskCategory.HOMEWORK, TaskPriority.MEDIUM, today.minusDays(1), createdAt = 1)
    private val gym = Task("gym", "Gym", "legs", TaskCategory.PERSONAL, TaskPriority.LOW, null, isCompleted = true, isFavourite = true, createdAt = 2)
    private val all = listOf(exam, homework, gym)

    private fun ids(filter: TaskFilter, sort: SortOrder = SortOrder.DEADLINE) =
        filterAndSort(all, filter, sort).map { it.id }

    @Test
    fun search_looksInTitleAndDescription_ignoringCase() {
        assertEquals(listOf("exam"), ids(TaskFilter(query = "sql")))
        assertEquals(listOf("hw"), ids(TaskFilter(query = "CALCULUS")))
    }

    @Test
    fun filters_byCategoryStatusFavouriteAndOverdue() {
        assertEquals(listOf("exam"), ids(TaskFilter(categories = setOf(TaskCategory.EXAMS))))
        assertEquals(listOf("gym"), ids(TaskFilter(status = StatusFilter.COMPLETED)))
        assertEquals(listOf("gym"), ids(TaskFilter(favouritesOnly = true)))
        assertEquals(listOf("hw"), ids(TaskFilter(overdueOnly = true)))   // yesterday and not done
    }

    @Test
    fun sorting_byDeadline_putsTasksWithoutDateLast() {
        assertEquals(listOf("hw", "exam", "gym"), ids(TaskFilter(), SortOrder.DEADLINE))
    }

    @Test
    fun sorting_byPriorityNewestAndName() {
        assertEquals(listOf("exam", "hw", "gym"), ids(TaskFilter(), SortOrder.PRIORITY))
        assertEquals(listOf("exam", "gym", "hw"), ids(TaskFilter(), SortOrder.NEWEST))
        assertEquals(listOf("hw", "exam", "gym"), ids(TaskFilter(), SortOrder.ALPHABETICAL))
    }
}
