package com.example.studenttaskmanager.presentation.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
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
import com.example.studenttaskmanager.presentation.components.ProgressCard
import com.example.studenttaskmanager.presentation.components.SectionHeader
import com.example.studenttaskmanager.presentation.components.StatisticsCard
import com.example.studenttaskmanager.presentation.components.TaskCard
import com.example.studenttaskmanager.presentation.navigation.MainTab
import com.example.studenttaskmanager.presentation.theme.Spacing
import com.example.studenttaskmanager.presentation.theme.StudentTaskManagerTheme
import com.example.studenttaskmanager.presentation.theme.extendedColors
import com.example.studenttaskmanager.domain.usecase.GetTaskStatisticsUseCase
import com.example.studenttaskmanager.domain.model.TaskPriority
import java.time.Clock
import java.time.ZoneId

// Home dashboard: greeting, today's progress, numbers, today / high priority / upcoming tasks
@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onTabSelected: (MainTab) -> Unit,
    onTaskClick: (String) -> Unit,
    onToggleComplete: (Task) -> Unit,
    onAddTask: () -> Unit,
    onSettingsClick: () -> Unit,
    onIdeasClick: () -> Unit,
    onSeeAllClick: () -> Unit,
    onRetry: () -> Unit
) {
    AppScaffold(
        title = stringResource(R.string.app_name),
        actions = {
            AppIconButton(R.drawable.ic_settings, stringResource(R.string.title_settings), onSettingsClick)
        },
        bottomBar = { AppBottomNavigation(selectedTab = MainTab.HOME, onTabSelected = onTabSelected) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddTask,
                icon = { Icon(painterResource(R.drawable.ic_add), contentDescription = null) },
                text = { Text(text = stringResource(R.string.action_new_task)) }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(
                start = Spacing.medium,
                end = Spacing.medium,
                top = Spacing.small,
                bottom = Spacing.fabSpace
            ),
            verticalArrangement = Arrangement.spacedBy(Spacing.small),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            item(key = "greeting") { Greeting(uiState) }
            when (val content = uiState.content) {
                ScreenState.Loading -> item(key = "loading") { LoadingState() }
                is ScreenState.Error -> item(key = "error") {
                    ErrorState(message = stringResource(content.messageRes), onRetry = onRetry)
                }
                ScreenState.Empty -> {
                    item(key = "empty") {
                        EmptyState(
                            title = stringResource(R.string.home_empty_title),
                            message = stringResource(R.string.home_empty_message),
                            actionLabel = stringResource(R.string.action_add_first_task),
                            onAction = onAddTask
                        )
                    }
                    item(key = "ideas") { IdeasCard(onIdeasClick) }
                }
                is ScreenState.Content -> homeContent(
                    content = content.data,
                    uiState = uiState,
                    onTaskClick = onTaskClick,
                    onToggleComplete = onToggleComplete,
                    onIdeasClick = onIdeasClick,
                    onSeeAllClick = onSeeAllClick
                )
            }
        }
    }
}

private fun LazyListScope.homeContent(
    content: HomeContent,
    uiState: HomeUiState,
    onTaskClick: (String) -> Unit,
    onToggleComplete: (Task) -> Unit,
    onIdeasClick: () -> Unit,
    onSeeAllClick: () -> Unit
) {
    val stats = content.statistics
    item(key = "progress") {
        val doneToday = content.todayTasks.count { it.isCompleted }
        ProgressCard(
            title = stringResource(R.string.home_today_progress),
            message = if (content.todayTasks.isEmpty()) {
                stringResource(R.string.home_no_tasks_today)
            } else {
                stringResource(R.string.home_progress_message, doneToday, content.todayTasks.size)
            },
            progress = stats.todayCompletionRate
        )
    }
    item(key = "stats") {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.small)) {
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.small)) {
                StatisticsCard(stats.dueToday.toString(), stringResource(R.string.stat_due_today), R.drawable.ic_today, MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                StatisticsCard(stats.overdue.toString(), stringResource(R.string.stat_overdue), R.drawable.ic_warning, MaterialTheme.colorScheme.error, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.small)) {
                StatisticsCard(stats.completed.toString(), stringResource(R.string.stat_completed), R.drawable.ic_check_circle, MaterialTheme.extendedColors.success, Modifier.weight(1f))
                StatisticsCard(stats.pending.toString(), stringResource(R.string.stat_pending), R.drawable.ic_schedule, MaterialTheme.extendedColors.warning, Modifier.weight(1f))
            }
        }
    }
    taskSection(
        keyPrefix = "today",
        title = R.string.home_section_today,
        tasks = content.todayTasks,
        emptyText = R.string.home_no_tasks_today,
        uiState = uiState,
        onTaskClick = onTaskClick,
        onToggleComplete = onToggleComplete,
        onSeeAllClick = null
    )
    taskSection(
        keyPrefix = "high",
        title = R.string.home_section_high_priority,
        tasks = content.highPriorityTasks,
        emptyText = R.string.home_no_high_priority,
        uiState = uiState,
        onTaskClick = onTaskClick,
        onToggleComplete = onToggleComplete,
        onSeeAllClick = null
    )
    taskSection(
        keyPrefix = "upcoming",
        title = R.string.home_section_upcoming,
        tasks = content.upcomingTasks,
        emptyText = R.string.home_no_upcoming,
        uiState = uiState,
        onTaskClick = onTaskClick,
        onToggleComplete = onToggleComplete,
        onSeeAllClick = onSeeAllClick
    )
    item(key = "ideas") { IdeasCard(onIdeasClick) }
}

