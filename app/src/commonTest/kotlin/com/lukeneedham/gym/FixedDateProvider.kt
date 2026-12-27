package com.lukeneedham.gym

import com.lukeneedham.gym.domain.DateProvider
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

class FixedDateProvider(private val date: LocalDate, private val time: LocalTime = LocalTime(9, 30)) : DateProvider {
    override fun today(): LocalDate = date
    override fun now(): LocalTime = time
}
