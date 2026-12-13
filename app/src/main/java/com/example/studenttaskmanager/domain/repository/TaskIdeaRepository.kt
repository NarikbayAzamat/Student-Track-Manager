package com.example.studenttaskmanager.domain.repository

import com.example.studenttaskmanager.domain.model.TaskIdea
import kotlinx.coroutines.flow.Flow

// Task ideas from the DummyJSON REST API, cached in Room so they also show offline
interface TaskIdeaRepository {

    // The cached ideas (empty until the first successful download)
    fun observeIdeas(): Flow<List<TaskIdea>>

    // Downloads new ideas and saves them in the cache.
    // Throws IOException (no internet) or ServerException (error code from the server).
    suspend fun refreshIdeas()
}
