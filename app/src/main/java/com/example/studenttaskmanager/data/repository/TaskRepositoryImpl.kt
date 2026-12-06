package com.example.studenttaskmanager.data.repository

import com.example.studenttaskmanager.data.remote.ApiService
import com.example.studenttaskmanager.data.remote.TodoDto
import com.example.studenttaskmanager.domain.model.Task
import com.example.studenttaskmanager.domain.model.categories
import com.example.studenttaskmanager.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

// Gets the tasks from the DummyJSON API and turns them into our Task model.
// Errors (no internet, server error) are NOT caught here: they go up to the ViewModel,
// which decides what message to show.
class TaskRepositoryImpl(
    private val api: ApiService
) : TaskRepository {

    // Tasks we already downloaded (+ the user's local changes)
    private val _tasks = MutableStateFlow<List<Task>>(emptyList())
    override val tasks: Flow<List<Task>> = _tasks.asStateFlow()

    override suspend fun getTasks(): List<Task> {
        val response = api.getTodos(limit = TASKS_LIMIT)   // network request
        val tasks = response.todos.map { it.toTask() }    // API class -> our model
        _tasks.value = tasks
        return tasks
    }

    override fun observeTask(id: Int): Flow<Task?> =
        _tasks.map { list -> list.find { it.id == id } }

    // DummyJSON does not really save new todos, so add / complete / delete
    // only change our local list (they are lost after Refresh).
    override suspend fun addTask(title: String, description: String, category: String) {
        val newId = (_tasks.value.maxOfOrNull { it.id } ?: 0) + 1
        val newTask = Task(newId, title, description, category, isCompleted = false)
        _tasks.update { list -> listOf(newTask) + list }
    }

    override fun setCompleted(id: Int, isCompleted: Boolean) {
        _tasks.update { list ->
            list.map { task -> if (task.id == id) task.copy(isCompleted = isCompleted) else task }
        }
    }

    override fun deleteTask(id: Int) {
        _tasks.update { list -> list.filterNot { it.id == id } }
    }

    companion object {
        private const val TASKS_LIMIT = 20
    }
}

// Mapper: TodoDto (how the API sends it) -> Task (how our app uses it)
private fun TodoDto.toTask(): Task = Task(
    id = id,
    title = todo,
    description = "",      // the API has no description
    // The API has no category. We pick one from userId, so the filter chips still work
    // and the same todo always gets the same category.
    category = categories[userId % categories.size],
    isCompleted = completed
)
