package com.example.studenttaskmanager.presentation.screens.settings

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.studenttaskmanager.R
import com.example.studenttaskmanager.domain.model.AppSettings
import com.example.studenttaskmanager.domain.model.SortOrder
import com.example.studenttaskmanager.domain.model.ThemeMode
import com.example.studenttaskmanager.presentation.common.labelRes
import com.example.studenttaskmanager.presentation.components.AppScaffold
import com.example.studenttaskmanager.presentation.components.ConfirmDialog
import com.example.studenttaskmanager.presentation.components.LoadingState
import com.example.studenttaskmanager.presentation.components.SelectableChip
import com.example.studenttaskmanager.presentation.theme.Spacing
import com.example.studenttaskmanager.presentation.theme.StudentTaskManagerTheme

data class SettingsActions(
    val onBack: () -> Unit = {},
    val onThemeModeChange: (ThemeMode) -> Unit = {},
    val onDefaultSortOrderChange: (SortOrder) -> Unit = {},
    val onNotificationsToggle: (Boolean) -> Unit = {},   // the Route checks the permission first
    val onOpenSystemSettings: () -> Unit = {},
    val onClearCompletedConfirmed: () -> Unit = {},
    val onSignOut: () -> Unit = {}
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    appVersion: String,
    notificationsBlocked: Boolean,      // the setting is on, but Android does not allow notifications
    actions: SettingsActions
) {
    var showClearDialog by rememberSaveable { mutableStateOf(false) }
    var showSignOutDialog by rememberSaveable { mutableStateOf(false) }

    AppScaffold(title = stringResource(R.string.title_settings), onBackClick = actions.onBack) { innerPadding ->
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (uiState.isLoading) {
                LoadingState()
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(Spacing.medium),
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(Spacing.medium)
                ) {
                    AccountCard(email = uiState.email)

                    SettingsGroup(title = stringResource(R.string.settings_appearance)) {
                        SettingTitle(R.drawable.ic_dark_mode, stringResource(R.string.settings_theme))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.small)) {
                            ThemeMode.entries.forEach { mode ->
                                SelectableChip(
                                    label = stringResource(mode.labelRes()),
                                    selected = uiState.settings.themeMode == mode,
                                    onClick = { actions.onThemeModeChange(mode) }
                                )
                            }
                        }
                    }

                    SettingsGroup(title = stringResource(R.string.settings_tasks)) {
                        SettingTitle(R.drawable.ic_sort, stringResource(R.string.settings_default_sort))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.small)) {
                            SortOrder.entries.forEach { order ->
                                SelectableChip(
                                    label = stringResource(order.labelRes()),
                                    selected = uiState.settings.defaultSortOrder == order,
                                    onClick = { actions.onDefaultSortOrderChange(order) }
                                )
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        ClickableRow(
                            iconRes = R.drawable.ic_delete,
                            title = stringResource(R.string.settings_clear_completed),
                            subtitle = stringResource(R.string.settings_clear_completed_hint),
                            onClick = { showClearDialog = true }
                        )
                    }

                    SettingsGroup(title = stringResource(R.string.settings_notifications)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Spacing.medium),
                            modifier = Modifier
                                .fillMaxWidth()
                                .toggleable(
                                    value = uiState.settings.notificationsEnabled,
                                    role = Role.Switch,
                                    onValueChange = actions.onNotificationsToggle
                                )
                                .heightIn(min = Spacing.touchTarget)
                        ) {
                            Icon(painterResource(R.drawable.ic_notifications), contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = stringResource(R.string.settings_reminders), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                                Text(text = stringResource(R.string.settings_reminders_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = uiState.settings.notificationsEnabled, onCheckedChange = null)
                        }
                        if (notificationsBlocked) {
                            ClickableRow(
                                iconRes = R.drawable.ic_warning,
                                title = stringResource(R.string.settings_notifications_blocked),
                                subtitle = stringResource(R.string.permission_open_settings),
                                onClick = actions.onOpenSystemSettings,
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }

                    SettingsGroup(title = stringResource(R.string.settings_about)) {
                        InfoRow(R.drawable.ic_info, stringResource(R.string.settings_version), appVersion)
                        Text(
                            text = stringResource(R.string.settings_about_text),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    ClickableRow(
                        iconRes = R.drawable.ic_logout,
                        title = stringResource(R.string.action_sign_out),
                        subtitle = null,
                        onClick = { showSignOutDialog = true },
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }

    if (showClearDialog) {
        ConfirmDialog(
            title = stringResource(R.string.dialog_clear_title),
            message = stringResource(R.string.dialog_clear_message),
            confirmLabel = stringResource(R.string.action_clear),
            onConfirm = {
                showClearDialog = false
                actions.onClearCompletedConfirmed()
            },
            onDismiss = { showClearDialog = false }
        )
    }
    if (showSignOutDialog) {
        ConfirmDialog(
            title = stringResource(R.string.dialog_sign_out_title),
            message = stringResource(R.string.dialog_sign_out_message),
            confirmLabel = stringResource(R.string.action_sign_out),
            onConfirm = {
                showSignOutDialog = false
                actions.onSignOut()
            },
            onDismiss = { showSignOutDialog = false },
            isDestructive = false
        )
    }
}

@Composable
private fun AccountCard(email: String) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.medium),
            modifier = Modifier.padding(Spacing.medium)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(Spacing.avatar + Spacing.small)
                    .background(MaterialTheme.colorScheme.primary, CircleShape)
            ) {
                Text(
                    text = email.firstOrNull()?.uppercase().orEmpty(),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
            Column {
                Text(
                    text = stringResource(R.string.settings_signed_in_as),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = email,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
private fun SettingsGroup(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.small)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = Spacing.extraSmall)
        )
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.small), modifier = Modifier.padding(Spacing.medium)) {
                content()
            }
        }
    }
}

@Composable
private fun SettingTitle(@DrawableRes iconRes: Int, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.medium)) {
        Icon(painterResource(iconRes), contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Text(text = title, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun InfoRow(@DrawableRes iconRes: Int, title: String, value: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.medium),
        modifier = Modifier.heightIn(min = Spacing.touchTarget)
    ) {
        Icon(painterResource(iconRes), contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Text(text = title, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
        Text(text = value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ClickableRow(
    @DrawableRes iconRes: Int,
    title: String,
    subtitle: String?,
    onClick: () -> Unit,
    tint: Color = MaterialTheme.colorScheme.primary
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Spacing.touchTarget)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.medium),
            modifier = Modifier.padding(vertical = Spacing.small, horizontal = Spacing.extraSmall)
        ) {
            Icon(painterResource(iconRes), contentDescription = null, tint = tint)
            Column {
                Text(text = title, style = MaterialTheme.typography.bodyLarge, color = if (tint == MaterialTheme.colorScheme.error) tint else MaterialTheme.colorScheme.onSurface)
                if (subtitle != null) {
                    Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

private val previewState = SettingsUiState(isLoading = false, settings = AppSettings(), email = "azamat@kbtu.kz")

@Preview(showBackground = true, heightDp = 1100)
@Composable
private fun SettingsScreenPreview() {
    StudentTaskManagerTheme { SettingsScreen(previewState, "2.0", notificationsBlocked = false, actions = SettingsActions()) }
}

@Preview(showBackground = true, name = "Dark", heightDp = 1100)
@Composable
private fun SettingsScreenDarkPreview() {
    StudentTaskManagerTheme(darkTheme = true) {
        SettingsScreen(
            previewState.copy(settings = AppSettings(themeMode = ThemeMode.DARK)),
            "2.0",
            notificationsBlocked = true,
            actions = SettingsActions()
        )
    }
}
