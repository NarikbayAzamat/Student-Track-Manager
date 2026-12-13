package com.example.studenttaskmanager.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.example.studenttaskmanager.R
import com.example.studenttaskmanager.domain.model.DayCount
import com.example.studenttaskmanager.presentation.PreviewData
import com.example.studenttaskmanager.presentation.common.DateFormats
import com.example.studenttaskmanager.presentation.theme.Spacing
import com.example.studenttaskmanager.presentation.theme.StudentTaskManagerTheme

// Simple 7-day bar chart made of Boxes (no chart library).
// The tallest day fills the chart; every other bar is a fraction of it.
@Composable
fun WeeklyBarChart(days: List<DayCount>, modifier: Modifier = Modifier) {
    val maxCount = days.maxOfOrNull { it.count }?.coerceAtLeast(1) ?: 1   // never divide by zero
    Row(
        horizontalArrangement = Arrangement.spacedBy(Spacing.small),
        verticalAlignment = Alignment.Bottom,
        modifier = modifier.fillMaxWidth()
    ) {
        days.forEach { day ->
            val fraction by animateFloatAsState(
                targetValue = day.count.toFloat() / maxCount,
                animationSpec = tween(durationMillis = 800),
                label = "bar"
            )
            val description = stringResource(R.string.cd_chart_bar, day.date.format(DateFormats.dayOfWeekShort), day.count)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.extraSmall),
                modifier = Modifier
                    .weight(1f)
                    .semantics { contentDescription = description }
            ) {
                Text(
                    text = day.count.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Box(
                    contentAlignment = Alignment.BottomCenter,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(Spacing.chartHeight)
                        .background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.small)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(fraction)
                            .background(MaterialTheme.colorScheme.primary, MaterialTheme.shapes.small)
                    )
                }
                Text(
                    text = day.date.format(DateFormats.dayOfWeekShort),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

private val previewDays = (6 downTo 0).map { DayCount(PreviewData.today.minusDays(it.toLong()), listOf(1, 3, 0, 2, 5, 1, 4)[it]) }

@Preview(showBackground = true)
@Composable
private fun WeeklyBarChartPreview() {
    StudentTaskManagerTheme { WeeklyBarChart(days = previewDays, modifier = Modifier.padding(Spacing.medium)) }
}

@Preview(showBackground = true, name = "Dark")
@Composable
private fun WeeklyBarChartDarkPreview() {
    StudentTaskManagerTheme(darkTheme = true) {
        Surface { WeeklyBarChart(days = previewDays, modifier = Modifier.padding(Spacing.medium)) }
    }
}
