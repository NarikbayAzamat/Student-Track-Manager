package com.example.studenttaskmanager.presentation.screens.settings

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studenttaskmanager.R
import com.example.studenttaskmanager.domain.model.AppSettings
import com.example.studenttaskmanager.domain.model.SortOrder
import com.example.studenttaskmanager.domain.model.ThemeMode
import com.example.studenttaskmanager.domain.repository.AnalyticsRepository
import com.example.studenttaskmanager.domain.repository.AuthRepository
import com.example.studenttaskmanager.domain.repository.SettingsRepository
import com.example.studenttaskmanager.domain.usecase.ClearCompletedTasksUseCase
import com.example.studenttaskmanager.domain.usecase.SignOutUseCase
import com.example.studenttaskmanager.presentation.common.UiEvent
import com.example.studenttaskmanager.presentation.common.toMessageRes
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val isLoading: Boolean = true,
    val settings: AppSettings = AppSettings(),
    val email: String = ""
)

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    authRepository: AuthRepository,
    private val clearCompletedTasks: ClearCompletedTasksUseCase,
    private val signOut: SignOutUseCase,
    analytics: AnalyticsRepository
) : ViewModel() {

    private val email = authRepository.currentUserEmail.orEmpty()

    // Settings come from DataStore; every change is saved there and comes back through this Flow
    val uiState: StateFlow<SettingsUiState> = settingsRepository.settings
        .map { settings -> SettingsUiState(isLoading = false, settings = settings, email = email) }
        .catch { emit(SettingsUiState(isLoading = false, email = email)) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SettingsUiState(email = email)
        )

    private val _events = Channel<UiEvent>(Channel.BUFFERED)
    val events: Flow<UiEvent> = _events.receiveAsFlow()

    // Separate one-time event for sign out, so the Route can go to Login
    private val _signedOut = Channel<Unit>(Channel.BUFFERED)
    val signedOut: Flow<Unit> = _signedOut.receiveAsFlow()

    init {
        analytics.logScreenView("settings")
    }

    fun onThemeModeChange(mode: ThemeMode) = launchSafely { settingsRepository.setThemeMode(mode) }

    fun onDefaultSortOrderChange(order: SortOrder) = launchSafely { settingsRepository.setDefaultSortOrder(order) }

    // Called by the screen after the permission check (Android 13+)
    fun onNotificationsChange(enabled: Boolean) = launchSafely { settingsRepository.setNotificationsEnabled(enabled) }

    fun onClearCompletedConfirmed() = launchSafely {
        val count = clearCompletedTasks()
        _events.send(
            UiEvent.ShowMessage(if (count == 0) R.string.message_nothing_to_clear else R.string.message_completed_cleared)
        )
    }

    fun onSignOut() {
        signOut()
        _signedOut.trySend(Unit)
    }

    private fun launchSafely(action: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                action()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Settings action failed", e)
                _events.send(UiEvent.ShowMessage(e.toMessageRes()))
            }
        }
    }

    private companion object {
        const val TAG = "SettingsViewModel"
    }
}
