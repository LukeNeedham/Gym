package com.lukeneedham.gym.screenshot

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.lukeneedham.gym.domain.DayColor
import com.lukeneedham.gym.ui.components.DaySummary
import com.lukeneedham.gym.ui.home.HomePageContent
import com.lukeneedham.gym.ui.home.HomeUiState
import com.lukeneedham.gym.ui.theme.AppTheme

/** Rendered by CI to docs/screenshots/<position in order.txt>-HomePage.png. */
@Preview
@Composable
private fun HomePageScreenshot() {
    val state = HomeUiState(
        days = listOf(
            DaySummary(id = 1, name = "Push day", color = DayColor.Red, exerciseCount = 5),
            DaySummary(id = 2, name = "Pull day", color = DayColor.Blue, exerciseCount = 5),
            DaySummary(id = 3, name = "Leg day", color = DayColor.Green, exerciseCount = 4),
        ),
    )
    AppTheme {
        HomePageContent(state, onStartWorkout = {}, onOpenHistory = {}, onOpenProgress = {}, onOpenPlan = {}, onOpenSettings = {})
    }
}
