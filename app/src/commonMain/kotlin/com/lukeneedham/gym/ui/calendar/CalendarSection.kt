package com.lukeneedham.gym.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.gym.domain.CompletedSet
import com.lukeneedham.gym.domain.CompletedWorkout
import com.lukeneedham.gym.domain.DayColor
import com.lukeneedham.gym.generated.resources.Res
import com.lukeneedham.gym.generated.resources.calendar_delete_workout
import com.lukeneedham.gym.generated.resources.calendar_next_month
import com.lukeneedham.gym.generated.resources.calendar_no_workouts
import com.lukeneedham.gym.generated.resources.calendar_previous_month
import com.lukeneedham.gym.generated.resources.calendar_selected_date
import com.lukeneedham.gym.generated.resources.calendar_set_reps
import com.lukeneedham.gym.generated.resources.calendar_set_weight
import com.lukeneedham.gym.generated.resources.calendar_title
import com.lukeneedham.gym.generated.resources.month_names
import com.lukeneedham.gym.generated.resources.weekday_letters
import com.lukeneedham.gym.ui.components.AppIconButton
import com.lukeneedham.gym.ui.components.AppIcons
import com.lukeneedham.gym.ui.components.AppText
import com.lukeneedham.gym.ui.format.formatHourMinute
import com.lukeneedham.gym.ui.format.formatWeight
import com.lukeneedham.gym.ui.theme.AppTheme
import com.lukeneedham.gym.ui.theme.toColor
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.tooling.preview.Preview

/** The history: a month with the workouts that were done, and those of the selected day. */
@Composable
fun CalendarSection(
    state: CalendarState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onDayClick: (dayOfMonth: Int) -> Unit,
    onDeleteWorkout: (workoutId: Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val monthNames = stringArrayResource(Res.array.month_names)
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        AppText(text = stringResource(Res.string.calendar_title), fontSize = 27.sp, fontWeight = FontWeight.SemiBold)
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppIconButton(
                icon = AppIcons.chevronLeft,
                contentDescription = stringResource(Res.string.calendar_previous_month),
                onClick = onPreviousMonth,
                modifier = Modifier.border(1.dp, AppTheme.current.colors.arrowRing, CircleShape),
                enabled = state.canGoPrevious,
            )
            AppText(
                text = "${monthNames[state.monthIndex]} ${state.year}",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
            )
            AppIconButton(
                icon = AppIcons.chevronRight,
                contentDescription = stringResource(Res.string.calendar_next_month),
                onClick = onNextMonth,
                modifier = Modifier.border(1.dp, AppTheme.current.colors.arrowRing, CircleShape),
                enabled = state.canGoNext,
            )
        }
        MonthGrid(state = state, onDayClick = onDayClick)
        SelectedDay(state = state, monthNames = monthNames, onDeleteWorkout = onDeleteWorkout)
    }
}

