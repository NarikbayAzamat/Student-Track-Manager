# SIS 4 — Architecture plan (MVVM)

![Architecture diagram](04-architecture-mvvm.png)

## Screens (View = the waiter)

| Screen | Route composable | ViewModel |
|---|---|---|
| `TaskListScreen` (start screen) | `TaskListRoute` | `TaskListViewModel` |
| `TaskDetailScreen` | `TaskDetailRoute` | `TaskDetailViewModel` |
| `AddTaskScreen` | `AddTaskRoute` | `AddTaskViewModel` |

Screens only get a `uiState` and lambdas. They don't know that a ViewModel exists.
The `...Route` composable gets the ViewModel, collects `uiState` with `collectAsStateWithLifecycle()` and passes it to the screen.

## Order board (UiState fields)

**TaskListUiState**
- `isLoading: Boolean` — true while the repository "downloads" the tasks
- `tasks: List<Task>` — tasks after search + category filter (what the list shows)
- `searchQuery: String`
- `selectedCategory: String` — "All", "Homework", ...
- `categories: List<String>` — chips to show
- `errorMessage: String?` — not null when loading failed

The 4 situations: **loading** (`isLoading`), **error** (`errorMessage != null`), **empty** (`tasks` is empty), **content** (everything else).

**TaskDetailUiState** — `isLoading`, `task: Task?` (null = not found), `isDeleted`

**AddTaskUiState** — `title`, `description`, `selectedCategory`, `categories`, `isSaving`, `isSaved` (+ `canSave` computed from title)

## Events (orders from the user)

| ViewModel | Events |
|---|---|
| TaskListViewModel | `onSearchChange(text)`, `onCategorySelected(category)`, `onRetry()`, `onSimulateErrorClick()` |
| TaskDetailViewModel | `onCompletedChange(done)`, `onDeleteClick()` |
| AddTaskViewModel | `onTitleChange(text)`, `onDescriptionChange(text)`, `onCategorySelected(category)`, `onSaveClick()` |

## Repository (Model = the fridge)

`TaskRepository` owns the list of tasks. Nobody else changes it.
- `tasks: StateFlow<List<Task>>` — the current tasks
- `loadTasks()` — waits with `delay(1500)` like a real server; throws an error when `shouldFail = true`
- `observeTask(id)`, `addTask(...)`, `setCompleted(id, done)`, `deleteTask(id)`

There is one shared repository, so a task added on the Add screen also appears on the list.

## Trace one click: the user taps the "Exam" chip

1. `TaskListScreen` calls the lambda `onCategorySelected("Exam")`. The screen does nothing else.
2. `TaskListRoute` passed `viewModel::onCategorySelected` as that lambda, so `TaskListViewModel.onCategorySelected("Exam")` runs.
3. The ViewModel saves "Exam" in `SavedStateHandle`, filters the tasks it got from `TaskRepository`, and updates the state: `_uiState.update { it.copy(selectedCategory = "Exam", tasks = examTasks) }`.
4. `uiState` (StateFlow) sends the new state. `collectAsStateWithLifecycle()` in the Route gets it and Compose recomposes `TaskListScreen`.
5. The screen shows the "Exam" chip as selected and only exam tasks in the list. If there are none, it shows the empty state.
