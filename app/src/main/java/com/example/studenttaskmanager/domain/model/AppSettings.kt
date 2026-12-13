package com.example.studenttaskmanager.domain.model

// User preferences saved with DataStore
data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val defaultSortOrder: SortOrder = SortOrder.DEADLINE,
    val notificationsEnabled: Boolean = true
)

enum class ThemeMode { SYSTEM, LIGHT, DARK }
