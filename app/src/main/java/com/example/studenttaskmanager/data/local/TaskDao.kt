package com.example.studenttaskmanager.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

// SQL queries for the "tasks" table. Functions that return Flow emit again after every change.
@Dao
abstract class TaskDao {

    @Query("SELECT * FROM tasks WHERE userId = :userId")
    abstract fun observeTasks(userId: String): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE id = :id AND userId = :userId")
    abstract fun observeTask(id: String, userId: String): Flow<TaskEntity?>

    @Query("SELECT * FROM tasks WHERE id = :id AND userId = :userId")
    abstract suspend fun getTask(id: String, userId: String): TaskEntity?

    @Query("SELECT * FROM tasks WHERE userId = :userId AND isCompleted = 1")
    abstract suspend fun getCompletedTasks(userId: String): List<TaskEntity>

    // Insert, or replace the row with the same id
    @Upsert
    abstract suspend fun upsert(task: TaskEntity)

    @Upsert
    abstract suspend fun upsertAll(tasks: List<TaskEntity>)

    @Query("DELETE FROM tasks WHERE id = :id")
    abstract suspend fun delete(id: String)

    @Query("DELETE FROM tasks WHERE userId = :userId AND isCompleted = 1")
    abstract suspend fun deleteCompletedTasks(userId: String)

    @Query("DELETE FROM tasks WHERE userId = :userId")
    abstract suspend fun deleteAllForUser(userId: String)

    @Query("DELETE FROM tasks WHERE userId = :userId AND id NOT IN (:keepIds)")
    abstract suspend fun deleteAllExcept(userId: String, keepIds: List<String>)

    // Makes the local table equal to the list from Firestore, in one transaction
    // (so the UI never sees a half-updated list)
    @Transaction
    open suspend fun replaceAllForUser(userId: String, tasks: List<TaskEntity>) {
        if (tasks.isEmpty()) {
            deleteAllForUser(userId)
        } else {
            deleteAllExcept(userId, tasks.map { it.id })
            upsertAll(tasks)
        }
    }
}
