package com.example.studenttaskmanager.presentation.screens.calendar

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import com.example.studenttaskmanager.R
import com.example.studenttaskmanager.domain.model.Task
import com.example.studenttaskmanager.presentation.PreviewData
import com.example.studenttaskmanager.presentation.common.DateFormats
import com.example.studenttaskmanager.presentation.common.ScreenState
import com.example.studenttaskmanager.presentation.components.AppBottomNavigation
import com.example.studenttaskmanager.presentation.components.AppIconButton
import com.example.studenttaskmanager.presentation.components.AppScaffold
import com.example.studenttaskmanager.presentation.components.EmptyState
import com.example.studenttaskmanager.presentation.components.ErrorState
import com.example.studenttaskmanager.presentation.components.LoadingState
import com.example.studenttaskmanager.presentation.components.SectionHeader
import com.example.studenttaskmanager.presentation.components.TaskCard
import com.example.studenttaskmanager.presentation.navigation.MainTab
import com.example.studenttaskmanager.presentation.theme.Spacing
import com.example.studenttaskmanager.presentation.theme.StudentTaskManagerTheme
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

data class CalendarActions(
    val onTabSelected: (MainTab) -> Unit = {},
    val onTaskClick: (String) -> Unit = {},
    val onToggleComplete: (Task) -> Unit = {},
    val onAddTask: (LocalDate) -> Unit = {},
    val onDateSelected: (LocalDate) -> Unit = {},
    val onPreviousMonth: () -> Unit = {},
    val onNextMonth: () -> Unit = {},
    val onTodayClick: () -> Unit = {},
    val onRetry: () -> Unit = {}
)

