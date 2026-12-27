package com.lukeneedham.gym.ui.calendar

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.lukeneedham.gym.ui.theme.AppTheme

/** A pop up over the page that asks if the workout is really deleted. Closing it any other way than the button cancels. */
@Composable
internal fun DeleteWorkoutDialog(workoutName: String, onCancel: () -> Unit, onConfirm: () -> Unit) {
    Dialog(onDismissRequest = onCancel) {
        DeleteWorkoutCard(workoutName = workoutName, onCancel = onCancel, onConfirm = onConfirm, modifier = Modifier.padding(8.dp))
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme { DeleteWorkoutDialog(workoutName = "Push Day", onCancel = {}, onConfirm = {}) }
}
