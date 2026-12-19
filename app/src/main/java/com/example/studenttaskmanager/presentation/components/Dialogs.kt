package com.example.studenttaskmanager.presentation.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.studenttaskmanager.R
import com.example.studenttaskmanager.presentation.theme.StudentTaskManagerTheme

// "Are you sure?" dialog, e.g. before deleting a task
@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    isDestructive: Boolean = true,
    dismissLabel: String = stringResource(R.string.action_cancel)
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                painter = painterResource(if (isDestructive) R.drawable.ic_delete else R.drawable.ic_info),
                contentDescription = null
            )
        },
        title = { Text(text = title) },
        text = { Text(text = message) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = confirmLabel,
                    color = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(text = dismissLabel) }
        }
    )
}

// Shown when the user denied the notification permission: explains why it is needed (FN-12)
@Composable
fun NotificationPermissionDialog(onOpenSettings: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(painter = painterResource(R.drawable.ic_notifications), contentDescription = null) },
        title = { Text(text = stringResource(R.string.permission_title)) },
        text = { Text(text = stringResource(R.string.permission_explanation)) },
        confirmButton = {
            TextButton(onClick = onOpenSettings) { Text(text = stringResource(R.string.permission_open_settings)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(text = stringResource(R.string.action_not_now)) }
        }
    )
}

@Preview
@Composable
private fun ConfirmDialogPreview() {
    StudentTaskManagerTheme {
        ConfirmDialog("Delete task?", "This task will be deleted.", "Delete", onConfirm = {}, onDismiss = {})
    }
}

@Preview(name = "Dark")
@Composable
private fun NotificationPermissionDialogDarkPreview() {
    StudentTaskManagerTheme(darkTheme = true) {
        NotificationPermissionDialog(onOpenSettings = {}, onDismiss = {})
    }
}
