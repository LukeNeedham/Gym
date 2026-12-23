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
import com.lukeneedham.gym.generated.resources.Res
import com.lukeneedham.gym.generated.resources.home_history
import com.lukeneedham.gym.generated.resources.home_progress
import com.lukeneedham.gym.generated.resources.home_workouts
import com.lukeneedham.gym.ui.components.AppIcon
import com.lukeneedham.gym.ui.components.AppIcons
import com.lukeneedham.gym.ui.components.AppText
import com.lukeneedham.gym.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/** The buttons that jump to each section of the home page. They stay at the top once scrolled past, so they cover what is under them. */
@Composable
fun SectionTabs(
    onWorkouts: () -> Unit,
    onProgress: () -> Unit,
    onHistory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth().background(AppTheme.current.colors.background).padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        NavigationTile(
            icon = AppIcons.plan,
            text = stringResource(Res.string.home_workouts),
            onClick = onWorkouts,
            modifier = Modifier.weight(1f),
        )
        NavigationTile(
            icon = AppIcons.progress,
            text = stringResource(Res.string.home_progress),
            onClick = onProgress,
            modifier = Modifier.weight(1f),
        )
        NavigationTile(
            icon = AppIcons.history,
            text = stringResource(Res.string.home_history),
            onClick = onHistory,
            modifier = Modifier.weight(1f),
        )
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
    AppTheme { SectionTabs(onWorkouts = {}, onProgress = {}, onHistory = {}) }
}
