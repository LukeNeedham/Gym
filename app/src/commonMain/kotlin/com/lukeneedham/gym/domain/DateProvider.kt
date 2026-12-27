package com.lukeneedham.gym.domain

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

/** Today's date. ViewModels ask for it (composables never read the clock), and tests replace it. */
interface DateProvider {
    fun today(): LocalDate

    /** The time of day now, to the minute. */
    fun now(): LocalTime
}
