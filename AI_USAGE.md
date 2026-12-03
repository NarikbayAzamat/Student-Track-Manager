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
