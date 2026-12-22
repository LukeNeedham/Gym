package com.lukeneedham.gym.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    val colors = AppTheme.current.colors
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(colors.card)
            .clickable(role = Role.Button, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier
                .width(10.dp)
                .fillMaxHeight()
                .background(day.color.toColor(colors.day)),
        ) {}
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            AppText(text = day.name, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            AppText(
                text = stringResource(Res.string.day_exercise_count, day.exerciseCount),
                fontSize = 14.sp,
                color = colors.text.secondary,
            )
        }
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme { DayCard(day = DaySummary(id = 1, name = "Push day", color = DayColor.Red, exerciseCount = 5), onClick = {}) }
}
