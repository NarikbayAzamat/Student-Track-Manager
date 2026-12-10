package com.example.studenttaskmanager.presentation.screens.detail

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.studenttaskmanager.R
import com.example.studenttaskmanager.presentation.sampleTasks
import com.example.studenttaskmanager.presentation.components.EmptyState
import com.example.studenttaskmanager.presentation.components.InfoBadge
import com.example.studenttaskmanager.presentation.components.LoadingState
import com.example.studenttaskmanager.presentation.components.SectionHeader
import com.example.studenttaskmanager.presentation.components.TaskAppBar
import com.example.studenttaskmanager.presentation.theme.Spacing
import com.example.studenttaskmanager.presentation.theme.StudentTaskManagerTheme

// Detail screen: Scaffold -> TopAppBar with back + Column(title, Row of badges,
// description, Row with label + Switch, delete button)
// Stateless: it gets TaskDetailUiState and lambdas, it does not know the ViewModel.
@Composable
fun TaskDetailScreen(
    uiState: TaskDetailUiState,
    onBackClick: () -> Unit,
    onCompletedChange: (Boolean) -> Unit,
    onDeleteClick: () -> Unit
) {
    Scaffold(
        topBar = { TaskAppBar(title = "Task details", onBackClick = onBackClick) }
    ) { innerPadding ->
        val task = uiState.task
        if (uiState.isLoading) {
            LoadingState(text = "Loading task...", modifier = Modifier.padding(innerPadding))
        } else if (uiState.errorMessage != null && task == null) {
            EmptyState(
                title = "Something went wrong",
                message = uiState.errorMessage,
                imageRes = R.drawable.ic_warning,
                imageDescription = "Warning sign",
                modifier = Modifier.padding(innerPadding)
            )
        } else if (task == null) {
            EmptyState(
                title = "Task not found",
                message = "This task may have been deleted.",
                modifier = Modifier.padding(innerPadding)
            )
        } else {
            Column(
                verticalArrangement = Arrangement.spacedBy(Spacing.medium),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(Spacing.medium)
            ) {
                // Full title here, no ellipsis, so long titles can be read
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.small)) {
                    InfoBadge(text = task.category)
                    InfoBadge(text = task.statusText, highlighted = task.isCompleted)
                }

                Column {
                    SectionHeader(text = "Description")
                    Text(
                        text = task.description.ifBlank { "No description." },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = Spacing.medium, vertical = Spacing.small)
                    ) {
                        Text(
                            text = "Mark as completed",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = task.isCompleted,
                            onCheckedChange = onCompletedChange
                        )
                    }
                }

                OutlinedButton(
                    onClick = onDeleteClick,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = Spacing.touchTarget)
                ) {
                    Text(text = "Delete task")
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Content")
@Composable
fun TaskDetailScreenPreview() {
    StudentTaskManagerTheme {
        TaskDetailScreen(
            uiState = TaskDetailUiState(isLoading = false, task = sampleTasks[1]),
            onBackClick = {}, onCompletedChange = {}, onDeleteClick = {}
        )
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES, name = "Content dark")
@Composable
fun TaskDetailScreenDarkPreview() {
    StudentTaskManagerTheme {
        TaskDetailScreen(
            uiState = TaskDetailUiState(isLoading = false, task = sampleTasks[3]),
            onBackClick = {}, onCompletedChange = {}, onDeleteClick = {}
        )
    }
}

@Preview(showBackground = true, name = "Loading")
@Composable
fun TaskDetailScreenLoadingPreview() {
    StudentTaskManagerTheme {
        TaskDetailScreen(
            uiState = TaskDetailUiState(isLoading = true),
            onBackClick = {}, onCompletedChange = {}, onDeleteClick = {}
        )
    }
}

@Preview(showBackground = true, name = "Not found")
@Composable
fun TaskDetailScreenNotFoundPreview() {
    StudentTaskManagerTheme {
        TaskDetailScreen(
            uiState = TaskDetailUiState(isLoading = false, task = null),
            onBackClick = {}, onCompletedChange = {}, onDeleteClick = {}
        )
    }
}
