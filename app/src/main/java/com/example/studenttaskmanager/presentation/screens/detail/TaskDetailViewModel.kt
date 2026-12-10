package com.example.studenttaskmanager.presentation.screens.detail

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studenttaskmanager.domain.model.Task
import com.example.studenttaskmanager.domain.repository.AnalyticsRepository
import com.example.studenttaskmanager.domain.repository.TaskRepository
import com.example.studenttaskmanager.presentation.screens.list.toTasksMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TaskDetailUiState(
    val isLoading: Boolean = true,
    val task: Task? = null,        // null = no task with this id
    val isDeleted: Boolean = false, // true -> the screen goes back
    val errorMessage: String? = null
)

// taskId comes from the screen through Koin: koinViewModel { parametersOf(taskId) }
class TaskDetailViewModel(
    private val taskId: String,
    private val repository: TaskRepository,
    private val analytics: AnalyticsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TaskDetailUiState())
    val uiState: StateFlow<TaskDetailUiState> = _uiState.asStateFlow()

    init {
        Log.d(TAG, "init, taskId = $taskId")
        // Watch this task in Firestore: when it changes (also in the console), the screen updates
        viewModelScope.launch {
            repository.observeTask(taskId)
                .catch { e ->
                    Log.e(TAG, "Could not load task", e)
                    _uiState.update { it.copy(isLoading = false, errorMessage = e.toTasksMessage()) }
                }
                .collect { task ->
                    _uiState.update { it.copy(isLoading = false, task = task, errorMessage = null) }
                }
        }
    }

    fun onScreenShown() {
        analytics.logScreenView("task_detail")
    }

    fun onCompletedChange(isCompleted: Boolean) {
        val category = _uiState.value.task?.category.orEmpty()
        viewModelScope.launch {
            try {
                repository.setCompleted(taskId, isCompleted)
                if (isCompleted) analytics.logTaskCompleted(category)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Could not update task", e)
                _uiState.update { it.copy(errorMessage = e.toTasksMessage()) }
            }
        }
    }

    fun onDeleteClick() {
        // Firestore puts the delete in its queue right away (also offline),
        // so we can go back without waiting for the server.
        viewModelScope.launch {
            try {
                repository.deleteTask(taskId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Could not delete task", e)
            }
        }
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
