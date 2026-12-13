package com.example.studenttaskmanager.presentation.screens.login

import android.util.Log
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studenttaskmanager.R
import com.example.studenttaskmanager.domain.repository.AnalyticsRepository
import com.example.studenttaskmanager.domain.repository.AuthRepository
import com.example.studenttaskmanager.domain.repository.PushTokenRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    @param:StringRes val emailError: Int? = null,      // shown under the email field
    @param:StringRes val passwordError: Int? = null,   // shown under the password field
    @param:StringRes val formError: Int? = null,       // error from Firebase, shown under the buttons
    val isLoading: Boolean = false               // true -> fields and buttons are disabled
)

class LoginViewModel(
    private val authRepository: AuthRepository,
    private val pushTokenRepository: PushTokenRepository,
    private val analytics: AnalyticsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    // One-time "signed in" event (a Channel, so it is not repeated after rotation)
    private val _signedIn = Channel<Unit>(Channel.BUFFERED)
    val signedIn: Flow<Unit> = _signedIn.receiveAsFlow()

    init {
        analytics.logScreenView("login")
    }

    fun onEmailChange(text: String) {
        _uiState.update { it.copy(email = text, emailError = null, formError = null) }
    }

    fun onPasswordChange(text: String) {
        _uiState.update { it.copy(password = text, passwordError = null, formError = null) }
    }

    fun onSignInClick() = submit { email, password -> authRepository.signIn(email, password) }

    fun onCreateAccountClick() = submit { email, password -> authRepository.signUp(email, password) }

    // Shared code of "Sign in" and "Create account"
    private fun submit(action: suspend (email: String, password: String) -> Unit) {
        val state = _uiState.value
        if (state.isLoading) return
        val email = state.email.trim()
        val emailError = when {
            email.isEmpty() -> R.string.error_email_empty
            !EMAIL_REGEX.matches(email) -> R.string.error_email_invalid
            else -> null
        }
        val passwordError = when {
            state.password.isEmpty() -> R.string.error_password_empty
            state.password.length < MIN_PASSWORD_LENGTH -> R.string.error_password_short
            else -> null
        }
        if (emailError != null || passwordError != null) {
            _uiState.update { it.copy(emailError = emailError, passwordError = passwordError) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, formError = null) }
            try {
                action(email, state.password)
                savePushToken()
                _uiState.update { it.copy(isLoading = false) }
                _signedIn.send(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Sign in / sign up failed", e)   // full error only in Logcat
                _uiState.update { it.copy(isLoading = false, formError = e.toAuthMessageRes()) }
            }
        }
    }

    // Saves the FCM token in users/{uid}. If it fails or is slow, the user can still go on.
    private suspend fun savePushToken() {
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
        const val MIN_PASSWORD_LENGTH = 6          // Firebase's own minimum
        private val EMAIL_REGEX = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
    }
}
