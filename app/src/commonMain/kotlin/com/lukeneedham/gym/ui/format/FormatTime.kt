package com.lukeneedham.gym.ui.format

import kotlinx.datetime.LocalTime

/** A time of day as `18:45`, with the hour and the minute always on two digits. */
fun LocalTime.formatHourMinute(): String = "${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}"
