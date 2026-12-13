package com.example.studenttaskmanager.presentation.common

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import com.example.studenttaskmanager.R
import com.example.studenttaskmanager.domain.model.SortOrder
import com.example.studenttaskmanager.domain.model.StatusFilter
import com.example.studenttaskmanager.domain.model.TaskCategory
import com.example.studenttaskmanager.domain.model.TaskPriority
import com.example.studenttaskmanager.domain.model.ThemeMode
import com.example.studenttaskmanager.presentation.theme.extendedColors

// How domain values look on screen: text from strings.xml and colors from the theme.
// The domain layer knows nothing about Android resources, so this mapping lives here.

@StringRes
fun TaskCategory.labelRes(): Int = when (this) {
    TaskCategory.UNIVERSITY -> R.string.category_university
    TaskCategory.HOMEWORK -> R.string.category_homework
    TaskCategory.EXAMS -> R.string.category_exams
    TaskCategory.PERSONAL -> R.string.category_personal
    TaskCategory.OTHER -> R.string.category_other
}

@Composable
@ReadOnlyComposable
fun TaskCategory.color(): Color = when (this) {
    TaskCategory.UNIVERSITY -> MaterialTheme.extendedColors.categoryUniversity
    TaskCategory.HOMEWORK -> MaterialTheme.extendedColors.categoryHomework
    TaskCategory.EXAMS -> MaterialTheme.extendedColors.categoryExams
    TaskCategory.PERSONAL -> MaterialTheme.extendedColors.categoryPersonal
    TaskCategory.OTHER -> MaterialTheme.extendedColors.categoryOther
}

@StringRes
fun TaskPriority.labelRes(): Int = when (this) {
    TaskPriority.LOW -> R.string.priority_low
    TaskPriority.MEDIUM -> R.string.priority_medium
    TaskPriority.HIGH -> R.string.priority_high
}

@Composable
@ReadOnlyComposable
fun TaskPriority.color(): Color = when (this) {
    TaskPriority.LOW -> MaterialTheme.extendedColors.priorityLow
    TaskPriority.MEDIUM -> MaterialTheme.extendedColors.priorityMedium
    TaskPriority.HIGH -> MaterialTheme.extendedColors.priorityHigh
}

@StringRes
fun SortOrder.labelRes(): Int = when (this) {
    SortOrder.DEADLINE -> R.string.sort_deadline
    SortOrder.PRIORITY -> R.string.sort_priority
    SortOrder.NEWEST -> R.string.sort_newest
    SortOrder.OLDEST -> R.string.sort_oldest
    SortOrder.ALPHABETICAL -> R.string.sort_alphabetical
}

@StringRes
fun StatusFilter.labelRes(): Int = when (this) {
    StatusFilter.ALL -> R.string.filter_status_all
    StatusFilter.PENDING -> R.string.filter_status_pending
    StatusFilter.COMPLETED -> R.string.filter_status_completed
}

@StringRes
fun ThemeMode.labelRes(): Int = when (this) {
    ThemeMode.SYSTEM -> R.string.theme_system
    ThemeMode.LIGHT -> R.string.theme_light
    ThemeMode.DARK -> R.string.theme_dark
}

@DrawableRes
fun TaskCategory.iconRes(): Int = when (this) {
    TaskCategory.UNIVERSITY -> R.drawable.ic_task
    TaskCategory.HOMEWORK -> R.drawable.ic_edit
    TaskCategory.EXAMS -> R.drawable.ic_flag
    TaskCategory.PERSONAL -> R.drawable.ic_star_outline
    TaskCategory.OTHER -> R.drawable.ic_tasks
}
