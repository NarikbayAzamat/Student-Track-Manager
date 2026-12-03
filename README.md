# Student Task Manager

A simple Android app that helps university students keep their homework, exams, reading and personal study tasks in one place, so they don't forget deadlines.

Built with **Kotlin** and **Jetpack Compose** (Material 3) as a university assignment.

---

## Functionality

- User can see all tasks in a scrollable list (12 sample tasks).
- User can filter tasks by category with chips (All, Homework, Exam, Reading, Project, Personal).
- User can open a task to see its full details.
- User can mark a task as completed with a switch.
- Completed tasks are crossed out and shown as "Done".
- User can delete a task from the detail screen.
- User can add a new task with a title, description and category.
- The Save button is disabled while the title is empty.
- A friendly empty state is shown when a category has no tasks.
- Long task titles are cut with "..." so the layout does not break.
- The app supports light and dark mode.

> Tasks are kept in memory for now. Saving them on the phone (local storage) and editing tasks are planned for the next assignments.

---

## Screens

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

**Navigation.** Navigation Compose connects the 3 screens (`navigation/AppNavigation.kt`). The list screen opens `task_detail/{taskId}`; the detail screen reads `taskId` as an `Int` argument and finds the task with `tasks.find { it.id == taskId }`.

**State.**
- Category filter: `rememberSaveable { mutableStateOf("All") }` in `TaskListScreen`.
- Add task form: `remember { mutableStateOf("") }` for title, description and category.
- The task list itself is a `mutableStateListOf<Task>()` in `AppNavigation`, so every screen sees the same tasks.

**Reusable composables** (`ui/components/`):

| Component | What it is | Used in |
|---|---|---|
| `TaskAppBar` | Top bar with optional back arrow | List, Details, Add task |
| `SectionHeader` | Small primary-colored title | List, Details, Add task |
| `TagChip` | Selectable filter chip | List (filter), Add task (category) |
| `EmptyState` | Image + title + message | List (empty category), Details (task not found) |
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

## Current Folder Structure

```text
StudentTaskManager/
├── app/
│   ├── build.gradle.kts                     # app module config + dependencies
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/studenttaskmanager/
│       │   ├── MainActivity.kt              # entry point, sets the theme and navigation
│       │   ├── Task.kt                      # data class Task
│       │   ├── SampleData.kt                # 12 sample tasks + list of categories
│       │   ├── navigation/
│       │   │   └── AppNavigation.kt         # NavHost, routes, shared task list
│       │   └── ui/
│       │       ├── components/              # reusable composables
│       │       │   ├── CategoryAvatar.kt
│       │       │   ├── EmptyState.kt
│       │       │   ├── InfoBadge.kt
│       │       │   ├── SectionHeader.kt
│       │       │   ├── TagChip.kt
│       │       │   ├── TaskAppBar.kt
│       │       │   └── TaskCard.kt
│       │       ├── screens/                 # one file per screen
│       │       │   ├── TaskListScreen.kt
│       │       │   ├── TaskDetailScreen.kt
│       │       │   └── AddTaskScreen.kt
│       │       └── theme/                   # the design system
│       │           ├── Color.kt             # the only file with color values
│       │           ├── Spacing.kt           # 4 / 8 / 16 / 24 dp + sizes
│       │           ├── Theme.kt             # light + dark color schemes
│       │           └── Type.kt              # text styles
│       └── res/
│           ├── drawable/                    # ic_task, ic_add, ic_arrow_back + launcher icon
│           ├── mipmap-*/                    # launcher icons
│           ├── values/                      # strings.xml, themes.xml
│           ├── values-night/                # themes.xml for dark mode
│           └── xml/                         # backup rules
├── design/                                  # labeled sketches of every screen (Part A)
├── screenshots/                             # app screenshots, light + dark
├── gradle/
│   └── libs.versions.toml                   # library versions
├── build.gradle.kts
├── settings.gradle.kts
├── AI_USAGE.md                              # how I used AI in this assignment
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
