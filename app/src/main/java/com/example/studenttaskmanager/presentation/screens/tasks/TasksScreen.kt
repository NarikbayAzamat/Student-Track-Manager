package com.example.studenttaskmanager.presentation.screens.tasks

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.example.studenttaskmanager.R
import com.example.studenttaskmanager.domain.model.SortOrder
import com.example.studenttaskmanager.domain.model.StatusFilter
import com.example.studenttaskmanager.domain.model.Task
import com.example.studenttaskmanager.domain.model.TaskCategory
import com.example.studenttaskmanager.domain.model.TaskFilter
import com.example.studenttaskmanager.domain.model.TaskPriority
import com.example.studenttaskmanager.presentation.PreviewData
import com.example.studenttaskmanager.presentation.common.ScreenState
import com.example.studenttaskmanager.presentation.common.color
import com.example.studenttaskmanager.presentation.common.labelRes
import com.example.studenttaskmanager.presentation.components.AppBottomNavigation
import com.example.studenttaskmanager.presentation.components.AppIconButton
import com.example.studenttaskmanager.presentation.components.AppScaffold
import com.example.studenttaskmanager.presentation.components.ConfirmDialog
import com.example.studenttaskmanager.presentation.components.EmptyState
import com.example.studenttaskmanager.presentation.components.ErrorState
import com.example.studenttaskmanager.presentation.components.LoadingState
import com.example.studenttaskmanager.presentation.components.SelectableChip
import com.example.studenttaskmanager.presentation.components.TaskCard
import com.example.studenttaskmanager.presentation.navigation.MainTab
import com.example.studenttaskmanager.presentation.theme.Spacing
import com.example.studenttaskmanager.presentation.theme.StudentTaskManagerTheme

// All the actions of the Tasks screen, so the screen function does not need 20 parameters
data class TasksActions(
    val onTabSelected: (MainTab) -> Unit = {},
    val onTaskClick: (String) -> Unit = {},
    val onAddTask: () -> Unit = {},
    val onEditTask: (String) -> Unit = {},
    val onToggleComplete: (Task) -> Unit = {},
    val onToggleFavourite: (Task) -> Unit = {},
    val onDuplicate: (Task) -> Unit = {},
    val onDelete: (Task) -> Unit = {},
    val onQueryChange: (String) -> Unit = {},
    val onCategoryToggle: (TaskCategory) -> Unit = {},
    val onAllCategoriesClick: () -> Unit = {},
    val onPriorityToggle: (TaskPriority) -> Unit = {},
    val onStatusChange: (StatusFilter) -> Unit = {},
    val onFavouritesOnlyToggle: () -> Unit = {},
    val onOverdueOnlyToggle: () -> Unit = {},
    val onResetFilters: () -> Unit = {},
    val onSortOrderChange: (SortOrder) -> Unit = {},
    val onRetry: () -> Unit = {}
)

