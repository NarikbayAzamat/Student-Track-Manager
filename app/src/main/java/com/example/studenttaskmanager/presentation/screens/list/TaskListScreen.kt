package com.example.studenttaskmanager.presentation.screens.list

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.studenttaskmanager.R
import com.example.studenttaskmanager.presentation.sampleTasks
import com.example.studenttaskmanager.presentation.components.EmptyState
import com.example.studenttaskmanager.presentation.components.LoadingState
import com.example.studenttaskmanager.presentation.components.SectionHeader
import com.example.studenttaskmanager.presentation.components.TagChip
import com.example.studenttaskmanager.presentation.components.TaskAppBar
import com.example.studenttaskmanager.presentation.components.TaskCard
import com.example.studenttaskmanager.presentation.theme.Spacing
import com.example.studenttaskmanager.presentation.theme.StudentTaskManagerTheme

// Stateless start screen: it only gets the UiState and lambdas.
// It does not know that TaskListViewModel exists, so it can be previewed in every state.
// Scaffold -> TopAppBar + FAB + Column(search, LazyRow of chips, header, content)
@Composable
fun TaskListScreen(
    uiState: TaskListUiState,
    onSearchChange: (String) -> Unit,
    onCategorySelected: (String) -> Unit,
    onRetry: () -> Unit,
    onTaskClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    onSignOutClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TaskAppBar(
                title = "Student Task Manager",
                actions = {
                    // Download the tasks from the API again
                    IconButton(onClick = onRetry) {
                        Icon(
                            painter = painterResource(R.drawable.ic_refresh),
                            contentDescription = "Refresh tasks"
                        )
                    }
                    IconButton(onClick = onSignOutClick) {
                        Icon(
                            painter = painterResource(R.drawable.ic_logout),
                            contentDescription = "Sign out"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_add),
                    contentDescription = "Add task"
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text(text = "Search tasks") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = Spacing.medium, end = Spacing.medium, top = Spacing.small)
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = Spacing.medium, vertical = Spacing.small),
                horizontalArrangement = Arrangement.spacedBy(Spacing.small)
            ) {
                items(uiState.categories) { category ->
                    TagChip(
                        label = category,
                        selected = category == uiState.selectedCategory,
                        onClick = { onCategorySelected(category) }
                    )
                }
            }

            // One branch for each state from the ViewModel.
            // The data (filtered tasks, error text) is already prepared by the ViewModel.
            when (val state = uiState.tasksState) {
                is TasksState.Loading -> LoadingState(text = "Loading tasks...")

                is TasksState.Error -> EmptyState(
                    title = "Something went wrong",
                    message = state.message,
                    imageRes = R.drawable.ic_warning,
                    imageDescription = "Warning sign",
                    actionLabel = "Retry",
                    onActionClick = onRetry
                )

                is TasksState.Success -> {
                    if (state.tasks.isEmpty()) {
                        EmptyState(
                            title = "No tasks found",
                            message = "Try another search or category, or tap + to add a task."
                        )
                    } else {
                        SectionHeader(
                            text = "Your tasks (${state.tasks.size})",
                            modifier = Modifier.padding(horizontal = Spacing.medium)
                        )
                        LazyColumn(
                            contentPadding = PaddingValues(
                                start = Spacing.medium,
                                end = Spacing.medium,
                                top = Spacing.small,
                                bottom = Spacing.fabSpace
                            ),
                            verticalArrangement = Arrangement.spacedBy(Spacing.small)
                        ) {
                            items(state.tasks, key = { it.id }) { task ->
                                TaskCard(
                                    task = task,
                                    onClick = { onTaskClick(task.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ---------- Previews: one for each of the 4 states, made from fake UiState objects ----------

@Composable
private fun TaskListScreenForPreview(uiState: TaskListUiState) {
    StudentTaskManagerTheme {
        TaskListScreen(
            uiState = uiState,
            onSearchChange = {},
            onCategorySelected = {},
            onRetry = {},
            onTaskClick = {},
            onAddClick = {},
            onSignOutClick = {}
        )
    }
}

@Preview(showBackground = true, name = "1. Loading")
@Composable
fun TaskListLoadingPreview() {
    TaskListScreenForPreview(TaskListUiState(tasksState = TasksState.Loading))
}

@Preview(showBackground = true, name = "2. Content")
@Composable
fun TaskListContentPreview() {
    TaskListScreenForPreview(TaskListUiState(tasksState = TasksState.Success(sampleTasks)))
}

@Preview(showBackground = true, name = "3. Empty")
@Composable
fun TaskListEmptyPreview() {
    TaskListScreenForPreview(
        TaskListUiState(tasksState = TasksState.Success(emptyList()), selectedCategory = "Project")
    )
}

@Preview(showBackground = true, name = "4. Error")
@Composable
fun TaskListErrorPreview() {
    TaskListScreenForPreview(
        TaskListUiState(
            tasksState = TasksState.Error("No internet connection. Check your Wi-Fi and press Retry.")
        )
    )
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES, name = "Content dark")
@Composable
fun TaskListContentDarkPreview() {
    TaskListScreenForPreview(TaskListUiState(tasksState = TasksState.Success(sampleTasks)))
}
