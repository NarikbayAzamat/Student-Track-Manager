package com.example.studenttaskmanager.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.example.studenttaskmanager.R
import com.example.studenttaskmanager.presentation.theme.Spacing
import com.example.studenttaskmanager.presentation.theme.StudentTaskManagerTheme
import com.example.studenttaskmanager.presentation.theme.extendedColors
import kotlin.math.roundToInt

// Animated circular progress with the percentage in the middle
@Composable
fun ProgressRing(
    progress: Float,                 // 0.0 .. 1.0
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 800),
        label = "progress"
    )
    Box(contentAlignment = Alignment.Center, modifier = modifier.size(Spacing.progressRing)) {
        CircularProgressIndicator(
            progress = { animatedProgress },
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            strokeWidth = Spacing.progressStroke,
            strokeCap = StrokeCap.Round,
            modifier = Modifier.size(Spacing.progressRing)
        )
        Text(
            text = stringResource(R.string.percent_value, (animatedProgress * 100).roundToInt()),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

// Card with the ring on the left and a title + text on the right (Home "Today's progress")
@Composable
fun ProgressCard(
    title: String,
    message: String,
    progress: Float,
    modifier: Modifier = Modifier
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.medium),
            modifier = Modifier.padding(Spacing.medium)
        ) {
            ProgressRing(progress = progress)
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.extraSmall), modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

// A label, a count and an animated horizontal bar (category / priority distribution)
@Composable
fun DistributionBar(
    label: String,
    count: Int,
    fraction: Float,
    color: Color,
    modifier: Modifier = Modifier
) {
    val animatedFraction by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 800),
        label = "fraction"
    )
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.extraSmall), modifier = modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(Spacing.small).background(color, MaterialTheme.shapes.extraSmall))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = Spacing.small)
            )
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        LinearProgressIndicator(
            progress = { animatedFraction },
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            strokeCap = StrokeCap.Round,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ProgressCardPreview() {
    StudentTaskManagerTheme {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.medium), modifier = Modifier.padding(Spacing.medium)) {
            ProgressCard(title = "Today's progress", message = "2 of 3 tasks done. Keep going!", progress = 0.66f)
            DistributionBar(label = "Exams", count = 4, fraction = 0.4f, color = MaterialTheme.extendedColors.categoryExams)
        }
    }
}

@Preview(showBackground = true, name = "Dark")
@Composable
private fun ProgressCardDarkPreview() {
    StudentTaskManagerTheme(darkTheme = true) {
        Column(
            verticalArrangement = Arrangement.spacedBy(Spacing.medium),
            modifier = Modifier.background(MaterialTheme.colorScheme.background).padding(Spacing.medium)
        ) {
            ProgressCard(title = "Today's progress", message = "No tasks for today", progress = 0f)
            DistributionBar(label = "High", count = 2, fraction = 0.25f, color = MaterialTheme.extendedColors.priorityHigh)
        }
    }
}
