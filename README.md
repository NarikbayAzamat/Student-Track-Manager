# Student Task Manager

A simple Android app that helps university students keep their homework, exams, reading and personal study tasks in one place, so they don't forget deadlines.

Built with **Kotlin** and **Jetpack Compose** (Material 3) as a university assignment.

---

## Functionality

- The app downloads real tasks from the **[DummyJSON](https://dummyjson.com/todos) REST API** and shows them in a scrollable list.
- User can search tasks by title or description.
- User can filter tasks by category with chips (All, Homework, Exam, Reading, Project, Personal).
- While tasks are downloading, a loading spinner is shown.
- User can download the tasks again with the **Refresh** button in the top bar.
- Without internet the app does not crash: it shows "No internet connection" and a **Retry** button. A server error shows a different message.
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

> DummyJSON does not really save changes, so added, completed and deleted tasks only change the list on the phone and are reset after **Refresh**. DummyJSON todos have no category or description, so the app picks a category from the todo's `userId`.

---

## Screens

*(Screenshots from SIS 3. Since then the list screen also has a search field and a Refresh button, and the tasks come from the API.)*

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

**Navigation.** Navigation Compose connects the 3 screens (`presentation/navigation/AppNavigation.kt`). The list screen opens `task_detail/{taskId}`; `AppNavigation` reads `taskId` and Koin passes it to `TaskDetailViewModel` with `parametersOf(taskId)`.

**Architecture.** MVVM with data / domain / presentation layers, connected with Koin dependency injection. See the [Architecture](#architecture) section below.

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

## Architecture

### Layers (SIS 5)

```text
presentation  ──►  domain  ◄──  data
(screens,          (Task,       (Retrofit, DTOs,
 ViewModels)        interface)   TaskRepositoryImpl)
```

| Layer | Package | What is inside | Knows about |
|---|---|---|---|
| **domain** | `domain/model`, `domain/repository` | `Task` data class, `categories`, `TaskRepository` interface with `suspend fun getTasks(): List<Task>` | nothing (plain Kotlin, no Retrofit, no Android) |
| **data** | `data/remote`, `data/repository` | `ApiService`, `TodoDto`, `TaskRepositoryImpl` | domain + Retrofit |
| **presentation** | `presentation/...` | screens, Routes, ViewModels, components, theme | domain only (the interface) |
| **di** | `di/NetworkModule.kt`, `di/AppModule.kt` | Koin modules: build OkHttp, Retrofit, the API, the repository and the ViewModels | everything, this is where layers are connected |

**How the data gets to the screen**

1. Koin (`di/NetworkModule.kt`) creates one `OkHttpClient`, one `Retrofit` with base URL `https://dummyjson.com/` and `GsonConverterFactory`, and one `ApiService`.
2. `ApiService.getTodos(limit)` sends `GET /todos?limit=20`. The JSON is `{ "todos": [ ... ] }`, so it returns the wrapper `TodosResponse(todos: List<TodoDto>)`.
3. `TaskRepositoryImpl.getTasks()` calls the API and turns every `TodoDto` into our `Task` with the mapper `TodoDto.toTask()` (`todo` → `title`, `completed` → `isCompleted`).
4. `TaskListViewModel` (it only knows the `TaskRepository` interface) calls `repository.getTasks()` inside `viewModelScope.launch` and `try`, then sets `TasksState.Success(tasks)`. In `catch` it sets `TasksState.Error(message)`.
5. `TaskListScreen` shows the state with `when (state)`.

**Loading / Success / Error**

```kotlin
sealed interface TasksState {
    data object Loading : TasksState
    data class Success(val tasks: List<Task>) : TasksState
    data class Error(val message: String) : TasksState
}
```

| State | What the screen shows |
|---|---|
| `Loading` (the start state) | `LoadingState` spinner |
| `Success` with tasks | `LazyColumn` of `TaskCard`s |
| `Success` with an empty list | `EmptyState` "No tasks found" |
| `Error` | the message + **Retry** button |

**Error handling** (in `TaskListViewModel.loadTasks()`)

| Exception | When | Message |
|---|---|---|
| `IOException` | Wi-Fi off, airplane mode, no internet | "No internet connection. Check your Wi-Fi and press Retry." |
| `HttpException` | the server answers with an error code | "Server error (code 404). Please try again later." |
| any other `Exception` | e.g. JSON we could not read | "Something went wrong. Please press Retry." |

**Tested:** I ran the app and saw the list from DummyJSON. Then I turned off Wi-Fi on the emulator and pressed Refresh / Retry: the app showed "No internet connection" with a Retry button and did not crash. After turning Wi-Fi on and pressing Retry, the list came back.

### Dependency injection with Koin (SIS 6)

**Idea:** a class *asks* for what it needs in its constructor, it does not *build* it. Koin builds everything once, in the `di/` package, and passes it in.

```kotlin
// Before (SIS 5): the ViewModel got its repository from a hand-made object
repository = AppContainer.taskRepository        // AppContainer built TaskRepositoryImpl(RetrofitClient.apiService)

// After (SIS 6): the ViewModel only asks, Koin provides
class TaskListViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val repository: TaskRepository        // interface
) : ViewModel()
```

**Who builds what**

| Module | Definition | Kind | Why |
|---|---|---|---|
| `networkModule` (`di/NetworkModule.kt`) | `OkHttpClient` (+ logging interceptor) | `single` | one HTTP client for the whole app |
| | `Retrofit` (base URL, Gson) | `single` | building Retrofit is expensive, one is enough |
| | `ApiService` | `single` | created once from Retrofit |
| `appModule` (`di/AppModule.kt`) | `TaskRepository` → `TaskRepositoryImpl(get())` | `single<TaskRepository>` | one shared list of downloaded tasks; bound to the **interface** |
| | `TaskListViewModel(get(), get())` | `viewModel` | survives rotation, cleared when the screen closes |
| | `TaskDetailViewModel(taskId, get())` | `viewModel` with parameter | the screen passes the id: `koinViewModel { parametersOf(taskId) }` |
| | `AddTaskViewModel(get())` | `viewModel` | |

**How it starts.** `StudentTaskApp` (a custom `Application`, registered in `AndroidManifest.xml` with `android:name=".StudentTaskApp"`) calls `startKoin { androidLogger(); androidContext(...); modules(networkModule, appModule) }` before any screen opens. The Routes then get their ViewModels with `koinViewModel()`.

**What was removed:** `RetrofitClient` object, `AppContainer` object, and all three `ViewModelProvider.Factory` blocks. No class builds its own dependencies anymore.

**Checked in a test:** `KoinModulesTest` calls `appModule.verify(...)`, so a missing definition fails the test instead of crashing the app. A second test builds the whole graph and checks that OkHttp, Retrofit and the repository are really singletons.

### MVVM (SIS 4)

![MVVM architecture](design/04-architecture-mvvm.png)

The plan I made before the SIS 4 refactoring is in [`design/04-architecture-plan.md`](design/04-architecture-plan.md). (The diagram shows the SIS 4 version, when the repository was still a fake server with `delay()`.)

Like a restaurant:

| Layer | In the restaurant | In my app |
|---|---|---|
| **View** | the waiter: shows things, passes orders, never cooks | `TaskListScreen`, `TaskDetailScreen`, `AddTaskScreen` (stateless) + `...Route` composables |
| **ViewModel** | the chef: takes orders, prepares the state, survives rotation | `TaskListViewModel`, `TaskDetailViewModel`, `AddTaskViewModel` |
| **Model / Repository** | the fridge: stores the data | `TaskRepository` interface → `TaskRepositoryImpl` (DummyJSON API) |

*(The "restaurant manager" who hires everyone is Koin: it builds the repository and the ViewModels and hands them over.)*

**Events go up, state comes down.**

- Each screen gets only a `uiState` and lambdas. It does not know a ViewModel exists, so I can preview it in any state (loading, content, empty, error) with a fake `UiState`.
- Each `...Route` gets its ViewModel from Koin with `koinViewModel()`, collects `uiState` with `collectAsStateWithLifecycle()`, and passes `viewModel::onSomething` as the lambdas.
- Each ViewModel has a `private val _uiState = MutableStateFlow(...)` and a public read-only `val uiState: StateFlow`. It only changes the state with `_uiState.update { it.copy(...) }`.

**TaskListUiState** — `tasksState` (Loading / Success / Error), `searchQuery`, `selectedCategory`, `categories`

**Events handled by the ViewModels**

- `TaskListViewModel`: `onSearchChange`, `onCategorySelected`, `onRetry` (Retry and Refresh buttons)
- `TaskDetailViewModel`: `onCompletedChange`, `onDeleteClick`
- `AddTaskViewModel`: `onTitleChange`, `onDescriptionChange`, `onCategorySelected`, `onSaveClick`

All searching and filtering happens in `TaskListViewModel.filterTasks()`, not in a composable.

### Trace one click: the user taps the "Exam" chip

1. **View.** In `presentation/screens/list/TaskListScreen.kt` the chip is a `TagChip` with `onClick = { onCategorySelected(category) }`. The screen only calls the lambda.
2. **Route.** `presentation/screens/list/TaskListRoute.kt` passed `onCategorySelected = viewModel::onCategorySelected`, so the call goes to the ViewModel.
3. **ViewModel.** `TaskListViewModel.onCategorySelected("Exam")`:
   - saves "Exam" in `savedStateHandle["selected_category"]`
   - calls `_uiState.update { it.copy(selectedCategory = "Exam") }`
   - calls `refreshListIfLoaded()` → `showFilteredTasks()`, which filters `allTasks` (the list it got from the repository) and updates the state again with `copy(tasksState = TasksState.Success(filtered))`.
4. **State comes down.** `uiState` is a `StateFlow`, so it sends the new `TaskListUiState`. `collectAsStateWithLifecycle()` in `TaskListRoute` receives it, and Compose recomposes `TaskListScreen`.
5. **Screen.** The "Exam" chip is now selected (`category == uiState.selectedCategory`) and the `LazyColumn` shows only exam tasks. If nothing matches, the `Success` list is empty and the empty state is shown instead.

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

`app/src/test/.../TaskListViewModelTest.kt` tests `TaskListViewModel` without a phone and without internet. Because the ViewModel only knows the `TaskRepository` interface, the test gives it a `FakeTaskRepository` instead of the real API:
- the state starts as `Loading`, then becomes `Success`
- choosing a category shows only tasks of that category
- search finds tasks by title
- with "no internet" the state is `Error`, and `onRetry()` loads the tasks

`KoinModulesTest.kt` checks the Koin setup: `appModule.verify()` finds missing definitions, and a second test checks that `OkHttpClient`, `Retrofit` and `TaskRepository` are singletons.

Run them in Android Studio: right-click `TaskListViewModelTest` → **Run**.

---

## Current Folder Structure

```text
StudentTaskManager/
├── app/
│   ├── build.gradle.kts                         # app module config + dependencies (Retrofit, Gson, Koin)
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml              # INTERNET permission, android:name=".StudentTaskApp"
│       │   ├── java/com/example/studenttaskmanager/
│       │   │   ├── StudentTaskApp.kt            # Application class, starts Koin
│       │   │   ├── MainActivity.kt              # entry point + lifecycle logs
│       │   │   ├── di/                          # Koin: the only place where objects are built
│       │   │   │   ├── NetworkModule.kt         # single: OkHttpClient, Retrofit, ApiService
│       │   │   │   └── AppModule.kt             # single: TaskRepository; viewModel: all ViewModels
│       │   │   ├── domain/                      # plain Kotlin, no Retrofit, no Android
│       │   │   │   ├── model/
│       │   │   │   │   ├── Task.kt              # data class Task
│       │   │   │   │   └── Categories.kt        # list of categories
│       │   │   │   └── repository/
│       │   │   │       └── TaskRepository.kt    # interface: suspend fun getTasks(): List<Task>
│       │   │   ├── data/
│       │   │   │   ├── remote/                  # talks to the API
│       │   │   │   │   ├── ApiService.kt        # @GET("todos")
│       │   │   │   │   └── TodoDto.kt           # JSON classes (TodosResponse, TodoDto)
│       │   │   │   └── repository/
│       │   │   │       └── TaskRepositoryImpl.kt # calls the API, TodoDto -> Task
│       │   │   └── presentation/
│       │   │       ├── PreviewData.kt           # fake tasks for @Preview and tests
│       │   │       ├── navigation/
│       │   │       │   └── AppNavigation.kt     # NavHost + routes
│       │   │       ├── screens/                 # one folder per screen
│       │   │       │   ├── list/
│       │   │       │   │   ├── TaskListScreen.kt      # when (state): Loading / Success / Error
│       │   │       │   │   ├── TaskListRoute.kt       # ViewModel -> screen
│       │   │       │   │   └── TaskListViewModel.kt   # TasksState + error handling
│       │   │       │   ├── detail/
│       │   │       │   │   ├── TaskDetailScreen.kt
│       │   │       │   │   ├── TaskDetailRoute.kt
│       │   │       │   │   └── TaskDetailViewModel.kt # id from Koin parametersOf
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
│       │       ├── drawable/                    # ic_task, ic_add, ic_arrow_back, ic_warning, ic_refresh
│       │       ├── mipmap-*/                    # launcher icons
│       │       ├── values/                      # strings.xml, themes.xml
│       │       ├── values-night/                # themes.xml for dark mode
│       │       └── xml/                         # backup rules
│       └── test/java/com/example/studenttaskmanager/
│           ├── FakeTaskRepository.kt            # fake data for tests, no internet
│           ├── TaskListViewModelTest.kt         # unit tests for the ViewModel
│           └── KoinModulesTest.kt               # checks the Koin modules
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

The app needs internet. To see the error state, turn off Wi-Fi (or turn on airplane mode) and tap **Refresh** in the top bar, then turn Wi-Fi on and tap **Retry**.
