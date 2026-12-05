# Student Task Manager

A simple Android app that helps university students keep their homework, exams, reading and personal study tasks in one place, so they don't forget deadlines.

Built with **Kotlin** and **Jetpack Compose** (Material 3) as a university assignment.

---

## Functionality

- User can see all tasks in a scrollable list (12 sample tasks).
- User can search tasks by title or description.
- User can filter tasks by category with chips (All, Homework, Exam, Reading, Project, Personal).
- While tasks are "downloading", a loading spinner is shown.
- If loading fails, an error message with a **Retry** button is shown (test it with the ⚠ button in the top bar).
- User can open a task to see its full details.
- User can mark a task as completed with a switch.
- Completed tasks are crossed out and shown as "Done".
- User can delete a task from the detail screen.
- User can add a new task with a title, description and category.
- The Save button is disabled while the title is empty.
- A friendly empty state is shown when no task matches the search or filter.
- Search text, selected filter and the typed form survive phone rotation.
- Long task titles are cut with "..." so the layout does not break.
- The app supports light and dark mode.

> Tasks are kept in memory inside `TaskRepository`, which pretends to be a slow server. Saving them on the phone (database) is planned for the next assignments; only the repository will change.

---

## Screens

*(Screenshots from SIS 3. Since SIS 4 the list screen also has a search field and the ⚠ button in the top bar.)*

| Screen | Light mode | Dark mode |
|---|---|---|
| Task list | <img src="screenshots/task-list-light.png" width="220"> | <img src="screenshots/task-list-dark.png" width="220"> |
| Task details | <img src="screenshots/task-details-light.png" width="220"> | <img src="screenshots/task-details-dark.png" width="220"> |
| Add task | <img src="screenshots/add-task-light.png" width="220"> | <img src="screenshots/add-task-dark.png" width="220"> |
| Empty state | <img src="screenshots/empty-state-light.png" width="220"> | <img src="screenshots/empty-state-dark.png" width="220"> |

---

## Sketch vs. final app

The labeled sketches are in the [`design/`](design) folder (they were my first commit).

| Screen | Sketch | App |
|---|---|---|
| Task list | <img src="design/01-task-list-annotations.png" width="220"> | <img src="screenshots/task-list-dark.png" width="220"> |
| Task details | <img src="design/02-task-details-annotations.png" width="220"> | <img src="screenshots/task-details-dark.png" width="220"> |
| Add task | <img src="design/03-add-task-annotaions.png" width="220"> | <img src="screenshots/add-task-dark.png" width="220"> |

**What stayed the same**

- Every screen is a `Scaffold` with a `TopAppBar`; details and add task have a back arrow.
- Task list: `LazyRow` of chips, a "Your tasks" header, a `LazyColumn` of `Card`s (each card is a `Row` with the category square and a `Column` of 2 `Text`s) and a "+" FAB.
- Task details: title, a `Row` with 2 badges (category + status), description and a `Row` with "Mark as completed" + `Switch`.
- Add task: labels, two text fields, a `Row` of category chips and a `Row` with Cancel / Save.

**What changed and why**

- **Categories.** The sketch had Study / Exam / Other. In the app I used Homework, Exam, Reading, Project and Personal, because they match real student tasks better. The chips are in a `LazyRow` on the Add Task screen too, because 5 chips don't fit in one row on small phones.
- **Header counter.** "Your tasks" now shows how many tasks are visible, e.g. "Your tasks (12)".
- **Delete button.** I added a "Delete task" button on the detail screen; it was missing in the sketch.
- **Empty state.** Not in the sketch. When a category has no tasks (try "Project"), the app shows an image and a short message instead of a blank screen.
- **Category square.** In the sketch it was labeled "Image"; in the app it is a `Box` with the first two letters of the category. The real `Image` (with a `contentDescription`) is used in the empty state.

---

## How it is built

