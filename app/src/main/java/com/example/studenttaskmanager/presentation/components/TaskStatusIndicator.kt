package com.example.studenttaskmanager.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.example.studenttaskmanager.R
import com.example.studenttaskmanager.domain.model.DeadlineStatus
import com.example.studenttaskmanager.domain.model.Task
import com.example.studenttaskmanager.domain.model.deadlineStatus
import com.example.studenttaskmanager.presentation.PreviewData
import com.example.studenttaskmanager.presentation.common.dueDateText
import com.example.studenttaskmanager.presentation.theme.Spacing
import com.example.studenttaskmanager.presentation.theme.StudentTaskManagerTheme
import com.example.studenttaskmanager.presentation.theme.extendedColors
import java.time.LocalDateTime

// Clock icon + deadline text, colored by status:
// overdue = red, due today = amber, completed = green, upcoming = grey
@Composable
fun TaskStatusIndicator(task: Task, now: LocalDateTime, modifier: Modifier = Modifier) {
    val status = task.deadlineStatus(now)
    val color = when (status) {
        DeadlineStatus.OVERDUE -> MaterialTheme.colorScheme.error
        DeadlineStatus.DUE_TODAY -> MaterialTheme.extendedColors.warning
        DeadlineStatus.COMPLETED -> MaterialTheme.extendedColors.success
        DeadlineStatus.UPCOMING, DeadlineStatus.NO_DEADLINE -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val dueDate = task.dueDate
    val text = when {
        status == DeadlineStatus.COMPLETED -> stringResource(R.string.status_completed)
        dueDate == null -> stringResource(R.string.status_no_deadline)
        status == DeadlineStatus.OVERDUE -> stringResource(
            R.string.status_overdue_since, dueDateText(dueDate, task.dueTime, now.toLocalDate())
        )
        else -> dueDateText(dueDate, task.dueTime, now.toLocalDate())
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.extraSmall),
        modifier = modifier
    ) {
        Icon(
            painter = painterResource(if (status == DeadlineStatus.COMPLETED) R.drawable.ic_check_circle else R.drawable.ic_schedule),
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(Spacing.iconSmall)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TaskStatusIndicatorPreview() {
    StudentTaskManagerTheme {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.small), modifier = Modifier.padding(Spacing.small)) {
            PreviewData.tasks.forEach { TaskStatusIndicator(it, PreviewData.now) }
        }
    }
}

@Preview(showBackground = true, name = "Dark")
@Composable
private fun TaskStatusIndicatorDarkPreview() {
    StudentTaskManagerTheme(darkTheme = true) {
        Surface {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.small), modifier = Modifier.padding(Spacing.small)) {
                PreviewData.tasks.forEach { TaskStatusIndicator(it, PreviewData.now) }
            }
        }
    }
}
