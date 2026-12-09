package com.example.studenttaskmanager.presentation.screens.detail

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studenttaskmanager.domain.model.Task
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

// taskId comes from the screen through Koin: koinViewModel { parametersOf(taskId) }
class TaskDetailViewModel(
    private val taskId: Int,
    private val repository: TaskRepository
) : ViewModel() {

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
    }
}
