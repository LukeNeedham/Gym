package com.lukeneedham.gym.domain

import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.todayIn

class SystemDateProvider : DateProvider {

    @OptIn(ExperimentalTime::class)
    override fun today(): LocalDate = Clock.System.todayIn(TimeZone.currentSystemDefault())

    @OptIn(ExperimentalTime::class)
    override fun now(): LocalTime {
        val time = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).time
        return LocalTime(time.hour, time.minute)
    }
}
