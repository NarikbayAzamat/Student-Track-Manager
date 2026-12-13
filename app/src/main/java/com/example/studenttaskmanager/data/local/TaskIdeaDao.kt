package com.example.studenttaskmanager.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
abstract class TaskIdeaDao {

    @Query("SELECT * FROM task_ideas ORDER BY id")
    abstract fun observeIdeas(): Flow<List<TaskIdeaEntity>>

    @Upsert
    abstract suspend fun upsertAll(ideas: List<TaskIdeaEntity>)

    @Query("DELETE FROM task_ideas")
    abstract suspend fun deleteAll()

    // New download replaces the old cache
    @Transaction
    open suspend fun replaceAll(ideas: List<TaskIdeaEntity>) {
        deleteAll()
        upsertAll(ideas)
    }
}
