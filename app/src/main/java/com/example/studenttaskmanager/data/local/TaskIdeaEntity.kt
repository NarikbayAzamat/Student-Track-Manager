package com.example.studenttaskmanager.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

// Cache of the task ideas downloaded from the DummyJSON API, so they also show offline
@Entity(tableName = "task_ideas")
data class TaskIdeaEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val fetchedAt: Long
)
