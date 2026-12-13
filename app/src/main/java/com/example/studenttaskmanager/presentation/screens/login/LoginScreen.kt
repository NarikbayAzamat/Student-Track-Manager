package com.example.studenttaskmanager.presentation.screens.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.studenttaskmanager.R
import com.example.studenttaskmanager.presentation.components.AppIconButton
import com.example.studenttaskmanager.presentation.theme.Spacing
import com.example.studenttaskmanager.presentation.theme.StudentTaskManagerTheme

// Stateless login screen: logo, email + password with errors under the fields,
// "Sign in" and "Create account". While isLoading, the fields and buttons are disabled.
@Composable
fun LoginScreen(
    uiState: LoginUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSignInClick: () -> Unit,
    onCreateAccountClick: () -> Unit
) {
    // Local UI state only: show/hide the password (rememberSaveable keeps it on rotation)
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { innerPadding ->
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.medium),
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .padding(Spacing.large)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .padding(top = Spacing.large)
                        .size(Spacing.imageSize)
                        .background(
                            Brush.linearGradient(
                                listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.tertiary)
                            ),
                            MaterialTheme.shapes.extraLarge
                        )
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_task),
                        contentDescription = stringResource(R.string.cd_app_logo),
                        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onPrimary),
                        modifier = Modifier.size(Spacing.imageSize / 2)
                    )
                }
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = stringResource(R.string.login_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                OutlinedTextField(
                    value = uiState.email,
                    onValueChange = onEmailChange,
                    label = { Text(text = stringResource(R.string.label_email)) },
                    singleLine = true,
                    enabled = !uiState.isLoading,
                    isError = uiState.emailError != null,
                    supportingText = if (uiState.emailError != null) {
                        { Text(text = stringResource(uiState.emailError)) }
                    } else {
                        null
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = uiState.password,
                    onValueChange = onPasswordChange,
                    label = { Text(text = stringResource(R.string.label_password)) },
                    singleLine = true,
                    enabled = !uiState.isLoading,
                    isError = uiState.passwordError != null,
                    supportingText = {
                        Text(text = stringResource(uiState.passwordError ?: R.string.hint_password))
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        AppIconButton(
                            iconRes = if (passwordVisible) R.drawable.ic_visibility_off else R.drawable.ic_visibility,
                            contentDescription = stringResource(
                                if (passwordVisible) R.string.cd_hide_password else R.string.cd_show_password
                            ),
                            onClick = { passwordVisible = !passwordVisible }
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = {
                        focusManager.clearFocus()
                        onSignInClick()
                    }),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                )

                if (uiState.formError != null) {
                    Text(
                        text = stringResource(uiState.formError),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Button(
                    onClick = onSignInClick,
                    enabled = !uiState.isLoading,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = Spacing.touchTarget + Spacing.small)
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(
                            strokeWidth = Spacing.extraSmall / 2,
                            modifier = Modifier.size(Spacing.icon)
                        )
                    } else {
                        Text(text = stringResource(R.string.action_sign_in))
                    }
                }
                OutlinedButton(
                    onClick = onCreateAccountClick,
                    enabled = !uiState.isLoading,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = Spacing.touchTarget + Spacing.small)
                ) {
                    Text(text = stringResource(R.string.action_create_account))
                }
            }
        }
    }
}

@Composable
private fun LoginPreview(uiState: LoginUiState, darkTheme: Boolean = false) {
    StudentTaskManagerTheme(darkTheme = darkTheme) {
        LoginScreen(uiState, onEmailChange = {}, onPasswordChange = {}, onSignInClick = {}, onCreateAccountClick = {})
    }
}

@Preview(showBackground = true, name = "Empty")
@Composable
private fun LoginScreenPreview() = LoginPreview(LoginUiState())

@Preview(showBackground = true, name = "Errors")
@Composable
private fun LoginScreenErrorPreview() = LoginPreview(
    LoginUiState(email = "student", password = "123", emailError = R.string.error_email_invalid, passwordError = R.string.error_password_short)
)

@Preview(showBackground = true, name = "Loading, dark")
@Composable
private fun LoginScreenDarkPreview() = LoginPreview(
    LoginUiState(email = "student@kbtu.kz", password = "secret12", isLoading = true), darkTheme = true
)
