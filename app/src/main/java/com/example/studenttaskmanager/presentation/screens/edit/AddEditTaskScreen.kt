package com.example.studenttaskmanager.presentation.screens.edit

import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.studenttaskmanager.R
import com.example.studenttaskmanager.domain.model.TaskCategory
import com.example.studenttaskmanager.domain.model.TaskPriority
import com.example.studenttaskmanager.presentation.PreviewData
import com.example.studenttaskmanager.presentation.common.DateFormats
import com.example.studenttaskmanager.presentation.common.color
import com.example.studenttaskmanager.presentation.common.dueDateText
import com.example.studenttaskmanager.presentation.common.labelRes
import com.example.studenttaskmanager.presentation.components.AppIconButton
import com.example.studenttaskmanager.presentation.components.AppScaffold
import com.example.studenttaskmanager.presentation.components.EmptyState
import com.example.studenttaskmanager.presentation.components.LoadingState
import com.example.studenttaskmanager.presentation.components.SelectableChip
import com.example.studenttaskmanager.presentation.theme.Spacing
import com.example.studenttaskmanager.presentation.theme.StudentTaskManagerTheme
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset

data class AddEditTaskActions(
    val onBack: () -> Unit = {},
    val onTitleChange: (String) -> Unit = {},
    val onDescriptionChange: (String) -> Unit = {},
    val onCategoryChange: (TaskCategory) -> Unit = {},
    val onPriorityChange: (TaskPriority) -> Unit = {},
    val onDueDateChange: (LocalDate?) -> Unit = {},
    val onDueTimeChange: (LocalTime?) -> Unit = {},
    // The Route checks the notification permission before it changes the state
    val onReminderToggle: (Boolean) -> Unit = {},
    val onFavouriteChange: (Boolean) -> Unit = {},
    val onSave: () -> Unit = {}
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddEditTaskScreen(uiState: AddEditTaskUiState, actions: AddEditTaskActions) {
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    var showTimePicker by rememberSaveable { mutableStateOf(false) }

    AppScaffold(
        title = stringResource(if (uiState.isEditMode) R.string.title_edit_task else R.string.title_new_task),
        onBackClick = actions.onBack,
        actions = {
            if (!uiState.isLoading && !uiState.isNotFound) {
                TextButton(onClick = actions.onSave, enabled = !uiState.isSaving) {
                    Text(text = stringResource(R.string.action_save))
                }
            }
        }
    ) { innerPadding ->
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                uiState.isLoading -> LoadingState()
                uiState.isNotFound -> EmptyState(
                    title = stringResource(R.string.detail_not_found_title),
                    message = stringResource(R.string.detail_not_found_message),
                    iconRes = R.drawable.ic_info,
                    actionLabel = stringResource(R.string.action_go_back),
                    onAction = actions.onBack
                )
                else -> Column(
                    verticalArrangement = Arrangement.spacedBy(Spacing.medium),
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(Spacing.medium)
                ) {
                    OutlinedTextField(
                        value = uiState.title,
                        onValueChange = actions.onTitleChange,
                        label = { Text(text = stringResource(R.string.label_title)) },
                        singleLine = true,
                        isError = uiState.titleError != null,
                        supportingText = {
                            Row {
                                Text(
                                    text = uiState.titleError?.let { stringResource(it) }.orEmpty(),
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = stringResource(
                                        R.string.char_counter,
                                        uiState.title.trim().length,
                                        AddEditTaskViewModel.MAX_TITLE_LENGTH
                                    )
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Next
                        ),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = uiState.description,
                        onValueChange = actions.onDescriptionChange,
                        label = { Text(text = stringResource(R.string.label_description)) },
                        placeholder = { Text(text = stringResource(R.string.hint_description)) },
                        minLines = 3,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            keyboardType = KeyboardType.Text
                        ),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    )

                    FormSection(title = stringResource(R.string.label_category)) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.small)) {
                            TaskCategory.entries.forEach { category ->
                                SelectableChip(
                                    label = stringResource(category.labelRes()),
                                    selected = uiState.category == category,
                                    onClick = { actions.onCategoryChange(category) },
                                    dotColor = category.color()
                                )
                            }
                        }
                    }
                    FormSection(title = stringResource(R.string.label_priority)) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.small)) {
                            TaskPriority.entries.forEach { priority ->
                                SelectableChip(
                                    label = stringResource(priority.labelRes()),
                                    selected = uiState.priority == priority,
                                    onClick = { actions.onPriorityChange(priority) },
                                    dotColor = priority.color()
                                )
                            }
                        }
                    }
                    FormSection(title = stringResource(R.string.label_deadline)) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.small)) {
                            SelectableChip(
                                label = stringResource(R.string.date_today),
                                selected = uiState.dueDate == uiState.today,
                                onClick = { actions.onDueDateChange(uiState.today) }
                            )
                            SelectableChip(
                                label = stringResource(R.string.date_tomorrow),
                                selected = uiState.dueDate == uiState.today.plusDays(1),
                                onClick = { actions.onDueDateChange(uiState.today.plusDays(1)) }
                            )
                            SelectableChip(
                                label = stringResource(R.string.date_next_week),
                                selected = uiState.dueDate == uiState.today.plusWeeks(1),
                                onClick = { actions.onDueDateChange(uiState.today.plusWeeks(1)) }
                            )
                        }
                        PickerRow(
                            iconRes = R.drawable.ic_calendar,
                            text = uiState.dueDate?.format(DateFormats.fullDate) ?: stringResource(R.string.action_pick_date),
                            onClick = { showDatePicker = true },
                            onClear = if (uiState.dueDate != null) {
                                { actions.onDueDateChange(null) }
                            } else null,
                            clearDescription = stringResource(R.string.action_clear_date)
                        )
                        PickerRow(
                            iconRes = R.drawable.ic_schedule,
                            text = uiState.dueTime?.format(DateFormats.time) ?: stringResource(R.string.action_pick_time),
                            onClick = { showTimePicker = true },
                            enabled = uiState.dueDate != null,
                            onClear = if (uiState.dueTime != null) {
                                { actions.onDueTimeChange(null) }
                            } else null,
                            clearDescription = stringResource(R.string.action_clear_time)
                        )
                    }

                    SwitchRow(
                        iconRes = R.drawable.ic_notifications,
                        title = stringResource(R.string.label_reminder),
                        subtitle = when {
                            uiState.dueDate == null -> stringResource(R.string.reminder_needs_date_hint)
                            else -> stringResource(
                                R.string.reminder_hint,
                                dueDateText(uiState.dueDate, uiState.dueTime ?: DEFAULT_REMINDER_TIME, uiState.today)
                            )
                        },
                        checked = uiState.reminderEnabled,
                        enabled = uiState.dueDate != null,
                        errorText = uiState.reminderError?.let { stringResource(it) },
                        onCheckedChange = actions.onReminderToggle
                    )
                    SwitchRow(
                        iconRes = R.drawable.ic_star_outline,
                        title = stringResource(R.string.label_favourite),
                        subtitle = stringResource(R.string.favourite_hint),
                        checked = uiState.isFavourite,
                        onCheckedChange = actions.onFavouriteChange
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.small)) {
                        OutlinedButton(
                            onClick = actions.onBack,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = Spacing.touchTarget + Spacing.small)
                        ) {
                            Text(text = stringResource(R.string.action_cancel))
                        }
                        Button(
                            onClick = actions.onSave,
                            enabled = !uiState.isSaving,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = Spacing.touchTarget + Spacing.small)
                        ) {
                            if (uiState.isSaving) {
                                CircularProgressIndicator(strokeWidth = Spacing.extraSmall / 2, modifier = Modifier.size(Spacing.icon))
                            } else {
                                Text(text = stringResource(if (uiState.isEditMode) R.string.action_save_changes else R.string.action_create_task))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        DueDatePickerDialog(
            initialDate = uiState.dueDate ?: uiState.today,
            onConfirm = { date ->
                showDatePicker = false
                actions.onDueDateChange(date)
            },
            onDismiss = { showDatePicker = false }
        )
    }
    if (showTimePicker) {
        DueTimePickerDialog(
            initialTime = uiState.dueTime ?: DEFAULT_REMINDER_TIME,
            onConfirm = { time ->
                showTimePicker = false
                actions.onDueTimeChange(time)
            },
            onDismiss = { showTimePicker = false }
        )
    }
}

