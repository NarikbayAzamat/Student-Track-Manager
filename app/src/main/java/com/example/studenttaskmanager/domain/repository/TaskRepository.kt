package com.example.studenttaskmanager.domain.repository

import com.example.studenttaskmanager.domain.model.Task
import kotlinx.coroutines.flow.Flow

// What the app needs from "somewhere that stores tasks".
// Only plain Kotlin here: no Retrofit, no Android. The ViewModels only know this interface,
// so the data can come from an API, a database or a fake list in tests.
interface TaskRepository {

    // Downloads the tasks (from the API) and returns them
    suspend fun getTasks(): List<Task>

    // The tasks we already have. Emits again after add / delete / complete.
    val tasks: Flow<List<Task>>

    // One task, or null if there is no task with this id
    fun observeTask(id: Int): Flow<Task?>

    suspend fun addTask(title: String, description: String, category: String)

    fun setCompleted(id: Int, isCompleted: Boolean)

    fun deleteTask(id: Int)
}
