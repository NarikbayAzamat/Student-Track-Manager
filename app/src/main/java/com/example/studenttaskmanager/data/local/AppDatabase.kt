package com.example.studenttaskmanager.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

// The Room database. Created once by Koin (di/DatabaseModule.kt).
// When a table changes later, the version goes up and a Migration keeps the user's data
// (we never use fallbackToDestructiveMigration, which would delete everything).
@Database(
    entities = [TaskEntity::class, TaskIdeaEntity::class],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun taskIdeaDao(): TaskIdeaDao

    companion object {
        const val NAME = "student_task_manager.db"
    }
}
