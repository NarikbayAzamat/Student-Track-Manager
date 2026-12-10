package com.example.studenttaskmanager.presentation.screens.add

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.studenttaskmanager.presentation.components.SectionHeader
import com.example.studenttaskmanager.presentation.components.TagChip
import com.example.studenttaskmanager.presentation.components.TaskAppBar
import com.example.studenttaskmanager.presentation.theme.Spacing
import com.example.studenttaskmanager.presentation.theme.StudentTaskManagerTheme

// Stateless form screen: it gets AddTaskUiState and lambdas, it does not know the ViewModel.
// Scaffold -> TopAppBar with back + Column(labels, text fields,
// LazyRow of category chips, Row with Cancel and Save buttons)
@Composable
fun AddTaskScreen(
    uiState: AddTaskUiState,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onCategorySelected: (String) -> Unit,
    onSaveClick: () -> Unit,
    onBackClick: () -> Unit
) {
    Scaffold(
        topBar = { TaskAppBar(title = "Add task", onBackClick = onBackClick) }
    ) { innerPadding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(Spacing.small),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(Spacing.medium)
        ) {
            SectionHeader(text = "Title")
            OutlinedTextField(
                value = uiState.title,
                onValueChange = onTitleChange,
                placeholder = { Text(text = "Task title") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            SectionHeader(text = "Description")
            OutlinedTextField(
                value = uiState.description,
                onValueChange = onDescriptionChange,
                placeholder = { Text(text = "Details") },
                minLines = 4,
                modifier = Modifier.fillMaxWidth()
            )

            SectionHeader(text = "Category")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.small)) {
                items(uiState.categories) { category ->
                    TagChip(
                        label = category,
                        selected = category == uiState.selectedCategory,
                        onClick = { onCategorySelected(category) }
                    )
                }
            }

            if (uiState.errorMessage != null) {
                Text(
                    text = uiState.errorMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(Spacing.medium))

            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.medium)) {
                OutlinedButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = Spacing.touchTarget)
                ) {
                    Text(text = "Cancel")
                }
                Button(
                    onClick = onSaveClick,
                    enabled = uiState.canSave,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = Spacing.touchTarget)
                ) {
                    Text(text = if (uiState.isSaving) "Saving..." else "Save")
                }
            }
        }
    }
}

@Composable
private fun AddTaskScreenForPreview(uiState: AddTaskUiState) {
    StudentTaskManagerTheme {
        AddTaskScreen(
            uiState = uiState,
            onTitleChange = {},
            onDescriptionChange = {},
            onCategorySelected = {},
            onSaveClick = {},
            onBackClick = {}
        )
    }
}

@Preview(showBackground = true, name = "Empty form")
@Composable
fun AddTaskScreenPreview() {
    AddTaskScreenForPreview(AddTaskUiState())
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES, name = "Filled, dark")
@Composable
fun AddTaskScreenDarkPreview() {
    AddTaskScreenForPreview(
        AddTaskUiState(title = "Read chapter 4", description = "Pages 80-110", selectedCategory = "Reading")
    )
}

@Preview(showBackground = true, name = "Saving")
@Composable
fun AddTaskScreenSavingPreview() {
    AddTaskScreenForPreview(AddTaskUiState(title = "Read chapter 4", isSaving = true))
}
