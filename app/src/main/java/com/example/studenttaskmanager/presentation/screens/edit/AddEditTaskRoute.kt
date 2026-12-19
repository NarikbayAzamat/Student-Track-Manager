package com.example.studenttaskmanager.presentation.screens.edit

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.example.studenttaskmanager.R
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studenttaskmanager.presentation.common.CollectUiEvents
import com.example.studenttaskmanager.presentation.common.UiEvent
import com.example.studenttaskmanager.presentation.common.openAppSettings
import com.example.studenttaskmanager.presentation.common.rememberNotificationPermissionRequest
import com.example.studenttaskmanager.presentation.components.ConfirmDialog
import com.example.studenttaskmanager.presentation.components.NotificationPermissionDialog
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun AddEditTaskRoute(
    taskId: String?,
    initialDate: String?,
    onBack: () -> Unit,
    viewModel: AddEditTaskViewModel = koinViewModel { parametersOf(taskId, initialDate) }
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showPermissionDialog by rememberSaveable { mutableStateOf(false) }
    var showDiscardDialog by rememberSaveable { mutableStateOf(false) }

    // Leaving with unsaved changes asks first (top bar arrow, Cancel button and the phone's Back)
    val requestBack: () -> Unit = {
        if (uiState.hasUnsavedChanges) showDiscardDialog = true else onBack()
    }
    BackHandler(enabled = uiState.hasUnsavedChanges) { showDiscardDialog = true }

    // Runtime permission (Android 13+): turn the reminder on only if notifications are allowed
    val requestNotificationPermission = rememberNotificationPermissionRequest { granted ->
        if (granted) viewModel.onReminderChange(true) else showPermissionDialog = true
    }

    CollectUiEvents(
        events = viewModel.events,
        onEvent = { event -> if (event == UiEvent.NavigateBack) onBack() }
    )

    AddEditTaskScreen(
        uiState = uiState,
        actions = AddEditTaskActions(
            onBack = requestBack,
            onTitleChange = viewModel::onTitleChange,
            onDescriptionChange = viewModel::onDescriptionChange,
            onCategoryChange = viewModel::onCategoryChange,
            onPriorityChange = viewModel::onPriorityChange,
            onDueDateChange = viewModel::onDueDateChange,
            onDueTimeChange = viewModel::onDueTimeChange,
            onReminderToggle = { enabled ->
                if (enabled) requestNotificationPermission() else viewModel.onReminderChange(false)
            },
            onFavouriteChange = viewModel::onFavouriteChange,
            onSave = viewModel::onSave
        )
    )

    if (showDiscardDialog) {
        ConfirmDialog(
            title = stringResource(R.string.dialog_discard_title),
            message = stringResource(R.string.dialog_discard_message),
            confirmLabel = stringResource(R.string.action_discard),
            dismissLabel = stringResource(R.string.action_keep_editing),
            onConfirm = {
                showDiscardDialog = false
                onBack()
            },
            onDismiss = { showDiscardDialog = false }
        )
    }

    if (showPermissionDialog) {
        NotificationPermissionDialog(
            onOpenSettings = {
                showPermissionDialog = false
                openAppSettings(context)
            },
            onDismiss = { showPermissionDialog = false }
        )
    }
}
