package com.example.studenttaskmanager.presentation.screens.list

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studenttaskmanager.domain.model.Task
import com.example.studenttaskmanager.domain.model.categories as taskCategories
import com.example.studenttaskmanager.domain.repository.AnalyticsRepository
import com.example.studenttaskmanager.domain.repository.AuthRepository
import com.example.studenttaskmanager.domain.repository.TaskRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

const val ALL_CATEGORIES = "All"

// The 3 states of the task list. A sealed interface means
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
    val categories: List<String> = listOf(ALL_CATEGORIES) + taskCategories,
    val isImporting: Boolean = false,    // "Import example tasks" is running
    val message: String? = null          // one-time message shown in a Snackbar
)

// State of the "Import example tasks" button
private data class ImportState(
    val isImporting: Boolean = false,
    val message: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class TaskListViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val repository: TaskRepository,   // the interface, not TaskRepositoryImpl
    private val authRepository: AuthRepository,
    private val analytics: AnalyticsRepository
) : ViewModel() {

    // Search and filter are kept in SavedStateHandle, so they survive rotation and process death
    private val searchQuery = savedStateHandle.getStateFlow(KEY_SEARCH, "")
    private val selectedCategory = savedStateHandle.getStateFlow(KEY_CATEGORY, ALL_CATEGORIES)

    // Every Retry increases this number, and flatMapLatest starts listening to Firestore again
    private val retryCount = MutableStateFlow(0)
    private val importState = MutableStateFlow(ImportState())

    // Live list from Firestore -> Loading, then Success(...) after every change,
    // or Error(...) if the Flow fails (errors are caught, the app does not crash)
    private val tasksState: Flow<TasksState> = retryCount.flatMapLatest {
        repository.observeTasks()
            .map<List<Task>, TasksState> { tasks -> TasksState.Success(tasks) }
            .onStart { emit(TasksState.Loading) }
            .catch { e ->
                Log.e(TAG, "Could not load tasks", e)
                emit(TasksState.Error(e.toTasksMessage()))
            }
    }

    // Everything the screen needs, in one StateFlow.
    // WhileSubscribed(5_000): stop listening to Firestore 5 seconds after the screen is gone
    // (but not during a rotation, which takes less than 5 seconds).
    val uiState: StateFlow<TaskListUiState> = combine(
        tasksState, searchQuery, selectedCategory, importState
    ) { state, query, category, import ->
        TaskListUiState(
            // Search and filter happen here, not in the composable
            tasksState = if (state is TasksState.Success) {
                TasksState.Success(filterTasks(state.tasks, query, category))
            } else {
                state
            },
            searchQuery = query,
            selectedCategory = category,
            isImporting = import.isImporting,
            message = import.message
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TaskListUiState(
            searchQuery = searchQuery.value,
            selectedCategory = selectedCategory.value
        )
    )

    init {
        Log.d(TAG, "init")
    }

    // ---------- Events from the screen ----------

    fun onScreenShown() {
        analytics.logScreenView("task_list")
    }

    fun onSearchChange(text: String) {
        savedStateHandle[KEY_SEARCH] = text
    }

    fun onCategorySelected(category: String) {
        savedStateHandle[KEY_CATEGORY] = category
    }

    fun onRetry() {
        retryCount.update { it + 1 }
    }

    // Downloads example todos from DummyJSON (SIS5 API) and saves them to Firestore.
    // The live list then shows them by itself.
    fun onImportClick() {
        if (importState.value.isImporting) return
        viewModelScope.launch {
            importState.update { it.copy(isImporting = true, message = null) }
            val message = try {
                val count = repository.importExampleTasks()
                analytics.logExampleTasksImported(count)
                "Added $count example tasks."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Import failed", e)
                e.toTasksMessage()   // e.g. "No internet connection..." when Wi-Fi is off
            }
            importState.update { it.copy(isImporting = false, message = message) }
        }
    }

    // The Snackbar has shown the message, so remove it (it should be shown only once)
    fun onMessageShown() {
        importState.update { it.copy(message = null) }
    }

    fun onSignOutClick() {
        authRepository.signOut()
    }

    // ---------- Logic ----------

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
    }
}
