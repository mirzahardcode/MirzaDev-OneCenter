package com.mirzadev.onecenter.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class StatusColors(
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val onWarning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color
)

internal val LightStatusColors = StatusColors(
    success = AppPalette.success40,
    onSuccess = AppPalette.success100,
    successContainer = AppPalette.success90,
    onSuccessContainer = AppPalette.success10,
    warning = AppPalette.warning40,
    onWarning = AppPalette.warning100,
    warningContainer = AppPalette.warning90,
    onWarningContainer = AppPalette.warning10
)

internal val DarkStatusColors = StatusColors(
    success = AppPalette.success80,
    onSuccess = AppPalette.success20,
    successContainer = AppPalette.success30,
    onSuccessContainer = AppPalette.success90,
    warning = AppPalette.warning80,
    onWarning = AppPalette.warning20,
    warningContainer = AppPalette.warning30,
    onWarningContainer = AppPalette.warning90
)

val LocalStatusColors = staticCompositionLocalOf { LightStatusColors }
