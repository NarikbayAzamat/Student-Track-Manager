package com.example.studenttaskmanager.presentation.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studenttaskmanager.domain.model.ThemeMode
import com.example.studenttaskmanager.domain.repository.AuthRepository
import com.example.studenttaskmanager.domain.repository.SettingsRepository
import com.example.studenttaskmanager.presentation.navigation.Routes
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class MainUiState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val startDestination: String = Routes.LOGIN
)

// ViewModel of the app root: the theme from DataStore and the first screen.
class MainViewModel(
    settingsRepository: SettingsRepository,
    authRepository: AuthRepository
) : ViewModel() {

    // Decided once: Firebase remembers the session, so a signed-in user starts on Home
    private val startDestination = if (authRepository.currentUserId != null) Routes.HOME else Routes.LOGIN

    val uiState: StateFlow<MainUiState> = settingsRepository.settings
        .map { settings -> MainUiState(themeMode = settings.themeMode, startDestination = startDestination) }
        .catch { emit(MainUiState(startDestination = startDestination)) }   // broken settings file -> defaults
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = MainUiState(startDestination = startDestination)
        )
}
