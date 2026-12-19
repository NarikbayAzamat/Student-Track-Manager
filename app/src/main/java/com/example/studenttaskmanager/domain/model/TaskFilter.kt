package com.example.studenttaskmanager.domain.model

// What the user chose on the Tasks screen. Empty sets mean "all".
data class TaskFilter(
    val query: String = "",
    val categories: Set<TaskCategory> = emptySet(),
    val priorities: Set<TaskPriority> = emptySet(),
    val status: StatusFilter = StatusFilter.ALL,
    val favouritesOnly: Boolean = false,
    val overdueOnly: Boolean = false
) {
    // true when anything except the search text is selected (shows the "Reset filters" button)
    val hasActiveFilters: Boolean
        get() = categories.isNotEmpty() || priorities.isNotEmpty() ||
            status != StatusFilter.ALL || favouritesOnly || overdueOnly
}

enum class StatusFilter { ALL, PENDING, COMPLETED }

enum class SortOrder { DEADLINE, PRIORITY, NEWEST, OLDEST, ALPHABETICAL }
