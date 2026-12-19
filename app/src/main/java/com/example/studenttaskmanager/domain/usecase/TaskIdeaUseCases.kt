package com.example.studenttaskmanager.domain.usecase

import com.example.studenttaskmanager.domain.model.TaskCategory
import com.example.studenttaskmanager.domain.model.TaskIdea
import com.example.studenttaskmanager.domain.model.TaskPriority
import com.example.studenttaskmanager.domain.repository.AnalyticsRepository
import com.example.studenttaskmanager.domain.repository.TaskIdeaRepository
import kotlinx.coroutines.flow.Flow

class ObserveTaskIdeasUseCase(private val repository: TaskIdeaRepository) {
    operator fun invoke(): Flow<List<TaskIdea>> = repository.observeIdeas()
}

class RefreshTaskIdeasUseCase(private val repository: TaskIdeaRepository) {
    suspend operator fun invoke() = repository.refreshIdeas()
}

// Turns an idea from the API into a real task of the user
class AddIdeaToTasksUseCase(
    private val saveTask: SaveTaskUseCase,
    private val analytics: AnalyticsRepository
) {
    suspend operator fun invoke(idea: TaskIdea): SaveTaskResult {
        val result = saveTask(
            TaskInput(
                title = idea.title,
                description = "",
                category = TaskCategory.PERSONAL,
                priority = TaskPriority.MEDIUM,
                dueDate = null,
                dueTime = null,
                reminderEnabled = false,
                isFavourite = false
            )
        )
        if (result is SaveTaskResult.Success) analytics.logIdeaAdded()
        return result
    }
}
