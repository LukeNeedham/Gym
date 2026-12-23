package com.lukeneedham.gym

import com.lukeneedham.gym.domain.CompletedWorkout
import com.lukeneedham.gym.domain.DayColor
import com.lukeneedham.gym.ui.calendar.CalendarSelection
import com.lukeneedham.gym.ui.calendar.CalendarStateBuilder
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CalendarStateBuilderTest {

    private val today = LocalDate(2026, 12, 23)

    private fun workout(date: LocalDate) = CompletedWorkout(id = 1, dayName = "Push", color = DayColor.Red, date = date, sets = emptyList())

    @Test
    fun `with no workout only the current month is shown`() {
        val state = CalendarStateBuilder.build(emptyList(), CalendarSelection.of(today), today)

        assertFalse(state.canGoPrevious)
        assertFalse(state.canGoNext)
    }

    @Test
    fun `goes back as far as the month of the first workout`() {
        val workouts = listOf(workout(LocalDate(2026, 10, 30)))

        val current = CalendarStateBuilder.build(workouts, CalendarSelection.of(today), today)
        val first = CalendarStateBuilder.build(workouts, CalendarSelection.of(LocalDate(2026, 10, 1)), today)

        assertTrue(current.canGoPrevious)
        assertFalse(current.canGoNext)
        assertFalse(first.canGoPrevious)
        assertTrue(first.canGoNext)
    }

    @Test
    fun `a month before the first workout is moved to it`() {
        val workouts = listOf(workout(LocalDate(2026, 11, 5)))

        val state = CalendarStateBuilder.build(workouts, CalendarSelection.of(LocalDate(2026, 9, 1)), today)

        assertEquals(LocalDate(2026, 11, 1), state.selection.month)
    }
}
