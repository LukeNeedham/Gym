package com.lukeneedham.gym.ui.theme

import androidx.compose.ui.graphics.Color

internal val DarkColors = AppThemeValues.Colors(
    background = Color(0xFF121318),
    card = Color(0xFF1F1F25),
    border = Color(0xFF46464F),
    text = AppThemeValues.Colors.Text(
        primary = Color(0xFFE4E1E9),
        secondary = Color(0xFFC7C5D0),
    ),
    accent = AppThemeValues.Colors.Accent(
        background = Color(0xFFBAC3FF),
        text = Color(0xFF08218A),
        container = Color(0xFF293CA0),
        containerText = Color(0xFFDEE0FF),
    ),
    sheet = AppThemeValues.Colors.Sheet(
        background = Color(0xFF2A2A31),
        handle = Color(0xFF918F9A),
    ),
    status = AppThemeValues.Colors.Status(
        failed = Color(0xFFFFB4AB),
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
    progressRing = Color(0xFFFFFFFF),
    arrowRing = Color(0xFFFFFFFF),
    newWorkout = Color(0xFFC4C4CA),
)
