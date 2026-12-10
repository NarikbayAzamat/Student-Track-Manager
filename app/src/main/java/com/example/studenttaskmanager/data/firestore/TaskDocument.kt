package com.example.studenttaskmanager.data.firestore

import com.example.studenttaskmanager.domain.model.Task
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp

// One task exactly as it is stored in Firestore at users/{uid}/tasks/{id}.
// Every field has a default value: Firestore needs an empty constructor to read it.
data class TaskDocument(
    @DocumentId val id: String = "",              // filled with the document id when reading
    val title: String = "",
    val description: String = "",
    val category: String = "",
    // "done", not "isCompleted": Firestore would save a Kotlin "isXxx" field as "xxx"
    val done: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null   // set by the Firestore server
)

// Firestore class -> our domain model
fun TaskDocument.toTask(): Task = Task(
    id = id,
    title = title,
    description = description,
    category = category,
    isCompleted = done
)
