package com.example.studenttaskmanager.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.example.studenttaskmanager.R
import com.example.studenttaskmanager.domain.model.Task
import com.example.studenttaskmanager.presentation.PreviewData
import com.example.studenttaskmanager.presentation.common.color
import com.example.studenttaskmanager.presentation.theme.Spacing
import com.example.studenttaskmanager.presentation.theme.StudentTaskManagerTheme
import com.example.studenttaskmanager.presentation.theme.extendedColors
import java.time.LocalDateTime

// One task in a list (Home, Tasks, Calendar).
// A colored strip on the left shows the priority. The menu actions are optional:
// a screen that passes null for them shows no "more" button.
@Composable
fun TaskCard(
    task: Task,
    now: LocalDateTime,
    onClick: () -> Unit,
    onToggleComplete: () -> Unit,
    modifier: Modifier = Modifier,
    onToggleFavourite: (() -> Unit)? = null,
    onEdit: (() -> Unit)? = null,
    onDuplicate: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null
) {
    // Completed tasks fade out a little (smooth color animation)
    val titleColor by animateColorAsState(
        targetValue = if (task.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
        label = "titleColor"
    )
    var menuExpanded by remember { mutableStateOf(false) }   // local UI state of this card only

    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = Spacing.extraSmall / 4),
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize()
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            Box(
                modifier = Modifier
                    .width(Spacing.priorityBar)
                    .fillMaxHeight()
                    .background(task.priority.color())
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = Spacing.small)
            ) {
                Checkbox(
                    checked = task.isCompleted,
                    onCheckedChange = { onToggleComplete() },
                    colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.extendedColors.success)
                )
                Column(
                    verticalArrangement = Arrangement.spacedBy(Spacing.extraSmall),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = titleColor,
                        textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (task.description.isNotBlank()) {
                        Text(
                            text = task.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(Spacing.small),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CategoryChip(category = task.category)
                        TaskStatusIndicator(task = task, now = now, modifier = Modifier.weight(1f, fill = false))
                    }
                }
                if (onToggleFavourite != null) {
                    AppIconButton(
                        iconRes = if (task.isFavourite) R.drawable.ic_star else R.drawable.ic_star_outline,
                        contentDescription = stringResource(
                            if (task.isFavourite) R.string.action_remove_favourite else R.string.action_add_favourite
                        ),
                        onClick = onToggleFavourite,
                        tint = if (task.isFavourite) MaterialTheme.extendedColors.warning else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else if (task.isFavourite) {
                    Icon(
                        painter = painterResource(R.drawable.ic_star),
                        contentDescription = stringResource(R.string.label_favourite),
                        tint = MaterialTheme.extendedColors.warning,
                        modifier = Modifier.padding(end = Spacing.medium)
                    )
                }
                if (onEdit != null || onDuplicate != null || onDelete != null) {
                    Box {
                        AppIconButton(
                            iconRes = R.drawable.ic_more_vert,
                            contentDescription = stringResource(R.string.action_more),
                            onClick = { menuExpanded = true }
                        )
                        DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                            if (onEdit != null) {
                                MenuItem(R.string.action_edit, R.drawable.ic_edit) { menuExpanded = false; onEdit() }
                            }
                            if (onDuplicate != null) {
                                MenuItem(R.string.action_duplicate, R.drawable.ic_copy) { menuExpanded = false; onDuplicate() }
                            }
                            if (onDelete != null) {
                                MenuItem(R.string.action_delete, R.drawable.ic_delete) { menuExpanded = false; onDelete() }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuItem(labelRes: Int, iconRes: Int, onClick: () -> Unit) {
    DropdownMenuItem(
        text = { Text(text = stringResource(labelRes)) },
        leadingIcon = { Icon(painter = painterResource(iconRes), contentDescription = null) },
        onClick = onClick
    )
}

@Preview(showBackground = true)
@Composable
private fun TaskCardPreview() {
    StudentTaskManagerTheme {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.small), modifier = Modifier.padding(Spacing.medium)) {
            PreviewData.tasks.take(3).forEach { task ->
                TaskCard(task, PreviewData.now, onClick = {}, onToggleComplete = {}, onToggleFavourite = {}, onEdit = {}, onDuplicate = {}, onDelete = {})
            }
        }
    }
}

@Preview(showBackground = true, name = "Dark")
@Composable
private fun TaskCardDarkPreview() {
    StudentTaskManagerTheme(darkTheme = true) {
        Column(
            verticalArrangement = Arrangement.spacedBy(Spacing.small),
            modifier = Modifier.background(MaterialTheme.colorScheme.background).padding(Spacing.medium)
        ) {
            PreviewData.tasks.drop(3).forEach { task ->
                TaskCard(task, PreviewData.now, onClick = {}, onToggleComplete = {})
            }
        }
    }
}
