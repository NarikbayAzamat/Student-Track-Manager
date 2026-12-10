package com.example.studenttaskmanager.presentation.screens.add

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studenttaskmanager.domain.repository.AnalyticsRepository
import com.example.studenttaskmanager.domain.repository.TaskRepository
import com.example.studenttaskmanager.domain.model.categories as taskCategories
import com.example.studenttaskmanager.presentation.screens.list.toTasksMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AddTaskUiState(
    val title: String = "",
    val description: String = "",
    val selectedCategory: String = taskCategories.first(),
    val categories: List<String> = taskCategories,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,  // true -> the screen goes back to the list
    val errorMessage: String? = null
) {
    // A task without a title makes no sense, so Save is disabled
    val canSave: Boolean
        get() = title.isNotBlank() && !isSaving
}

// The form lives here and not in remember {}, so the typed text survives rotation
class AddTaskViewModel(
    private val repository: TaskRepository,
    private val analytics: AnalyticsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddTaskUiState())
    val uiState: StateFlow<AddTaskUiState> = _uiState.asStateFlow()

    init {
        Log.d(TAG, "init")
    }

    fun onScreenShown() {
        analytics.logScreenView("add_task")
    }

    fun onTitleChange(text: String) {
        _uiState.update { it.copy(title = text) }
    }

    fun onDescriptionChange(text: String) {
        _uiState.update { it.copy(description = text) }
    }

    fun onCategorySelected(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun onSaveClick() {
        val state = _uiState.value
        if (!state.canSave) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            try {
                repository.addTask(
                    title = state.title.trim(),
                    description = state.description.trim(),
                    category = state.selectedCategory
                )
                analytics.logTaskCreated(state.selectedCategory)
                _uiState.update { it.copy(isSaving = false, isSaved = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Could not save task", e)
                _uiState.update { it.copy(isSaving = false, errorMessage = e.toTasksMessage()) }
            }
        }
    }

    override fun onCleared() {
        Log.d(TAG, "onCleared")
        super.onCleared()
    }

    companion object {
        private const val TAG = "AddTaskViewModel"
    }
}
