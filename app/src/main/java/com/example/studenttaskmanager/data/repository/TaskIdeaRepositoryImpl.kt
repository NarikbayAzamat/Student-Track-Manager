package com.example.studenttaskmanager.data.repository

import com.example.studenttaskmanager.data.local.TaskIdeaDao
import com.example.studenttaskmanager.data.local.TaskIdeaEntity
import com.example.studenttaskmanager.data.local.toDomain
import com.example.studenttaskmanager.data.remote.ApiService
import com.example.studenttaskmanager.domain.model.ServerException
import com.example.studenttaskmanager.domain.model.TaskIdea
import com.example.studenttaskmanager.domain.repository.TaskIdeaRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.time.Clock
import kotlin.random.Random

// Task ideas from DummyJSON, cached in Room (caching strategy: show the cache, refresh from the API).
// The screen always reads Room, so after the first download the ideas also show in airplane mode.
class TaskIdeaRepositoryImpl(
    private val api: ApiService,
    private val ideaDao: TaskIdeaDao,
    private val clock: Clock,
    private val ioDispatcher: CoroutineDispatcher
) : TaskIdeaRepository {

    override fun observeIdeas(): Flow<List<TaskIdea>> =
        ideaDao.observeIdeas().map { entities -> entities.map { it.toDomain() } }

    override suspend fun refreshIdeas() = withContext(ioDispatcher) {
        val response = try {
            // A random "skip" gives different ideas after every refresh
            api.getTodos(limit = IDEAS_PER_PAGE, skip = Random.nextInt(0, MAX_SKIP))
        } catch (e: HttpException) {
            throw ServerException(e.code())   // the UI does not need to know about Retrofit
        }
        val now = clock.millis()
        ideaDao.replaceAll(response.todos.map { TaskIdeaEntity(id = it.id, title = it.todo, fetchedAt = now) })
    }

    companion object {
        private const val IDEAS_PER_PAGE = 20
        private const val MAX_SKIP = 230    // DummyJSON has 254 todos
    }
}