// A header + its tasks. The same task can be in two sections, so the keys get a prefix
// (keys in one LazyColumn must be unique).
private fun LazyListScope.taskSection(
    keyPrefix: String,
    title: Int,
    tasks: List<Task>,
    emptyText: Int,
    uiState: HomeUiState,
    onTaskClick: (String) -> Unit,
    onToggleComplete: (Task) -> Unit,
    onSeeAllClick: (() -> Unit)?
) {
    item(key = "${keyPrefix}_header") {
        SectionHeader(
            title = stringResource(title),
            actionLabel = if (onSeeAllClick != null) stringResource(R.string.action_see_all) else null,
            onAction = { onSeeAllClick?.invoke() }
        )
    }
    if (tasks.isEmpty()) {
        item(key = "${keyPrefix}_empty") {
            Text(
                text = stringResource(emptyText),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        items(tasks, key = { task -> "${keyPrefix}_${task.id}" }) { task ->
            TaskCard(
                task = task,
                now = uiState.now,
                onClick = { onTaskClick(task.id) },
                onToggleComplete = { onToggleComplete(task) },
                modifier = Modifier.animateItem()
            )
        }
    }
}

@Composable
private fun Greeting(uiState: HomeUiState) {
    Column(modifier = Modifier.padding(vertical = Spacing.small)) {
        Text(
            text = uiState.now.toLocalDate().format(DateFormats.fullDate),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = if (uiState.userName.isBlank()) {
                stringResource(uiState.greetingRes)
            } else {
                stringResource(R.string.greeting_with_name, stringResource(uiState.greetingRes), uiState.userName)
            },
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

// Entry to the Ideas screen (data from the DummyJSON REST API)
@Composable
private fun IdeasCard(onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = Spacing.small)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.medium),
            modifier = Modifier.padding(Spacing.medium)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_lightbulb),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onTertiaryContainer
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.home_ideas_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Text(
                    text = stringResource(R.string.home_ideas_message),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
            Icon(
                painter = painterResource(R.drawable.ic_chevron_right),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onTertiaryContainer
            )
        }
    }
}

private fun previewState(): HomeUiState {
    val tasks = PreviewData.tasks
    val clock = Clock.fixed(PreviewData.now.atZone(ZoneId.systemDefault()).toInstant(), ZoneId.systemDefault())
    return HomeUiState(
        greetingRes = R.string.greeting_morning,
        userName = "Azamat",
        now = PreviewData.now,
        content = ScreenState.Content(
            HomeContent(
                statistics = GetTaskStatisticsUseCase(clock)(tasks),
                todayTasks = tasks.filter { it.dueDate == PreviewData.today },
                highPriorityTasks = tasks.filter { it.priority == TaskPriority.HIGH && !it.isCompleted },
                upcomingTasks = tasks.filter { it.dueDate?.isAfter(PreviewData.today) == true }
            )
        )
    )
}

@Composable
private fun HomePreview(uiState: HomeUiState, darkTheme: Boolean) {
    StudentTaskManagerTheme(darkTheme = darkTheme) {
        HomeScreen(uiState, {}, {}, {}, {}, {}, {}, {}, {})
    }
}

@Preview(showBackground = true, heightDp = 1400)
@Composable
private fun HomeScreenPreview() = HomePreview(previewState(), darkTheme = false)

@Preview(showBackground = true, name = "Dark", heightDp = 1400)
@Composable
private fun HomeScreenDarkPreview() = HomePreview(previewState(), darkTheme = true)

@Preview(showBackground = true, name = "Empty")
@Composable
private fun HomeScreenEmptyPreview() = HomePreview(
    HomeUiState(R.string.greeting_evening, "Azamat", PreviewData.now, ScreenState.Empty), darkTheme = false
)
