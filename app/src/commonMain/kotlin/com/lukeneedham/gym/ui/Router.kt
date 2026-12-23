package com.lukeneedham.gym.ui

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.lukeneedham.common.ui.CrashesPage
import com.lukeneedham.common.ui.DebugPage
import com.lukeneedham.common.ui.LogsPage
import com.lukeneedham.gym.ui.editday.EditDayPage
import com.lukeneedham.gym.ui.editday.EditDayViewModel
import com.lukeneedham.gym.ui.home.HomePage

/** Calls the page of [route], with the navigation as lambdas. The only place that calls a page. */
@Composable
fun Router(backStack: NavBackStack<NavKey>, route: Route) {
    // The common actions are defined once here, never repeated in each branch
    fun navigateTo(target: Route) { backStack.add(target) }
    fun onBack() { backStack.removeLastOrNull() }

    when (route) { // exhaustive: no `else`
        Route.Home -> HomePage(
            onOpenSettings = { navigateTo(Route.Settings) },
            onOpenWorkout = { dayId -> navigateTo(Route.EditDay(dayId)) },
            onNewWorkout = { navigateTo(Route.EditDay(EditDayViewModel.newDayId)) },
        )

        is Route.EditDay -> EditDayPage(dayId = route.dayId, onBack = ::onBack)

        Route.Settings -> SettingsPage(onBack = ::onBack, onOpenDebug = { navigateTo(Route.Debug) })

        Route.Debug -> DebugPage(
            onBack = ::onBack,
            onOpenLogs = { navigateTo(Route.Logs) },
            onOpenCrashes = { navigateTo(Route.Crashes) },
        )

        Route.Logs -> LogsPage(onBack = ::onBack)

        Route.Crashes -> CrashesPage(onBack = ::onBack)
    }
}
