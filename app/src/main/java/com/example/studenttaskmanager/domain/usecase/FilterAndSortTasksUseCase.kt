package com.example.studenttaskmanager.domain.usecase

import com.example.studenttaskmanager.domain.model.SortOrder
import com.example.studenttaskmanager.domain.model.StatusFilter
import com.example.studenttaskmanager.domain.model.Task
import com.example.studenttaskmanager.domain.model.TaskFilter
import com.example.studenttaskmanager.domain.model.isOverdue
import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime

// Search + filters + sorting of the Tasks screen. Pure Kotlin, so it is easy to unit test.
class FilterAndSortTasksUseCase(private val clock: Clock) {

    operator fun invoke(tasks: List<Task>, filter: TaskFilter, sortOrder: SortOrder): List<Task> {
        val now = LocalDateTime.now(clock)
        val query = filter.query.trim()

        val filtered = tasks.filter { task ->
            val matchesQuery = query.isEmpty() ||
                task.title.contains(query, ignoreCase = true) ||
                task.description.contains(query, ignoreCase = true)
            val matchesCategory = filter.categories.isEmpty() || task.category in filter.categories
            val matchesPriority = filter.priorities.isEmpty() || task.priority in filter.priorities
            val matchesStatus = when (filter.status) {
                StatusFilter.ALL -> true
                StatusFilter.PENDING -> !task.isCompleted
                StatusFilter.COMPLETED -> task.isCompleted
            }
            val matchesFavourite = !filter.favouritesOnly || task.isFavourite
            val matchesOverdue = !filter.overdueOnly || task.isOverdue(now)

            matchesQuery && matchesCategory && matchesPriority &&
                matchesStatus && matchesFavourite && matchesOverdue
        }
        return sort(filtered, sortOrder)
    }

    fun sort(tasks: List<Task>, sortOrder: SortOrder): List<Task> = when (sortOrder) {
        // Tasks without a deadline go to the end
        SortOrder.DEADLINE -> tasks.sortedWith(
            compareBy<Task> { it.dueDate ?: LocalDate.MAX }
                .thenBy { it.dueTime }
                .thenByDescending { it.priority.weight }
        )
        SortOrder.PRIORITY -> tasks.sortedWith(
            compareByDescending<Task> { it.priority.weight }.thenBy { it.dueDate ?: LocalDate.MAX }
        )
        SortOrder.NEWEST -> tasks.sortedByDescending { it.createdAt }
        SortOrder.OLDEST -> tasks.sortedBy { it.createdAt }
        SortOrder.ALPHABETICAL -> tasks.sortedBy { it.title.lowercase() }
    }
}
