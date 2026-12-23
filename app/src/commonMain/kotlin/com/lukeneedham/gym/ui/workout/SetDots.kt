package com.lukeneedham.gym.ui.workout

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.lukeneedham.common.debug.scale
import com.lukeneedham.common.ui.LocalAnimationSpeed
import com.lukeneedham.gym.generated.resources.Res
import com.lukeneedham.common.debug.scale
import com.lukeneedham.common.ui.LocalAnimationSpeed
import com.lukeneedham.gym.generated.resources.workout_set_progress
import com.lukeneedham.gym.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

private val slotSize = 20.dp
private val smallDotSize = 10.dp
private val dotBorder = 2.dp
/** How long a dot takes to fill and change size, before the animation speed debug setting. */
internal const val dotAnimationMillis = 300

/**
 * The progress through the sets of an exercise, like a page indicator: one dot per set. A finished set is a small filled dot, a set
 * to come a small outline, and the current set a bigger outline. The dots keep their place; only their fill and size animate.
 * [setNumber] is the current set, counted from 1.
 */
@Composable
internal fun SetDots(setNumber: Int, setCount: Int, color: Color, modifier: Modifier = Modifier) {
    val description = stringResource(Res.string.workout_set_progress, setNumber, setCount)
    Row(
        modifier = modifier.fillMaxWidth().semantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(setCount) { index ->
            val position = index + 1
            SetDot(isDone = position < setNumber, isCurrent = position == setNumber, color = color)
        }
    }
}

@Composable
private fun SetDot(isDone: Boolean, isCurrent: Boolean, color: Color) {
    val duration = LocalAnimationSpeed.current.scale(dotAnimationMillis)
    val size = animateDpAsState(if (isCurrent) slotSize else smallDotSize, animationSpec = tween(duration)).value
    val fill = animateColorAsState(if (isDone) color else Color.Transparent, animationSpec = tween(duration)).value
    // The slot is as big as the biggest dot, so no dot ever moves
    Box(modifier = Modifier.size(slotSize), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .size(size)
                .background(fill, CircleShape)
                .border(dotBorder, color, CircleShape),
        )
    }
}

@Composable
private fun PreviewDots(setNumber: Int, setCount: Int) {
    AppTheme {
        Box(Modifier.background(AppTheme.current.colors.sheet.background).padding(16.dp)) {
            SetDots(setNumber = setNumber, setCount = setCount, color = AppTheme.current.colors.text.primary)
        }
    }
}

@Preview
@Composable
private fun Preview() {
    PreviewDots(setNumber = 1, setCount = 3)
}

@Preview
@Composable
private fun PreviewMiddle() {
    PreviewDots(setNumber = 3, setCount = 5)
}
