package com.example.studenttaskmanager.di

import com.example.studenttaskmanager.data.remote.RetrofitClient
import com.example.studenttaskmanager.data.repository.TaskRepositoryImpl
import com.example.studenttaskmanager.domain.repository.TaskRepository

// The one place where we choose WHICH repository the app uses.
// ViewModels get it from here and only see the TaskRepository interface.
object AppContainer {
    val taskRepository: TaskRepository by lazy {
        TaskRepositoryImpl(RetrofitClient.apiService)
    }
}
