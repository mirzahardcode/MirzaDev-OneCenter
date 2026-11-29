package com.mirzadev.onecenter.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = AppPalette.primary80,
    onPrimary = AppPalette.primary20,
    primaryContainer = AppPalette.primary30,
    onPrimaryContainer = AppPalette.primary90,
    inversePrimary = AppPalette.primary40,
    secondary = AppPalette.secondary80,
    onSecondary = AppPalette.secondary20,
    secondaryContainer = AppPalette.secondary30,
    onSecondaryContainer = AppPalette.secondary90,
    tertiary = AppPalette.tertiary80,
    onTertiary = AppPalette.tertiary20,
    tertiaryContainer = AppPalette.tertiary30,
    onTertiaryContainer = AppPalette.tertiary90,
    background = AppPalette.neutral6,
    onBackground = AppPalette.neutral90,
    surface = AppPalette.neutral6,
    onSurface = AppPalette.neutral90,
    surfaceVariant = AppPalette.neutralVariant30,
    onSurfaceVariant = AppPalette.neutralVariant80,
    surfaceTint = AppPalette.primary80,
    inverseSurface = AppPalette.neutral90,
    inverseOnSurface = AppPalette.neutral20,
    error = AppPalette.error80,
    onError = AppPalette.error20,
    errorContainer = AppPalette.error30,
    onErrorContainer = AppPalette.error90,
    outline = AppPalette.neutralVariant60,
    outlineVariant = AppPalette.neutralVariant30,
    scrim = Color(0xFF000000),
    surfaceBright = AppPalette.neutral24,
    surfaceDim = AppPalette.neutral6,
    surfaceContainer = AppPalette.neutral12,
    surfaceContainerHigh = AppPalette.neutral17,
    surfaceContainerHighest = AppPalette.neutral22,
    surfaceContainerLow = AppPalette.neutral10,
    surfaceContainerLowest = AppPalette.neutral4
)

private val LightColorScheme = lightColorScheme(
    primary = AppPalette.primary40,
    onPrimary = AppPalette.primary100,
    primaryContainer = AppPalette.primary90,
    onPrimaryContainer = AppPalette.primary10,
    inversePrimary = AppPalette.primary80,
    secondary = AppPalette.secondary40,
    onSecondary = AppPalette.secondary100,
    secondaryContainer = AppPalette.secondary90,
    onSecondaryContainer = AppPalette.secondary10,
    tertiary = AppPalette.tertiary40,
    onTertiary = AppPalette.tertiary100,
    tertiaryContainer = AppPalette.tertiary90,
    onTertiaryContainer = AppPalette.tertiary10,
    background = AppPalette.neutral98,
    onBackground = AppPalette.neutral10,
    surface = AppPalette.neutral98,
    onSurface = AppPalette.neutral10,
    surfaceVariant = AppPalette.neutralVariant90,
    onSurfaceVariant = AppPalette.neutralVariant30,
    surfaceTint = AppPalette.primary40,
    inverseSurface = AppPalette.neutral20,
    inverseOnSurface = AppPalette.neutral95,
    error = AppPalette.error40,
    onError = AppPalette.error100,
    errorContainer = AppPalette.error90,
    onErrorContainer = AppPalette.error10,
    outline = AppPalette.neutralVariant50,
    outlineVariant = AppPalette.neutralVariant80,
    scrim = Color(0xFF000000),
    surfaceBright = AppPalette.neutral98,
    surfaceDim = AppPalette.neutral87,
    surfaceContainer = AppPalette.neutral94,
    surfaceContainerHigh = AppPalette.neutral92,
    surfaceContainerHighest = AppPalette.neutral90,
    surfaceContainerLow = AppPalette.neutral96,
    surfaceContainerLowest = AppPalette.neutral100
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MirzaDevCenterTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }


        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    CompositionLocalProvider(
        LocalStatusColors provides if (darkTheme) DarkStatusColors else LightStatusColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            shapes = AppShapes,
            typography = Typography,
            content = content
        )
    }
}