@Composable
private fun MonthGrid(state: CalendarState, onDayClick: (Int) -> Unit) {
    val weekdayLetters = stringArrayResource(Res.array.weekday_letters)
    // Empty cells before the 1st and after the last day, so that every row has seven cells
    val cells: List<CalendarDay?> = List(state.leadingBlanks) { null } + state.days
    val rows = cells.chunked(7)
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row {
            weekdayLetters.forEach { letter ->
                AppText(text = letter, fontSize = 13.sp, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            }
        }
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                for (index in 0 until 7) {
                    val day = row.getOrNull(index)
                    if (day == null) {
                        Box(Modifier.weight(1f).aspectRatio(1f))
                    } else {
                        DayCell(day = day, onClick = { onDayClick(day.dayOfMonth) }, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(day: CalendarDay, onClick: () -> Unit, modifier: Modifier) {
    val colors = AppTheme.current.colors
    val background = day.color?.toColor(colors.day)
    val textColor = if (background != null) colors.day.text else colors.text.primary
    // A width of 0 would draw a hairline, so the ring is always there and is invisible when it should not show
    val ringColor = when {
        day.isSelected -> colors.text.primary
        day.isToday -> colors.border
        else -> Color.Transparent
    }
    val ringWidth = if (day.isSelected) 3.dp else 1.dp
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .background(background ?: colors.card, CircleShape)
            .border(ringWidth, ringColor, CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        AppText(
            text = day.dayOfMonth.toString(),
            fontSize = 14.sp,
            fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Normal,
            color = textColor,
        )
    }
}

@Composable
private fun SelectedDay(state: CalendarState, monthNames: List<String>, onDeleteWorkout: (Long) -> Unit) {
    val date = state.selectedDate
    AppText(
        text = stringResource(
            Res.string.calendar_selected_date,
            date.dayOfMonth,
            monthNames[date.month.ordinal],
            date.year,
        ),
        fontSize = 18.sp,
        fontWeight = FontWeight.SemiBold,
    )
    if (state.selectedWorkouts.isEmpty()) {
        AppText(text = stringResource(Res.string.calendar_no_workouts), fontSize = 16.sp)
    }
    // The workout that is asked about, kept by its id so that the question closes when the workout is gone
    var askedAbout by remember { mutableStateOf<Long?>(null) }
    state.selectedWorkouts.forEach { workout ->
        WorkoutDetails(workout = workout, onDelete = { askedAbout = workout.id })
        if (askedAbout == workout.id) {
            DeleteWorkoutDialog(
                workoutName = workout.dayName,
                onCancel = { askedAbout = null },
                onConfirm = {
                    askedAbout = null
                    onDeleteWorkout(workout.id)
                },
            )
        }
    }
}

@Composable
private fun WorkoutDetails(workout: CompletedWorkout, onDelete: () -> Unit) {
    val colors = AppTheme.current.colors
    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.card, shape)
            .border(1.dp, workout.color.toColor(colors.day), shape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppText(text = workout.dayName, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            val times = workout.timesText()
            if (times != null) {
                AppText(text = times, fontSize = 13.sp, color = colors.text.secondary)
            }
            AppIconButton(
                icon = AppIcons.delete,
                contentDescription = stringResource(Res.string.calendar_delete_workout),
                onClick = onDelete,
                tint = AppTheme.current.colors.text.secondary,
            )
        }
        // A row for each exercise, in the order they were done, with a card for each of its sets
        workout.sets.groupBy { it.exerciseName }.forEach { (exerciseName, sets) ->
            ExerciseSets(exerciseName = exerciseName, sets = sets)
        }
    }
}

/** The start and end time as `18:05 - 18:45`, the end alone when the start was not kept, or null for a workout with neither. */
private fun CompletedWorkout.timesText(): String? {
    val end = completedTime?.formatHourMinute() ?: return null
    val start = startedTime?.formatHourMinute() ?: return end
    return "$start - $end"
}

/** One row of the table of a workout: the name of the exercise, then its sets in order, sharing the rest of the width equally. */
@Composable
private fun ExerciseSets(exerciseName: String, sets: List<CompletedSet>) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        AppText(text = exerciseName, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.width(96.dp))
        Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            sets.forEach { set -> SetCard(set, modifier = Modifier.weight(1f)) }
        }
    }
}

@Composable
private fun SetCard(set: CompletedSet, modifier: Modifier) {
    val colors = AppTheme.current.colors
    val shape = RoundedCornerShape(8.dp)
    Column(
        modifier = modifier
            .background(colors.background, shape)
            .border(1.dp, colors.border, shape)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AppText(text = stringResource(Res.string.calendar_set_reps, set.reps), fontSize = 14.sp)
        if (set.weight != null) {
            AppText(
                text = stringResource(Res.string.calendar_set_weight, formatWeight(set.weight)),
                fontSize = 13.sp,
                color = colors.text.secondary,
            )
        }
    }
}

/** Builds the states of the previews, which differ only in the workouts done on the selected day. */
private object PreviewStates {
    private val date = LocalDate(2026, 12, 16)

    fun withWorkouts(workouts: List<CompletedWorkout>): CalendarState = CalendarState(
        year = 2026,
        monthIndex = 11,
        leadingBlanks = 1,
        days = (1..31).map { day ->
            CalendarDay(
                dayOfMonth = day,
                color = when (day) {
                    2, 9, 16 -> DayColor.Red
                    4, 11, 18 -> DayColor.Blue
                    else -> null
                },
                isToday = day == 22,
                isSelected = day == 16,
            )
        },
        selectedDate = date,
        selectedWorkouts = workouts,
        selection = CalendarSelection(month = LocalDate(2026, 12, 1), selected = date),
        canGoPrevious = true,
        canGoNext = false,
    )

    fun workout(id: Long, dayName: String, color: DayColor, setsPerExercise: List<Pair<String, Int>>): CompletedWorkout =
        CompletedWorkout(
            id = id,
            dayName = dayName,
            color = color,
            date = date,
            startedTime = LocalTime(17, 40),
            completedTime = LocalTime(18, 45),
            sets = setsPerExercise.flatMap { (exercise, count) ->
                (1..count).map { number -> CompletedSet(exercise, number, reps = 12 - number, weight = 20.0 + 2.5 * number) }
            },
        )
}

@Composable
private fun PreviewSection(workouts: List<CompletedWorkout>) {
    AppTheme {
        CalendarSection(
            PreviewStates.withWorkouts(workouts),
            onPreviousMonth = {},
            onNextMonth = {},
            onDayClick = {},
            onDeleteWorkout = {},
        )
    }
}

@Preview
@Composable
private fun Preview() {
    val workout = CompletedWorkout(
        id = 1,
        dayName = "Push",
        color = DayColor.Red,
        date = LocalDate(2026, 12, 16),
        startedTime = LocalTime(8, 20),
        completedTime = LocalTime(9, 5),
        sets = listOf(
            CompletedSet("Bench press", 1, 8, 60.0),
            CompletedSet("Bench press", 2, 8, 60.0),
            CompletedSet("Bench press", 3, 6, 62.5),
            CompletedSet("Push ups", 1, 15, null),
            CompletedSet("Push ups", 2, 12, null),
        ),
    )
    PreviewSection(listOf(workout))
}

@Preview
@Composable
private fun PreviewNoWorkouts() {
    PreviewSection(emptyList())
}

@Preview
@Composable
private fun PreviewSameSetsEverywhere() {
    val exercises = listOf("Bench Press", "Incline Bench Press", "Cross Chest Cable Fly", "Lateral Plate Raise")
    PreviewSection(listOf(PreviewStates.workout(1, "Push Day", DayColor.Red, exercises.map { it to 3 })))
}

@Preview
@Composable
private fun PreviewDifferentSetCounts() {
    PreviewSection(
        listOf(
            PreviewStates.workout(
                1,
                "Pull Day",
                DayColor.Blue,
                listOf("Deadlift" to 1, "Pull Ups" to 2, "Barbell Row" to 3, "Face Pull" to 4, "Bicep Curl" to 5),
            ),
        ),
    )
}

@Preview
@Composable
private fun PreviewManySets() {
    PreviewSection(
        listOf(
            PreviewStates.workout(1, "Endurance", DayColor.Red, listOf("Overhead Plate Extension" to 8, "Squat" to 6)),
        ),
    )
}

@Preview
@Composable
private fun PreviewSingleSets() {
    PreviewSection(listOf(PreviewStates.workout(1, "Quick", DayColor.Blue, listOf("Bench Press" to 1, "Squat" to 1))))
}

@Preview
@Composable
private fun PreviewTwoWorkouts() {
    PreviewSection(
        listOf(
            PreviewStates.workout(1, "Push Day", DayColor.Red, listOf("Bench Press" to 3, "Tricep Rope Pushdown" to 4)),
            PreviewStates.workout(2, "Legs", DayColor.Blue, listOf("Squat" to 5, "Leg Curl" to 2)),
        ),
    )
}
