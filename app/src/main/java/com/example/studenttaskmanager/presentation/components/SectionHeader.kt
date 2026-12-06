package com.example.studenttaskmanager.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.studenttaskmanager.presentation.theme.Spacing
import com.example.studenttaskmanager.presentation.theme.StudentTaskManagerTheme

// Small title above a part of a screen ("Your tasks", "Title", "Description"...)
@Composable
fun SectionHeader(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier.padding(vertical = Spacing.small)
    )
}

@Preview(showBackground = true)
@Composable
fun SectionHeaderPreview() {
    StudentTaskManagerTheme {
        Surface {
            SectionHeader(text = "Your tasks")
        }
    }
}
