package com.example.studenttaskmanager

import com.example.studenttaskmanager.domain.model.Task
import com.example.studenttaskmanager.domain.repository.TaskRepository
import com.example.studenttaskmanager.presentation.sampleTasks
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.io.IOException

// A fake repository for tests: no Firebase and no internet needed.
// Because the ViewModel only knows the TaskRepository interface, we can give it this class.
class FakeTaskRepository : TaskRepository {

    // Works like Firestore: changing it makes observeTasks() emit again
    val tasks = MutableStateFlow(sampleTasks)

    // true = the live list fails (like a Firestore error)
    var failToLoad = false

    // true = act like Wi-Fi is off for "Import example tasks"
    var noInternet = false

    override fun observeTasks(): Flow<List<Task>> = flow {
        if (failToLoad) throw IOException("No internet")
        emitAll(tasks)
    }

    override fun observeTask(id: String): Flow<Task?> = tasks.map { list -> list.find { it.id == id } }

    override suspend fun addTask(title: String, description: String, category: String) {
        tasks.update { listOf(Task("new", title, description, category, false)) + it }
    }

    override suspend fun setCompleted(id: String, isCompleted: Boolean) {
        tasks.update { list -> list.map { if (it.id == id) it.copy(isCompleted = isCompleted) else it } }
    }

    override suspend fun deleteTask(id: String) {
        tasks.update { list -> list.filterNot { it.id == id } }
    }

    override suspend fun importExampleTasks(): Int {
        if (noInternet) throw IOException("No internet")
        tasks.update { listOf(Task("imported", "Imported task", "", "Personal", false)) + it }
        return 1
    }
}
