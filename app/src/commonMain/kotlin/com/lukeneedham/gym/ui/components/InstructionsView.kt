package com.lukeneedham.gym.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.gym.generated.resources.Res
import com.lukeneedham.gym.generated.resources.instructions_edit
import com.lukeneedham.gym.generated.resources.instructions_empty
import com.lukeneedham.gym.generated.resources.instructions_title
import com.lukeneedham.gym.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/** The written instructions of an exercise, as they are read during the workout. The edit icon opens the [InstructionsEditor]. */
@Composable
fun InstructionsView(
    instructions: List<String>,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.current.colors
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppText(
                text = stringResource(Res.string.instructions_title),
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            AppIconButton(
                icon = AppIcons.edit,
                contentDescription = stringResource(Res.string.instructions_edit),
                onClick = onEdit,
            )
        }
        if (instructions.isEmpty()) {
            AppText(text = stringResource(Res.string.instructions_empty), fontSize = 14.sp, color = colors.text.secondary)
        }
        instructions.forEach { instruction ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppText(text = "•", fontSize = 16.sp, color = colors.text.secondary)
                AppText(text = instruction, fontSize = 16.sp, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        InstructionsView(instructions = listOf("Bench at 30 degrees", "Elbows tucked"), onEdit = {})
    }
}
