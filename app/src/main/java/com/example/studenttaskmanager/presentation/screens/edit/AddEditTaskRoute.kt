package com.example.studenttaskmanager.presentation.screens.edit

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studenttaskmanager.presentation.common.CollectUiEvents
import com.example.studenttaskmanager.presentation.common.UiEvent
import com.example.studenttaskmanager.presentation.common.openAppSettings
import com.example.studenttaskmanager.presentation.common.rememberNotificationPermissionRequest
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
            onBack = onBack,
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
