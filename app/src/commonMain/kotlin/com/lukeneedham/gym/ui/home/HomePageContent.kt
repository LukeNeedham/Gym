package com.lukeneedham.gym.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.gym.domain.DayColor
import com.lukeneedham.gym.generated.resources.Res
import com.lukeneedham.gym.generated.resources.home_history
import com.lukeneedham.gym.generated.resources.home_no_days
import com.lukeneedham.gym.generated.resources.home_plan
import com.lukeneedham.gym.generated.resources.home_progress
import com.lukeneedham.gym.generated.resources.home_settings
import com.lukeneedham.gym.generated.resources.home_start_title
import com.lukeneedham.gym.generated.resources.home_title
import com.lukeneedham.gym.ui.components.AppButton
import com.lukeneedham.gym.ui.components.AppButtonStyle
import com.lukeneedham.gym.ui.components.AppText
import com.lukeneedham.gym.ui.components.DayCard
import com.lukeneedham.gym.ui.components.DaySummary
import com.lukeneedham.gym.ui.components.PageContainer
import com.lukeneedham.gym.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/** All of the page's UI. `internal`: the screenshots of the app use it too. */
@Composable
internal fun HomePageContent(
    state: HomeUiState,
    onStartWorkout: (dayId: Long) -> Unit,
    onOpenHistory: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenPlan: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    PageContainer {
        AppText(text = stringResource(Res.string.home_title), fontSize = 32.sp, fontWeight = FontWeight.Bold)
        AppText(text = stringResource(Res.string.home_start_title), fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        if (state.days.isEmpty()) {
            AppText(text = stringResource(Res.string.home_no_days), fontSize = 16.sp)
        }
        state.days.forEach { day ->
            DayCard(day = day, onClick = { onStartWorkout(day.id) })
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AppButton(
                text = stringResource(Res.string.home_history),
                onClick = onOpenHistory,
                modifier = Modifier.weight(1f),
                style = AppButtonStyle.Secondary,
            )
            AppButton(
                text = stringResource(Res.string.home_progress),
                onClick = onOpenProgress,
                modifier = Modifier.weight(1f),
                style = AppButtonStyle.Secondary,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AppButton(
                text = stringResource(Res.string.home_plan),
                onClick = onOpenPlan,
                modifier = Modifier.weight(1f),
                style = AppButtonStyle.Secondary,
            )
            AppButton(
                text = stringResource(Res.string.home_settings),
                onClick = onOpenSettings,
                modifier = Modifier.weight(1f),
                style = AppButtonStyle.Secondary,
            )
        }
    }
}

@Preview
@Composable
private fun Preview() {
    val state = HomeUiState(
        days = listOf(
            DaySummary(id = 1, name = "Push day", color = DayColor.Red, exerciseCount = 5),
            DaySummary(id = 2, name = "Pull day", color = DayColor.Blue, exerciseCount = 4),
        ),
    )
    AppTheme {
        HomePageContent(state, onStartWorkout = {}, onOpenHistory = {}, onOpenProgress = {}, onOpenPlan = {}, onOpenSettings = {})
    }
}
