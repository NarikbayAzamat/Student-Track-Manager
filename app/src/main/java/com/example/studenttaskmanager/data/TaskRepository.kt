package com.example.studenttaskmanager.data

import com.example.studenttaskmanager.domain.model.Task
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.io.IOException

// The "fridge": the only place that owns the list of tasks.
// ViewModels ask the repository for data, the UI never touches the list directly.
// For now it pretends to be a server (delay + possible error).
// Later in the semester only this class will change to use a real database / internet.
class TaskRepository {

    private val _tasks = MutableStateFlow<List<Task>>(emptyList())
    val tasks: StateFlow<List<Task>> = _tasks.asStateFlow()

    private var isLoaded = false

    // Set to true to test the error state. The next loadTasks() call fails once,
    // so pressing "Retry" after that works (like a server that came back online).
    var shouldFail = false

    // "Downloads" the tasks from the server.
    suspend fun loadTasks() {
        delay(LOAD_DELAY_MS)
        if (shouldFail) {
            shouldFail = false
            throw IOException("Could not connect to the server")
        }
        if (!isLoaded) {
            _tasks.value = sampleTasks
            isLoaded = true
        }
    }

    // Emits the task with this id every time the list changes (null if it does not exist)
    fun observeTask(id: Int): Flow<Task?> =
        tasks.map { list -> list.find { it.id == id } }

    suspend fun addTask(title: String, description: String, category: String) {
        delay(SAVE_DELAY_MS)
        val newId = (_tasks.value.maxOfOrNull { it.id } ?: 0) + 1
        val newTask = Task(newId, title, description, category, isCompleted = false)
        // New task goes to the top of the list
        _tasks.update { list -> listOf(newTask) + list }
    }

    fun setCompleted(id: Int, isCompleted: Boolean) {
        _tasks.update { list ->
            list.map { task -> if (task.id == id) task.copy(isCompleted = isCompleted) else task }
        }
    }

    fun deleteTask(id: Int) {
        _tasks.update { list -> list.filterNot { it.id == id } }
    }

    companion object {
        private const val LOAD_DELAY_MS = 1500L
        private const val SAVE_DELAY_MS = 500L

        // One shared repository for the whole app, so all screens see the same tasks
        val instance = TaskRepository()
    }
}
