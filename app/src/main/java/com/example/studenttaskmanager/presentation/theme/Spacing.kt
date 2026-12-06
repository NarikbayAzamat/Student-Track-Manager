package com.example.studenttaskmanager.presentation.theme

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object Spacing {
    // Gaps and paddings: the app only uses these four values
    val extraSmall: Dp = 4.dp
    val small: Dp = 8.dp
    val medium: Dp = 16.dp
    val large: Dp = 24.dp

    // Sizes (not gaps)
    val iconSize: Dp = 40.dp       // category avatar in a task card
    val touchTarget: Dp = 48.dp    // minimum height of buttons
    val imageSize: Dp = 96.dp      // picture in the empty state
    val fabSpace: Dp = 88.dp       // space under the list so the FAB does not cover the last card
}
