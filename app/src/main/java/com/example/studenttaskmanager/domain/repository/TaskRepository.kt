package com.example.studenttaskmanager.domain.repository

import com.example.studenttaskmanager.domain.model.Task
import kotlinx.coroutines.flow.Flow

// Where the signed-in user's tasks are stored. The ViewModels and use cases only know this interface.
// The real class (data/repository/TaskRepositoryImpl) keeps them in Room and syncs them with Firestore.
interface TaskRepository {

    // All tasks of the signed-in user. Emits again after every change (live).
    fun observeTasks(): Flow<List<Task>>

    // One task, or null if it does not exist (for example after it was deleted)
    fun observeTask(id: String): Flow<Task?>

    suspend fun getTask(id: String): Task?

    // Creates the task, or updates it if a task with the same id exists
    suspend fun saveTask(task: Task)

    suspend fun deleteTask(id: String)

    // Deletes all completed tasks and returns them
    suspend fun deleteCompletedTasks(): List<Task>

    // Downloads the latest tasks from the cloud once (used by Retry)
    suspend fun refresh()

    // A new unique id for a task
    fun newTaskId(): String
}
