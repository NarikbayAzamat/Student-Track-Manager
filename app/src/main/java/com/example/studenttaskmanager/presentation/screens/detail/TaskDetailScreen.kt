package com.example.studenttaskmanager.presentation.screens.detail

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.studenttaskmanager.R
import com.example.studenttaskmanager.domain.model.Task
import com.example.studenttaskmanager.presentation.PreviewData
import com.example.studenttaskmanager.presentation.common.DateFormats
import com.example.studenttaskmanager.presentation.common.ScreenState
import com.example.studenttaskmanager.presentation.common.color
import com.example.studenttaskmanager.presentation.components.AppIconButton
import com.example.studenttaskmanager.presentation.components.AppScaffold
import com.example.studenttaskmanager.presentation.components.CategoryChip
import com.example.studenttaskmanager.presentation.components.ConfirmDialog
import com.example.studenttaskmanager.presentation.components.EmptyState
import com.example.studenttaskmanager.presentation.components.ErrorState
import com.example.studenttaskmanager.presentation.components.LoadingState
import com.example.studenttaskmanager.presentation.components.PriorityBadge
import com.example.studenttaskmanager.presentation.components.TaskStatusIndicator
import com.example.studenttaskmanager.presentation.theme.Spacing
import com.example.studenttaskmanager.presentation.theme.StudentTaskManagerTheme
import com.example.studenttaskmanager.presentation.theme.extendedColors
import java.time.Instant
import java.time.ZoneId

