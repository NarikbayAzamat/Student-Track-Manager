package com.example.studenttaskmanager.presentation.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.example.studenttaskmanager.R
import com.example.studenttaskmanager.presentation.theme.Spacing
import com.example.studenttaskmanager.presentation.theme.StudentTaskManagerTheme
import com.example.studenttaskmanager.presentation.theme.extendedColors

// One number with a label, e.g. "3 / Overdue". Used on Home and Progress.
@Composable
fun StatisticsCard(
    value: String,
    label: String,
    @DrawableRes iconRes: Int,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(Spacing.small),
            modifier = Modifier.padding(Spacing.medium)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(Spacing.avatar)
                    .background(accentColor.copy(alpha = 0.15f), MaterialTheme.shapes.medium)
            ) {
                Icon(painter = painterResource(iconRes), contentDescription = null, tint = accentColor)
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun StatisticsCardPreview() {
    StudentTaskManagerTheme {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.small), modifier = Modifier.padding(Spacing.medium)) {
            StatisticsCard("4", "Due today", R.drawable.ic_today, MaterialTheme.colorScheme.primary, Modifier.weight(1f))
            StatisticsCard("2", "Overdue", R.drawable.ic_warning, MaterialTheme.colorScheme.error, Modifier.weight(1f))
        }
    }
}

@Preview(showBackground = true, name = "Dark")
@Composable
private fun StatisticsCardDarkPreview() {
    StudentTaskManagerTheme(darkTheme = true) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(Spacing.small),
            modifier = Modifier.background(MaterialTheme.colorScheme.background).padding(Spacing.medium)
        ) {
            StatisticsCard("12", "Completed", R.drawable.ic_check_circle, MaterialTheme.extendedColors.success, Modifier.weight(1f))
            StatisticsCard("5", "Pending", R.drawable.ic_schedule, MaterialTheme.extendedColors.warning, Modifier.weight(1f))
        }
    }
}
