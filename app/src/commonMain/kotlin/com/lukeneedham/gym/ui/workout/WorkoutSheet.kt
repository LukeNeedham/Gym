package com.lukeneedham.gym.ui.workout

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberStandardBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lukeneedham.common.debug.scale
import com.lukeneedham.common.ui.LocalAnimationSpeed
import com.lukeneedham.gym.ui.theme.AppTheme
import com.lukeneedham.gym.ui.theme.WorkoutColors
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel

/** How much of the sheet shows at the bottom of every page when it is closed: the pages leave this much room for it. */
val workoutSheetPeekHeight: Dp = 72.dp

private val handleAreaHeight = 12.dp

/**
 * The workout sheet: a Material standard bottom sheet whose tab is always at the bottom of every page. It follows the finger,
 * flings open or closed and settles on its own. Only the container (surface, handle, drag, insets): the tab is [WorkoutPeek]
 * and what it opens to is [WorkoutSheetContent]. The pages are its [content].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutSheet(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val viewModel = koinViewModel<WorkoutSheetViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isExpanded by viewModel.isExpanded.collectAsStateWithLifecycle()

    val sheetState = rememberStandardBottomSheetState(initialValue = SheetValue.PartiallyExpanded, skipHiddenState = true)
    val scaffoldState = rememberBottomSheetScaffoldState(bottomSheetState = sheetState)
    val scope = rememberCoroutineScope()

    // The ViewModel closes the sheet when a workout ends, and the sheet tells it when the user drags it: each follows the other
    LaunchedEffect(isExpanded) {
        if (isExpanded && sheetState.currentValue != SheetValue.Expanded) sheetState.expand()
        if (!isExpanded && sheetState.currentValue != SheetValue.PartiallyExpanded) sheetState.partialExpand()
    }
    val isSheetExpanded = sheetState.currentValue == SheetValue.Expanded
    LaunchedEffect(isSheetExpanded) { viewModel.onExpandedChange(isSheetExpanded) }

    // Back closes the sheet before anything under it: only while it is open
    SheetBackHandler(enabled = isExpanded) { scope.launch { sheetState.partialExpand() } }

    // The surface of the sheet takes the colour of the workout; the pages under it keep the app's colours
    val appColors = AppTheme.current.colors
    val colors = state.workoutColor?.let { WorkoutColors.derive(appColors, it) } ?: appColors
    val sheetColors = colors.sheet
    val navigationBarHeight = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val topInset by animateDpAsState(
        targetValue = if (sheetState.targetValue == SheetValue.Expanded) statusBarHeight else 0.dp,
        animationSpec = tween(LocalAnimationSpeed.current.scale(200)),
    )

    BottomSheetScaffold(
        modifier = modifier.fillMaxSize(),
        scaffoldState = scaffoldState,
        sheetPeekHeight = workoutSheetPeekHeight + navigationBarHeight,
        sheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        sheetContainerColor = sheetColors.background,
        sheetContentColor = colors.text.primary,
        sheetTonalElevation = 0.dp,
        sheetShadowElevation = 8.dp,
        sheetDragHandle = {
            Box(
                modifier = Modifier.fillMaxWidth().height(handleAreaHeight).padding(top = 8.dp),
                contentAlignment = Alignment.TopCenter,
            ) {
                Box(
                    modifier = Modifier
                        .width(32.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(sheetColors.handle),
                )
            }
        },
        containerColor = Color.Transparent,
        sheetContent = {
            Column(modifier = Modifier.fillMaxWidth().fillMaxHeight().padding(top = topInset)) {
                // The tab: tapping it toggles the sheet; dragging it is the sheet's own drag
                WorkoutPeek(
                    state = state,
                    isExpanded = isExpanded,
                    onMenuClick = viewModel::onToggleExercises,
                    modifier = Modifier
                        .height(workoutSheetPeekHeight - handleAreaHeight)
                        .clickable(role = Role.Button) {
                            scope.launch { if (isSheetExpanded) sheetState.partialExpand() else sheetState.expand() }
                        },
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .navigationBarsPadding()
                        .imePadding()
                        .verticalScroll(rememberScrollState()),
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
                        onExerciseClick = viewModel::onJumpToExercise,
                    )
                }
            }
        },
    ) {
        content()
    }
}
