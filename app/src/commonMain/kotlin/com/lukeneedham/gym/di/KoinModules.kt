package com.lukeneedham.gym.di

import com.lukeneedham.gym.domain.DateProvider
import com.lukeneedham.gym.domain.SystemDateProvider
import com.lukeneedham.gym.ui.SettingsViewModel
import com.lukeneedham.gym.ui.calendar.CalendarViewModel
import com.lukeneedham.gym.ui.editday.EditDayViewModel
import com.lukeneedham.gym.ui.home.HomeViewModel
import com.lukeneedham.gym.ui.plan.PlanViewModel
import com.lukeneedham.gym.ui.progress.ProgressViewModel
import com.lukeneedham.gym.ui.workout.WorkoutViewModel
import com.lukeneedham.common.DebugKit
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/** All of the app's Koin modules: `App` starts Koin with [modules]. A feature with many bindings gets an object of its own that this one lists. */
object KoinModules {

    private val app = module {
        single<DateProvider> { SystemDateProvider() }
        viewModel { SettingsViewModel(isDebugEnabled = DebugKit.enabled) }
        viewModelOf(::HomeViewModel)
        viewModelOf(::PlanViewModel)
        viewModelOf(::CalendarViewModel)
        viewModelOf(::ProgressViewModel)
        // The pages of one day get the id of the day as a parameter: `koinViewModel(parameters = { parametersOf(dayId) })`
        viewModel { params -> EditDayViewModel(dayId = params.get<Long>(), repository = get()) }
        viewModel { params -> WorkoutViewModel(dayId = params.get<Long>(), repository = get(), dateProvider = get()) }
    }

    val modules: List<Module> = listOf(app)
}
