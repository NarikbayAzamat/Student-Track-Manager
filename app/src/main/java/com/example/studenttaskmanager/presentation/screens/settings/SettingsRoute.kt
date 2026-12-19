package com.example.studenttaskmanager.presentation.screens.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studenttaskmanager.BuildConfig
import com.example.studenttaskmanager.presentation.common.CollectUiEvents
import com.example.studenttaskmanager.presentation.common.hasNotificationPermission
import com.example.studenttaskmanager.presentation.common.openAppSettings
import com.example.studenttaskmanager.presentation.common.rememberNotificationPermissionRequest
import com.example.studenttaskmanager.presentation.components.NotificationPermissionDialog
import org.koin.androidx.compose.koinViewModel

@Composable
fun SettingsRoute(
    onBack: () -> Unit,
    onSignedOut: () -> Unit,
    viewModel: SettingsViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showPermissionDialog by rememberSaveable { mutableStateOf(false) }

    // Checked again every time the screen is shown (the user may have changed it in the phone settings)
    var hasPermission by remember { mutableStateOf(hasNotificationPermission(context)) }
    LifecycleResumeEffect(Unit) {
        hasPermission = hasNotificationPermission(context)
        onPauseOrDispose { }
    }

    val requestPermission = rememberNotificationPermissionRequest { granted ->
        hasPermission = granted
        if (granted) viewModel.onNotificationsChange(true) else showPermissionDialog = true
    }

    val currentOnSignedOut by rememberUpdatedState(onSignedOut)
    LaunchedEffect(viewModel) {
        viewModel.signedOut.collect { currentOnSignedOut() }
    }
    CollectUiEvents(events = viewModel.events)

    SettingsScreen(
        uiState = uiState,
        appVersion = BuildConfig.VERSION_NAME,
        notificationsBlocked = uiState.settings.notificationsEnabled && !hasPermission,
        actions = SettingsActions(
            onBack = onBack,
            onThemeModeChange = viewModel::onThemeModeChange,
            onDefaultSortOrderChange = viewModel::onDefaultSortOrderChange,
            onNotificationsToggle = { enabled ->
                if (enabled) requestPermission() else viewModel.onNotificationsChange(false)
            },
            onOpenSystemSettings = { openAppSettings(context) },
            onClearCompletedConfirmed = viewModel::onClearCompletedConfirmed,
            onSignOut = viewModel::onSignOut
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
