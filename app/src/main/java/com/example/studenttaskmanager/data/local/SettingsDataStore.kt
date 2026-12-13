package com.example.studenttaskmanager.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore

// One DataStore file ("settings") for the whole app. Koin gives it to SettingsRepositoryImpl.
val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")
