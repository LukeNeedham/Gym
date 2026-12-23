package com.lukeneedham.gym.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import com.lukeneedham.gym.domain.DayColor

/**
 * The colours of the workout sheet while a workout is shown: all derived from the colour of that workout, mixed towards white or
 * black for surfaces and text. The status colours stay as they are (deleting is always red), as does the white progress ring.
 */
object WorkoutColors {

    fun derive(base: AppThemeValues.Colors, workout: DayColor): AppThemeValues.Colors {
        val color = workout.toColor(base.day)
        val isDark = base.background.luminance() < 0.5f
        // What surfaces are mixed from, and what text is mixed towards
        val paper = if (isDark) base.background else Color.White
        val ink = if (isDark) Color.White else Color.Black
        fun surface(light: Float, dark: Float) = lerp(paper, color, if (isDark) dark else light)
        fun text(light: Float, dark: Float) = lerp(color, ink, if (isDark) dark else light)

        val primary = text(light = 0.8f, dark = 0.85f)
        return base.copy(
            background = surface(light = 0.08f, dark = 0.08f),
            card = surface(light = 0.07f, dark = 0.28f),
            border = surface(light = 0.55f, dark = 0.5f),
            text = AppThemeValues.Colors.Text(primary = primary, secondary = text(light = 0.55f, dark = 0.55f)),
            accent = AppThemeValues.Colors.Accent(
                background = color,
                text = base.day.text,
                container = surface(light = 0.4f, dark = 0.4f),
                containerText = primary,
            ),
            sheet = AppThemeValues.Colors.Sheet(
                background = surface(light = 0.18f, dark = 0.18f),
                handle = text(light = 0.3f, dark = 0.3f),
            ),
        )
    }
}
