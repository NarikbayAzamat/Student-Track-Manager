package com.example.studenttaskmanager.domain.repository

import com.example.studenttaskmanager.domain.model.Task
import kotlinx.coroutines.flow.Flow

// What the app needs from "somewhere that stores tasks".
// Only plain Kotlin here: no Firebase, no Retrofit, no Android. The ViewModels only know
// this interface, so the data can come from Firestore, an API or a fake list in tests.
interface TaskRepository {

    // The signed-in user's tasks. Emits again every time they change (live).
    fun observeTasks(): Flow<List<Task>>

    // One task, or null if there is no task with this id
    fun observeTask(id: String): Flow<Task?>

    suspend fun addTask(title: String, description: String, category: String)

    suspend fun setCompleted(id: String, isCompleted: Boolean)

    suspend fun deleteTask(id: String)

    // Downloads example todos from the DummyJSON API and saves them as tasks.
    // Returns how many tasks were added.
    suspend fun importExampleTasks(): Int
}
