package com.lukeneedham.gym.screenshot

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.lukeneedham.gym.domain.DayColor
import com.lukeneedham.gym.ui.components.DaySummary
import com.lukeneedham.gym.ui.plan.PlanPageContent
import com.lukeneedham.gym.ui.plan.PlanUiState
import com.lukeneedham.gym.ui.theme.AppTheme

/** Rendered by CI to docs/screenshots/<position in order.txt>-PlanPage.png. */
@Preview
@Composable
private fun PlanPageScreenshot() {
    val state = PlanUiState(
        days = listOf(
            DaySummary(id = 1, name = "Push day", color = DayColor.Red, exerciseCount = 5),
            DaySummary(id = 2, name = "Pull day", color = DayColor.Blue, exerciseCount = 5),
        ),
        newDayName = "",
    )
    AppTheme { PlanPageContent(state, onBack = {}, onOpenDay = {}, onNewDayNameChange = {}, onAddDay = {}) }
}
