package com.example.studenttaskmanager.presentation.common

import androidx.annotation.StringRes

// One-time things a ViewModel asks the screen to do (not part of the state,
// because they must happen once, not again after rotation)
sealed interface UiEvent {
    data class ShowMessage(@param:StringRes val messageRes: Int, val withUndo: Boolean = false) : UiEvent
    data object NavigateBack : UiEvent
    data class OpenTask(val taskId: String) : UiEvent
}
