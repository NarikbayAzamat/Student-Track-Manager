package com.example.studenttaskmanager.presentation.screens.ideas

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studenttaskmanager.presentation.common.CollectUiEvents
import org.koin.androidx.compose.koinViewModel

@Composable
fun IdeasRoute(
    onBack: () -> Unit,
    viewModel: IdeasViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    CollectUiEvents(events = viewModel.events)
    IdeasScreen(
        uiState = uiState,
        onBack = onBack,
        onRefresh = viewModel::onRefresh,
        onAddIdea = viewModel::onAddIdea
    )
}
