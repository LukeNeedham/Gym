package com.lukeneedham.gym.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.gym.domain.DayColor
import com.lukeneedham.gym.generated.resources.Res
import com.lukeneedham.gym.generated.resources.home_days_title
import com.lukeneedham.gym.ui.components.AppText
import com.lukeneedham.gym.ui.components.DayCard
import com.lukeneedham.gym.ui.components.DaySummary
import com.lukeneedham.gym.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/** The workouts of the plan, each opening its setup, and the way to add one. */
@Composable
fun WorkoutsSection(
    workouts: List<DaySummary>,
    onOpenWorkout: (dayId: Long) -> Unit,
    onNewWorkout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        AppText(text = stringResource(Res.string.home_days_title), fontSize = 27.sp, fontWeight = FontWeight.SemiBold)
        workouts.forEach { workout ->
            DayCard(day = workout, onClick = { onOpenWorkout(workout.id) })
        }
        NewWorkoutCard(onClick = onNewWorkout)
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        WorkoutsSection(
            workouts = listOf(DaySummary(id = 1, name = "Push", color = DayColor.Red, exerciseCount = 5)),
            onOpenWorkout = {},
            onNewWorkout = {},
        )
    }
}

@Preview
@Composable
private fun PreviewEmpty() {
    AppTheme { WorkoutsSection(workouts = emptyList(), onOpenWorkout = {}, onNewWorkout = {}) }
}

@Preview
@Composable
private fun PreviewSeveral() {
    AppTheme {
        WorkoutsSection(
            workouts = listOf(
                DaySummary(id = 1, name = "Push Day", color = DayColor.Red, exerciseCount = 6),
                DaySummary(id = 2, name = "Pull Day", color = DayColor.Blue, exerciseCount = 5),
                DaySummary(id = 3, name = "Legs", color = DayColor.Red, exerciseCount = 1),
            ),
            onOpenWorkout = {},
            onNewWorkout = {},
        )
    }
}
