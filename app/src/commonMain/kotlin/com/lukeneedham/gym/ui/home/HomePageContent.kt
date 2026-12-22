package com.lukeneedham.gym.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.gym.domain.DayColor
import com.lukeneedham.gym.generated.resources.Res
import com.lukeneedham.gym.generated.resources.home_days_title
import com.lukeneedham.gym.generated.resources.home_history
import com.lukeneedham.gym.generated.resources.home_no_days
import com.lukeneedham.gym.generated.resources.home_plan
import com.lukeneedham.gym.generated.resources.home_progress
import com.lukeneedham.gym.generated.resources.home_settings
import com.lukeneedham.gym.generated.resources.home_start_hint
import com.lukeneedham.gym.generated.resources.home_title
import com.lukeneedham.gym.ui.components.AppIcon
import com.lukeneedham.gym.ui.components.AppIconButton
import com.lukeneedham.gym.ui.components.AppIcons
import com.lukeneedham.gym.ui.components.AppText
import com.lukeneedham.gym.ui.components.DayCard
import com.lukeneedham.gym.ui.components.DaySummary
import com.lukeneedham.gym.ui.components.PageContainer
import com.lukeneedham.gym.ui.components.PageHeader
import com.lukeneedham.gym.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/**
 * All of the page's UI. `internal`: the screenshots of the app use it too. A workout is started from the sheet at the bottom of the
 * app, not from here.
 */
@Composable
internal fun HomePageContent(
    state: HomeUiState,
    onOpenHistory: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenPlan: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val colors = AppTheme.current.colors
    PageContainer {
        PageHeader(
            title = stringResource(Res.string.home_title),
            actions = {
                AppIconButton(
                    icon = AppIcons.settings,
                    contentDescription = stringResource(Res.string.home_settings),
                    onClick = onOpenSettings,
                )
            },
        )
        AppText(
            text = stringResource(Res.string.home_start_hint),
            fontSize = 16.sp,
            color = colors.text.secondary,
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.accent.container, RoundedCornerShape(24.dp))
                .padding(20.dp),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            NavigationTile(
                icon = AppIcons.history,
                text = stringResource(Res.string.home_history),
                onClick = onOpenHistory,
                modifier = Modifier.weight(1f),
            )
            NavigationTile(
                icon = AppIcons.progress,
                text = stringResource(Res.string.home_progress),
                onClick = onOpenProgress,
                modifier = Modifier.weight(1f),
            )
            NavigationTile(
                icon = AppIcons.plan,
                text = stringResource(Res.string.home_plan),
                onClick = onOpenPlan,
                modifier = Modifier.weight(1f),
            )
        }
        AppText(text = stringResource(Res.string.home_days_title), fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        if (state.days.isEmpty()) {
            AppText(text = stringResource(Res.string.home_no_days), fontSize = 16.sp, color = colors.text.secondary)
        }
        state.days.forEach { day ->
            DayCard(day = day, onClick = onOpenPlan)
        }
    }
}

@Composable
private fun NavigationTile(icon: ImageVector, text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = AppTheme.current.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(colors.card)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        AppIcon(icon = icon, contentDescription = null, tint = colors.accent.background)
        AppText(text = text, fontSize = 14.sp, fontWeight = FontWeight.Medium)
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
        HomePageContent(state, onOpenHistory = {}, onOpenProgress = {}, onOpenPlan = {}, onOpenSettings = {})
    }
}
