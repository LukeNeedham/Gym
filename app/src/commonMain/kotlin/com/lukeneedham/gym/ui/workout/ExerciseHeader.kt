package com.lukeneedham.gym.ui.workout

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.common.debug.scale
import com.lukeneedham.common.ui.LocalAnimationSpeed
import com.lukeneedham.gym.ui.components.AppText
import com.lukeneedham.gym.ui.theme.AppTheme
import org.jetbrains.compose.ui.tooling.preview.Preview

private const val slideMillis = 400

private data class HeaderState(
    val exerciseName: String,
    val exerciseNumber: Int,
    val setNumber: Int,
    val setCount: Int,
    val color: Color,
)

/**
 * The name of the exercise and the dots of its sets. When the exercise changes, all of it slides out to the left and the next
 * one slides in from the right; a change of set only animates the dots.
 */
@Composable
internal fun ExerciseHeader(
    exerciseName: String,
    exerciseNumber: Int,
    setNumber: Int,
    setCount: Int,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val duration = LocalAnimationSpeed.current.scale(slideMillis)
    AnimatedContent(
        targetState = HeaderState(exerciseName, exerciseNumber, setNumber, setCount, color),
        modifier = modifier.fillMaxWidth(),
        // The same exercise with another set is not a new page: the old one keeps its own state while it slides out
        contentKey = { it.exerciseNumber },
        transitionSpec = {
            slideInHorizontally(tween(duration)) { it } togetherWith slideOutHorizontally(tween(duration)) { -it }
        },
        label = "ExerciseHeader",
    ) { header ->
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AppText(
                text = header.exerciseName,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            SetDots(setNumber = header.setNumber, setCount = header.setCount, color = header.color)
        }
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        Column(Modifier.background(AppTheme.current.colors.sheet.background).padding(16.dp)) {
            ExerciseHeader(
                exerciseName = "Bench press",
                exerciseNumber = 1,
                setNumber = 2,
                setCount = 3,
                color = AppTheme.current.colors.text.primary,
            )
        }
    }
}
