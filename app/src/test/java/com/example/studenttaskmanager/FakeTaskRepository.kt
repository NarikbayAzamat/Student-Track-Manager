package com.example.studenttaskmanager

import com.example.studenttaskmanager.domain.model.Task
import com.example.studenttaskmanager.domain.repository.TaskRepository
import com.example.studenttaskmanager.presentation.sampleTasks
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.io.IOException

// A fake repository for tests: no internet needed.
// Because the ViewModel only knows the TaskRepository interface, we can give it this class.
class FakeTaskRepository : TaskRepository {

    private val _tasks = MutableStateFlow<List<Task>>(emptyList())
    override val tasks: Flow<List<Task>> = _tasks

    // true = act like Wi-Fi is off
    var noInternet = false

    override suspend fun getTasks(): List<Task> {
        if (noInternet) throw IOException("No internet")
        _tasks.value = sampleTasks
        return sampleTasks
    }

    override fun observeTask(id: Int): Flow<Task?> = _tasks.map { list -> list.find { it.id == id } }

    override suspend fun addTask(title: String, description: String, category: String) {
        _tasks.update { listOf(Task(100, title, description, category, false)) + it }
    }

    override fun setCompleted(id: Int, isCompleted: Boolean) {
        _tasks.update { list -> list.map { if (it.id == id) it.copy(isCompleted = isCompleted) else it } }
    }

    override fun deleteTask(id: Int) {
        _tasks.update { list -> list.filterNot { it.id == id } }
    }
}
