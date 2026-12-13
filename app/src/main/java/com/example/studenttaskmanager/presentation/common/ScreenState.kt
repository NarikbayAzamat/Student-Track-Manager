package com.example.studenttaskmanager.presentation.common

import androidx.annotation.StringRes

// The 4 states every data screen can be in (Loading / Empty / Error + Retry / Content).
// A sealed interface: the screen's `when` must handle all of them.
sealed interface ScreenState<out T> {
    data object Loading : ScreenState<Nothing>
    data object Empty : ScreenState<Nothing>
    data class Error(@param:StringRes val messageRes: Int) : ScreenState<Nothing>
    data class Content<T>(val data: T) : ScreenState<T>
}
