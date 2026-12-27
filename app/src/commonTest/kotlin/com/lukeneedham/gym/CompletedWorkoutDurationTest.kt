package com.lukeneedham.gym

import com.lukeneedham.gym.domain.CompletedWorkout
import com.lukeneedham.gym.domain.DayColor
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.minutes
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

class CompletedWorkoutDurationTest {

    private fun workout(started: LocalTime?, completed: LocalTime?) = CompletedWorkout(
        id = 1,
        dayName = "Push",
        color = DayColor.Red,
        date = LocalDate(2026, 12, 22),
        sets = emptyList(),
        startedTime = started,
        completedTime = completed,
    )

    @Test
    fun durationIsTheTimeBetweenStartAndEnd() {
        assertEquals(65.minutes, workout(LocalTime(17, 40), LocalTime(18, 45)).duration)
    }

    @Test
    fun durationWrapsPastMidnight() {
        assertEquals(30.minutes, workout(LocalTime(23, 50), LocalTime(0, 20)).duration)
    }

    @Test
    fun durationIsNullWhenATimeIsMissing() {
        assertNull(workout(null, LocalTime(18, 45)).duration)
        assertNull(workout(LocalTime(17, 40), null).duration)
    }
}
