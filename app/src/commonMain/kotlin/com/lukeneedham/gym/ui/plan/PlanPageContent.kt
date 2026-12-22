package com.lukeneedham.gym.ui.plan

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.unit.sp
import com.lukeneedham.gym.domain.DayColor
import com.lukeneedham.gym.generated.resources.Res
import com.lukeneedham.gym.generated.resources.plan_add_day
import com.lukeneedham.gym.generated.resources.plan_empty
import com.lukeneedham.gym.generated.resources.plan_new_day_label
import com.lukeneedham.gym.generated.resources.plan_title
import com.lukeneedham.gym.ui.components.AppButton
import com.lukeneedham.gym.ui.components.AppText
import com.lukeneedham.gym.ui.components.AppTextField
import com.lukeneedham.gym.ui.components.DayCard
import com.lukeneedham.gym.ui.components.DaySummary
import com.lukeneedham.gym.ui.components.PageContainer
import com.lukeneedham.gym.ui.components.PageHeader
import com.lukeneedham.gym.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/** All of the page's UI. `internal`: the screenshots of the app use it too. */
@Composable
internal fun PlanPageContent(
    state: PlanUiState,
    onBack: () -> Unit,
    onOpenDay: (dayId: Long) -> Unit,
    onNewDayNameChange: (String) -> Unit,
    onAddDay: () -> Unit,
) {
    PageContainer {
        PageHeader(title = stringResource(Res.string.plan_title), onBack = onBack)
        if (state.days.isEmpty()) {
            AppText(text = stringResource(Res.string.plan_empty), fontSize = 16.sp)
        }
        state.days.forEach { day ->
            DayCard(day = day, onClick = { onOpenDay(day.id) })
        }
        AppTextField(
            value = state.newDayName,
            onValueChange = onNewDayNameChange,
            label = stringResource(Res.string.plan_new_day_label),
            modifier = Modifier.fillMaxWidth(),
        )
        AppButton(
            text = stringResource(Res.string.plan_add_day),
            onClick = onAddDay,
            enabled = state.canAddDay,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Preview
@Composable
private fun Preview() {
    val state = PlanUiState(
        days = listOf(
            DaySummary(id = 1, name = "Push day", color = DayColor.Red, exerciseCount = 5),
            DaySummary(id = 2, name = "Pull day", color = DayColor.Blue, exerciseCount = 4),
        ),
        newDayName = "Legs",
    )
    AppTheme { PlanPageContent(state, onBack = {}, onOpenDay = {}, onNewDayNameChange = {}, onAddDay = {}) }
}