// All tasks with search, filters and sorting
@Composable
fun TasksScreen(uiState: TasksUiState, actions: TasksActions) {
    // Local UI state (rememberSaveable keeps it after rotation)
    var showFilters by rememberSaveable { mutableStateOf(false) }
    var showSortMenu by rememberSaveable { mutableStateOf(false) }
    // The task the user wants to delete; the dialog asks before anything is deleted
    var taskIdToDelete by rememberSaveable { mutableStateOf<String?>(null) }
    val focusManager = LocalFocusManager.current

    AppScaffold(
        title = stringResource(R.string.title_tasks),
        subtitle = pluralStringResource(R.plurals.task_count, uiState.totalCount, uiState.totalCount),
        actions = {
            Box {
                AppIconButton(R.drawable.ic_sort, stringResource(R.string.action_sort), { showSortMenu = true })
                SortMenu(
                    expanded = showSortMenu,
                    current = uiState.sortOrder,
                    onSelect = { order ->
                        showSortMenu = false
                        actions.onSortOrderChange(order)
                    },
                    onDismiss = { showSortMenu = false }
                )
            }
            IconButton(onClick = { showFilters = !showFilters }) {
                BadgedBox(badge = { if (uiState.filter.hasActiveFilters) Badge() }) {
                    Icon(
                        painter = painterResource(R.drawable.ic_filter),
                        contentDescription = stringResource(if (showFilters) R.string.action_hide_filters else R.string.action_show_filters)
                    )
                }
            }
        },
        bottomBar = { AppBottomNavigation(selectedTab = MainTab.TASKS, onTabSelected = actions.onTabSelected) },
        floatingActionButton = {
            // Same labelled button as on Home, so "add" looks the same everywhere
            ExtendedFloatingActionButton(
                onClick = actions.onAddTask,
                icon = { Icon(painterResource(R.drawable.ic_add), contentDescription = null) },
                text = { Text(text = stringResource(R.string.action_new_task)) }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(start = Spacing.medium, end = Spacing.medium, bottom = Spacing.fabSpace),
            verticalArrangement = Arrangement.spacedBy(Spacing.small),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            item(key = "search") {
                OutlinedTextField(
                    value = uiState.filter.query,
                    onValueChange = actions.onQueryChange,
                    placeholder = { Text(text = stringResource(R.string.hint_search)) },
                    leadingIcon = { Icon(painterResource(R.drawable.ic_search), contentDescription = null) },
                    trailingIcon = {
                        if (uiState.filter.query.isNotEmpty()) {
                            AppIconButton(R.drawable.ic_close, stringResource(R.string.action_clear_search), { actions.onQueryChange("") })
                        }
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.extraLarge,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item(key = "categories") {
                CategoryRow(selected = uiState.filter.categories, actions = actions)
            }
            item(key = "filters") {
                AnimatedVisibility(
                    visible = showFilters,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    FilterPanel(filter = uiState.filter, actions = actions)
                }
            }
            when (val content = uiState.content) {
                ScreenState.Loading -> item(key = "loading") { LoadingState() }
                is ScreenState.Error -> item(key = "error") {
                    ErrorState(message = stringResource(content.messageRes), onRetry = actions.onRetry)
                }
                ScreenState.Empty -> item(key = "empty") {
                    EmptyState(
                        title = stringResource(R.string.tasks_empty_title),
                        message = stringResource(R.string.tasks_empty_message),
                        actionLabel = stringResource(R.string.action_add_first_task),
                        onAction = actions.onAddTask
                    )
                }
                is ScreenState.Content -> {
                    if (content.data.isEmpty()) {
                        item(key = "no_results") {
                            EmptyState(
                                title = stringResource(R.string.tasks_no_results_title),
                                message = stringResource(R.string.tasks_no_results_message),
                                iconRes = R.drawable.ic_search,
                                actionLabel = stringResource(R.string.action_reset_filters),
                                onAction = actions.onResetFilters
                            )
                        }
                    } else {
                        items(content.data, key = { task -> task.id }) { task ->
                            TaskCard(
                                task = task,
                                now = uiState.now,
                                onClick = { actions.onTaskClick(task.id) },
                                onToggleComplete = { actions.onToggleComplete(task) },
                                onToggleFavourite = { actions.onToggleFavourite(task) },
                                onEdit = { actions.onEditTask(task.id) },
                                onDuplicate = { actions.onDuplicate(task) },
                                onDelete = { taskIdToDelete = task.id },
                                modifier = Modifier.animateItem()
                            )
                        }
                    }
                }
            }
        }
    }

    val taskToDelete = (uiState.content as? ScreenState.Content)?.data?.firstOrNull { it.id == taskIdToDelete }
    if (taskToDelete != null) {
        ConfirmDialog(
            title = stringResource(R.string.dialog_delete_title),
            message = stringResource(R.string.dialog_delete_message, taskToDelete.title),
            confirmLabel = stringResource(R.string.action_delete),
            onConfirm = {
                taskIdToDelete = null
                actions.onDelete(taskToDelete)
            },
            onDismiss = { taskIdToDelete = null }
        )
    }
}

// Horizontal list of category chips ("All" + every category)
@Composable
private fun CategoryRow(selected: Set<TaskCategory>, actions: TasksActions) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.small)) {
        item(key = "all") {
            SelectableChip(
                label = stringResource(R.string.filter_all_categories),
                selected = selected.isEmpty(),
                onClick = actions.onAllCategoriesClick
            )
        }
        items(TaskCategory.entries, key = { it.name }) { category ->
            SelectableChip(
                label = stringResource(category.labelRes()),
                selected = category in selected,
                onClick = { actions.onCategoryToggle(category) },
                dotColor = category.color()
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FilterPanel(filter: TaskFilter, actions: TasksActions) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(Spacing.extraSmall),
            modifier = Modifier.padding(Spacing.medium)
        ) {
            FilterTitle(R.string.filter_status)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.small)) {
                StatusFilter.entries.forEach { status ->
                    SelectableChip(
                        label = stringResource(status.labelRes()),
                        selected = filter.status == status,
                        onClick = { actions.onStatusChange(status) }
                    )
                }
            }
            FilterTitle(R.string.filter_priority)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.small)) {
                TaskPriority.entries.forEach { priority ->
                    SelectableChip(
                        label = stringResource(priority.labelRes()),
                        selected = priority in filter.priorities,
                        onClick = { actions.onPriorityToggle(priority) },
                        dotColor = priority.color()
                    )
                }
            }
            FilterTitle(R.string.filter_more)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.small)) {
                SelectableChip(
                    label = stringResource(R.string.filter_favourites_only),
                    selected = filter.favouritesOnly,
                    onClick = actions.onFavouritesOnlyToggle
                )
                SelectableChip(
                    label = stringResource(R.string.filter_overdue_only),
                    selected = filter.overdueOnly,
                    onClick = actions.onOverdueOnlyToggle
                )
            }
            if (filter.hasActiveFilters || filter.query.isNotEmpty()) {
                TextButton(onClick = actions.onResetFilters) {
                    Text(text = stringResource(R.string.action_reset_filters))
                }
            }
        }
    }
}

