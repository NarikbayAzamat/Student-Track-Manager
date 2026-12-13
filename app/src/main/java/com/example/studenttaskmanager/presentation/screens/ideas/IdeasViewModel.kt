package com.example.studenttaskmanager.presentation.screens.ideas

import android.util.Log
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studenttaskmanager.R
import com.example.studenttaskmanager.domain.model.TaskIdea
import com.example.studenttaskmanager.domain.repository.AnalyticsRepository
import com.example.studenttaskmanager.domain.usecase.AddIdeaToTasksUseCase
import com.example.studenttaskmanager.domain.usecase.ObserveTaskIdeasUseCase
import com.example.studenttaskmanager.domain.usecase.RefreshTaskIdeasUseCase
import com.example.studenttaskmanager.domain.usecase.SaveTaskResult
import com.example.studenttaskmanager.presentation.common.ScreenState
import com.example.studenttaskmanager.presentation.common.UiEvent
import com.example.studenttaskmanager.presentation.common.toMessageRes
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class IdeasUiState(
    val content: ScreenState<List<TaskIdea>> = ScreenState.Loading,
    val isRefreshing: Boolean = false,
    // The last download failed but saved ideas are shown (offline mode banner)
    @param:StringRes val offlineMessage: Int? = null,
    val addedIdeaIds: Set<Int> = emptySet()
)

// Ideas come from the DummyJSON REST API (Retrofit) and are cached in Room.
// Room is the source of truth: the screen always shows the cache, the network only updates it.
class IdeasViewModel(
    observeIdeas: ObserveTaskIdeasUseCase,
    private val refreshIdeas: RefreshTaskIdeasUseCase,
    private val addIdeaToTasks: AddIdeaToTasksUseCase,
    analytics: AnalyticsRepository
) : ViewModel() {

    private data class RefreshState(
        val isRefreshing: Boolean = false,
        @param:StringRes val errorRes: Int? = null
    )

    private val refreshState = MutableStateFlow(RefreshState())
    private val addedIdeaIds = MutableStateFlow<Set<Int>>(emptySet())

    val uiState: StateFlow<IdeasUiState> = combine(
        observeIdeas(),
        refreshState,
        addedIdeaIds
    ) { ideas, refresh, added ->
        val content = when {
            ideas.isNotEmpty() -> ScreenState.Content(ideas)
            refresh.isRefreshing -> ScreenState.Loading
            refresh.errorRes != null -> ScreenState.Error(refresh.errorRes)   // nothing saved + no internet
            else -> ScreenState.Empty
        }
        IdeasUiState(
            content = content,
            isRefreshing = refresh.isRefreshing,
            offlineMessage = if (ideas.isNotEmpty()) refresh.errorRes else null,
            addedIdeaIds = added
        )
    }
        .catch { e -> emit(IdeasUiState(content = ScreenState.Error(e.toMessageRes()))) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = IdeasUiState()
        )

    private val _events = Channel<UiEvent>(Channel.BUFFERED)
    val events: Flow<UiEvent> = _events.receiveAsFlow()

    init {
        analytics.logScreenView("ideas")
        onRefresh()     // download fresh ideas every time the screen is opened
    }

    // Used by both "Refresh" and "Retry"
    fun onRefresh() {
        if (refreshState.value.isRefreshing) return
        viewModelScope.launch {
            refreshState.value = RefreshState(isRefreshing = true)
            try {
                refreshIdeas()
                refreshState.value = RefreshState()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Could not download ideas", e)
                refreshState.value = RefreshState(errorRes = e.toMessageRes())
            }
        }
    }

    fun onAddIdea(idea: TaskIdea) {
        if (idea.id in addedIdeaIds.value) return
        viewModelScope.launch {
            try {
                if (addIdeaToTasks(idea) is SaveTaskResult.Success) {
                    addedIdeaIds.update { it + idea.id }
                    _events.send(UiEvent.ShowMessage(R.string.message_idea_added))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Could not add idea", e)
                _events.send(UiEvent.ShowMessage(e.toMessageRes()))
            }
        }
    }

    private companion object {
        const val TAG = "IdeasViewModel"
    }
}
