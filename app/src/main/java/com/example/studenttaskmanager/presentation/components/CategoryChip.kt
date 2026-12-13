package com.example.studenttaskmanager.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.studenttaskmanager.R
import com.example.studenttaskmanager.domain.model.TaskCategory
import com.example.studenttaskmanager.presentation.common.color
import com.example.studenttaskmanager.presentation.common.labelRes
import com.example.studenttaskmanager.presentation.theme.Spacing
import com.example.studenttaskmanager.presentation.theme.StudentTaskManagerTheme

// Small colored label of a task's category (not clickable)
@Composable
fun CategoryChip(category: TaskCategory, modifier: Modifier = Modifier) {
    val color = category.color()
    Surface(
        shape = MaterialTheme.shapes.small,
        color = color.copy(alpha = 0.14f),
        contentColor = color,
        modifier = modifier
    ) {
        Text(
            text = stringResource(category.labelRes()),
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = Spacing.small, vertical = Spacing.extraSmall / 2)
        )
    }
}

// Selectable chip for filters and form choices. dotColor shows the category/priority color.
// Material chips get a 48 dp touch area automatically.
@Composable
fun SelectableChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    dotColor: Color? = null
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(text = label) },
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        leadingIcon = when {
            selected -> {
                { Icon(painterResource(R.drawable.ic_check), contentDescription = null, modifier = Modifier.size(Spacing.iconSmall)) }
            }
            dotColor != null -> {
                { Box(Modifier.size(Spacing.small).background(dotColor, CircleShape)) }
            }
            else -> null
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    )
}

@Preview(showBackground = true)
@Composable
private fun CategoryChipPreview() {
    StudentTaskManagerTheme {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.small), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(Spacing.small)) {
            CategoryChip(TaskCategory.EXAMS)
            SelectableChip(label = "Homework", selected = true, onClick = {})
            SelectableChip(label = "Personal", selected = false, onClick = {}, dotColor = TaskCategory.PERSONAL.color())
        }
    }
}

@Preview(showBackground = true, name = "Dark")
@Composable
private fun CategoryChipDarkPreview() {
    StudentTaskManagerTheme(darkTheme = true) {
        Surface {
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.small), modifier = Modifier.padding(Spacing.small)) {
                CategoryChip(TaskCategory.UNIVERSITY)
                SelectableChip(label = "All", selected = true, onClick = {})
            }
        }
    }
}
