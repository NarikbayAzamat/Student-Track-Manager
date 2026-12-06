package com.example.studenttaskmanager.presentation.screens.list

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.studenttaskmanager.domain.model.Task
import com.example.studenttaskmanager.data.TaskRepository
import com.example.studenttaskmanager.domain.model.categories as taskCategories
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

const val ALL_CATEGORIES = "All"

// The "order board" of the list screen. Only val properties: to change it we make a copy().
data class TaskListUiState(
    val isLoading: Boolean = true,
    val tasks: List<Task> = emptyList(),          // tasks after search + filter
    val searchQuery: String = "",
    val selectedCategory: String = ALL_CATEGORIES,
    val categories: List<String> = listOf(ALL_CATEGORIES) + taskCategories,
    val errorMessage: String? = null
)

// The "chef" of the list screen: takes events, prepares TaskListUiState.
class TaskListViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val repository: TaskRepository
) : ViewModel() {

    // private = only this ViewModel can change the state
    private val _uiState = MutableStateFlow(
        TaskListUiState(
            // Read search + filter back after the app was killed in the background
            searchQuery = savedStateHandle[KEY_SEARCH] ?: "",
            selectedCategory = savedStateHandle[KEY_CATEGORY] ?: ALL_CATEGORIES
        )
    )
    // public + read-only = the screen can only watch it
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
        applyFilters()
    }

    fun onCategorySelected(category: String) {
        savedStateHandle[KEY_CATEGORY] = category
        _uiState.update { it.copy(selectedCategory = category) }
        applyFilters()
    }

    fun onRetry() {
        loadTasks()
    }

    // For testing and for the defense: the next load fails, then shows the error state
    fun onSimulateErrorClick() {
        repository.shouldFail = true
        loadTasks()
    }

    // ---------- Logic ----------

    private fun loadTasks() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                repository.loadTasks()
                // After the first load, keep watching the repository.
                // If a task is added, completed or deleted, the list updates by itself.
                repository.tasks.collect { tasks ->
                    allTasks = tasks
                    _uiState.update { it.copy(isLoading = false) }
                    applyFilters()
                }
            } catch (e: IOException) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = e.message ?: "Something went wrong")
                }
            }
        }
    }

    // Search and filter happen here, not in the composable
    private fun applyFilters() {
        val state = _uiState.value
        val query = state.searchQuery.trim()
        val filtered = allTasks.filter { task ->
            val matchesCategory = state.selectedCategory == ALL_CATEGORIES ||
                task.category == state.selectedCategory
            val matchesSearch = query.isEmpty() ||
                task.title.contains(query, ignoreCase = true) ||
                task.description.contains(query, ignoreCase = true)
            matchesCategory && matchesSearch
        }
        _uiState.update { it.copy(tasks = filtered) }
    }

    override fun onCleared() {
        Log.d(TAG, "onCleared")
        super.onCleared()
    }

    companion object {
        private const val TAG = "TaskListViewModel"
        private const val KEY_SEARCH = "search_query"
        private const val KEY_CATEGORY = "selected_category"

        // Tells Android how to create this ViewModel (it needs a SavedStateHandle and the repository)
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                TaskListViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    repository = TaskRepository.instance
                )
            }
        }
    }
}
