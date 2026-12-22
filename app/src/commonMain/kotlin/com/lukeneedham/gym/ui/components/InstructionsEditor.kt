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
import com.lukeneedham.gym.generated.resources.delete
import com.lukeneedham.gym.generated.resources.instructions_add
import com.lukeneedham.gym.generated.resources.instructions_done
import com.lukeneedham.gym.generated.resources.instructions_empty
import com.lukeneedham.gym.generated.resources.instructions_item_label
import com.lukeneedham.gym.generated.resources.instructions_new_label
import com.lukeneedham.gym.generated.resources.instructions_title
import com.lukeneedham.gym.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/**
 * The list of instructions of an exercise (the angle of the bench, the form, the height of the cable): every one can be changed or
 * deleted, and a new one added. Used when setting up the exercise and during the workout, so it knows nothing about either.
 */
@Composable
fun InstructionsEditor(
    instructions: List<String>,
    newInstruction: String,
    onInstructionChange: (index: Int, text: String) -> Unit,
    onInstructionDelete: (index: Int) -> Unit,
    onNewInstructionChange: (String) -> Unit,
    onAddInstruction: () -> Unit,
    modifier: Modifier = Modifier,
    /** When set, a check icon next to the title closes the editor: used where the editor opens from the written instructions. */
    onDone: (() -> Unit)? = null,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppText(
                text = stringResource(Res.string.instructions_title),
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            if (onDone != null) {
                AppIconButton(
                    icon = AppIcons.check,
                    contentDescription = stringResource(Res.string.instructions_done),
                    onClick = onDone,
                    tint = AppTheme.current.colors.accent.text,
                    background = AppTheme.current.colors.accent.background,
                )
            }
        }
        if (instructions.isEmpty()) {
            AppText(
                text = stringResource(Res.string.instructions_empty),
                fontSize = 14.sp,
                color = AppTheme.current.colors.text.secondary,
            )
        }
        instructions.forEachIndexed { index, instruction ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
                AppTextField(
                    value = instruction,
                    onValueChange = { onInstructionChange(index, it) },
                    label = stringResource(Res.string.instructions_item_label, index + 1),
                    modifier = Modifier.weight(1f),
                )
                AppIconButton(
                    icon = AppIcons.delete,
                    contentDescription = stringResource(Res.string.delete),
                    onClick = { onInstructionDelete(index) },
                    tint = AppTheme.current.colors.status.failed,
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
            AppTextField(
                value = newInstruction,
                onValueChange = onNewInstructionChange,
                label = stringResource(Res.string.instructions_new_label),
                modifier = Modifier.weight(1f),
            )
            AppIconButton(
                icon = AppIcons.add,
                contentDescription = stringResource(Res.string.instructions_add),
                onClick = onAddInstruction,
                tint = if (newInstruction.isNotBlank()) AppTheme.current.colors.accent.text else AppTheme.current.colors.text.secondary,
                background = if (newInstruction.isNotBlank()) AppTheme.current.colors.accent.background else AppTheme.current.colors.card,
            )
        }
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        InstructionsEditor(
            instructions = listOf("Bench at 30 degrees", "Elbows tucked"),
            newInstruction = "",
            onInstructionChange = { _, _ -> },
            onInstructionDelete = {},
            onNewInstructionChange = {},
            onAddInstruction = {},
            onDone = {},
        )
    }
}