// Month grid + the tasks of the selected day
@Composable
fun CalendarScreen(uiState: CalendarUiState, actions: CalendarActions) {
    AppScaffold(
        title = stringResource(R.string.title_calendar),
        actions = {
            AppIconButton(R.drawable.ic_today, stringResource(R.string.action_go_to_today), actions.onTodayClick)
        },
        bottomBar = { AppBottomNavigation(selectedTab = MainTab.CALENDAR, onTabSelected = actions.onTabSelected) },
        floatingActionButton = {
            // Same labelled button as on Home, so "add" looks the same everywhere
            ExtendedFloatingActionButton(
                onClick = { actions.onAddTask(uiState.selectedDate) },
                icon = { Icon(painterResource(R.drawable.ic_add), contentDescription = null) },
                text = { Text(text = stringResource(R.string.action_new_task)) }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(start = Spacing.medium, end = Spacing.medium, bottom = Spacing.fabSpace),
            verticalArrangement = Arrangement.spacedBy(Spacing.small),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            item(key = "calendar") { MonthCard(uiState, actions) }
            item(key = "day_header") {
                val count = (uiState.selectedDayTasks as? ScreenState.Content)?.data?.size ?: 0
                Column {
                    SectionHeader(title = uiState.selectedDate.format(DateFormats.fullDate))
                    Text(
                        text = pluralStringResource(R.plurals.task_count, count, count),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            when (val content = uiState.selectedDayTasks) {
                ScreenState.Loading -> item(key = "loading") { LoadingState() }
                is ScreenState.Error -> item(key = "error") {
                    ErrorState(message = stringResource(content.messageRes), onRetry = actions.onRetry)
                }
                ScreenState.Empty -> item(key = "empty") {
                    EmptyState(
                        title = stringResource(R.string.calendar_empty_title),
                        message = stringResource(R.string.calendar_empty_message),
                        iconRes = R.drawable.ic_calendar,
                        actionLabel = stringResource(R.string.action_add_task_for_day),
                        onAction = { actions.onAddTask(uiState.selectedDate) }
                    )
                }
                is ScreenState.Content -> items(content.data, key = { it.id }) { task ->
                    TaskCard(
                        task = task,
                        now = uiState.now,
                        onClick = { actions.onTaskClick(task.id) },
                        onToggleComplete = { actions.onToggleComplete(task) },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }
}

@Composable
private fun MonthCard(uiState: CalendarUiState, actions: CalendarActions) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(Spacing.small)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AppIconButton(R.drawable.ic_chevron_left, stringResource(R.string.action_previous_month), actions.onPreviousMonth)
                Text(
                    text = uiState.month.format(DateFormats.monthYear).replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
                AppIconButton(R.drawable.ic_chevron_right, stringResource(R.string.action_next_month), actions.onNextMonth)
            }
            // Slide the grid left/right when the month changes
            AnimatedContent(
                targetState = uiState.month,
                transitionSpec = {
                    val forward = targetState > initialState
                    (slideInHorizontally { if (forward) it else -it } + fadeIn()) togetherWith
                        (slideOutHorizontally { if (forward) -it else it } + fadeOut())
                },
                label = "month"
            ) { month ->
                MonthGrid(month = month, uiState = uiState, onDateSelected = actions.onDateSelected)
            }
            if (uiState.selectedDate != uiState.today) {
                TextButton(onClick = actions.onTodayClick, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Text(text = stringResource(R.string.action_go_to_today))
                }
            }
        }
    }
}

@Composable
private fun MonthGrid(month: YearMonth, uiState: CalendarUiState, onDateSelected: (LocalDate) -> Unit) {
    // Weeks start on Monday. Empty cells before the 1st day of the month.
    val firstDay = month.atDay(1)
    val leadingBlanks = firstDay.dayOfWeek.value - DayOfWeek.MONDAY.value
    val cells: List<LocalDate?> = List(leadingBlanks) { null } + (1..month.lengthOfMonth()).map { month.atDay(it) }
    Column {
        Row {
            DayOfWeek.values().forEach { day ->
                Text(
                    text = day.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(Modifier.height(Spacing.extraSmall))
        cells.chunked(DAYS_IN_WEEK).forEach { week ->
            Row {
                week.forEach { date ->
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        if (date != null) {
                            DayCell(
                                date = date,
                                isToday = date == uiState.today,
                                isSelected = date == uiState.selectedDate,
                                taskCount = uiState.taskCountByDate[date] ?: 0,
                                hasOverdue = date in uiState.overdueDates,
                                onClick = { onDateSelected(date) }
                            )
                        }
                    }
                }
                // Fill the last week so the cells keep their width
                repeat(DAYS_IN_WEEK - week.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun DayCell(
    date: LocalDate,
    isToday: Boolean,
    isSelected: Boolean,
    taskCount: Int,
    hasOverdue: Boolean,
    onClick: () -> Unit
) {
    val description = pluralStringResource(R.plurals.cd_calendar_day, taskCount, date.format(DateFormats.fullDate), taskCount)
    val background = when {
        isSelected -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.surface
    }
    val textColor = when {
        isSelected -> MaterialTheme.colorScheme.onPrimary
        isToday -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurface
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .size(Spacing.touchTarget)
            .clip(CircleShape)
            .background(background)
            .then(if (isToday && !isSelected) Modifier.border(Spacing.extraSmall / 4, MaterialTheme.colorScheme.primary, CircleShape) else Modifier)
            .clickable(onClick = onClick)
            .semantics {
                contentDescription = description
                selected = isSelected
            }
    ) {
        Text(
            text = date.dayOfMonth.toString(),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Normal,
            color = textColor
        )
        Box(
            modifier = Modifier
                .padding(top = Spacing.extraSmall / 2)
                .size(Spacing.dot)
                .background(
                    color = when {
                        taskCount == 0 -> Color.Transparent
                        isSelected -> MaterialTheme.colorScheme.onPrimary
                        hasOverdue -> MaterialTheme.colorScheme.error
                        else -> MaterialTheme.colorScheme.primary
                    },
                    shape = CircleShape
                )
        )
    }
}

private const val DAYS_IN_WEEK = 7

private fun previewState() = CalendarUiState(
    month = YearMonth.from(PreviewData.today),
    selectedDate = PreviewData.today,
    now = PreviewData.now,
    taskCountByDate = PreviewData.tasks.mapNotNull { it.dueDate }.groupingBy { it }.eachCount(),
    overdueDates = setOf(PreviewData.today.minusDays(1)),
    selectedDayTasks = ScreenState.Content(PreviewData.tasks.filter { it.dueDate == PreviewData.today })
)

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun CalendarScreenPreview() {
    StudentTaskManagerTheme { CalendarScreen(previewState(), CalendarActions()) }
}

@Preview(showBackground = true, name = "Dark", heightDp = 900)
@Composable
private fun CalendarScreenDarkPreview() {
    StudentTaskManagerTheme(darkTheme = true) {
        CalendarScreen(previewState().copy(selectedDate = PreviewData.today.plusDays(3), selectedDayTasks = ScreenState.Empty), CalendarActions())
    }
}
