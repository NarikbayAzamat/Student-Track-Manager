package com.example.studenttaskmanager.domain.usecase

import com.example.studenttaskmanager.domain.model.Task
import com.example.studenttaskmanager.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow

// The live list of the user's tasks (used by Home, Tasks, Calendar and Progress)
class ObserveTasksUseCase(private val repository: TaskRepository) {
    operator fun invoke(): Flow<List<Task>> = repository.observeTasks()
}

// One live task (used by Task details)
class ObserveTaskUseCase(private val repository: TaskRepository) {
    operator fun invoke(id: String): Flow<Task?> = repository.observeTask(id)
}

// One task, read once (used by the Edit form)
class GetTaskUseCase(private val repository: TaskRepository) {
    suspend operator fun invoke(id: String): Task? = repository.getTask(id)
}

// Downloads the latest tasks from the cloud (used by Retry)
class RefreshTasksUseCase(private val repository: TaskRepository) {
    suspend operator fun invoke() = repository.refresh()
}
