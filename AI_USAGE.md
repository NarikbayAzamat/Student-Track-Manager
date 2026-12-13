# AI Usage

## Which AI tools did I use, and for what?

- **Claude** (claude.ai): to write the SIS1 project description and README, to turn my sketches into Compose code (theme, components, screens, navigation), and to make the Git commits.
- **Android Studio** autocomplete and the official Jetpack Compose documentation, to check things I did not understand.

The sketches in `/design` (Part A) I made myself, before any code.

## One case where the AI was wrong or produced something ugly

The README that AI generated for SIS1 had a **wrong and ugly "Current Folder Structure"**. It was drawn with `+--` and `|` characters, so it was hard to read on GitHub, and it only showed `MainActivity.kt`. After I added `Task.kt`, `SampleData.kt` and `Spacing.kt`, the README no longer matched the real project. I noticed it when I compared the README with the Project view in Android Studio. I asked AI to redraw it as a proper tree, then checked every file and folder against Android Studio myself.

A second thing I checked: the Android Studio template has `dynamicColor = true` in `Theme.kt`. With that, on Android 12+ phones the app takes colors from the wallpaper and **ignores my own color scheme**, so the "change the primary color in one place" self-test would fail. I turned dynamic color off.

## What did I change or write by hand?

- The sketches and the labels on them (`/design`).
- The `Task` data class, the sample tasks and categories (`SampleData.kt`), and the first version of the `Spacing` object.
- I read every file and checked that colors only come from `Color.kt`, font sizes only from `Type.kt` and spacing only from `Spacing.kt`.
- I ran the app in light and dark mode and took the screenshots myself.

---

# SIS 4: MVVM refactor

## Which AI tools did I use, and for what?

- **Claude** (claude.ai): to draw the architecture diagram from my plan, to write the Repository, ViewModels, Routes and unit tests, to update the README and to make the commits.
- **Android Studio**: Logcat (to check the rotation logs), the Preview panel (to check the 4 states) and the test runner.

## One place where AI put logic in the wrong layer, and how I moved it

In my SIS3 code (which AI wrote), **filtering was inside a composable**. `TaskListScreen` had this line:

```kotlin
val visibleTasks = if (selectedCategory == ALL) tasks else tasks.filter { it.category == selectedCategory }
```

The data was in the wrong layer too: the list of tasks was `remember { mutableStateListOf<Task>() }` inside `AppNavigation`, and adding/deleting a task also happened there. So the "waiter" was cooking. Because it lived in `remember`, the added tasks were lost when the phone rotated.

How I moved it:
- The task list moved to `TaskRepository` (the only place that owns the data).
- Filtering and search moved to `TaskListViewModel.applyFilters()`. The screen now just shows `uiState.tasks`.
- Add, delete and "mark completed" moved to `AddTaskViewModel.onSaveClick()` and `TaskDetailViewModel`, which call the repository.
- I checked it by searching the `ui/screens/*Screen.kt` files for `filter`, `sorted` and `remember`. Now the screens have none of them.

## One case where the AI was wrong

The first version of the architecture diagram had both arrows between the View and the ViewModel pointing up, so it looked like the events and the state went the same way. Labels like "events go up" were also confusing in a picture where the View is on top. I noticed it when I compared the picture with the lecture slide, and fixed it: events arrow goes from the screen to the ViewModel, state arrow goes from the ViewModel to the screen.

## What did I change or write by hand?

- The plan: which screens get a ViewModel, the UiState fields and the events (`design/04-architecture-plan.md`).
- I ran the app, rotated the emulator and copied the real Logcat output into the README.
- I tested the error state with the ⚠ button and Retry, and checked that search, filter and the Add Task form survive rotation.

---

# SIS 5: REST API (Retrofit)

## Which AI tools did I use, and for what?

- **Claude**: to choose the API (DummyJSON `/todos`), to write the Retrofit classes, `TaskRepositoryImpl`, the domain interface, the Loading / Success / Error state, the fake repository for tests, and to update the README.
- **Android Studio**: Gradle sync, running the app, Logcat (to see the `IOException` when Wi-Fi was off) and the test runner.

