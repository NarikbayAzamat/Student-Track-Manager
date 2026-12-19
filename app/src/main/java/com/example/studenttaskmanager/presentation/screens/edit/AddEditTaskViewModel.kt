package com.example.studenttaskmanager.presentation.screens.edit

import android.util.Log
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studenttaskmanager.R
import com.example.studenttaskmanager.domain.model.Task
import com.example.studenttaskmanager.domain.model.TaskCategory
import com.example.studenttaskmanager.domain.model.TaskPriority
import com.example.studenttaskmanager.domain.repository.AnalyticsRepository
import com.example.studenttaskmanager.domain.usecase.GetTaskUseCase
import com.example.studenttaskmanager.domain.usecase.SaveTaskResult
import com.example.studenttaskmanager.domain.usecase.SaveTaskUseCase
import com.example.studenttaskmanager.domain.usecase.TaskInput
import com.example.studenttaskmanager.presentation.common.UiEvent
import com.example.studenttaskmanager.presentation.common.toMessageRes
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import java.time.LocalTime

data class AddEditTaskUiState(
    val isEditMode: Boolean = false,
    val isLoading: Boolean = false,        // loading the task to edit
    val isNotFound: Boolean = false,       // the task to edit does not exist any more
    val isSaving: Boolean = false,
    val title: String = "",
    val description: String = "",
    val category: TaskCategory = TaskCategory.UNIVERSITY,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val dueDate: LocalDate? = null,
    val dueTime: LocalTime? = null,
    val reminderEnabled: Boolean = false,
    val isFavourite: Boolean = false,
    @param:StringRes val titleError: Int? = null,      // shown under the title field
    @param:StringRes val reminderError: Int? = null,   // shown under the reminder switch
    val hasUnsavedChanges: Boolean = false,  // true -> leaving the screen asks "Discard changes?"
    val today: LocalDate
)

// Only the fields the user can change. Comparing two of these tells if something was edited.
private data class FormFields(
    val title: String,
    val description: String,
    val category: TaskCategory,
    val priority: TaskPriority,
    val dueDate: LocalDate?,
    val dueTime: LocalTime?,
    val reminderEnabled: Boolean,
    val isFavourite: Boolean
)

private fun AddEditTaskUiState.formFields() =
    FormFields(title, description, category, priority, dueDate, dueTime, reminderEnabled, isFavourite)

// One form for both "New task" (taskId = null) and "Edit task".
// initialDate comes from the Calendar ("add a task for this day"), format yyyy-MM-dd.
class AddEditTaskViewModel(
    private val taskId: String?,
    initialDate: String?,
    private val getTask: GetTaskUseCase,
    private val saveTask: SaveTaskUseCase,
    analytics: AnalyticsRepository,
    clock: Clock
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AddEditTaskUiState(
            isEditMode = taskId != null,
            isLoading = taskId != null,
            dueDate = initialDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() },
            today = LocalDate.now(clock)
        )
    )
    val uiState: StateFlow<AddEditTaskUiState> = _uiState.asStateFlow()

    private val _events = Channel<UiEvent>(Channel.BUFFERED)
    val events: Flow<UiEvent> = _events.receiveAsFlow()

    // The task before editing (null for a new task)
    private var originalTask: Task? = null

    // The form as it was when the screen opened (or after loading the task)
    private var savedForm = _uiState.value.formFields()

    init {
        analytics.logScreenView(if (taskId == null) "add_task" else "edit_task")
        if (taskId != null) loadTask(taskId)
    }

    private fun loadTask(id: String) {
        viewModelScope.launch {
            try {
                val task = getTask(id)
                originalTask = task
                _uiState.update { state ->
                    if (task == null) {
                        state.copy(isLoading = false, isNotFound = true)
                    } else {
                        state.copy(
                            isLoading = false,
                            title = task.title,
                            description = task.description,
                            category = task.category,
                            priority = task.priority,
                            dueDate = task.dueDate,
                            dueTime = task.dueTime,
                            reminderEnabled = task.reminderEnabled,
                            isFavourite = task.isFavourite
                        )
                    }
                }
                savedForm = _uiState.value.formFields()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Could not load task", e)
                _uiState.update { it.copy(isLoading = false, isNotFound = true) }
            }
        }
    }

    fun onTitleChange(text: String) = editForm { it.copy(title = text, titleError = null) }

    fun onDescriptionChange(text: String) = editForm { it.copy(description = text) }

    fun onCategoryChange(category: TaskCategory) = editForm { it.copy(category = category) }

    fun onPriorityChange(priority: TaskPriority) = editForm { it.copy(priority = priority) }

    fun onDueDateChange(date: LocalDate?) = editForm {
        // Without a date there is no time and no reminder
        if (date == null) it.copy(dueDate = null, dueTime = null, reminderEnabled = false, reminderError = null)
        else it.copy(dueDate = date, reminderError = null)
    }

    fun onDueTimeChange(time: LocalTime?) = editForm { it.copy(dueTime = time) }

    // Called only after the notification permission was checked by the screen
    fun onReminderChange(enabled: Boolean) = editForm { it.copy(reminderEnabled = enabled, reminderError = null) }

    fun onFavouriteChange(favourite: Boolean) = editForm { it.copy(isFavourite = favourite) }

    // Every change of a form field goes through here, so "unsaved changes" is always correct
    private fun editForm(change: (AddEditTaskUiState) -> AddEditTaskUiState) {
        _uiState.update { state ->
            val newState = change(state)
            newState.copy(hasUnsavedChanges = newState.formFields() != savedForm)
        }
    }

    fun onSave() {
        val state = _uiState.value
        if (state.isSaving || state.isLoading) return
        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            try {
                val input = TaskInput(
                    title = state.title,
                    description = state.description,
                    category = state.category,
                    priority = state.priority,
                    dueDate = state.dueDate,
                    dueTime = state.dueTime,
                    reminderEnabled = state.reminderEnabled,
                    isFavourite = state.isFavourite
                )
                when (val result = saveTask(input, originalTask)) {
                    is SaveTaskResult.Success -> {
                        savedForm = _uiState.value.formFields()
                        _uiState.update { it.copy(isSaving = false, hasUnsavedChanges = false) }
                        _events.send(UiEvent.ShowMessage(if (result.isNew) R.string.message_task_created else R.string.message_task_updated))
                        _events.send(UiEvent.NavigateBack)
                    }
                    SaveTaskResult.EmptyTitle ->
                        _uiState.update { it.copy(isSaving = false, titleError = R.string.error_title_empty) }
                    SaveTaskResult.TitleTooLong ->
                        _uiState.update { it.copy(isSaving = false, titleError = R.string.error_title_too_long) }
                    SaveTaskResult.ReminderNeedsDate ->
                        _uiState.update { it.copy(isSaving = false, reminderError = R.string.error_reminder_needs_date) }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Could not save task", e)
                _uiState.update { it.copy(isSaving = false) }
                _events.send(UiEvent.ShowMessage(e.toMessageRes()))
            }
        }
    }

    companion object {
        private const val TAG = "AddEditTaskViewModel"
        const val MAX_TITLE_LENGTH = SaveTaskUseCase.MAX_TITLE_LENGTH
    }
}
