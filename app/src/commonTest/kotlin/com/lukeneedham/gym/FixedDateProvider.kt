package com.lukeneedham.gym

import com.lukeneedham.gym.domain.DateProvider
import kotlinx.datetime.LocalDate

class FixedDateProvider(private val date: LocalDate) : DateProvider {
    override fun today(): LocalDate = date
}
