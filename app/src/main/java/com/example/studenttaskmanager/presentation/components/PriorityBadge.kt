package com.example.studenttaskmanager.presentation.components

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.tooling.preview.Preview
import com.example.studenttaskmanager.R
import com.example.studenttaskmanager.domain.model.TaskPriority
import com.example.studenttaskmanager.presentation.common.color
import com.example.studenttaskmanager.presentation.common.labelRes
import com.example.studenttaskmanager.presentation.theme.Spacing
import com.example.studenttaskmanager.presentation.theme.StudentTaskManagerTheme

// Flag icon + "High" / "Medium" / "Low" in the priority's color
@Composable
fun PriorityBadge(priority: TaskPriority, modifier: Modifier = Modifier) {
    val color = priority.color()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.extraSmall),
        modifier = modifier
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_flag),
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(Spacing.iconSmall)
        )
        Text(
            text = stringResource(priority.labelRes()),
            style = MaterialTheme.typography.labelMedium,
            color = color
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PriorityBadgePreview() {
    StudentTaskManagerTheme {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.medium), modifier = Modifier.padding(Spacing.small)) {
            TaskPriority.entries.forEach { PriorityBadge(it) }
        }
    }
}

@Preview(showBackground = true, name = "Dark")
@Composable
private fun PriorityBadgeDarkPreview() {
    StudentTaskManagerTheme(darkTheme = true) {
        Surface {
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.medium), modifier = Modifier.padding(Spacing.small)) {
                TaskPriority.entries.forEach { PriorityBadge(it) }
            }
        }
    }
}
