package com.example.studenttaskmanager.domain.repository

import com.example.studenttaskmanager.domain.model.AppSettings
import com.example.studenttaskmanager.domain.model.SortOrder
import com.example.studenttaskmanager.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow

// User preferences that stay after the app is closed (DataStore in the data layer)
interface SettingsRepository {
    val settings: Flow<AppSettings>
    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setDefaultSortOrder(order: SortOrder)
    suspend fun setNotificationsEnabled(enabled: Boolean)
}