private val DEFAULT_REMINDER_TIME: LocalTime = LocalTime.of(9, 0)

@Composable
private fun FormSection(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.small)) {
        Text(text = title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        content()
    }
}

// A button-like row that opens a picker, with an optional "clear" button
@Composable
private fun PickerRow(
    @DrawableRes iconRes: Int,
    text: String,
    onClick: () -> Unit,
    onClear: (() -> Unit)?,
    clearDescription: String,
    enabled: Boolean = true
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Spacing.touchTarget + Spacing.small)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.medium),
            modifier = Modifier.padding(start = Spacing.medium)
        ) {
            val color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
            Icon(painterResource(iconRes), contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(text = text, style = MaterialTheme.typography.bodyLarge, color = color, modifier = Modifier.weight(1f))
            if (onClear != null) {
                AppIconButton(R.drawable.ic_close, clearDescription, onClear)
            }
        }
    }
}

// The whole row is one toggle (easy to tap, and TalkBack reads it as a switch)
@Composable
private fun SwitchRow(
    @DrawableRes iconRes: Int,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true,
    errorText: String? = null
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.medium),
            modifier = Modifier
                .toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange)
                .heightIn(min = Spacing.touchTarget + Spacing.small)
                .padding(horizontal = Spacing.medium, vertical = Spacing.small)
        ) {
            Icon(painterResource(iconRes), contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (errorText != null) {
                    Text(text = errorText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }
            // onCheckedChange = null: the Row handles the click
            Switch(checked = checked, onCheckedChange = null, enabled = enabled)
        }
    }
}

