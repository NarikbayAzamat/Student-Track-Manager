package com.example.studenttaskmanager.di

import com.example.studenttaskmanager.data.repository.AuthRepositoryImpl
import com.example.studenttaskmanager.data.repository.TaskRepositoryImpl
import com.example.studenttaskmanager.domain.repository.AuthRepository
import com.example.studenttaskmanager.domain.repository.TaskRepository
import com.example.studenttaskmanager.presentation.screens.add.AddTaskViewModel
import com.example.studenttaskmanager.presentation.screens.detail.TaskDetailViewModel
import com.example.studenttaskmanager.presentation.screens.list.TaskListViewModel
import com.example.studenttaskmanager.presentation.screens.login.LoginViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

// App layer: the repository and the ViewModels.
// get() = "Koin, give me whatever this parameter needs".
val appModule = module {

    // One repository for the whole app (it keeps the downloaded tasks).
    // Registered as the INTERFACE, so ViewModels can ask for TaskRepository.
    single<TaskRepository> { TaskRepositoryImpl(get()) }
    single<AuthRepository> { AuthRepositoryImpl(get()) }            // FirebaseAuth

    // ViewModels must use viewModel { }: then they survive rotation
    // and are cleared when their screen is closed.
    viewModel { LoginViewModel(get()) }                             // AuthRepository
    viewModel { TaskListViewModel(get(), get(), get()) }            // SavedStateHandle + TaskRepository + AuthRepository
    // (taskId: Int) is a parameter that the screen passes with parametersOf(taskId)
    viewModel { (taskId: Int) -> TaskDetailViewModel(taskId, get()) }
    viewModel { AddTaskViewModel(get()) }               // TaskRepository
}
