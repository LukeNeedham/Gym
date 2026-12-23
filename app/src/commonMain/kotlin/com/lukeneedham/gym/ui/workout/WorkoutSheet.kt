package com.lukeneedham.gym.ui.workout

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lukeneedham.gym.ui.theme.AppTheme
import androidx.compose.ui.unit.lerp
import com.lukeneedham.common.debug.scale
import com.lukeneedham.common.ui.LocalAnimationSpeed
import org.koin.compose.viewmodel.koinViewModel

/** How much of the sheet shows at the bottom of every page when it is closed: the pages leave this much room for it. */
val workoutSheetPeekHeight: Dp = 72.dp

private val fullSwipeVelocity = 300f

/**
 * The workout sheet: a tab at the bottom of every page that opens into a full page. Only the container (surface, handle, drag,
 * animation and insets): the tab is [WorkoutPeek] and what it opens to is [WorkoutSheetContent].
 */
@Composable
fun WorkoutSheet(modifier: Modifier = Modifier) {
    val viewModel = koinViewModel<WorkoutSheetViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isExpanded by viewModel.isExpanded.collectAsStateWithLifecycle()

    // Back closes the sheet before anything under it: only while it is open
    SheetBackHandler(enabled = isExpanded) { viewModel.onExpandedChange(false) }

    val progress by animateFloatAsState(targetValue = if (isExpanded) 1f else 0f, animationSpec = tween(durationMillis = LocalAnimationSpeed.current.scale(300)))
    val sheetColors = AppTheme.current.colors.sheet
    val navigationBarHeight = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val height = lerp(workoutSheetPeekHeight + navigationBarHeight, maxHeight, progress)
        val cornerRadius = lerp(28.dp, 0.dp, progress)
        val shape = RoundedCornerShape(topStart = cornerRadius, topEnd = cornerRadius)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(height)
                .shadow(elevation = 8.dp, shape = shape)
                .clip(shape)
                .background(sheetColors.background)
                .padding(top = statusBarHeight * progress),
        ) {
            // The tab: tapping it or swiping it opens the sheet, and tapping or swiping down closes it
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .draggable(
                        state = rememberDraggableState { },
                        orientation = Orientation.Vertical,
                        onDragStopped = { velocity ->
                            if (velocity < -fullSwipeVelocity) viewModel.onExpandedChange(true)
                            if (velocity > fullSwipeVelocity) viewModel.onExpandedChange(false)
                        },
                    )
                    .clickable(role = Role.Button) { viewModel.onExpandedChange(!isExpanded) },
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(top = 8.dp)
                        .width(32.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(sheetColors.handle),
                )
                WorkoutPeek(state = state, isExpanded = isExpanded, modifier = Modifier.height(workoutSheetPeekHeight - 12.dp))
            }
            // Not even laid out while the sheet is closed
            if (progress > 0f) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .alpha(progress)
                        .navigationBarsPadding()
                        .imePadding()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(0.dp),
                ) {
                    WorkoutSheetContent(
                        state = state,
                        onStartDay = viewModel::onStartDay,
                        onPickAnotherDay = viewModel::onPickAnotherDay,
                        onFinishedDone = viewModel::onFinishedDone,
                        onRepsChange = viewModel::onRepsChange,
                        onWeightChange = viewModel::onWeightChange,
                        onEditInstructions = viewModel::onEditInstructions,
                        onDoneEditingInstructions = viewModel::onDoneEditingInstructions,
                        onInstructionChange = viewModel::onInstructionChange,
                        onInstructionDelete = viewModel::onInstructionDelete,
                        onNewInstructionChange = viewModel::onNewInstructionChange,
                        onAddInstruction = viewModel::onAddInstruction,
                        onSaveSet = viewModel::onSaveSet,
                        onSkipExercise = viewModel::onSkipExercise,
                        onFinishEarly = viewModel::onFinishEarly,
                        onDiscard = viewModel::onDiscard,
                        onDiscardCancel = viewModel::onDiscardCancel,
                        onDiscardConfirm = viewModel::onDiscardConfirm,
                        onSetDotsAnimated = viewModel::onSetDotsAnimated,
                    )
                }
            }
        }
    }
}