@Composable
fun TaskDetailScreen(
    uiState: TaskDetailUiState,
    onBack: () -> Unit,
    onEdit: (String) -> Unit,
    onToggleComplete: (Task) -> Unit,
    onToggleFavourite: (Task) -> Unit,
    onDuplicate: (Task) -> Unit,
    onDeleteConfirmed: () -> Unit,
    onRetry: () -> Unit
) {
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }
    var showMenu by rememberSaveable { mutableStateOf(false) }
    val task = (uiState.content as? ScreenState.Content)?.data

    AppScaffold(
        title = stringResource(R.string.title_task_details),
        onBackClick = onBack,
        actions = {
            if (task != null) {
                AppIconButton(
                    iconRes = if (task.isFavourite) R.drawable.ic_star else R.drawable.ic_star_outline,
                    contentDescription = stringResource(
                        if (task.isFavourite) R.string.action_remove_favourite else R.string.action_add_favourite
                    ),
                    onClick = { onToggleFavourite(task) },
                    tint = if (task.isFavourite) MaterialTheme.extendedColors.warning else null
                )
                AppIconButton(R.drawable.ic_edit, stringResource(R.string.action_edit), { onEdit(task.id) })
                Box {
                    AppIconButton(R.drawable.ic_more_vert, stringResource(R.string.action_more), { showMenu = true })
                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        DropdownMenuItem(
                            text = { Text(text = stringResource(R.string.action_duplicate)) },
                            leadingIcon = { Icon(painterResource(R.drawable.ic_copy), contentDescription = null) },
                            onClick = { showMenu = false; onDuplicate(task) }
                        )
                        DropdownMenuItem(
                            text = { Text(text = stringResource(R.string.action_delete)) },
                            leadingIcon = { Icon(painterResource(R.drawable.ic_delete), contentDescription = null) },
                            onClick = { showMenu = false; showDeleteDialog = true }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (val content = uiState.content) {
                ScreenState.Loading -> LoadingState()
                is ScreenState.Error -> ErrorState(message = stringResource(content.messageRes), onRetry = onRetry)
                ScreenState.Empty -> EmptyState(
                    title = stringResource(R.string.detail_not_found_title),
                    message = stringResource(R.string.detail_not_found_message),
                    iconRes = R.drawable.ic_info,
                    actionLabel = stringResource(R.string.action_go_back),
                    onAction = onBack
                )
                is ScreenState.Content -> TaskDetailContent(
                    task = content.data,
                    uiState = uiState,
                    onToggleComplete = onToggleComplete,
                    onDeleteClick = { showDeleteDialog = true }
                )
            }
        }
    }

    if (showDeleteDialog) {
        ConfirmDialog(
            title = stringResource(R.string.dialog_delete_title),
            message = stringResource(R.string.dialog_delete_message, task?.title.orEmpty()),
            confirmLabel = stringResource(R.string.action_delete),
            onConfirm = {
                showDeleteDialog = false
                onDeleteConfirmed()
            },
            onDismiss = { showDeleteDialog = false }
        )
    }
}

@Composable
private fun TaskDetailContent(
    task: Task,
    uiState: TaskDetailUiState,
    onToggleComplete: (Task) -> Unit,
    onDeleteClick: () -> Unit
) {
    val zone = ZoneId.systemDefault()
    Column(
        verticalArrangement = Arrangement.spacedBy(Spacing.medium),
        modifier = Modifier
            .widthIn(max = 640.dp)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(Spacing.medium)
    ) {
        // Header: priority strip, title, chips, deadline status
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.small), modifier = Modifier.padding(Spacing.medium)) {
                Box(
                    Modifier
                        .size(width = Spacing.extraLarge, height = Spacing.extraSmall)
                        .background(task.priority.color(), MaterialTheme.shapes.extraSmall)
                )
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                )
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.medium), verticalAlignment = Alignment.CenterVertically) {
                    CategoryChip(task.category)
                    PriorityBadge(task.priority)
                }
                TaskStatusIndicator(task = task, now = uiState.now)
            }
        }

        DetailSection(title = stringResource(R.string.label_description)) {
            Text(
                text = task.description.ifBlank { stringResource(R.string.detail_no_description) },
                style = MaterialTheme.typography.bodyLarge,
                color = if (task.description.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
            )
        }

        DetailSection(title = stringResource(R.string.detail_section_info)) {
            InfoRow(
                R.drawable.ic_calendar,
                stringResource(R.string.label_due_date),
                task.dueDate?.format(DateFormats.fullDate) ?: stringResource(R.string.status_no_deadline)
            )
            InfoRow(
                R.drawable.ic_schedule,
                stringResource(R.string.label_due_time),
                task.dueTime?.format(DateFormats.time) ?: stringResource(R.string.detail_no_time)
            )
            InfoRow(
                R.drawable.ic_notifications,
                stringResource(R.string.label_reminder),
                stringResource(if (task.reminderEnabled) R.string.detail_reminder_on else R.string.detail_reminder_off)
            )
            InfoRow(
                R.drawable.ic_today,
                stringResource(R.string.label_created),
                Instant.ofEpochMilli(task.createdAt).atZone(zone).toLocalDate().format(DateFormats.mediumDate)
            )
            val completedAt = task.completedAt
            if (task.isCompleted && completedAt != null) {
                InfoRow(
                    R.drawable.ic_check_circle,
                    stringResource(R.string.label_completed_on),
                    Instant.ofEpochMilli(completedAt).atZone(zone).toLocalDate().format(DateFormats.mediumDate)
                )
            }
        }

        Button(
            onClick = { onToggleComplete(task) },
            shape = MaterialTheme.shapes.medium,
            colors = if (task.isCompleted) ButtonDefaults.buttonColors() else ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.extendedColors.success,
                contentColor = MaterialTheme.colorScheme.surface
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = Spacing.touchTarget + Spacing.small)
        ) {
            Icon(painterResource(R.drawable.ic_check), contentDescription = null)
            Text(
                text = stringResource(if (task.isCompleted) R.string.action_mark_not_done else R.string.action_mark_done),
                modifier = Modifier.padding(start = Spacing.small)
            )
        }
        OutlinedButton(
            onClick = onDeleteClick,
            shape = MaterialTheme.shapes.medium,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = Spacing.touchTarget + Spacing.small)
        ) {
            Icon(painterResource(R.drawable.ic_delete), contentDescription = null)
            Text(text = stringResource(R.string.action_delete_task), modifier = Modifier.padding(start = Spacing.small))
        }
    }
}

@Composable
private fun DetailSection(title: String, content: @Composable () -> Unit) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.small), modifier = Modifier.padding(Spacing.medium)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            content()
        }
    }
}

@Composable
private fun InfoRow(@DrawableRes iconRes: Int, label: String, value: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.medium),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Spacing.touchTarget)
    ) {
        Icon(painterResource(iconRes), contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Column {
            Text(text = label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = value, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun DetailPreview(uiState: TaskDetailUiState, darkTheme: Boolean) {
    StudentTaskManagerTheme(darkTheme = darkTheme) {
        TaskDetailScreen(uiState, {}, {}, {}, {}, {}, {}, {})
    }
}

@Preview(showBackground = true, heightDp = 1000)
@Composable
private fun TaskDetailPreview() = DetailPreview(
    TaskDetailUiState(PreviewData.now, ScreenState.Content(PreviewData.tasks[0])), darkTheme = false
)

@Preview(showBackground = true, name = "Dark", heightDp = 1000)
@Composable
private fun TaskDetailDarkPreview() = DetailPreview(
    TaskDetailUiState(PreviewData.now, ScreenState.Content(PreviewData.tasks[4])), darkTheme = true
)

@Preview(showBackground = true, name = "Not found")
@Composable
private fun TaskDetailNotFoundPreview() = DetailPreview(TaskDetailUiState(PreviewData.now, ScreenState.Empty), darkTheme = false)
