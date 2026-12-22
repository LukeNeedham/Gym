package com.lukeneedham.gym.ui.workout

import androidx.compose.runtime.Composable

/** Calls [onBack] when the system's back is used, but only while [enabled]: the platform decides how back is sent. */
@Composable
internal expect fun SheetBackHandler(enabled: Boolean, onBack: () -> Unit)
