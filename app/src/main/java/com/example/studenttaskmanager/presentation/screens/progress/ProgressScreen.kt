package com.example.studenttaskmanager.presentation.screens.progress

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.studenttaskmanager.R
import com.example.studenttaskmanager.domain.model.TaskCategory
import com.example.studenttaskmanager.domain.model.TaskPriority
import com.example.studenttaskmanager.domain.model.TaskStatistics
import com.example.studenttaskmanager.domain.usecase.GetTaskStatisticsUseCase
import com.example.studenttaskmanager.presentation.PreviewData
import com.example.studenttaskmanager.presentation.common.ScreenState
import com.example.studenttaskmanager.presentation.common.color
import com.example.studenttaskmanager.presentation.common.labelRes
import com.example.studenttaskmanager.presentation.components.AppBottomNavigation
import com.example.studenttaskmanager.presentation.components.AppScaffold
import com.example.studenttaskmanager.presentation.components.DistributionBar
import com.example.studenttaskmanager.presentation.components.EmptyState
import com.example.studenttaskmanager.presentation.components.ErrorState
import com.example.studenttaskmanager.presentation.components.LoadingState
import com.example.studenttaskmanager.presentation.components.ProgressRing
import com.example.studenttaskmanager.presentation.components.StatisticsCard
import com.example.studenttaskmanager.presentation.components.WeeklyBarChart
import com.example.studenttaskmanager.presentation.navigation.MainTab
import com.example.studenttaskmanager.presentation.theme.Spacing
import com.example.studenttaskmanager.presentation.theme.StudentTaskManagerTheme
import com.example.studenttaskmanager.presentation.theme.extendedColors
import java.time.Clock
import java.time.ZoneId

@Composable
fun ProgressScreen(
    uiState: ProgressUiState,
    onTabSelected: (MainTab) -> Unit,
    onRetry: () -> Unit
) {
    AppScaffold(
        title = stringResource(R.string.title_progress),
        bottomBar = { AppBottomNavigation(selectedTab = MainTab.PROGRESS, onTabSelected = onTabSelected) }
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(Spacing.medium),
            verticalArrangement = Arrangement.spacedBy(Spacing.medium),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (val content = uiState.content) {
                ScreenState.Loading -> item(key = "loading") { LoadingState() }
                is ScreenState.Error -> item(key = "error") {
                    ErrorState(message = stringResource(content.messageRes), onRetry = onRetry)
                }
                ScreenState.Empty -> item(key = "empty") {
                    EmptyState(
                        title = stringResource(R.string.progress_empty_title),
                        message = stringResource(R.string.progress_empty_message),
                        iconRes = R.drawable.ic_progress
                    )
                }
                is ScreenState.Content -> {
                    val stats = content.data
                    item(key = "overall") { OverallCard(stats) }
                    item(key = "numbers") { NumbersGrid(stats) }
                    item(key = "week") {
                        SectionCard(
                            title = stringResource(R.string.progress_last_seven_days),
                            subtitle = stringResource(R.string.progress_this_week, stats.completedThisWeek)
                        ) {
                            WeeklyBarChart(days = stats.lastSevenDays)
                        }
                    }
                    item(key = "categories") {
                        SectionCard(title = stringResource(R.string.progress_by_category)) {
                            TaskCategory.entries.forEach { category ->
                                val count = stats.byCategory[category] ?: 0
                                DistributionBar(
                                    label = stringResource(category.labelRes()),
                                    count = count,
                                    fraction = fraction(count, stats.total),
                                    color = category.color()
                                )
                            }
                        }
                    }
                    item(key = "priorities") {
                        SectionCard(title = stringResource(R.string.progress_by_priority)) {
                            TaskPriority.entries.reversed().forEach { priority ->
                                val count = stats.byPriority[priority] ?: 0
                                DistributionBar(
                                    label = stringResource(priority.labelRes()),
                                    count = count,
                                    fraction = fraction(count, stats.total),
                                    color = priority.color()
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun fraction(part: Int, whole: Int): Float = if (whole == 0) 0f else part.toFloat() / whole

@Composable
private fun OverallCard(stats: TaskStatistics) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.medium),
            modifier = Modifier.padding(Spacing.medium)
        ) {
            ProgressRing(progress = stats.completionRate)
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.extraSmall), modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.progress_overall),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = stringResource(R.string.progress_overall_message, stats.completed, stats.total),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = stringResource(R.string.progress_completed_today, stats.completedToday),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
private fun NumbersGrid(stats: TaskStatistics) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.small)) {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.small)) {
            StatisticsCard(stats.total.toString(), stringResource(R.string.stat_total), R.drawable.ic_tasks, MaterialTheme.colorScheme.primary, Modifier.weight(1f))
            StatisticsCard(stats.completed.toString(), stringResource(R.string.stat_completed), R.drawable.ic_check_circle, MaterialTheme.extendedColors.success, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.small)) {
            StatisticsCard(stats.pending.toString(), stringResource(R.string.stat_pending), R.drawable.ic_schedule, MaterialTheme.extendedColors.warning, Modifier.weight(1f))
            StatisticsCard(stats.overdue.toString(), stringResource(R.string.stat_overdue), R.drawable.ic_warning, MaterialTheme.colorScheme.error, Modifier.weight(1f))
        }
    }
}

@Composable
private fun SectionCard(title: String, subtitle: String? = null, content: @Composable () -> Unit) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.medium), modifier = Modifier.padding(Spacing.medium)) {
            Column {
                Text(text = title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                if (subtitle != null) {
                    Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            content()
        }
    }
}

private fun previewStats(): TaskStatistics {
    val clock = Clock.fixed(PreviewData.now.atZone(ZoneId.systemDefault()).toInstant(), ZoneId.systemDefault())
    return GetTaskStatisticsUseCase(clock)(PreviewData.tasks)
}

@Preview(showBackground = true, heightDp = 1300)
@Composable
private fun ProgressScreenPreview() {
    StudentTaskManagerTheme { ProgressScreen(ProgressUiState(ScreenState.Content(previewStats())), {}, {}) }
}

@Preview(showBackground = true, name = "Dark", heightDp = 1300)
@Composable
private fun ProgressScreenDarkPreview() {
    StudentTaskManagerTheme(darkTheme = true) { ProgressScreen(ProgressUiState(ScreenState.Content(previewStats())), {}, {}) }
}

@Preview(showBackground = true, name = "Empty")
@Composable
private fun ProgressScreenEmptyPreview() {
    StudentTaskManagerTheme { ProgressScreen(ProgressUiState(ScreenState.Empty), {}, {}) }
}
