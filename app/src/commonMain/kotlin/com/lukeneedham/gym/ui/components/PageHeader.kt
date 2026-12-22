package com.lukeneedham.gym.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import com.lukeneedham.gym.generated.resources.Res
import com.lukeneedham.gym.generated.resources.back
import org.jetbrains.compose.resources.stringResource

/** The title of a page with the way back. */
@Composable
fun PageHeader(title: String, onBack: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        AppButton(text = stringResource(Res.string.back), onClick = onBack, style = AppButtonStyle.Secondary)
        AppText(text = title, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
    }
}
