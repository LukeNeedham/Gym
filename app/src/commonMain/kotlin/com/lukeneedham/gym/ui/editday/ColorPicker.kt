package com.lukeneedham.gym.ui.editday

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.lukeneedham.gym.domain.DayColor
import com.lukeneedham.gym.generated.resources.Res
import com.lukeneedham.gym.generated.resources.day_color_names
import com.lukeneedham.gym.ui.theme.AppTheme
import com.lukeneedham.gym.ui.theme.toColor
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/** One swatch for each colour a day can have: the selected one has a ring. */
@Composable
internal fun ColorPicker(selected: DayColor, onSelected: (DayColor) -> Unit) {
    val colors = AppTheme.current.colors
    val names = stringArrayResource(Res.array.day_color_names)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        DayColor.entries.chunked(4).forEach { rowColors ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                rowColors.forEach { color ->
                    val ring = if (color == selected) colors.text.primary else colors.border
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(color.toColor(colors.day))
                            .border(if (color == selected) 3.dp else 1.dp, ring, CircleShape)
                            .semantics { contentDescription = names[color.ordinal] }
                            .clickable(role = Role.RadioButton) { onSelected(color) },
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme { ColorPicker(selected = DayColor.Green, onSelected = {}) }
}
