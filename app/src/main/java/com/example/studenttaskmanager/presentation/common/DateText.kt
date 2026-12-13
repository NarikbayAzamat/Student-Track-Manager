package com.example.studenttaskmanager.presentation.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.studenttaskmanager.R
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

// Date and time texts shown on screen, in the phone's language
object DateFormats {
    val shortDate: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMM", Locale.getDefault())
    val fullDate: DateTimeFormatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL)
    val mediumDate: DateTimeFormatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
    val monthYear: DateTimeFormatter = DateTimeFormatter.ofPattern("LLLL yyyy", Locale.getDefault())
    val time: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    val dayOfWeekShort: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE", Locale.getDefault())
}

// "Today", "Tomorrow", "Yesterday" or "12 Dec", plus the time if there is one
@Composable
fun dueDateText(date: LocalDate, time: LocalTime?, today: LocalDate): String {
    val day = when (date) {
        today -> stringResource(R.string.date_today)
        today.plusDays(1) -> stringResource(R.string.date_tomorrow)
        today.minusDays(1) -> stringResource(R.string.date_yesterday)
        else -> date.format(DateFormats.shortDate)
    }
    return if (time == null) day else stringResource(R.string.date_with_time, day, time.format(DateFormats.time))
}
