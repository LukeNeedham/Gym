package com.lukeneedham.gym.ui.theme

import androidx.compose.ui.graphics.Color

internal val DarkColors = AppThemeValues.Colors(
    background = Color(0xFF121214),
    card = Color(0xFF1F1F24),
    border = Color(0xFF8E8E98),
    text = Color(0xFFE4E1E6),
    accent = AppThemeValues.Colors.Accent(
        background = Color(0xFFBAC3FF),
        text = Color(0xFF1B2278),
    ),
    status = AppThemeValues.Colors.Status(
        failed = Color(0xFFF2B8B5),
        warning = Color(0xFFE6C34A),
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
