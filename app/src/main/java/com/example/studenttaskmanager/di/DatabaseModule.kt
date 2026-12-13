package com.example.studenttaskmanager.di

import androidx.room.Room
import androidx.work.WorkManager
import com.example.studenttaskmanager.data.local.AppDatabase
import com.example.studenttaskmanager.data.local.settingsDataStore
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

// Local storage on the phone: the Room database, its DAOs, DataStore and WorkManager
val databaseModule = module {
    // One database for the whole app (creating it is expensive)
    single {
        Room.databaseBuilder(androidContext(), AppDatabase::class.java, AppDatabase.NAME).build()
    }
    single { get<AppDatabase>().taskDao() }
    single { get<AppDatabase>().taskIdeaDao() }

    // Preferences DataStore ("settings" file)
    single { androidContext().settingsDataStore }

    single { WorkManager.getInstance(androidContext()) }
}
