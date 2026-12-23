package com.lukeneedham.gym.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.lukeneedham.gym.generated.resources.Res
import com.lukeneedham.gym.generated.resources.home_new_workout
import com.lukeneedham.gym.generated.resources.home_new_workout_subtitle
import com.lukeneedham.gym.ui.components.WorkoutCard
import com.lukeneedham.gym.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/** The last entry of the workouts: looks like them, in grey, and sets up a new one. */
@Composable
fun NewWorkoutCard(onClick: () -> Unit, modifier: Modifier = Modifier) {
    WorkoutCard(
        title = stringResource(Res.string.home_new_workout),
        subtitle = stringResource(Res.string.home_new_workout_subtitle),
        stripColor = AppTheme.current.colors.newWorkout,
        onClick = onClick,
        modifier = modifier,
    )
}

@Preview
@Composable
private fun Preview() {
    AppTheme { NewWorkoutCard(onClick = {}) }
}
