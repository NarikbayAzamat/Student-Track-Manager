package com.example.studenttaskmanager.data.repository

import android.util.Log
import com.example.studenttaskmanager.data.firestore.TaskDocument
import com.example.studenttaskmanager.data.firestore.toDocument
import com.example.studenttaskmanager.data.firestore.toEntity
import com.example.studenttaskmanager.data.local.TaskDao
import com.example.studenttaskmanager.data.local.toDomain
import com.example.studenttaskmanager.data.local.toEntity
import com.example.studenttaskmanager.domain.model.Task
import com.example.studenttaskmanager.domain.repository.TaskRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

// Offline-first storage of the tasks:
//  - Room is the single source of truth: every screen reads the tasks from Room (works offline).
//  - Every change is also written to Firestore at users/{uid}/tasks/{id} (the Firestore SDK
//    keeps the write in a queue while offline and sends it later).
//  - A Firestore listener copies cloud changes (other phone, Firebase console) into Room.
@OptIn(ExperimentalCoroutinesApi::class)
class TaskRepositoryImpl(
    private val taskDao: TaskDao,
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth,
    private val appScope: CoroutineScope,
    private val ioDispatcher: CoroutineDispatcher
) : TaskRepository {

    // The signed-in user's uid as a Flow: emits again on sign-in and sign-out
    private val userIdFlow: Flow<String?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth -> trySend(firebaseAuth.currentUser?.uid) }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }.distinctUntilChanged()

    init {
        // Runs for the whole life of the app (appScope): while someone is signed in,
        // keep Room equal to Firestore. collectLatest stops the old listener on sign-out.
        appScope.launch {
            userIdFlow.collectLatest { uid -> if (uid != null) listenToCloud(uid) }
        }
    }

    private fun requireUserId(): String = checkNotNull(auth.currentUser?.uid) { "Nobody is signed in" }

    private fun tasksCollection(uid: String): CollectionReference =
        firestore.collection("users").document(uid).collection("tasks")

    private suspend fun listenToCloud(uid: String) {
        tasksCollection(uid).snapshots()
            .catch { e -> Log.w(TAG, "Cloud sync stopped", e) }   // e.g. no access: keep the local data
            .collect { snapshot ->
                // An empty answer from Firestore's offline cache does not mean "the user has no tasks"
                if (snapshot.metadata.isFromCache && snapshot.isEmpty) return@collect
                saveSnapshotToRoom(uid, snapshot)
            }
    }

    private suspend fun saveSnapshotToRoom(uid: String, snapshot: QuerySnapshot) {
        val entities = snapshot.documents.mapNotNull { document ->
            // A broken document is skipped instead of crashing the app
            runCatching { document.toObject(TaskDocument::class.java)?.toEntity(uid) }.getOrNull()
        }
        withContext(ioDispatcher) { taskDao.replaceAllForUser(uid, entities) }
    }

    override fun observeTasks(): Flow<List<Task>> =
        userIdFlow.flatMapLatest { uid ->
            if (uid == null) flowOf(emptyList())
            else taskDao.observeTasks(uid).map { entities -> entities.map { it.toDomain() } }
        }

    override fun observeTask(id: String): Flow<Task?> =
        userIdFlow.flatMapLatest { uid ->
            if (uid == null) flowOf(null)
            else taskDao.observeTask(id, uid).map { it?.toDomain() }
        }

    override suspend fun getTask(id: String): Task? = withContext(ioDispatcher) {
        taskDao.getTask(id, requireUserId())?.toDomain()
    }

    override suspend fun saveTask(task: Task) {
        val uid = requireUserId()
        // 1) Room first: the UI updates at once, also offline
        withContext(ioDispatcher) { taskDao.upsert(task.toEntity(uid)) }
        // 2) Cloud: not awaited, so saving never hangs without internet
        tasksCollection(uid).document(task.id).set(task.toDocument())
            .addOnFailureListener { e -> Log.w(TAG, "Could not save task to the cloud", e) }
    }

    override suspend fun deleteTask(id: String) {
        val uid = requireUserId()
        withContext(ioDispatcher) { taskDao.delete(id) }
        tasksCollection(uid).document(id).delete()
            .addOnFailureListener { e -> Log.w(TAG, "Could not delete task in the cloud", e) }
    }

    override suspend fun deleteCompletedTasks(): List<Task> {
        val uid = requireUserId()
        val completed = withContext(ioDispatcher) {
            val entities = taskDao.getCompletedTasks(uid)
            taskDao.deleteCompletedTasks(uid)
            entities
        }
        // One batch = all deletes are sent together
        val batch = firestore.batch()
        completed.forEach { batch.delete(tasksCollection(uid).document(it.id)) }
        batch.commit().addOnFailureListener { e -> Log.w(TAG, "Could not delete tasks in the cloud", e) }
        return completed.map { it.toDomain() }
    }

    // Retry: ask the server directly. Throws if there is no connection.
    override suspend fun refresh() {
        val uid = requireUserId()
        val snapshot = tasksCollection(uid).get(Source.SERVER).await()
        saveSnapshotToRoom(uid, snapshot)
    }

    // Firestore makes a random unique id on the phone (no internet needed)
    override fun newTaskId(): String = tasksCollection(requireUserId()).document().id

    companion object {
        private const val TAG = "TaskRepository"
    }
}
