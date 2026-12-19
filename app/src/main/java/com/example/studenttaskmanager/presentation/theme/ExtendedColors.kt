package com.example.studenttaskmanager.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Colors that Material 3 does not have (success, warning, priorities, categories).
// They are defined once here, for light and dark, and used through MaterialTheme.extendedColors.
@Immutable
data class ExtendedColors(
    val success: Color,
    val warning: Color,
    val priorityLow: Color,
    val priorityMedium: Color,
    val priorityHigh: Color,
    val categoryUniversity: Color,
    val categoryHomework: Color,
    val categoryExams: Color,
    val categoryPersonal: Color,
    val categoryOther: Color
)

val LightExtendedColors = ExtendedColors(
    success = Green500,
    warning = Amber500,
    priorityLow = Sky500,
    priorityMedium = Amber500,
    priorityHigh = Red500,
    categoryUniversity = Indigo500,
    categoryHomework = Violet500,
    categoryExams = Pink500,
    categoryPersonal = Teal500,
    categoryOther = Slate500
)

val DarkExtendedColors = ExtendedColors(
    success = Green400,
    warning = Amber400,
    priorityLow = Sky400,
    priorityMedium = Amber400,
    priorityHigh = Red400,
    categoryUniversity = Indigo400,
    categoryHomework = Violet400,
    categoryExams = Pink400,
    categoryPersonal = Teal400,
    categoryOther = Slate400
)

val LocalExtendedColors = staticCompositionLocalOf { LightExtendedColors }

// Lets screens write MaterialTheme.extendedColors.success, like MaterialTheme.colorScheme.primary
val MaterialTheme.extendedColors: ExtendedColors
    @Composable
    @ReadOnlyComposable
    get() = LocalExtendedColors.current
