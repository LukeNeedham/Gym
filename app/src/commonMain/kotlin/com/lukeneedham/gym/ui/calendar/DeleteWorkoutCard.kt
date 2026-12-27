package com.lukeneedham.gym.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.gym.generated.resources.Res
import com.lukeneedham.gym.generated.resources.calendar_delete_text
import com.lukeneedham.gym.generated.resources.calendar_delete_title
import com.lukeneedham.gym.generated.resources.cancel
import com.lukeneedham.gym.generated.resources.delete
import com.lukeneedham.gym.ui.components.AppButton
import com.lukeneedham.gym.ui.components.AppButtonStyle
import com.lukeneedham.gym.ui.components.AppText
import com.lukeneedham.gym.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

/** The question that asks if a workout of the history is really deleted: what the person reads in [DeleteWorkoutDialog]. */
@Composable
internal fun DeleteWorkoutCard(workoutName: String, onCancel: () -> Unit, onConfirm: () -> Unit, modifier: Modifier = Modifier) {
    val colors = AppTheme.current.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.card, RoundedCornerShape(24.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        AppText(text = stringResource(Res.string.calendar_delete_title), fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        AppText(
            text = stringResource(Res.string.calendar_delete_text, workoutName),
            fontSize = 14.sp,
            color = colors.text.secondary,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppButton(
                text = stringResource(Res.string.cancel),
                onClick = onCancel,
                modifier = Modifier.weight(1f),
                style = AppButtonStyle.Secondary,
            )
            AppButton(
                text = stringResource(Res.string.delete),
                onClick = onConfirm,
                modifier = Modifier.weight(1f),
                style = AppButtonStyle.Danger,
            )
        }
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme { DeleteWorkoutCard(workoutName = "Push Day", onCancel = {}, onConfirm = {}) }
}

@Preview
@Composable
private fun PreviewLongName() {
    AppTheme { DeleteWorkoutCard(workoutName = "Upper body strength and endurance workout", onCancel = {}, onConfirm = {}) }
}