## Things I had to check myself

- **The JSON is wrapped in an object.** DummyJSON returns `{ "todos": [...], "total": 254 }`, not a plain list, so `ApiService` must return `TodosResponse`, not `List<TodoDto>`. I opened `https://dummyjson.com/todos` in the browser and compared the keys (`id`, `todo`, `completed`, `userId`) with `TodoDto`.
- **The API does not fit my app 100%.** DummyJSON todos have no description and no category, but my app has category chips. The AI picked the category from `userId`. This is not real data, so I wrote it in the README instead of hiding it.
- **`catch (e: Exception)` also catches `CancellationException`.** When the user presses Retry, the old request is cancelled. Without `catch (e: CancellationException) { throw e }` the old request would show an Error after the new one already started.
- **The old SIS 4 "⚠ simulate error" button** was test code inside the real UI. Now I test errors the real way (Wi-Fi off), so I replaced it with a Refresh button.

## What did I change or write by hand?

- I tested the app with Wi-Fi on and off on the emulator and checked that it does not crash.
- I ran the unit tests in Android Studio.

---

# SIS 6: Dependency Injection with Koin

## Which AI tools did I use, and for what?

- **Claude**: to move all object building into Koin modules (`di/NetworkModule.kt`, `di/AppModule.kt`), write the `StudentTaskApp` Application class, replace the ViewModel factories with `koinViewModel()`, do both bonus tasks (`parametersOf` and the Koin test), update the README and open the `sis6-koin` pull request.
- **Android Studio**: Gradle sync, running the app and the unit tests, Logcat (Koin and OkHttp logs).

## Things I had to check myself

- **The repository must be registered as the interface.** `single { TaskRepositoryImpl(get()) }` would only register the Impl type, and the ViewModels ask for `TaskRepository`, so the app would crash with "No definition found". It must be `single<TaskRepository> { ... }`.
- **ViewModels must be `viewModel { }`, not `single` or `factory`.** With `single` the same ViewModel would be reused for every task detail screen, and with `factory` it would be recreated on rotation.
- **`SavedStateHandle` still works.** `TaskListViewModel` needs it for the search and filter. Koin gives it with `get()` inside `viewModel { }`, so I did not have to change the ViewModel.
- **`verify()` needs to know about types from other modules.** `appModule` uses `ApiService`, which is declared in `networkModule`, so the test lists it in `extraTypes`.

## What did I change or write by hand?

- I ran the app on the branch and checked that Loading, Success and Error (Wi-Fi off) still work exactly as in SIS 5.
- I ran the unit tests, including the new Koin test.

---

# SIS 7: Firebase

## Which AI tools did I use, and for what?

- **Claude**: to write the Firebase code step by step (Koin `firebaseModule`, `AuthRepository` + login screen, Firestore repository with `snapshots()`, `stateIn` in the ViewModel, security rules, `PushService` + notification channel, Analytics events), to update the tests and the README, and to open the `sis7-firebase` pull request.
- **Firebase console** (by hand): creating the project, Email/Password sign-in, Firestore in production mode, publishing the rules, Rules Playground, sending a test push message, DebugView.
- **Android Studio**: building, Logcat (FCM token, errors), running the tests.

## One case where the AI was wrong

The first version did not build: `Unresolved reference 'auth'` in `PushService.kt` and `Unresolved reference 'logEvent'` / `'param'` in `AnalyticsRepositoryImpl.kt`. The AI used the Kotlin shortcuts `Firebase.auth`, `Firebase.analytics` and `logEvent { param(...) }`, but with my Firebase BoM (35.1.0) they were not found, while the Firestore shortcuts worked. I found it in the **Build** panel in Android Studio. The fix was to use the normal Java API that works in every version: `FirebaseAuth.getInstance()`, `FirebaseAnalytics.getInstance(context)` (in Koin with `androidContext()`) and `analytics.logEvent(name, Bundle())`. After that the build still failed inside the Firebase / Play services library files: the newest BoM was built with a newer Kotlin than my project (2.2.10). I changed the BoM to 34.3.0 (2025), which works with my Kotlin version.

