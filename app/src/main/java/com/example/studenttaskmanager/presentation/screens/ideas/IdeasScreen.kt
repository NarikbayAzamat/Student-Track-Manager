package com.example.studenttaskmanager.presentation.screens.ideas

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.studenttaskmanager.R
import com.example.studenttaskmanager.domain.model.TaskIdea
import com.example.studenttaskmanager.presentation.common.ScreenState
import com.example.studenttaskmanager.presentation.components.AppIconButton
import com.example.studenttaskmanager.presentation.components.AppScaffold
import com.example.studenttaskmanager.presentation.components.EmptyState
import com.example.studenttaskmanager.presentation.components.ErrorState
import com.example.studenttaskmanager.presentation.components.LoadingState
import com.example.studenttaskmanager.presentation.theme.Spacing
import com.example.studenttaskmanager.presentation.theme.StudentTaskManagerTheme
import com.example.studenttaskmanager.presentation.theme.extendedColors

@Composable
fun IdeasScreen(
    uiState: IdeasUiState,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onAddIdea: (TaskIdea) -> Unit
) {
    AppScaffold(
        title = stringResource(R.string.title_ideas),
        subtitle = stringResource(R.string.ideas_subtitle),
        onBackClick = onBack,
        actions = {
            if (uiState.isRefreshing) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(Spacing.touchTarget)) {
                    CircularProgressIndicator(strokeWidth = Spacing.extraSmall / 2, modifier = Modifier.size(Spacing.icon))
                }
            } else {
                AppIconButton(R.drawable.ic_refresh, stringResource(R.string.action_refresh), onRefresh)
            }
        }
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(Spacing.medium),
            verticalArrangement = Arrangement.spacedBy(Spacing.small),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            item(key = "offline") {
                // Offline mode: the download failed, the saved (cached) ideas are shown
                AnimatedVisibility(visible = uiState.offlineMessage != null) {
                    OfflineBanner(message = uiState.offlineMessage?.let { stringResource(it) }.orEmpty())
                }
            }
            when (val content = uiState.content) {
                ScreenState.Loading -> item(key = "loading") { LoadingState(text = stringResource(R.string.ideas_loading)) }
                is ScreenState.Error -> item(key = "error") {
                    ErrorState(message = stringResource(content.messageRes), onRetry = onRefresh)
                }
                ScreenState.Empty -> item(key = "empty") {
                    EmptyState(
                        title = stringResource(R.string.ideas_empty_title),
                        message = stringResource(R.string.ideas_empty_message),
                        iconRes = R.drawable.ic_lightbulb,
                        actionLabel = stringResource(R.string.action_refresh),
                        onAction = onRefresh
                    )
                }
                is ScreenState.Content -> {
                    if (uiState.isRefreshing) {
                        item(key = "progress") { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
                    }
                    items(content.data, key = { idea -> idea.id }) { idea ->
                        IdeaCard(
                            idea = idea,
                            isAdded = idea.id in uiState.addedIdeaIds,
                            onAdd = { onAddIdea(idea) },
                            modifier = Modifier.animateItem()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OfflineBanner(message: String) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.errorContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.small),
            modifier = Modifier.padding(Spacing.medium)
        ) {
            Icon(painterResource(R.drawable.ic_cloud_download), contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
            Text(
                text = stringResource(R.string.ideas_offline, message),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
        }
    }
}

@Composable
private fun IdeaCard(idea: TaskIdea, isAdded: Boolean, onAdd: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.medium),
            modifier = Modifier.padding(start = Spacing.medium, top = Spacing.small, bottom = Spacing.small)
        ) {
            Icon(painterResource(R.drawable.ic_lightbulb), contentDescription = null, tint = MaterialTheme.extendedColors.warning)
            Text(
                text = idea.title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            if (isAdded) {
                Icon(
                    painter = painterResource(R.drawable.ic_check_circle),
                    contentDescription = stringResource(R.string.cd_idea_added),
                    tint = MaterialTheme.extendedColors.success,
                    modifier = Modifier.padding(Spacing.medium)
                )
            } else {
                AppIconButton(
                    iconRes = R.drawable.ic_add,
                    contentDescription = stringResource(R.string.cd_add_idea, idea.title),
                    onClick = onAdd,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

private val previewIdeas = listOf(
    TaskIdea(1, "Do something nice for someone you care about"),
    TaskIdea(2, "Memorize a poem"),
    TaskIdea(3, "Learn to play a new board game")
)

@Preview(showBackground = true)
@Composable
private fun IdeasScreenPreview() {
    StudentTaskManagerTheme {
        IdeasScreen(IdeasUiState(content = ScreenState.Content(previewIdeas), addedIdeaIds = setOf(2)), {}, {}, {})
    }
}

@Preview(showBackground = true, name = "Offline, dark")
@Composable
private fun IdeasScreenOfflinePreview() {
    StudentTaskManagerTheme(darkTheme = true) {
        IdeasScreen(IdeasUiState(content = ScreenState.Content(previewIdeas), offlineMessage = R.string.error_no_internet), {}, {}, {})
    }
}

@Preview(showBackground = true, name = "Error")
@Composable
private fun IdeasScreenErrorPreview() {
    StudentTaskManagerTheme {
        IdeasScreen(IdeasUiState(content = ScreenState.Error(R.string.error_no_internet)), {}, {}, {})
    }
}
