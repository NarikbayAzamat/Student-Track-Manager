# Student Task Manager

An Android app that helps university students plan lectures, homework and exams, never miss a deadline and see their progress. Tasks are stored on the phone (Room) and synced to the cloud (Firebase), so they work offline and appear on every phone where the student signs in.

Final project for the KBTU **Android Development** course. Kotlin, Jetpack Compose, MVVM + Clean Architecture.

| | |
|---|---|
| **Download** | Debug APK in [GitHub Releases](https://github.com/NarikbayAzamat/Student-Track-Manager/releases) |
| **Demo video (2 min)** | [Watch on YouTube](https://youtu.be/MyBXJTE6i4s) |
| **Min / target SDK** | 24 (Android 7.0) / 37 |

## Screenshots

Every screen in the light and the dark theme (Settings → Theme).

| **Home** · light | **Home** · dark | **Tasks** · light | **Tasks** · dark |
|---|---|---|---|
| ![Home light](screenshots/final/01-home-light.png) | ![Home dark](screenshots/final/01-home-dark.png) | ![Tasks light](screenshots/final/02-tasks-light.png) | ![Tasks dark](screenshots/final/02-tasks-dark.png) |

| **Task details** · light | **Task details** · dark | **New task** · light | **New task** · dark |
|---|---|---|---|
| ![Task details light](screenshots/final/03-task-details-light.png) | ![Task details dark](screenshots/final/03-task-details-dark.png) | ![New task light](screenshots/final/04-add-task-light.png) | ![New task dark](screenshots/final/04-add-task-dark.png) |

| **Calendar** · light | **Calendar** · dark | **Progress** · light | **Progress** · dark |
|---|---|---|---|
| ![Calendar light](screenshots/final/05-calendar-light.png) | ![Calendar dark](screenshots/final/05-calendar-dark.png) | ![Progress light](screenshots/final/06-progress-light.png) | ![Progress dark](screenshots/final/06-progress-dark.png) |

| **Settings** · light | **Settings** · dark | **Login** · light | **Login** · dark |
|---|---|---|---|
| ![Settings light](screenshots/final/07-settings-light.png) | ![Settings dark](screenshots/final/07-settings-dark.png) | ![Login light](screenshots/final/08-login-light.png) | ![Login dark](screenshots/final/08-login-dark.png) |

## Features

**Tasks**
- Create, view, edit, duplicate and delete tasks (delete asks for confirmation on the details screen, and the list offers **Undo**).
- Title, description, category (University, Homework, Exams, Personal, Other), priority (Low, Medium, High), due date and optional due time, favourite flag.
- Mark as completed / not completed, with Undo.
- Overdue detection: overdue tasks are shown in red, tasks due today in amber.
- Validation messages under the fields (empty title, too long title, reminder without a date).

**Finding tasks**
- Search by title or description.
- Filters: category chips, status (all / pending / completed), priority, favourites only, overdue only, "Reset filters".
- Sorting: deadline, priority, newest, oldest, A to Z. The default sort order is a setting.

**Planning and progress**
- **Home** dashboard: greeting, today's progress ring, numbers (due today, overdue, completed, pending), today's / high-priority / upcoming tasks.
- **Calendar**: month grid with dots on days that have tasks (red = overdue), tasks of the selected day, "add a task for this day".
- **Progress**: overall completion, tasks completed in the last 7 days (bar chart), tasks by category and by priority.

**Other**
- **Reminders**: a notification at the due time (or 09:00 on the due day), planned with WorkManager. Asks for the notification permission when the user turns a reminder on; if the user denies it, a dialog explains why it is needed and opens the phone settings.
- **Task ideas** from the [DummyJSON](https://dummyjson.com/todos) REST API, cached in Room, so they are shown offline too ("Offline mode" banner). One tap adds an idea to your tasks.
- **Settings** (saved with DataStore): theme (system / light / dark), default sort order, reminders on/off, clear completed tasks, sign out.
- **Account**: sign up, sign in and sign out with Firebase Authentication. The session is remembered.
- **Sync**: tasks are saved in Firestore under `users/{uid}/tasks`; a change on one phone appears on the other.
- Light and dark theme, portrait and landscape, animations (screen transitions, list items, progress rings, month change, expanding filters).

## Architecture

MVVM + Clean Architecture in one module, with 4 packages: `presentation`, `domain`, `data`, `di`.

```mermaid
flowchart TB
    subgraph presentation["presentation (Jetpack Compose)"]
        Screen["Screen (stateless)"] -- "events (clicks)" --> VM["ViewModel\nStateFlow&lt;UiState&gt;"]
        VM -- "state" --> Screen
    end
    subgraph domain["domain (pure Kotlin)"]
        UC["Use cases\nSaveTask, FilterAndSortTasks,\nGetTaskStatistics, ..."]
        RI["Repository interfaces\nTaskRepository, SettingsRepository, ..."]
        M["Models\nTask, TaskFilter, AppSettings"]
    end
    subgraph data["data"]
        Impl["Repository implementations"]
        Room[("Room\ntasks + idea cache")]
        DS[("DataStore\nsettings")]
        FS[("Firestore\nusers/{uid}/tasks")]
        Auth["Firebase Auth"]
        API["Retrofit\nDummyJSON API"]
        WM["WorkManager\nreminders"]
    end
    VM --> UC --> RI
    Impl -. implements .-> RI
    Impl --> Room & DS & FS & Auth & API & WM
    DI["di (Koin)"] -. creates and injects .-> VM & UC & Impl
```

- **presentation**: one `ViewModel` per screen with one read-only `StateFlow<UiState>` (the `MutableStateFlow` is private). Every screen is split into a stateless `XxxScreen` (only draws the state and sends events up) and an `XxxRoute` (gets the ViewModel from Koin). No composable calls a repository, DAO, API or Firebase.
- **domain**: plain Kotlin, no `android.*`, Room, Retrofit or Firebase imports. Repository interfaces, models and 17 use cases that hold the business rules (validation, overdue logic, filtering, statistics).
- **data**: Room entities/DAOs, Firestore documents, Retrofit DTOs and **mappers** to the domain models, so no `@Entity` or JSON class reaches the UI.
- **di**: Koin modules: `networkModule`, `firebaseModule`, `databaseModule`, `appModule`.

**Offline-first tasks.** Room is the single source of truth: the screens always read Room. A save goes to Room first and then to Firestore. A Firestore snapshot listener copies changes from the cloud into Room. So the app works without internet and syncs when it is back. **Retry** downloads the tasks from the server again.

**Data flow, one example (tap the checkbox on a task):**
`TaskCard` → `TasksViewModel.onToggleComplete()` → `ToggleTaskCompletionUseCase` → `TaskRepository.saveTask()` → Room (+ Firestore) → Room's `Flow` emits → `stateIn` → new `UiState` → the card is redrawn. A Snackbar offers Undo.

### Package tree

```text
app/src/main/java/com/example/studenttaskmanager/
├── MainActivity.kt                 # the only Activity: hosts the Compose UI
├── StudentTaskApp.kt               # Application: starts Koin, creates the notification channel
├── di/
│   ├── AppModule.kt                # repositories, use cases, ViewModels, Clock, dispatcher
│   ├── DatabaseModule.kt           # Room, DAOs, DataStore, WorkManager
│   ├── FirebaseModule.kt           # FirebaseAuth, Firestore, Analytics, Messaging
│   └── NetworkModule.kt            # OkHttp, Retrofit, ApiService
├── domain/
│   ├── model/                      # Task, TaskFilter, AppSettings, TaskStatistics, DeadlineStatus, ...
│   ├── repository/                 # TaskRepository, SettingsRepository, AuthRepository, ... (interfaces)
│   └── usecase/                    # SaveTask, ToggleTaskCompletion, FilterAndSortTasks, GetTaskStatistics, ...
├── data/
│   ├── local/                      # Room: AppDatabase, TaskEntity, TaskDao, idea cache, mappers; DataStore
│   ├── firestore/                  # TaskDocument + mappers
│   ├── remote/                     # Retrofit ApiService + TodoDto
│   ├── repository/                 # implementations of the domain interfaces
│   ├── reminder/                   # WorkManagerReminderScheduler
│   └── notification/               # NotificationHelper, ReminderWorker, PushService (FCM)
└── presentation/
    ├── app/                        # StudentTaskManagerApp (root), MainViewModel (theme + start screen)
    ├── navigation/                 # routes, bottom-bar tabs, NavHost
    ├── theme/                      # colors, typography, shapes, spacing (design system)
    ├── common/                     # ScreenState, UiEvent, Snackbar, permission helper, shared task actions
    ├── components/                 # TaskCard, chips, cards, charts, empty/error/loading states, dialogs
    └── screens/                    # login, home, tasks, calendar, progress, detail, edit, settings, ideas
```

Each folder in `screens/` has `XxxScreen.kt`, `XxxRoute.kt` and `XxxViewModel.kt`.

## Screens and navigation

| Screen | Route | How to open |
|---|---|---|
| Login | `login` | start screen when signed out |
| Home | `home` | bottom bar |
| Tasks | `tasks` | bottom bar |
| Calendar | `calendar` | bottom bar |
| Progress | `progress` | bottom bar |
| Task details | `task/{taskId}` | tap a task (**navigation argument**) |
| Add / edit task | `task_edit?taskId={taskId}&date={date}` | "+" button, "Edit", or "add a task for this day" |
| Settings | `settings` | settings icon on Home |
| Task ideas | `ideas` | "Need inspiration?" card on Home |

Every screen that loads data has **Loading**, **Empty** and **Error + Retry** states (`presentation/common/ScreenState.kt`).

## Setup

1. Clone the repository and open it in **Android Studio** (2026.1 or newer).
2. **Firebase** (`google-services.json` is not in Git because it belongs to my Firebase project):
   1. Create a project in the [Firebase console](https://console.firebase.google.com/) and add an Android app with the package name `com.example.studenttaskmanager`.
   2. Download `google-services.json` and put it into the `app/` folder.
   3. **Authentication** → Sign-in method → enable **Email/Password**.
   4. **Firestore Database** → create a database, then paste the rules from [`firestore.rules`](firestore.rules) and publish them. Every user can only read and write `users/{their uid}` and the documents under it.
   5. (Optional) **Cloud Messaging** for push messages and **Analytics** → DebugView for events.
3. Sync Gradle and press **Run**. To build the APK: **Build → Build App Bundle(s) / APK(s) → Build APK(s)**; the file is `app/build/outputs/apk/debug/app-debug.apk`.
4. Unit tests: in the Gradle panel run `app → Tasks → other → testDebugUnitTest` (or `./gradlew testDebugUnitTest`).

## Libraries

| Library | Used for |
|---|---|
| Jetpack Compose + Material 3 (BOM 2026.02.01) | the whole UI |
| Navigation Compose 2.9.0 | screens, arguments, bottom navigation |
| Lifecycle ViewModel / runtime-compose 2.11.0 | ViewModels, `collectAsStateWithLifecycle` |
| Kotlin Coroutines + Flow | async work, `StateFlow`, `stateIn`, `combine` |
| Room 2.8.4 (KSP 2.3.4) | local database: tasks and the idea cache |
| DataStore Preferences 1.1.7 | settings (theme, sort order, reminders) |
| WorkManager 2.10.1 | deadline reminders |
| Retrofit 2.11.0 + Gson, OkHttp logging 4.12.0 | DummyJSON REST API |
| Firebase BoM 34.3.0: Auth, Firestore, Messaging, Analytics | account, cloud sync, push, events |
| Koin 4.1.1 | dependency injection |
| desugar_jdk_libs 2.1.5 | `java.time` (LocalDate) on Android 7 |
| JUnit 4, kotlinx-coroutines-test, koin-test | unit tests |

## Tests

24 unit tests in `app/src/test` (run in Android Studio, all passing):
- `SaveTaskUseCaseTest`: validation, new task id and time, trimming, reminder planned/removed.
- `FilterAndSortTasksUseCaseTest`: search, every filter, every sort order.
- `GetTaskStatisticsUseCaseTest`: empty list (no division by zero), counts and rates.
- `TaskActionsUseCasesTest`: complete/reopen with reminders, duplicate, clear completed.
- `TasksViewModelTest`: empty state, default sort from settings, search with no results, delete + Undo, Retry.
- `AddEditTaskViewModelTest`: the form knows when it has unsaved changes (so leaving asks "Discard changes?").
- `KoinModulesTest`: every Koin definition can be created.

## Requirements → where to find them

| Requirement | Where |
|---|---|
| AR-1 Packages presentation / domain / data / di | `app/src/main/java/com/example/studenttaskmanager/` |
| AR-2 Domain has no Android / Room / Retrofit / Firebase | `domain/` (only `java.*` and `kotlinx.coroutines`) |
| AR-3 Interfaces in domain, implementations in data | `domain/repository/*` ↔ `data/repository/*Impl.kt` |
| AR-4 Use cases called by ViewModels | `domain/usecase/*`, e.g. `SaveTaskUseCase` in `AddEditTaskViewModel`, `FilterAndSortTasksUseCase` in `TasksViewModel` |
| AR-5 One ViewModel per screen, one read-only `StateFlow` | `presentation/screens/*/XxxViewModel.kt` |
| AR-6 Unidirectional data flow, no data access in composables | `XxxScreen.kt` (state in, events out), `XxxRoute.kt` |
| AR-7 Dependencies through Koin | `di/*.kt`, `koinViewModel()` in every Route |
| AR-8 Mappers, no `@Entity` / DTO in the UI | `data/local/TaskMappers.kt`, `data/firestore/TaskDocument.kt`, `data/repository/TaskIdeaRepositoryImpl.kt` |
| AR-9 Single Activity with NavHost | `MainActivity.kt`, `presentation/navigation/AppNavigation.kt` |
| AR-10 Service in the manifest | `AndroidManifest.xml` → `data.notification.PushService` |
| FN-2 Create / read / update / delete | `AddEditTaskViewModel`, `TaskDetailViewModel`, `TaskActionsViewModel` |
| FN-3 4+ screens, navigation argument | `AppNavigation.kt` (`task/{taskId}`) |
| FN-4 Retrofit + JSON | `data/remote/ApiService.kt`, `TaskIdeaRepositoryImpl.kt` |
| FN-5 Loading / Empty / Error + Retry | `presentation/common/ScreenState.kt`, `components/StateViews.kt` |
| FN-6 Room entity / DAO / database, DAO returns `Flow` | `data/local/TaskEntity.kt`, `TaskDao.kt`, `AppDatabase.kt` |
| FN-7 DataStore setting that persists | `data/repository/SettingsRepositoryImpl.kt`, Settings screen |
| FN-8 API data cached in Room, shown offline | `TaskIdeaEntity`, `TaskIdeaDao`, `IdeasViewModel` (offline banner) |
| FN-9 Survives rotation | ViewModels + `rememberSaveable` for dialogs and local UI state |
| FN-10 `viewModelScope`, IO dispatcher | ViewModels; `ioDispatcher` in `TaskRepositoryImpl`, `TaskIdeaRepositoryImpl` |
| FN-11 `stateIn` + `catch` | e.g. `HomeViewModel`, `TasksViewModel`, `ProgressViewModel` |
| FN-12 Runtime permission (notifications) | `common/NotificationPermission.kt`, `AddEditTaskRoute`, `SettingsRoute`, `components/Dialogs.kt` |
| FN-13 Firebase Auth sign up / in / out + session | `AuthRepositoryImpl`, `LoginViewModel`, `SettingsViewModel`, `MainViewModel` |
| FN-14 Firestore `users/{uid}`, owner-only rules | `TaskRepositoryImpl`, `PushTokenRepositoryImpl`, [`firestore.rules`](firestore.rules) |
| UI-2 Lazy lists with stable keys, Scaffold + TopAppBar | `items(..., key = { it.id })` in every list, `components/AppScaffold.kt` |
| UI-3 / UI-4 Custom Material 3 theme, design system, own icon | `presentation/theme/*`, `res/mipmap-*`, `res/drawable/ic_launcher_*` |
| UI-5 Dark theme | `Theme.kt` (light + dark schemes), Settings → Theme |
| UI-7 Accessibility | `contentDescription` on icons, 48 dp touch targets (`Spacing.touchTarget`), switch rows with `Role.Switch` |
| UI-8 Polish | validation under fields, keyboard types, Snackbar + Undo, empty states with icon and text |
| UI-9 Animations | `AppNavigation` (fade), `animateItem`, `AnimatedVisibility`, `AnimatedContent` (calendar), `animateFloatAsState` (rings, bars) |
| CQ-4 User text in `strings.xml` | `res/values/strings.xml` |

## AI usage

See [AI_USAGE.md](AI_USAGE.md).
