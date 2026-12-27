package com.makmur.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val MakMurColorScheme = lightColorScheme(
    primary = PinkStrong,
    onPrimary = White,
    primaryContainer = PinkSoft,
    onPrimaryContainer = PinkDeep,

    secondary = Ink,
    onSecondary = White,
    secondaryContainer = PinkSoft,
    onSecondaryContainer = PinkDeep,

    tertiary = Green,
    onTertiary = White,
    tertiaryContainer = Cloud,
    onTertiaryContainer = Ink,

    background = White,
    onBackground = Ink,
    surface = White,
    onSurface = Ink,
    surfaceVariant = Cloud,
    onSurfaceVariant = InkSoft,
    surfaceContainerLowest = White,
    surfaceContainerLow = White,
    surfaceContainer = White,
    surfaceContainerHigh = White,
    surfaceContainerHighest = Cloud,

    inverseSurface = Ink,
    inverseOnSurface = White,
    outline = FieldLine,
    outlineVariant = Line,

    error = PinkDeep,
    onError = White,
    errorContainer = PinkSoft,
    onErrorContainer = PinkDeep
)

@Composable
fun MakMurTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = MakMurColorScheme, typography = Typography, content = content)
}
