package com.lukeneedham.gym.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.lukeneedham.gym.domain.DayColor
import com.lukeneedham.gym.generated.resources.Res
import com.lukeneedham.gym.generated.resources.day_exercise_count
import com.lukeneedham.gym.ui.theme.AppTheme
import com.lukeneedham.gym.ui.theme.toColor
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/** A day of the plan: a card with its colour on the left, its name and how many exercises it has. */
@Composable
fun DayCard(day: DaySummary, onClick: () -> Unit, modifier: Modifier = Modifier) {
    WorkoutCard(
        title = day.name,
        subtitle = stringResource(Res.string.day_exercise_count, day.exerciseCount),
        stripColor = day.color.toColor(AppTheme.current.colors.day),
        onClick = onClick,
        modifier = modifier,
    )
}

@Preview
@Composable
private fun Preview() {
    AppTheme { DayCard(day = DaySummary(id = 1, name = "Push", color = DayColor.Red, exerciseCount = 5), onClick = {}) }
}
