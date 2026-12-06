package com.example.studenttaskmanager.presentation.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.example.studenttaskmanager.R
import com.example.studenttaskmanager.presentation.theme.Spacing
import com.example.studenttaskmanager.presentation.theme.StudentTaskManagerTheme

// Friendly message instead of a blank screen.
// Used for: empty list, task not found, and the error state (with a Retry button).
@Composable
fun EmptyState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    @DrawableRes imageRes: Int = R.drawable.ic_task,
    imageDescription: String = "Clipboard with a check mark",
    actionLabel: String? = null,
    onActionClick: () -> Unit = {}
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.small),
        modifier = modifier
            .fillMaxWidth()
            .padding(Spacing.large)
    ) {
        Image(
            painter = painterResource(imageRes),
            contentDescription = imageDescription,
            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary),
            modifier = Modifier.size(Spacing.imageSize)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        // The button is only shown when the caller gives a label (e.g. "Retry")
        if (actionLabel != null) {
            Button(
                onClick = onActionClick,
                modifier = Modifier.heightIn(min = Spacing.touchTarget)
            ) {
                Text(text = actionLabel)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun EmptyStatePreview() {
    StudentTaskManagerTheme {
        Surface {
            EmptyState(
                title = "No tasks here",
                message = "Tap + to add your first task."
            )
        }
    }
}

@Preview(showBackground = true, name = "With button")
@Composable
fun EmptyStateWithButtonPreview() {
    StudentTaskManagerTheme {
        Surface {
            EmptyState(
                title = "Something went wrong",
                message = "Could not connect to the server",
                imageRes = R.drawable.ic_warning,
                imageDescription = "Warning sign",
                actionLabel = "Retry"
            )
        }
    }
}
