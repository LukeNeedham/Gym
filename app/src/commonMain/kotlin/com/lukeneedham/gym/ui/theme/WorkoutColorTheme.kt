package com.lukeneedham.gym.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.lukeneedham.gym.domain.DayColor
import org.jetbrains.compose.ui.tooling.preview.Preview

/** Draws its [content] in the colours of the [workout] (see [WorkoutColors]), or in the app's own when there is none. */
@Composable
fun WorkoutColorTheme(workout: DayColor?, content: @Composable () -> Unit) {
    val theme = AppTheme.current
    val colors = workout?.let { WorkoutColors.derive(theme.colors, it) } ?: theme.colors
    val selection = if (workout == null) {
        LocalTextSelectionColors.current
    } else {
        TextSelectionColors(handleColor = colors.accent.background, backgroundColor = colors.accent.container)
    }
    CompositionLocalProvider(
        LocalAppTheme provides theme.copy(colors = colors),
        LocalTextSelectionColors provides selection,
        content = content,
    )
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        WorkoutColorTheme(DayColor.Blue) {
            val colors = AppTheme.current.colors
            BasicText(
                text = "Pull",
                style = TextStyle(color = colors.text.primary),
                modifier = Modifier.background(colors.sheet.background).padding(16.dp),
            )
        }
    }
}
