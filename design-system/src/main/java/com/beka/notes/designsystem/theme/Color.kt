package com.beka.notes.designsystem.theme

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

internal val Day = lightColorScheme(
    primary = Color(0xFF10803E),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD9F6E2),
    tertiary = Color(0xFF18B455),
    onTertiary = Color.White,
    background = Color(0xFFF3F4F6),
    onBackground = Color(0xFF17191C),
    surface = Color.White,
    onSurface = Color(0xFF17191C),
    onSurfaceVariant = Color(0xFF686C73),
    surfaceVariant = Color(0xFFE6E8EB),
    outline = Color(0xFFADB3B9),
    outlineVariant = Color(0xFFE0E2E5),
)

internal val Night = darkColorScheme(
    primary = Color(0xFF54DE82),
    onPrimary = Color(0xFF041B0D),
    primaryContainer = Color(0xFF173B25),
    tertiary = Color(0xFF23C968),
    onTertiary = Color(0xFF041B0D),
    background = Color(0xFF101113),
    onBackground = Color(0xFFF5F6F7),
    surface = Color(0xFF1E2023),
    onSurface = Color(0xFFF5F6F7),
    onSurfaceVariant = Color(0xFFA3A7AD),
    surfaceVariant = Color(0xFF2D3034),
    outline = Color(0xFF676D73),
    outlineVariant = Color(0xFF36393E),
)

@Composable
internal fun animatedPalette(darkTheme: Boolean): ColorScheme {
    val progress by animateFloatAsState(
        if (darkTheme) 1f else 0f,
        tween(NotesMotion.Navigation),
        label = "night mode",
    )
    if (progress == 1f) return Night
    if (progress == 0f) return Day
    return Day.copy(
        primary = lerp(Day.primary, Night.primary, progress),
        onPrimary = lerp(Day.onPrimary, Night.onPrimary, progress),
        primaryContainer = lerp(Day.primaryContainer, Night.primaryContainer, progress),
        tertiary = lerp(Day.tertiary, Night.tertiary, progress),
        onTertiary = lerp(Day.onTertiary, Night.onTertiary, progress),
        background = lerp(Day.background, Night.background, progress),
        onBackground = lerp(Day.onBackground, Night.onBackground, progress),
        surface = lerp(Day.surface, Night.surface, progress),
        onSurface = lerp(Day.onSurface, Night.onSurface, progress),
        onSurfaceVariant = lerp(Day.onSurfaceVariant, Night.onSurfaceVariant, progress),
        surfaceVariant = lerp(Day.surfaceVariant, Night.surfaceVariant, progress),
        outline = lerp(Day.outline, Night.outline, progress),
        outlineVariant = lerp(Day.outlineVariant, Night.outlineVariant, progress),
    )
}
