package com.example.studenttaskmanager.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

private val LightColorScheme = lightColorScheme(
    primary = Indigo500,
    onPrimary = White,
    primaryContainer = Indigo100,
    onPrimaryContainer = Indigo900,
    inversePrimary = Indigo300,
    secondary = Violet500,
    onSecondary = White,
    secondaryContainer = Violet100,
    onSecondaryContainer = Violet900,
    tertiary = Sky500,
    onTertiary = White,
    tertiaryContainer = Sky100,
    onTertiaryContainer = Sky900,
    background = Slate50,
    onBackground = Slate900,
    surface = White,
    onSurface = Slate900,
    surfaceVariant = Slate100,
    onSurfaceVariant = Slate500,
    surfaceTint = Indigo500,
    inverseSurface = Slate800,
    inverseOnSurface = Slate100,
    error = Red500,
    onError = White,
    errorContainer = Red100,
    onErrorContainer = Red900,
    outline = Slate300,
    outlineVariant = Slate200,
    surfaceContainerLowest = White,
    surfaceContainerLow = Slate50,
    surfaceContainer = Slate100,
    surfaceContainerHigh = Slate200,
    surfaceContainerHighest = Slate300
)

private val DarkColorScheme = darkColorScheme(
    primary = Indigo400,
    onPrimary = Indigo950,
    primaryContainer = Indigo700,
    onPrimaryContainer = Indigo100,
    inversePrimary = Indigo600,
    secondary = Violet400,
    onSecondary = Violet950,
    secondaryContainer = Violet800,
    onSecondaryContainer = Violet100,
    tertiary = Sky400,
    onTertiary = Sky900,
    tertiaryContainer = Sky800,
    onTertiaryContainer = Sky100,
    background = Slate950,
    onBackground = Slate200,
    surface = Slate900,
    onSurface = Slate100,
    surfaceVariant = Slate800,
    onSurfaceVariant = Slate400,
    surfaceTint = Indigo400,
    inverseSurface = Slate200,
    inverseOnSurface = Slate900,
    error = Red400,
    onError = Red950,
    errorContainer = Red900,
    onErrorContainer = Red100,
    outline = Slate600,
    outlineVariant = Slate700,
    surfaceContainerLowest = Slate950,
    surfaceContainerLow = SlateDarkLow,
    surfaceContainer = Slate800,
    surfaceContainerHigh = SlateDarkHigh,
    surfaceContainerHighest = Slate700
)

// The app theme. darkTheme comes from the user's setting (Light / Dark / System) in DataStore.
// Dynamic color is off on purpose: the app always uses its own indigo colors.
@Composable
fun StudentTaskManagerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalExtendedColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
