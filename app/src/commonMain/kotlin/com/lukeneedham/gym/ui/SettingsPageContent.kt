package com.lukeneedham.gym.ui

import androidx.compose.runtime.Composable
import com.lukeneedham.common.ui.DebugButton
import com.lukeneedham.gym.generated.resources.Res
import com.lukeneedham.gym.generated.resources.settings_title
import com.lukeneedham.gym.ui.components.PageContainer
import com.lukeneedham.gym.ui.components.PageHeader
import com.lukeneedham.gym.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/** All of the page's UI. `internal`: the screenshots of the app use it too. */
@Composable
internal fun SettingsPageContent(
    state: SettingsUiState,
    onBack: () -> Unit,
    onOpenDebug: () -> Unit,
) {
    PageContainer {
        PageHeader(title = stringResource(Res.string.settings_title), onBack = onBack)
        // Draws nothing unless debugging is on, so it stays in the layout for release builds
        if (state.isDebugEnabled) DebugButton(onClick = onOpenDebug)
    }
}

/** For Android Studio while building the page: debugging on. */
@Preview
@Composable
private fun Preview() {
    AppTheme {
        SettingsPageContent(state = SettingsUiState(isDebugEnabled = true), onBack = {}, onOpenDebug = {})
    }
}