@Composable
private fun FilterTitle(textRes: Int) {
    Text(
        text = stringResource(textRes),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun SortMenu(expanded: Boolean, current: SortOrder, onSelect: (SortOrder) -> Unit, onDismiss: () -> Unit) {
    DropdownMenu(expanded = expanded, onDismissRequest = onDismiss) {
        Text(
            text = stringResource(R.string.sort_by),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = Spacing.medium, vertical = Spacing.small)
        )
        SortOrder.entries.forEach { order ->
            DropdownMenuItem(
                text = { Text(text = stringResource(order.labelRes())) },
                onClick = { onSelect(order) },
                trailingIcon = {
                    if (order == current) {
                        Icon(painterResource(R.drawable.ic_check), contentDescription = stringResource(R.string.cd_selected))
                    }
                }
            )
        }
    }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun TasksScreenPreview() {
    StudentTaskManagerTheme {
        TasksScreen(
            TasksUiState(now = PreviewData.now, totalCount = 6, content = ScreenState.Content(PreviewData.tasks)),
            TasksActions()
        )
    }
}

@Preview(showBackground = true, name = "Dark", heightDp = 900)
@Composable
private fun TasksScreenDarkPreview() {
    StudentTaskManagerTheme(darkTheme = true) {
        TasksScreen(
            TasksUiState(
                filter = TaskFilter(query = "exam", categories = setOf(TaskCategory.EXAMS)),
                now = PreviewData.now,
                totalCount = 6,
                content = ScreenState.Content(PreviewData.tasks.take(2))
            ),
            TasksActions()
        )
    }
}

@Preview(showBackground = true, name = "No results")
@Composable
private fun TasksScreenNoResultsPreview() {
    StudentTaskManagerTheme {
        TasksScreen(
            TasksUiState(filter = TaskFilter(query = "zzz"), now = PreviewData.now, totalCount = 6, content = ScreenState.Content(emptyList())),
            TasksActions()
        )
    }
}
