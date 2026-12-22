package com.lukeneedham.gym.ui

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/** The destinations of the app, one per page: [Home] is `HomePage`, and so on. */
@Serializable
sealed interface Route : NavKey {
    @Serializable
    data object Home : Route

    /** The days of the plan. */
    @Serializable
    data object Plan : Route

    @Serializable
    data class EditDay(val dayId: Long) : Route

    @Serializable
    data class Workout(val dayId: Long) : Route

    /** The calendar of the workouts that were done. */
    @Serializable
    data object Calendar : Route

    @Serializable
    data object Progress : Route

    @Serializable
    data object Settings : Route

    @Serializable
    data object Debug : Route

    @Serializable
    data object Logs : Route

    @Serializable
    data object Crashes : Route
}
