package com.example.studenttaskmanager.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.studenttaskmanager.R
import com.example.studenttaskmanager.data.Task
import com.example.studenttaskmanager.data.categories
import com.example.studenttaskmanager.data.sampleTasks
import com.example.studenttaskmanager.ui.components.EmptyState
import com.example.studenttaskmanager.ui.components.SectionHeader
import com.example.studenttaskmanager.ui.components.TagChip
import com.example.studenttaskmanager.ui.components.TaskAppBar
import com.example.studenttaskmanager.ui.components.TaskCard
import com.example.studenttaskmanager.ui.theme.Spacing
import com.example.studenttaskmanager.ui.theme.StudentTaskManagerTheme

private const val ALL = "All"

// Start screen: Scaffold -> TopAppBar + FAB + Column(LazyRow of chips, header, LazyColumn of cards)
@Composable
fun TaskListScreen(
    tasks: List<Task>,
    onTaskClick: (Int) -> Unit,
    onAddClick: () -> Unit
) {
    // Selected filter chip. rememberSaveable = remember + it survives
    // going to another screen and coming back.
    var selectedCategory by rememberSaveable { mutableStateOf(ALL) }

    val filters = listOf(ALL) + categories
    val visibleTasks = if (selectedCategory == ALL) {
        tasks
    } else {
        tasks.filter { it.category == selectedCategory }
    }

    Scaffold(
        topBar = { TaskAppBar(title = "Student Task Manager") },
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
            LazyRow(
                contentPadding = PaddingValues(horizontal = Spacing.medium, vertical = Spacing.small),
                horizontalArrangement = Arrangement.spacedBy(Spacing.small)
            ) {
                items(filters) { category ->
                    TagChip(
                        label = category,
                        selected = category == selectedCategory,
                        onClick = { selectedCategory = category }
                    )
                }
            }

            SectionHeader(
                text = "Your tasks (${visibleTasks.size})",
                modifier = Modifier.padding(horizontal = Spacing.medium)
            )

            if (visibleTasks.isEmpty()) {
                EmptyState(
                    title = "No tasks here",
                    message = "There are no tasks in this category. Tap + to add one."
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(
                        start = Spacing.medium,
                        end = Spacing.medium,
                        top = Spacing.small,
                        bottom = Spacing.fabSpace
                    ),
                    verticalArrangement = Arrangement.spacedBy(Spacing.small)
                ) {
                    items(visibleTasks, key = { it.id }) { task ->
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

@Preview(showBackground = true)
@Composable
fun TaskListScreenPreview() {
    StudentTaskManagerTheme {
        TaskListScreen(tasks = sampleTasks, onTaskClick = {}, onAddClick = {})
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES, name = "Dark")
@Composable
fun TaskListScreenDarkPreview() {
    StudentTaskManagerTheme {
        TaskListScreen(tasks = sampleTasks, onTaskClick = {}, onAddClick = {})
    }
}

@Preview(showBackground = true, name = "Empty list")
@Composable
fun TaskListScreenEmptyPreview() {
    StudentTaskManagerTheme {
        TaskListScreen(tasks = emptyList(), onTaskClick = {}, onAddClick = {})
    }
}
