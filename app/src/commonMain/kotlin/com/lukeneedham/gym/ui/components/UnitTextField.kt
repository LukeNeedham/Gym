package com.lukeneedham.gym.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.gym.ui.theme.AppTheme
import org.jetbrains.compose.ui.tooling.preview.Preview

/** The width of the box, in ems of the typed text: room for four of the widest digits. */
private const val boxEms = 4

private val textSize = 18.sp

/** A one line number field of a fixed width, with its [unit] written right after it. */
@Composable
fun UnitTextField(
    value: String,
    onValueChange: (String) -> Unit,
    unit: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Number,
) {
    val theme = AppTheme.current
    val colors = theme.colors
    val shape = RoundedCornerShape(16.dp)
    val boxWidth = with(LocalDensity.current) { (textSize * boxEms).toDp() }
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = TextStyle(color = colors.text.primary, fontFamily = theme.typefaces.body, fontSize = textSize),
            cursorBrush = SolidColor(colors.text.primary),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            modifier = Modifier
                .width(boxWidth)
                .background(colors.background, shape)
                .border(1.dp, colors.border, shape)
                .semantics { contentDescription = unit },
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier.heightIn(min = 48.dp).padding(horizontal = 12.dp),
                    contentAlignment = Alignment.CenterStart,
                ) { innerTextField() }
            },
        )
        AppText(text = unit, fontSize = 16.sp, color = colors.text.secondary)
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme { UnitTextField(value = "62.5", onValueChange = {}, unit = "kg") }
}