**Navigation.** Navigation Compose connects the 3 screens (`navigation/AppNavigation.kt`). The list screen opens `task_detail/{taskId}`; `TaskDetailViewModel` reads `taskId` from its `SavedStateHandle`.

**Architecture.** MVVM — see the [Architecture](#architecture-mvvm) section below.

**Reusable composables** (`ui/components/`):

| Component | What it is | Used in |
|---|---|---|
| `TaskAppBar` | Top bar with optional back arrow and action icons | List, Details, Add task |
| `SectionHeader` | Small primary-colored title | List, Details, Add task |
| `TagChip` | Selectable filter chip | List (filter), Add task (category) |
| `EmptyState` | Image + title + message (+ optional button) | List (empty + error with Retry), Details (task not found) |
| `LoadingState` | Spinner + text | List, Details |
| `CategoryAvatar` | Square with category letters | `TaskCard` |
| `InfoBadge` | Non-clickable label | Details (category and status) |
| `TaskCard` | One task in the list | List |

Every screen and component has a `@Preview`, including dark mode previews.

**Styling.**
- Custom green color scheme (light + dark) made with Material Theme Builder. All color values are only in `ui/theme/Color.kt`. Dynamic color is turned off, so the app always uses our own colors.
- All text styles come from `MaterialTheme.typography` (`ui/theme/Type.kt`). Screens don't have font sizes.
- Spacing uses only 4, 8, 16 and 24 dp from the `Spacing` object (`ui/theme/Spacing.kt`).
- Buttons have `heightIn(min = 48.dp)`. Icon buttons, chips and the switch are already 48 dp touch targets in Material 3.

---

## Architecture (MVVM)

![MVVM architecture](design/04-architecture-mvvm.png)

The plan I made before refactoring is in [`design/04-architecture-plan.md`](design/04-architecture-plan.md).

Like a restaurant:

| Layer | In the restaurant | In my app |
|---|---|---|
| **View** | the waiter: shows things, passes orders, never cooks | `TaskListScreen`, `TaskDetailScreen`, `AddTaskScreen` (stateless) + `...Route` composables |
| **ViewModel** | the chef: takes orders, prepares the state, survives rotation | `TaskListViewModel`, `TaskDetailViewModel`, `AddTaskViewModel` |
| **Model / Repository** | the fridge: stores the data | `data/TaskRepository.kt` (+ `Task`, `SampleData`) |

**Events go up, state comes down.**

- Each screen gets only a `uiState` and lambdas. It does not know a ViewModel exists, so I can preview it in any state (loading, content, empty, error) with a fake `UiState`.
- Each `...Route` gets its ViewModel with `viewModel(factory = ...)`, collects `uiState` with `collectAsStateWithLifecycle()`, and passes `viewModel::onSomething` as the lambdas.
- Each ViewModel has a `private val _uiState = MutableStateFlow(...)` and a public read-only `val uiState: StateFlow`. It only changes the state with `_uiState.update { it.copy(...) }`.
- `TaskRepository` owns the tasks (`tasks: StateFlow<List<Task>>`). `loadTasks()` waits `delay(1500)` like a server and throws `IOException` when `shouldFail = true`.

**TaskListUiState** — `isLoading`, `tasks`, `searchQuery`, `selectedCategory`, `categories`, `errorMessage`

| State | When | What the screen shows |
|---|---|---|
| Loading | `isLoading == true` | `LoadingState` spinner |
| Error | `errorMessage != null` | `EmptyState` with ⚠ and **Retry** |
| Empty | `tasks.isEmpty()` | `EmptyState` "No tasks found" |
| Content | otherwise | `LazyColumn` of `TaskCard`s |

**Events handled by the ViewModels**

- `TaskListViewModel`: `onSearchChange`, `onCategorySelected`, `onRetry`, `onSimulateErrorClick`
- `TaskDetailViewModel`: `onCompletedChange`, `onDeleteClick`
- `AddTaskViewModel`: `onTitleChange`, `onDescriptionChange`, `onCategorySelected`, `onSaveClick`

All searching and filtering happens in `TaskListViewModel.applyFilters()`, not in a composable.

### Trace one click: the user taps the "Exam" chip

1. **View.** In `ui/screens/list/TaskListScreen.kt` the chip is a `TagChip` with `onClick = { onCategorySelected(category) }`. The screen only calls the lambda.
2. **Route.** `ui/screens/list/TaskListRoute.kt` passed `onCategorySelected = viewModel::onCategorySelected`, so the call goes to the ViewModel.
3. **ViewModel.** `TaskListViewModel.onCategorySelected("Exam")`:
   - saves "Exam" in `savedStateHandle["selected_category"]`
   - calls `_uiState.update { it.copy(selectedCategory = "Exam") }`
   - calls `applyFilters()`, which filters `allTasks` (the list it got from `TaskRepository.tasks`) and updates the state again with `copy(tasks = filtered)`.
4. **State comes down.** `uiState` is a `StateFlow`, so it sends the new `TaskListUiState`. `collectAsStateWithLifecycle()` in `TaskListRoute` receives it, and Compose recomposes `TaskListScreen`.
5. **Screen.** The "Exam" chip is now selected (`category == uiState.selectedCategory`) and the `LazyColumn` shows only exam tasks. If the search also matches nothing, `uiState.tasks` is empty and the empty state is shown instead.

### Proof: rotation

`MainActivity` logs `onCreate`, `onStart`, `onResume`, `onPause`, `onStop` and `onDestroy`. Each ViewModel logs `init` and `onCleared`. This is Logcat after I typed "exam" in the search, selected the **Exam** chip and rotated the phone twice (portrait → landscape → portrait) on the list screen. Logcat filter: `tag:MainActivity | tag:ViewModel`.

```text
2026-12-06 03:42:13.410  9391-9391  MainActivity            com.example.studenttaskmanager       D  onPause
2026-12-06 03:42:13.423  9391-9391  MainActivity            com.example.studenttaskmanager       D  onStop
2026-12-06 03:42:13.452  9391-9391  MainActivity            com.example.studenttaskmanager       D  onDestroy
2026-12-06 03:42:13.470  9391-9391  MainActivity            com.example.studenttaskmanager       D  onCreate
2026-12-06 03:42:13.479  9391-9391  MainActivity            com.example.studenttaskmanager       D  onStart
2026-12-06 03:42:13.481  9391-9391  MainActivity            com.example.studenttaskmanager       D  onResume
2026-12-06 03:42:16.322  9391-9391  MainActivity            com.example.studenttaskmanager       D  onPause
2026-12-06 03:42:16.328  9391-9391  MainActivity            com.example.studenttaskmanager       D  onStop
2026-12-06 03:42:16.386  9391-9391  MainActivity            com.example.studenttaskmanager       D  onDestroy
2026-12-06 03:42:16.403  9391-9391  MainActivity            com.example.studenttaskmanager       D  onCreate
2026-12-06 03:42:16.414  9391-9391  MainActivity            com.example.studenttaskmanager       D  onStart
2026-12-06 03:42:16.415  9391-9391  MainActivity            com.example.studenttaskmanager       D  onResume
```

**Why the Activity was recreated but the ViewModel was not.** Rotation is a configuration change, so Android destroys `MainActivity` and creates a new one: for each rotation we see `onPause → onStop → onDestroy` and then `onCreate → onStart → onResume` again. But there is not a single `TaskListViewModel` line between them: no `onCleared` and no new `init` (its only `init` was when the app first started). ViewModels are kept in a `ViewModelStore`, which Android keeps alive during a configuration change and gives to the new Activity, so the new screen gets the same ViewModel back. Because of this, the search text, the selected filter and the loaded tasks are still there after rotation, and the app does not wait for the "server" again. `onCleared()` is called only when the screen is really finished, for example when I press back on the detail screen.

### Tests

`app/src/test/.../TaskListViewModelTest.kt` tests `TaskListViewModel` without a phone:
- choosing a category shows only tasks of that category
- search finds tasks by title
- a failed load shows an error, and `onRetry()` loads the tasks

Run them in Android Studio: right-click `TaskListViewModelTest` → **Run**.

---

## Current Folder Structure

```text
StudentTaskManager/
├── app/
│   ├── build.gradle.kts                         # app module config + dependencies
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/example/studenttaskmanager/
│       │   │   ├── MainActivity.kt              # entry point + lifecycle logs
│       │   │   ├── data/                        # MODEL (the fridge)
│       │   │   │   ├── Task.kt                  # data class Task
│       │   │   │   ├── SampleData.kt            # 12 sample tasks + categories
│       │   │   │   └── TaskRepository.kt        # owns the tasks, delay() + simulated error
│       │   │   ├── navigation/
│       │   │   │   └── AppNavigation.kt         # NavHost + routes, connects the Routes
│       │   │   └── ui/
│       │   │       ├── screens/                 # VIEW + VIEWMODEL, one folder per screen
│       │   │       │   ├── list/
│       │   │       │   │   ├── TaskListScreen.kt      # stateless screen + 4 state previews
│       │   │       │   │   ├── TaskListRoute.kt       # ViewModel -> screen
│       │   │       │   │   └── TaskListViewModel.kt   # TaskListUiState + events
│       │   │       │   ├── detail/
│       │   │       │   │   ├── TaskDetailScreen.kt
│       │   │       │   │   ├── TaskDetailRoute.kt
│       │   │       │   │   └── TaskDetailViewModel.kt # id from SavedStateHandle
│       │   │       │   └── add/
│       │   │       │       ├── AddTaskScreen.kt
│       │   │       │       ├── AddTaskRoute.kt
│       │   │       │       └── AddTaskViewModel.kt
│       │   │       ├── components/              # reusable composables
│       │   │       │   ├── CategoryAvatar.kt
│       │   │       │   ├── EmptyState.kt
│       │   │       │   ├── InfoBadge.kt
│       │   │       │   ├── LoadingState.kt
│       │   │       │   ├── SectionHeader.kt
│       │   │       │   ├── TagChip.kt
│       │   │       │   ├── TaskAppBar.kt
│       │   │       │   └── TaskCard.kt
│       │   │       └── theme/                   # the design system
│       │   │           ├── Color.kt             # the only file with color values
│       │   │           ├── Spacing.kt           # 4 / 8 / 16 / 24 dp + sizes
│       │   │           ├── Theme.kt             # light + dark color schemes
│       │   │           └── Type.kt              # text styles
│       │   └── res/
│       │       ├── drawable/                    # ic_task, ic_add, ic_arrow_back, ic_warning
│       │       ├── mipmap-*/                    # launcher icons
│       │       ├── values/                      # strings.xml, themes.xml
│       │       ├── values-night/                # themes.xml for dark mode
│       │       └── xml/                         # backup rules
│       └── test/java/com/example/studenttaskmanager/
│           └── TaskListViewModelTest.kt         # unit tests for the ViewModel
├── design/                                      # SIS3 sketches + SIS4 architecture plan
├── screenshots/                                 # app screenshots, light + dark
├── gradle/
│   └── libs.versions.toml                       # library versions
├── build.gradle.kts
├── settings.gradle.kts
├── AI_USAGE.md                                  # how I used AI
└── README.md
```

---

## Build and Run

1. Clone or download the repository.
2. Open the project in Android Studio.
3. Allow Gradle to sync.
4. Connect an Android device or start an emulator.
5. Click **Run**.

To check dark mode, switch the phone or emulator to dark theme (Settings → Display → Dark theme).

To see the error state, tap the ⚠ button in the top bar of the list screen, then tap **Retry**.
