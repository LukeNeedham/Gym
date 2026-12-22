package com.lukeneedham.gym.screenshot

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.lukeneedham.gym.domain.CompletedSet
import com.lukeneedham.gym.domain.CompletedWorkout
import com.lukeneedham.gym.domain.DayColor
import com.lukeneedham.gym.ui.calendar.CalendarDay
import com.lukeneedham.gym.ui.calendar.CalendarPageContent
import com.lukeneedham.gym.ui.calendar.CalendarUiState
import com.lukeneedham.gym.ui.theme.AppTheme
import kotlinx.datetime.LocalDate

/** Rendered by CI to docs/screenshots/<position in order.txt>-CalendarPage.png. */
@Preview
@Composable
private fun CalendarPageScreenshot() {
    val state = CalendarUiState(
        year = 2026,
        monthIndex = 11,
        leadingBlanks = 1,
        days = (1..31).map { day ->
            CalendarDay(
                dayOfMonth = day,
                color = when (day) {
                    1, 8, 15 -> DayColor.Red
                    3, 10, 17 -> DayColor.Blue
                    5, 12, 19 -> DayColor.Green
                    else -> null
                },
                isToday = day == 22,
                isSelected = day == 15,
            )
        },
        selectedDate = LocalDate(2026, 12, 15),
        selectedWorkouts = listOf(
            CompletedWorkout(
                id = 1,
                dayName = "Push day",
                color = DayColor.Red,
                date = LocalDate(2026, 12, 15),
                sets = listOf(
                    CompletedSet("Bench press", 1, 8, 62.5),
                    CompletedSet("Bench press", 2, 8, 62.5),
                    CompletedSet("Bench press", 3, 7, 62.5),
                    CompletedSet("Overhead press", 1, 10, 40.0),
                ),
            ),
        ),
    )
    AppTheme {
        CalendarPageContent(state, onBack = {}, onPreviousMonth = {}, onNextMonth = {}, onDayClick = {}, onDeleteWorkout = {})
    }
}
