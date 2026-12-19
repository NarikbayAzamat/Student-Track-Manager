package com.example.studenttaskmanager.presentation.screens.progress

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studenttaskmanager.presentation.navigation.MainTab
import org.koin.androidx.compose.koinViewModel

@Composable
fun ProgressRoute(
    onTabSelected: (MainTab) -> Unit,
    viewModel: ProgressViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ProgressScreen(uiState = uiState, onTabSelected = onTabSelected, onRetry = viewModel::onRetry)
}
