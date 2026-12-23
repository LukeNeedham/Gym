package com.lukeneedham.gym.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import com.lukeneedham.gym.domain.DayColor
import com.lukeneedham.gym.generated.resources.Res
import com.lukeneedham.gym.generated.resources.home_settings
import com.lukeneedham.gym.generated.resources.home_title
import com.lukeneedham.gym.ui.calendar.CalendarSection
import com.lukeneedham.gym.ui.calendar.CalendarSelection
import com.lukeneedham.gym.ui.calendar.CalendarStateBuilder
import com.lukeneedham.gym.ui.components.AppIconButton
import com.lukeneedham.gym.ui.components.AppIcons
import com.lukeneedham.gym.ui.components.DaySummary
import com.lukeneedham.gym.ui.components.PageHeader
import com.lukeneedham.gym.ui.progress.ProgressMetric
import com.lukeneedham.gym.ui.progress.ProgressSection
import com.lukeneedham.gym.ui.progress.ProgressState
import com.lukeneedham.gym.ui.theme.AppTheme
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/** Where each part is in the list of the page, for the buttons that jump to it. */
private const val tabsIndex = 1
private const val workoutsIndex = 2
private const val progressIndex = 3
private const val historyIndex = 4

/** The space between two items of the page's list. */
private val itemGap = 16.dp

/** The space from the bottom of a section to the top of the next one, and under the last one. */
private val sectionGap = 100.dp

/**
 * All of the page's UI: one list with the workouts, the progress and the history. `internal`: the screenshots of the app use it too.
 * A workout is started from the sheet at the bottom of the app, not from here.
 */
@Composable
internal fun HomePageContent(
    state: HomeUiState,
    onOpenSettings: () -> Unit,
    onOpenWorkout: (dayId: Long) -> Unit,
    onNewWorkout: () -> Unit,
    onExerciseSelected: (String) -> Unit,
    onMetricSelected: (ProgressMetric) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onDayClick: (dayOfMonth: Int) -> Unit,
    onDeleteWorkout: (workoutId: Long) -> Unit,
) {
    val colors = AppTheme.current.colors
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var tabsHeight by remember { mutableIntStateOf(0) }

    // A section is scrolled to just under the pinned buttons, not behind them
    fun jumpTo(index: Int) {
        scope.launch { listState.animateScrollToItem(index, scrollOffset = -tabsHeight) }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize().background(colors.background).safeDrawingPadding(),
        contentPadding = PaddingValues(start = 12.dp, top = 8.dp, end = 12.dp, bottom = sectionGap),
        verticalArrangement = Arrangement.spacedBy(itemGap),
    ) {
        item {
            PageHeader(
                title = stringResource(Res.string.home_title),
                actions = {
                    AppIconButton(
                        icon = AppIcons.settings,
                        contentDescription = stringResource(Res.string.home_settings),
                        onClick = onOpenSettings,
                    )
                },
            )
        }
        stickyHeader(key = tabsIndex) {
            SectionTabs(
                onWorkouts = { jumpTo(workoutsIndex) },
                onProgress = { jumpTo(progressIndex) },
                onHistory = { jumpTo(historyIndex) },
                modifier = Modifier.onSizeChanged { tabsHeight = it.height },
            )
        }
        // The gap is under a section and not over the next one, so that jumping to a section puts its title right under the buttons
        item {
            WorkoutsSection(
                workouts = state.days,
                onOpenWorkout = onOpenWorkout,
                onNewWorkout = onNewWorkout,
                modifier = Modifier.padding(bottom = sectionGap - itemGap),
            )
        }
        item {
            ProgressSection(
                state = state.progress,
                onExerciseSelected = onExerciseSelected,
                onMetricSelected = onMetricSelected,
                modifier = Modifier.padding(bottom = sectionGap - itemGap),
            )
        }
        item {
            CalendarSection(
                state = state.calendar,
                onPreviousMonth = onPreviousMonth,
                onNextMonth = onNextMonth,
                onDayClick = onDayClick,
                onDeleteWorkout = onDeleteWorkout,
            )
        }
    }
}

@Preview
@Composable
private fun Preview() {
    val state = HomeUiState(
        days = listOf(
            DaySummary(id = 1, name = "Push", color = DayColor.Red, exerciseCount = 5),
            DaySummary(id = 2, name = "Pull", color = DayColor.Blue, exerciseCount = 4),
        ),
        progress = ProgressState(exercises = emptyList(), selectedExercise = null, metric = ProgressMetric.TopWeight, points = emptyList()),
        calendar = CalendarStateBuilder.build(
            workouts = emptyList(),
            selection = CalendarSelection.of(LocalDate(2026, 12, 16)),
            today = LocalDate(2026, 12, 16),
        ),
    )
    AppTheme {
        HomePageContent(
            state = state,
            onOpenSettings = {},
            onOpenWorkout = {},
            onNewWorkout = {},
            onExerciseSelected = {},
            onMetricSelected = {},
            onPreviousMonth = {},
            onNextMonth = {},
            onDayClick = {},
            onDeleteWorkout = {},
        )
    }
}
