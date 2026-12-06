package com.example.studenttaskmanager.presentation.screens.list

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.studenttaskmanager.di.AppContainer
import com.example.studenttaskmanager.domain.model.Task
import com.example.studenttaskmanager.domain.model.categories as taskCategories
import com.example.studenttaskmanager.domain.repository.TaskRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

const val ALL_CATEGORIES = "All"

// The 3 states of loading data from the API. A sealed interface means
// the list can only be in ONE of these states at a time.
sealed interface TasksState {
    data object Loading : TasksState
    data class Success(val tasks: List<Task>) : TasksState  // tasks after search + filter
    data class Error(val message: String) : TasksState
}

// The "order board" of the list screen
data class TaskListUiState(
    val tasksState: TasksState = TasksState.Loading,   // starts as Loading
    val searchQuery: String = "",
    val selectedCategory: String = ALL_CATEGORIES,
    val categories: List<String> = listOf(ALL_CATEGORIES) + taskCategories
)

class TaskListViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val repository: TaskRepository   // the interface, not TaskRepositoryImpl
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        TaskListUiState(
            searchQuery = savedStateHandle[KEY_SEARCH] ?: "",
            selectedCategory = savedStateHandle[KEY_CATEGORY] ?: ALL_CATEGORIES
        )
    )
    val uiState: StateFlow<TaskListUiState> = _uiState.asStateFlow()

    // All tasks from the repository, before search and filter
    private var allTasks: List<Task> = emptyList()
    private var loadJob: Job? = null

    init {
        Log.d(TAG, "init")
        loadTasks()
    }

    // ---------- Events from the screen ----------

    fun onSearchChange(text: String) {
        savedStateHandle[KEY_SEARCH] = text
        _uiState.update { it.copy(searchQuery = text) }
        refreshListIfLoaded()
    }

    fun onCategorySelected(category: String) {
        savedStateHandle[KEY_CATEGORY] = category
        _uiState.update { it.copy(selectedCategory = category) }
        refreshListIfLoaded()
    }

    // Retry button (error state) and Refresh button (top bar): download again
    fun onRetry() {
        loadTasks()
    }

    // ---------- Loading from the API ----------

    private fun loadTasks() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(tasksState = TasksState.Loading) }
            try {
                repository.getTasks()   // network request, may throw
                // After the download, keep watching the repository:
                // if a task is added, completed or deleted, the list updates by itself.
                repository.tasks.collect { tasks ->
                    allTasks = tasks
                    showFilteredTasks()
                }
            } catch (e: IOException) {
                // No internet, Wi-Fi off, airplane mode, server not reachable
                Log.e(TAG, "No internet", e)
                showError("No internet connection. Check your Wi-Fi and press Retry.")
            } catch (e: HttpException) {
                // The server answered with an error code (404, 500, ...)
                Log.e(TAG, "Server error", e)
                showError("Server error (code ${e.code()}). Please try again later.")
            } catch (e: CancellationException) {
                throw e  // the job was cancelled on purpose (new Retry), not an error
            } catch (e: Exception) {
                // Anything else (for example JSON that we could not read): no crash
                Log.e(TAG, "Unknown error", e)
                showError("Something went wrong. Please press Retry.")
            }
        }
    }

    private fun showError(message: String) {
        _uiState.update { it.copy(tasksState = TasksState.Error(message)) }
    }

    // Search and filter happen here, not in the composable
    private fun showFilteredTasks() {
        _uiState.update { state ->
            state.copy(
                tasksState = TasksState.Success(
                    filterTasks(allTasks, state.searchQuery, state.selectedCategory)
                )
            )
        }
    }

    // While Loading or Error there is no list to filter yet
    private fun refreshListIfLoaded() {
        if (_uiState.value.tasksState is TasksState.Success) showFilteredTasks()
    }

    private fun filterTasks(tasks: List<Task>, searchQuery: String, category: String): List<Task> {
        val query = searchQuery.trim()
        return tasks.filter { task ->
            val matchesCategory = category == ALL_CATEGORIES || task.category == category
            val matchesSearch = query.isEmpty() ||
                task.title.contains(query, ignoreCase = true) ||
                task.description.contains(query, ignoreCase = true)
            matchesCategory && matchesSearch
        }
    }

    override fun onCleared() {
        Log.d(TAG, "onCleared")
        super.onCleared()
    }

    companion object {
        private const val TAG = "TaskListViewModel"
        private const val KEY_SEARCH = "search_query"
        private const val KEY_CATEGORY = "selected_category"

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                TaskListViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    repository = AppContainer.taskRepository
                )
            }
        }
    }
}
