package com.example.studenttaskmanager.presentation.screens.login

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studenttaskmanager.domain.repository.AnalyticsRepository
import com.example.studenttaskmanager.domain.repository.AuthRepository
import com.example.studenttaskmanager.domain.repository.PushTokenRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,      // true -> fields and buttons are disabled
    val errorMessage: String? = null,    // readable message, never the raw e.message
    val isSignedIn: Boolean = false      // true -> the screen goes to the task list
)

class LoginViewModel(
    private val authRepository: AuthRepository,
    private val pushTokenRepository: PushTokenRepository,
    private val analytics: AnalyticsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onScreenShown() {
        analytics.logScreenView("login")
    }

    fun onEmailChange(text: String) {
        _uiState.update { it.copy(email = text, errorMessage = null) }
    }

    fun onPasswordChange(text: String) {
        _uiState.update { it.copy(password = text, errorMessage = null) }
    }

    fun onSignInClick() {
        submit { email, password -> authRepository.signIn(email, password) }
    }

    fun onCreateAccountClick() {
        submit { email, password -> authRepository.signUp(email, password) }
    }

    // Shared code of "Sign in" and "Create account"
    private fun submit(action: suspend (email: String, password: String) -> Unit) {
        val state = _uiState.value
        if (state.isLoading) return
        val email = state.email.trim()
        if (email.isBlank() || state.password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Enter your email and password.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                action(email, state.password)
                onSignedIn()
                _uiState.update { it.copy(isLoading = false, isSignedIn = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Sign in / sign up failed", e)   // full error only in Logcat
                _uiState.update { it.copy(isLoading = false, errorMessage = e.toAuthMessage()) }
            }
        }
    }

    // Things to do right after a successful sign-in
    private suspend fun onSignedIn() {
        Log.d(TAG, "Signed in, uid = ${authRepository.currentUserId}")
        // Save the FCM token in users/{uid}. If it fails or is slow, the user can still go on.
        try {
            withTimeoutOrNull(TOKEN_TIMEOUT_MS) { pushTokenRepository.saveToken() }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Could not save FCM token", e)
        }
    }

    companion object {
        private const val TAG = "LoginViewModel"
        private const val TOKEN_TIMEOUT_MS = 5_000L
    }
}
