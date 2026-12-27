package com.ismartcoding.plain.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

internal val LightColors = lightColorScheme(
    primary = BrandPrimary, onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFCFE8E2), onPrimaryContainer = Color(0xFF0B4442),
    inversePrimary = Color(0xFF7FD6C2),
    secondary = BrandPrimary, onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDCEDE9), onSecondaryContainer = Color(0xFF0B4442),
    tertiary = Color(0xFF8A4B08), onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFBE3C8), onTertiaryContainer = Color(0xFF3A1F00),
    error = Color(0xFFBA1A1A), onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6), onErrorContainer = Color(0xFF410002),
    background = Color(0xFFE6EFED), onBackground = Color(0xFF10302F),
    surface = Color(0xFFFFFFFF), onSurface = Color(0xFF10302F),
    surfaceVariant = Color(0xFFFFFFFF), onSurfaceVariant = Color(0xFF4C6563),
    surfaceTint = BrandPrimary.copy(alpha = 0.05f),
    inverseSurface = Color(0xFF1D302F), inverseOnSurface = Color(0xFFFFFFFF),
    outline = Color(0xFF7B9491), outlineVariant = Color(0xFFD3E0DD),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFFF2F8F6), surfaceDim = Color(0xFFCBD9D6),
    surfaceContainerLowest = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFF2F8F6), surfaceContainerHigh = Color(0xFFE6EFED),
    surfaceContainerHighest = Color(0xFFDCEAE7),
)

internal val DarkColors = darkColorScheme(
    primary = Color(0xFF7FD6C2), onPrimary = Color(0xFF08302E),
    primaryContainer = Color(0xFF1F5551), onPrimaryContainer = Color(0xFFCFF3E8),
    inversePrimary = BrandPrimary,
    secondary = Color(0xFF7FD6C2), onSecondary = Color(0xFF08302E),
    secondaryContainer = Color(0xFF1F4644), onSecondaryContainer = Color(0xFFCFF3E8),
    tertiary = Color(0xFFF2B36B), onTertiary = Color(0xFF3A1F00),
    tertiaryContainer = Color(0xFF5A3A12), onTertiaryContainer = Color(0xFFFBE3C8),
    error = Color(0xFFFFB4AB), onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A), onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF0E1B1B), onBackground = Color(0xFFE3F0ED),
    surface = Color(0xFF1D302F), onSurface = Color(0xFFE3F0ED),
    surfaceVariant = Color(0xFF1D302F), onSurfaceVariant = Color(0xFFA3BDB9),
    surfaceTint = Color(0xFF7FD6C2).copy(alpha = 0.08f),
    inverseSurface = Color(0xFFE6EFED), inverseOnSurface = Color(0xFF10302F),
    outline = Color(0xFF6C8783), outlineVariant = Color(0xFF2C4341),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFF2F4745),
    surfaceDim = Color(0xFF0A1414),
    surfaceContainer = Color(0xFF162625),
    surfaceContainerLowest = Color(0xFF0A1414),
    surfaceContainerLow = Color(0xFF1D302F),
    surfaceContainerHigh = Color(0xFF243A38),
    surfaceContainerHighest = Color(0xFF2B4341),
)

internal val AmoledColors = DarkColors.copy(
    background = Color(0xFF000000),
    surface = Color(0xFF000000),
    surfaceVariant = Color(0xFF1D302F),
    surfaceDim = Color(0xFF000000),
)
