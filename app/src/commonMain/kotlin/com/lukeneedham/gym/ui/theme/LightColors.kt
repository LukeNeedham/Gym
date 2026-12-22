package com.lukeneedham.gym.ui.theme

import androidx.compose.ui.graphics.Color

internal val LightColors = AppThemeValues.Colors(
    background = Color(0xFFFFFFFF),
    card = Color(0xFFEEEEF3),
    border = Color(0xFF8A8A94),
    text = Color(0xFF1B1B1F),
    accent = AppThemeValues.Colors.Accent(
        background = Color(0xFF3F51B5),
        text = Color(0xFFFFFFFF),
    ),
    status = AppThemeValues.Colors.Status(
        failed = Color(0xFFB3261E),
        warning = Color(0xFF8D6E00),
    ),
    day = AppThemeValues.Colors.Day(
        red = Color(0xFFEF5350),
        orange = Color(0xFFFB8C00),
        yellow = Color(0xFFFDD835),
        green = Color(0xFF66BB6A),
        teal = Color(0xFF26A69A),
        blue = Color(0xFF42A5F5),
        purple = Color(0xFFAB47BC),
        pink = Color(0xFFEC407A),
        text = Color(0xFF111111),
    ),
)