// Material 3 date picker. It works with UTC milliseconds, so we convert with ZoneOffset.UTC.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DueDatePickerDialog(initialDate: LocalDate, onConfirm: (LocalDate) -> Unit, onDismiss: () -> Unit) {
    val state = rememberDatePickerState(
        initialSelectedDateMillis = initialDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val millis = state.selectedDateMillis
                    if (millis != null) onConfirm(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate())
                    else onDismiss()
                }
            ) { Text(text = stringResource(R.string.action_ok)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(text = stringResource(R.string.action_cancel)) } }
    ) {
        DatePicker(state = state)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DueTimePickerDialog(initialTime: LocalTime, onConfirm: (LocalTime) -> Unit, onDismiss: () -> Unit) {
    val state = rememberTimePickerState(initialHour = initialTime.hour, initialMinute = initialTime.minute, is24Hour = true)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.label_due_time)) },
        text = { TimePicker(state = state) },
        confirmButton = {
            TextButton(onClick = { onConfirm(LocalTime.of(state.hour, state.minute)) }) {
                Text(text = stringResource(R.string.action_ok))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(text = stringResource(R.string.action_cancel)) } }
    )
}

@Preview(showBackground = true, heightDp = 1100)
@Composable
private fun AddTaskPreview() {
    StudentTaskManagerTheme {
        AddEditTaskScreen(AddEditTaskUiState(today = PreviewData.today), AddEditTaskActions())
    }
}

@Preview(showBackground = true, name = "Edit with errors, dark", heightDp = 1100)
@Composable
private fun EditTaskDarkPreview() {
    StudentTaskManagerTheme(darkTheme = true) {
        AddEditTaskScreen(
            AddEditTaskUiState(
                isEditMode = true,
                title = "",
                titleError = R.string.error_title_empty,
                category = TaskCategory.EXAMS,
                priority = TaskPriority.HIGH,
                dueDate = PreviewData.today.plusDays(2),
                dueTime = LocalTime.of(10, 30),
                reminderEnabled = true,
                today = PreviewData.today
            ),
            AddEditTaskActions()
        )
    }
}
