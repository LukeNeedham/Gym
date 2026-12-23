package com.lukeneedham.gym.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.lukeneedham.common.ui.ProvideDebugSettings
import com.lukeneedham.gym.ui.theme.AppTheme
import com.lukeneedham.gym.ui.theme.toDebugTheme
import com.lukeneedham.gym.ui.workout.WorkoutSheet
import com.lukeneedham.gym.ui.workout.workoutSheetPeekHeight

/** The one composable `MainActivity` calls: everything the UI sits in, then the navigation, with the workout sheet over it. */
@Composable
fun Root() {
    AppTheme {
        ProvideDebugSettings(theme = AppTheme.current.toDebugTheme()) {
            // The tab of the workout sheet is always at the bottom: the pages end above it, and need no navigation bar padding of their own
            val tabSpace = PaddingValues(bottom = workoutSheetPeekHeight + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding())
            Box(Modifier.fillMaxSize()) {
                WorkoutSheet {
                    Box(Modifier.fillMaxSize().padding(tabSpace).consumeWindowInsets(tabSpace)) {
                        AppNavigation()
                    }
                }
            }
        }
    }
}
