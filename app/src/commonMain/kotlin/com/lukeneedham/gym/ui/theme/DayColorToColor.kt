package com.lukeneedham.gym.ui.theme

import androidx.compose.ui.graphics.Color
import com.lukeneedham.gym.domain.DayColor

/** The colour of a day in the plan, as the theme draws it. */
fun DayColor.toColor(colors: AppThemeValues.Colors.Day): Color = when (this) {
    DayColor.Red -> colors.red
    DayColor.Orange -> colors.orange
    DayColor.Yellow -> colors.yellow
    DayColor.Green -> colors.green
    DayColor.Teal -> colors.teal
    DayColor.Blue -> colors.blue
    DayColor.Purple -> colors.purple
    DayColor.Pink -> colors.pink
}
