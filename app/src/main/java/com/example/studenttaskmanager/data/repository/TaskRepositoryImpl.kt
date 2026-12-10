package com.example.studenttaskmanager.data.repository

import com.example.studenttaskmanager.data.firestore.TaskDocument
import com.example.studenttaskmanager.data.firestore.toTask
import com.example.studenttaskmanager.data.remote.ApiService
import com.example.studenttaskmanager.data.remote.TodoDto
import com.example.studenttaskmanager.domain.model.Task
import com.example.studenttaskmanager.domain.model.categories
import com.example.studenttaskmanager.domain.repository.TaskRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

// Stores the tasks in Cloud Firestore, under the signed-in user's uid:
//   users/{uid}/tasks/{taskId}
// Everything it needs comes from Koin through the constructor.
// Errors are not caught here: they go up to the ViewModel, which shows a message.
class TaskRepositoryImpl(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth,
    private val api: ApiService            // DummyJSON, only for "Import example tasks"
) : TaskRepository {

    // users/{uid}/tasks of the user who is signed in right now
    private fun tasksCollection(): CollectionReference {
        val uid = checkNotNull(auth.currentUser) { "Nobody is signed in" }.uid
        return db.collection("users").document(uid).collection("tasks")
    }

    // snapshots() = a live Flow: Firestore sends a new list after every change,
    // also changes made in the Firebase console. Newest tasks first.
    override fun observeTasks(): Flow<List<Task>> = flow {
        emitAll(
            tasksCollection()
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot -> snapshot.toObjects(TaskDocument::class.java).map { it.toTask() } }
        )
    }

    override fun observeTask(id: String): Flow<Task?> = flow {
        emitAll(
            tasksCollection().document(id)
                .snapshots()
                .map { snapshot -> snapshot.toObject(TaskDocument::class.java)?.toTask() }
        )
    }

    override suspend fun addTask(title: String, description: String, category: String) {
        tasksCollection()
            .add(TaskDocument(title = title, description = description, category = category))
            .await()
    }

    override suspend fun setCompleted(id: String, isCompleted: Boolean) {
        tasksCollection().document(id).update("done", isCompleted).await()
    }

    override suspend fun deleteTask(id: String) {
        tasksCollection().document(id).delete().await()
    }

    override suspend fun importExampleTasks(): Int {
        val todos = api.getTodos(limit = IMPORT_LIMIT).todos   // network request (Retrofit)
        val collection = tasksCollection()
        // A batch saves all tasks together: either all of them are saved or none
        val batch = db.batch()
        todos.forEach { todo -> batch.set(collection.document(), todo.toTaskDocument()) }
        batch.commit().await()
        return todos.size
    }

    companion object {
        private const val IMPORT_LIMIT = 10
    }
}

// DummyJSON todo -> our Firestore document.
// The API has no category, so we pick one from userId (the same todo always gets the same one).
private fun TodoDto.toTaskDocument(): TaskDocument = TaskDocument(
    title = todo,
    description = "Imported from DummyJSON",
    category = categories[userId % categories.size],
    done = completed
)