## Things I had to check myself

- **`isCompleted` would be saved as `completed`.** Firestore uses Java bean names, so a Kotlin `isXxx` property is saved without "is". That is why the Firestore class `TaskDocument` uses `done`, and the domain `Task` (without Firebase annotations) keeps `isCompleted`.
- **`WeakPasswordException` must be checked before `InvalidCredentialsException`.** It is a subclass, so in the other order a weak password would show "Wrong email or password".
- **Task ids changed from `Int` to `String`.** Firestore document ids are strings, so the navigation argument, `parametersOf(taskId)` and the Koin test had to change too.
- **The list needed a new way to Retry.** With `stateIn` there is no `loadTasks()` to call again, so Retry increases a counter and `flatMapLatest` subscribes to Firestore again.
- **`google-services.json` is not committed.** It belongs to my own Firebase project, so I added it to `.gitignore` and wrote in the README how to create it.

## What did I change or write by hand?

- All Firebase console work and the tests from the README (wrong password, live update from the console, Rules Playground, test push in background and foreground, DebugView).

---

# Final project

## Which AI tools did I use, and for what?

- **Claude**: after my teacher said at the SIS 7 defense that the design needed a lot of work and the app needed more features, I gave Claude the grading grid from the final project PDF and a list of features and design changes I wanted. Claude rewrote the design system, added Room, DataStore and WorkManager, wrote the new screens (Home, Tasks, Calendar, Progress, Task details, Add/Edit, Settings, Ideas), the use cases, the unit tests and this README, and made the commits. Where my wish list and the teacher's requirements disagreed, the teacher's requirements won (for example the list said "no Firebase", but the course requires Firebase Auth and Firestore, so they stayed).
- **Android Studio**: building, running on the emulator, the unit test runner, the Preview panel.

## Cases where the AI was wrong or had to be corrected

- **Compiler warnings.** The first build worked but had 12 warnings: `@StringRes val messageRes: Int` in constructors. With Kotlin 2.2 the annotation target of such a parameter is unclear (parameter or property). It was changed to `@param:StringRes`, and the next build had no warnings.
- **The Room schema file was missing from Git.** Room (with `exportSchema = true`) writes `app/schemas/.../1.json` during the build. It only appeared after the first build on my PC, so it was committed afterwards. Because the file already existed on my PC, Android Studio refused to pull ("Untracked files prevent merge"), and the local copy had to be removed first.
- **Two sections, one key.** On Home the same task can be in "Today" and in "High priority". `LazyColumn` crashes when two items have the same key, so the keys got a prefix (`today_<id>`, `high_<id>`).
- **Back button pressed twice.** A fast double tap on Back could pop two screens. Now `popBackStack()` runs only when the current screen is fully shown (`Lifecycle.State.RESUMED`).
- **Bottom navigation `popUpTo`.** The usual example uses `popUpTo(startDestination)`, but my start destination is Login, which is removed from the back stack after sign-in. That would make the back stack grow on every tab tap, so the tabs pop up to Home instead.

## Things I had to check myself

- **Old tasks still work.** Tasks saved in SIS 7 had other categories ("exam", "project", "reading") and no priority. `TaskCategory.fromStored()` maps them, so the old Firestore data is shown and not lost.
- **The notification permission.** On my emulator it was already allowed from SIS 7, so the reminder switch turned on immediately. To test "Deny", the app must be uninstalled first (or the permission removed in the phone settings).
- **Statistics with an empty list** must not divide by zero (there is a unit test for that).

## What did I change or write by hand?

- The list of features and design ideas, and the decision which ones to keep.
- Building and running the app on the emulator, checking every screen in light and dark theme, and running the unit tests (21 passed).
- The screenshots and the demo video.
