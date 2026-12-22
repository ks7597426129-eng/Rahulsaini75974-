package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val StreamDarkColorScheme = darkColorScheme(
    primary = StreamCrimson,
    onPrimary = StreamTextPrimary,
    primaryContainer = StreamCrimsonDark,
    onPrimaryContainer = StreamTextPrimary,
    secondary = StreamCoral,
    onSecondary = StreamCanvas,
    secondaryContainer = StreamSurfaceVariant,
    onSecondaryContainer = StreamTextPrimary,
    tertiary = StreamMint,
    onTertiary = StreamCanvas,
    background = StreamCanvas,
    onBackground = StreamTextPrimary,
    surface = StreamSidebar,
    onSurface = StreamTextPrimary,
    surfaceVariant = StreamSurfaceVariant,
    onSurfaceVariant = StreamTextSecondary,
    surfaceContainerLowest = StreamCanvas,
    surfaceContainerLow = StreamSidebar,
    surfaceContainer = StreamSurface,
    surfaceContainerHigh = StreamSurfaceVariant,
    surfaceContainerHighest = StreamSurfaceHover,
    outline = StreamDivider,
    outlineVariant = StreamSurfaceVariant,
    error = StreamLiveRed,
    onError = StreamTextPrimary,
)

private val StreamLightColorScheme = lightColorScheme(
    primary = StreamCrimson,
    onPrimary = StreamLightSurface,
    background = StreamLightCanvas,
    onBackground = StreamLightText,
    surface = StreamLightSurface,
    onSurface = StreamLightText,
    surfaceVariant = StreamLightVariant,
    onSurfaceVariant = StreamLightTextSecondary,
)

val StreamFreeShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun StreamFreeTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) StreamDarkColorScheme else StreamLightColorScheme,
        typography = StreamFreeTypography,
        shapes = StreamFreeShapes,
        content = content,
    )
}
