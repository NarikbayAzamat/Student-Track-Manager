package com.example.studenttaskmanager.presentation.theme

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// One spacing scale for the whole app (gaps and paddings), plus a few fixed sizes.
object Spacing {
    val extraSmall: Dp = 4.dp
    val small: Dp = 8.dp
    val medium: Dp = 16.dp
    val large: Dp = 24.dp
    val extraLarge: Dp = 32.dp

    // Sizes (not gaps)
    val touchTarget: Dp = 48.dp      // minimum size of anything the user taps
    val iconSmall: Dp = 18.dp
    val icon: Dp = 24.dp
    val avatar: Dp = 40.dp
    val imageSize: Dp = 96.dp        // picture in the empty state
    val progressRing: Dp = 120.dp    // circular progress on Home / Progress
    val chartHeight: Dp = 140.dp     // weekly bar chart
    val calendarCell: Dp = 44.dp
    val fabSpace: Dp = 88.dp         // space under lists so the FAB does not cover the last card
    val progressStroke: Dp = 10.dp
    val dot: Dp = 6.dp
    val priorityBar: Dp = 4.dp
}
