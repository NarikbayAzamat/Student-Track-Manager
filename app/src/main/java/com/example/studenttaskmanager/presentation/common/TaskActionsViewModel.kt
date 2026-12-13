package com.example.studenttaskmanager.presentation.common

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studenttaskmanager.R
import com.example.studenttaskmanager.domain.model.Task
import com.example.studenttaskmanager.domain.usecase.DeleteTaskUseCase
import com.example.studenttaskmanager.domain.usecase.DuplicateTaskUseCase
import com.example.studenttaskmanager.domain.usecase.RestoreTaskUseCase
import com.example.studenttaskmanager.domain.usecase.ToggleFavouriteUseCase
import com.example.studenttaskmanager.domain.usecase.ToggleTaskCompletionUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

// The use cases for the actions on a task card (complete, favourite, duplicate, delete, undo).
// Grouped in one class, so the screen ViewModels have short constructors.
class TaskActions(
    val toggleCompletion: ToggleTaskCompletionUseCase,
    val toggleFavourite: ToggleFavouriteUseCase,
    val duplicate: DuplicateTaskUseCase,
    val delete: DeleteTaskUseCase,
    val restore: RestoreTaskUseCase
)

// Base class of the ViewModels whose screens show task cards (Home, Tasks, Calendar, Task details).
// It owns the one-time events (Snackbar messages) and the "Undo" of the last action.
abstract class TaskActionsViewModel(protected val actions: TaskActions) : ViewModel() {

    // Channel = every event is received exactly once (not again after rotation)
    private val _events = Channel<UiEvent>(Channel.BUFFERED)
    val events: Flow<UiEvent> = _events.receiveAsFlow()

    // The task as it was before the last action that can be undone
    private var taskBeforeLastAction: Task? = null

    protected fun sendEvent(event: UiEvent) {
        _events.trySend(event)
    }

    fun onToggleComplete(task: Task) = launchAction {
        val updated = actions.toggleCompletion(task)
        taskBeforeLastAction = task
        sendEvent(
            UiEvent.ShowMessage(
                if (updated.isCompleted) R.string.message_task_completed else R.string.message_task_reopened,
                withUndo = true
            )
        )
    }

    fun onToggleFavourite(task: Task) = launchAction {
        val updated = actions.toggleFavourite(task)
        sendEvent(
            UiEvent.ShowMessage(
                if (updated.isFavourite) R.string.message_favourite_added else R.string.message_favourite_removed
            )
        )
    }

    fun onDuplicate(task: Task) = launchAction {
        val copy = actions.duplicate(task)
        sendEvent(UiEvent.ShowMessage(R.string.message_task_duplicated))
        onDuplicated(copy)
    }

    // Override to do something with the new copy (Task details opens it)
    protected open fun onDuplicated(copy: Task) {}

    fun onDelete(task: Task) = launchAction {
        actions.delete(task)
        taskBeforeLastAction = task
        sendEvent(UiEvent.ShowMessage(R.string.message_task_deleted, withUndo = true))
    }

    // Snackbar "Undo": save the task again exactly as it was
    fun onUndo() {
        val task = taskBeforeLastAction ?: return
        taskBeforeLastAction = null
        launchAction { actions.restore(task) }
    }

    // Runs an action in viewModelScope; an error becomes a Snackbar message instead of a crash
    protected fun launchAction(action: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                action()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Task action failed", e)
                sendEvent(UiEvent.ShowMessage(e.toMessageRes()))
            }
        }
    }

    private companion object {
        const val TAG = "TaskActions"
    }
}
