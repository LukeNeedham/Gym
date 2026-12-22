package com.lukeneedham.gym.domain

import kotlinx.datetime.LocalDate

/** Today's date. ViewModels ask for it (composables never read the clock), and tests replace it. */
interface DateProvider {
    fun today(): LocalDate
}
