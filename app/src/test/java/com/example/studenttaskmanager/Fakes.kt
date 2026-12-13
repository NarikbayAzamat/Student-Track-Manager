package com.example.studenttaskmanager

import com.example.studenttaskmanager.domain.model.AppSettings
import com.example.studenttaskmanager.domain.model.SortOrder
import com.example.studenttaskmanager.domain.model.Task
import com.example.studenttaskmanager.domain.model.ThemeMode
import com.example.studenttaskmanager.domain.repository.AnalyticsRepository
import com.example.studenttaskmanager.domain.repository.AuthRepository
import com.example.studenttaskmanager.domain.repository.ReminderScheduler
import com.example.studenttaskmanager.domain.repository.SettingsRepository
import com.example.studenttaskmanager.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

// Test doubles: simple in-memory versions of the repositories (no Room, no Firebase, no internet)

// Every test uses the same "now": Monday 14 December 2026, 10:00
val testClock: Clock = Clock.fixed(Instant.parse("2026-12-14T10:00:00Z"), ZoneOffset.UTC)

class FakeTaskRepository(initialTasks: List<Task> = emptyList()) : TaskRepository {
    val tasks = MutableStateFlow(initialTasks)
    var refreshCalls = 0
    private var nextId = 1

    override fun observeTasks(): Flow<List<Task>> = tasks
    override fun observeTask(id: String): Flow<Task?> = tasks.map { list -> list.firstOrNull { it.id == id } }
    override suspend fun getTask(id: String): Task? = tasks.value.firstOrNull { it.id == id }

    override suspend fun saveTask(task: Task) {
        tasks.update { list -> list.filterNot { it.id == task.id } + task }
    }

    override suspend fun deleteTask(id: String) {
        tasks.update { list -> list.filterNot { it.id == id } }
    }

    override suspend fun deleteCompletedTasks(): List<Task> {
        val completed = tasks.value.filter { it.isCompleted }
        tasks.update { list -> list.filterNot { it.isCompleted } }
        return completed
    }

    override suspend fun refresh() {
        refreshCalls++
    }

    override fun newTaskId(): String = "new-${nextId++}"
}

class FakeReminderScheduler : ReminderScheduler {
    val scheduled = mutableSetOf<String>()
    override fun schedule(task: Task) {
        scheduled += task.id
    }
    override fun cancel(taskId: String) {
        scheduled -= taskId
    }
    override fun cancelAll() {
        scheduled.clear()
    }
}

class FakeAnalyticsRepository : AnalyticsRepository {
    val events = mutableListOf<String>()
    override fun logScreenView(screenName: String) {
        events += "screen_view:$screenName"
    }
    override fun logTaskCreated(category: String) {
        events += "task_created:$category"
    }
    override fun logTaskCompleted(category: String) {
        events += "task_completed:$category"
    }
    override fun logIdeaAdded() {
        events += "idea_added"
    }
}

class FakeAuthRepository(
    override var currentUserId: String? = "test-uid",
    override val currentUserEmail: String? = "student@kbtu.kz"
) : AuthRepository {
    override suspend fun signIn(email: String, password: String) {
        currentUserId = "test-uid"
    }
    override suspend fun signUp(email: String, password: String) {
        currentUserId = "test-uid"
    }
    override fun signOut() {
        currentUserId = null
    }
}

class FakeSettingsRepository(initial: AppSettings = AppSettings()) : SettingsRepository {
    private val state = MutableStateFlow(initial)
    override val settings: Flow<AppSettings> = state
    override suspend fun setThemeMode(mode: ThemeMode) = state.update { it.copy(themeMode = mode) }
    override suspend fun setDefaultSortOrder(order: SortOrder) = state.update { it.copy(defaultSortOrder = order) }
    override suspend fun setNotificationsEnabled(enabled: Boolean) = state.update { it.copy(notificationsEnabled = enabled) }
}
