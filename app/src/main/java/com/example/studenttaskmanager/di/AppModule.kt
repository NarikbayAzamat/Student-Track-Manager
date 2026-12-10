package com.example.studenttaskmanager.di

import com.example.studenttaskmanager.data.repository.AuthRepositoryImpl
import com.example.studenttaskmanager.data.repository.PushTokenRepositoryImpl
import com.example.studenttaskmanager.data.repository.TaskRepositoryImpl
import com.example.studenttaskmanager.domain.repository.AuthRepository
import com.example.studenttaskmanager.domain.repository.PushTokenRepository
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

    // Repositories, registered as their INTERFACES, so ViewModels can ask for TaskRepository.
    single<TaskRepository> { TaskRepositoryImpl(get(), get(), get()) }  // FirebaseFirestore + FirebaseAuth + ApiService
    single<AuthRepository> { AuthRepositoryImpl(get()) }            // FirebaseAuth
    single<PushTokenRepository> { PushTokenRepositoryImpl(get(), get(), get()) }  // FirebaseMessaging + FirebaseFirestore + FirebaseAuth

    // ViewModels must use viewModel { }: then they survive rotation
    // and are cleared when their screen is closed.
    viewModel { LoginViewModel(get(), get()) }                      // AuthRepository + PushTokenRepository
    viewModel { TaskListViewModel(get(), get(), get()) }            // SavedStateHandle + TaskRepository + AuthRepository
    // (taskId: String) is a parameter that the screen passes with parametersOf(taskId)
    viewModel { (taskId: String) -> TaskDetailViewModel(taskId, get()) }
    viewModel { AddTaskViewModel(get()) }               // TaskRepository
}
