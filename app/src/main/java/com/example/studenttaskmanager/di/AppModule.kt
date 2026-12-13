package com.example.studenttaskmanager.di

import com.example.studenttaskmanager.data.reminder.WorkManagerReminderScheduler
import com.example.studenttaskmanager.data.repository.AnalyticsRepositoryImpl
import com.example.studenttaskmanager.data.repository.AuthRepositoryImpl
import com.example.studenttaskmanager.data.repository.PushTokenRepositoryImpl
import com.example.studenttaskmanager.data.repository.SettingsRepositoryImpl
import com.example.studenttaskmanager.data.repository.TaskIdeaRepositoryImpl
import com.example.studenttaskmanager.data.repository.TaskRepositoryImpl
import com.example.studenttaskmanager.domain.repository.AnalyticsRepository
import com.example.studenttaskmanager.domain.repository.AuthRepository
import com.example.studenttaskmanager.domain.repository.PushTokenRepository
import com.example.studenttaskmanager.domain.repository.ReminderScheduler
import com.example.studenttaskmanager.domain.repository.SettingsRepository
import com.example.studenttaskmanager.domain.repository.TaskIdeaRepository
import com.example.studenttaskmanager.domain.repository.TaskRepository
import com.example.studenttaskmanager.domain.usecase.AddIdeaToTasksUseCase
import com.example.studenttaskmanager.domain.usecase.ClearCompletedTasksUseCase
import com.example.studenttaskmanager.domain.usecase.DeleteTaskUseCase
import com.example.studenttaskmanager.domain.usecase.DuplicateTaskUseCase
import com.example.studenttaskmanager.domain.usecase.FilterAndSortTasksUseCase
import com.example.studenttaskmanager.domain.usecase.GetTaskStatisticsUseCase
import com.example.studenttaskmanager.domain.usecase.GetTaskUseCase
import com.example.studenttaskmanager.domain.usecase.ObserveTaskIdeasUseCase
import com.example.studenttaskmanager.domain.usecase.ObserveTaskUseCase
import com.example.studenttaskmanager.domain.usecase.ObserveTasksUseCase
import com.example.studenttaskmanager.domain.usecase.RefreshTaskIdeasUseCase
import com.example.studenttaskmanager.domain.usecase.RefreshTasksUseCase
import com.example.studenttaskmanager.domain.usecase.RestoreTaskUseCase
import com.example.studenttaskmanager.domain.usecase.SaveTaskUseCase
import com.example.studenttaskmanager.domain.usecase.SignOutUseCase
import com.example.studenttaskmanager.domain.usecase.ToggleFavouriteUseCase
import com.example.studenttaskmanager.domain.usecase.ToggleTaskCompletionUseCase
import com.example.studenttaskmanager.presentation.app.MainViewModel
import com.example.studenttaskmanager.presentation.common.TaskActions
import com.example.studenttaskmanager.presentation.screens.calendar.CalendarViewModel
import com.example.studenttaskmanager.presentation.screens.detail.TaskDetailViewModel
import com.example.studenttaskmanager.presentation.screens.edit.AddEditTaskViewModel
import com.example.studenttaskmanager.presentation.screens.home.HomeViewModel
import com.example.studenttaskmanager.presentation.screens.ideas.IdeasViewModel
import com.example.studenttaskmanager.presentation.screens.login.LoginViewModel
import com.example.studenttaskmanager.presentation.screens.progress.ProgressViewModel
import com.example.studenttaskmanager.presentation.screens.settings.SettingsViewModel
import com.example.studenttaskmanager.presentation.screens.tasks.TasksViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import java.time.Clock

// App layer: repositories, use cases and ViewModels.
// get() = "Koin, give me whatever this parameter needs".
val appModule = module {

    // Basic tools
    single<Clock> { Clock.systemDefaultZone() }                  // tests use a fixed clock instead
    single<CoroutineDispatcher> { Dispatchers.IO }                // disk and network work
    // Lives as long as the app (the Firestore -> Room sync runs here, not in a screen)
    single<CoroutineScope> { CoroutineScope(SupervisorJob() + Dispatchers.IO) }

    // Repositories, registered as their INTERFACES (the domain layer only knows the interfaces)
    single<TaskRepository> { TaskRepositoryImpl(get(), get(), get(), get(), get()) }  // TaskDao, Firestore, Auth, scope, IO
    single<TaskIdeaRepository> { TaskIdeaRepositoryImpl(get(), get(), get(), get()) } // ApiService, TaskIdeaDao, Clock, IO
    single<SettingsRepository> { SettingsRepositoryImpl(get()) }                       // DataStore
    single<AuthRepository> { AuthRepositoryImpl(get()) }                               // FirebaseAuth
    single<AnalyticsRepository> { AnalyticsRepositoryImpl(get()) }                     // FirebaseAnalytics
    single<PushTokenRepository> { PushTokenRepositoryImpl(get(), get(), get()) }       // Messaging, Firestore, Auth
    single<ReminderScheduler> { WorkManagerReminderScheduler(get(), get()) }           // WorkManager, Clock

    // Use cases: small classes without state, so a new one each time (factory)
    factoryOf(::ObserveTasksUseCase)
    factoryOf(::ObserveTaskUseCase)
    factoryOf(::GetTaskUseCase)
    factoryOf(::RefreshTasksUseCase)
    factoryOf(::SaveTaskUseCase)
    factoryOf(::ToggleTaskCompletionUseCase)
    factoryOf(::ToggleFavouriteUseCase)
    factoryOf(::DuplicateTaskUseCase)
    factoryOf(::DeleteTaskUseCase)
    factoryOf(::RestoreTaskUseCase)
    factoryOf(::ClearCompletedTasksUseCase)
    factoryOf(::FilterAndSortTasksUseCase)
    factoryOf(::GetTaskStatisticsUseCase)
    factoryOf(::ObserveTaskIdeasUseCase)
    factoryOf(::RefreshTaskIdeasUseCase)
    factoryOf(::AddIdeaToTasksUseCase)
    factoryOf(::SignOutUseCase)
    factoryOf(::TaskActions)

    // ViewModels: one per screen. viewModel { } keeps them alive on rotation.
    viewModelOf(::MainViewModel)
    viewModelOf(::LoginViewModel)
    viewModelOf(::HomeViewModel)
    viewModelOf(::TasksViewModel)
    viewModelOf(::CalendarViewModel)
    viewModelOf(::ProgressViewModel)
    viewModelOf(::SettingsViewModel)
    viewModelOf(::IdeasViewModel)
    // Navigation arguments come from the screen with parametersOf(...)
    viewModel { (taskId: String) -> TaskDetailViewModel(taskId, get(), get(), get(), get()) }
    viewModel { (taskId: String?, date: String?) -> AddEditTaskViewModel(taskId, date, get(), get(), get(), get()) }
}
