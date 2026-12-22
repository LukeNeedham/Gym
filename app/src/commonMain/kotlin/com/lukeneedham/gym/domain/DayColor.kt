package com.lukeneedham.gym.domain

import kotlinx.serialization.Serializable

/** The colour a day of the plan has in the calendar: push day, pull day and so on. The theme decides the actual colour. */
@Serializable
enum class DayColor {
    Red,
    Orange,
    Yellow,
    Green,
    Teal,
    Blue,
    Purple,
    Pink,
}
