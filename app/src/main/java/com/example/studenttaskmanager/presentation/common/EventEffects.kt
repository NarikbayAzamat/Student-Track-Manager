package com.example.studenttaskmanager.presentation.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import com.example.studenttaskmanager.R
import kotlinx.coroutines.flow.Flow

// Collects the one-time events of a ViewModel while the screen is shown.
// ShowMessage is handled here for every screen; other events go to onEvent.
@Composable
fun CollectUiEvents(
    events: Flow<UiEvent>,
    onUndo: () -> Unit = {},
    onEvent: (UiEvent) -> Unit = {}
) {
    val context = LocalContext.current
    val snackbar = LocalSnackbarController.current
    val currentOnUndo by rememberUpdatedState(onUndo)
    val currentOnEvent by rememberUpdatedState(onEvent)
    LaunchedEffect(events) {
        events.collect { event ->
            if (event is UiEvent.ShowMessage) {
                snackbar?.show(
                    message = context.getString(event.messageRes),
                    actionLabel = if (event.withUndo) context.getString(R.string.action_undo) else null,
                    onAction = { currentOnUndo() }
                )
            } else {
                currentOnEvent(event)
            }
        }
    }
}
