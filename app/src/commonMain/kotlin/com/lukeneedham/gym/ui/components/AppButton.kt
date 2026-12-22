package com.lukeneedham.gym.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.gym.ui.theme.AppTheme
import org.jetbrains.compose.ui.tooling.preview.Preview

enum class AppButtonStyle { Primary, Secondary, Danger }

/** A button at least 48dp high. */
@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: AppButtonStyle = AppButtonStyle.Primary,
    enabled: Boolean = true,
) {
    val colors = AppTheme.current.colors
    val shape = RoundedCornerShape(percent = 50)
    val background: Color
    val content: Color
    val outline: Color
    when (style) {
        AppButtonStyle.Primary -> {
            background = colors.accent.background
            content = colors.accent.text
            outline = colors.accent.background
        }
        AppButtonStyle.Secondary -> {
            background = colors.accent.container
            content = colors.accent.containerText
            outline = colors.accent.container
        }
        AppButtonStyle.Danger -> {
            background = Color.Transparent
            content = colors.status.failed
            outline = colors.status.failed
        }
    }
    Box(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.4f)
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(background)
            .border(1.dp, outline, shape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        AppText(text = text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = content, textAlign = TextAlign.Center)
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme { AppButton(text = "Save set", onClick = {}) }
}
