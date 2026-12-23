package com.lukeneedham.gym.ui.theme

import androidx.compose.ui.graphics.Color

internal val LightColors = AppThemeValues.Colors(
    background = Color(0xFFFBF8FF),
    card = Color(0xFFEFEDF6),
    border = Color(0xFFC7C5D0),
    text = AppThemeValues.Colors.Text(
        primary = Color(0xFF1B1B21),
        secondary = Color(0xFF5E5E68),
    ),
    accent = AppThemeValues.Colors.Accent(
        background = Color(0xFF4355B9),
        text = Color(0xFFFFFFFF),
        container = Color(0xFFDEE0FF),
        containerText = Color(0xFF00105C),
    ),
    sheet = AppThemeValues.Colors.Sheet(
        background = Color(0xFFE9E7F2),
        handle = Color(0xFF777680),
    ),
    status = AppThemeValues.Colors.Status(
        failed = Color(0xFFBA1A1A),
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
    progressRing = Color(0xFFFFFFFF),
    arrowRing = Color(0xFFFFFFFF),
    newWorkout = Color(0xFFC4C4CA),
)
