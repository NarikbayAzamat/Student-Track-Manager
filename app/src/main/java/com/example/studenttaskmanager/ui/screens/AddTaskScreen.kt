package com.example.studenttaskmanager.ui.screens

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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.studenttaskmanager.data.categories
import com.example.studenttaskmanager.ui.components.SectionHeader
import com.example.studenttaskmanager.ui.components.TagChip
import com.example.studenttaskmanager.ui.components.TaskAppBar
import com.example.studenttaskmanager.ui.theme.Spacing
import com.example.studenttaskmanager.ui.theme.StudentTaskManagerTheme

// Form screen: Scaffold -> TopAppBar with back + Column(labels, text fields,
// LazyRow of category chips, Row with Cancel and Save buttons)
@Composable
fun AddTaskScreen(
    onBackClick: () -> Unit,
    onSaveClick: (title: String, description: String, category: String) -> Unit
) {
    // Form state: remember + mutableStateOf
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(categories.first()) }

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
                value = title,
                onValueChange = { title = it },
                placeholder = { Text(text = "Task title") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            SectionHeader(text = "Description")
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                placeholder = { Text(text = "Details") },
                minLines = 4,
                modifier = Modifier.fillMaxWidth()
            )

            SectionHeader(text = "Category")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.small)) {
                items(categories) { category ->
                    TagChip(
                        label = category,
                        selected = category == selectedCategory,
                        onClick = { selectedCategory = category }
                    )
                }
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
                    onClick = { onSaveClick(title.trim(), description.trim(), selectedCategory) },
                    // A task without a title makes no sense, so Save is disabled
                    enabled = title.isNotBlank(),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = Spacing.touchTarget)
                ) {
                    Text(text = "Save")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AddTaskScreenPreview() {
    StudentTaskManagerTheme {
        AddTaskScreen(onBackClick = {}, onSaveClick = { _, _, _ -> })
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES, name = "Dark")
@Composable
fun AddTaskScreenDarkPreview() {
    StudentTaskManagerTheme {
        AddTaskScreen(onBackClick = {}, onSaveClick = { _, _, _ -> })
    }
}
