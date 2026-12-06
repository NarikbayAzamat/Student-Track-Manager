package com.example.studenttaskmanager.presentation.screens.detail

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.studenttaskmanager.domain.model.Task
import com.example.studenttaskmanager.di.AppContainer
import com.example.studenttaskmanager.domain.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TaskDetailUiState(
    val isLoading: Boolean = true,
    val task: Task? = null,        // null = no task with this id
    val isDeleted: Boolean = false // true -> the screen goes back
)

class TaskDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: TaskRepository
) : ViewModel() {

    // Navigation puts the route argument "taskId" into the SavedStateHandle
    private val taskId: Int = checkNotNull(savedStateHandle[TASK_ID_ARG])

    private val _uiState = MutableStateFlow(TaskDetailUiState())
    val uiState: StateFlow<TaskDetailUiState> = _uiState.asStateFlow()

    init {
        Log.d(TAG, "init, taskId = $taskId")
        // Watch this task: when it changes in the repository, the screen updates
        viewModelScope.launch {
            repository.observeTask(taskId).collect { task ->
                _uiState.update { it.copy(isLoading = false, task = task) }
            }
        }
    }

    fun onCompletedChange(isCompleted: Boolean) {
        repository.setCompleted(taskId, isCompleted)
    }

    fun onDeleteClick() {
        repository.deleteTask(taskId)
        _uiState.update { it.copy(isDeleted = true) }
    }

    override fun onCleared() {
        Log.d(TAG, "onCleared")
        super.onCleared()
    }

    companion object {
        private const val TAG = "TaskDetailViewModel"
        const val TASK_ID_ARG = "taskId"

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                TaskDetailViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    repository = AppContainer.taskRepository
                )
            }
        }
    }
}
