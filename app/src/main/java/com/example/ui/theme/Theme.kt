package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val ObsidianDarkColorScheme = darkColorScheme(
    primary = CoralRecord,
    onPrimary = SlateTextPrimary,
    primaryContainer = CoralRecordContainer,
    onPrimaryContainer = OnCoralRecordContainer,
    secondary = CyanReminder,
    onSecondary = ObsidianBg,
    secondaryContainer = CyanReminderContainer,
    onSecondaryContainer = OnCyanReminderContainer,
    tertiary = AmberSnooze,
    onTertiary = ObsidianBg,
    tertiaryContainer = AmberSnoozeContainer,
    onTertiaryContainer = OnAmberSnoozeContainer,
    background = ObsidianBg,
    onBackground = SlateTextPrimary,
    surface = ObsidianSurface,
    onSurface = SlateTextPrimary,
    surfaceVariant = ObsidianSurfaceElevated,
    onSurfaceVariant = SlateTextSecondary,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceElevated,
    surfaceContainerHigh = ObsidianSurfaceHighlight,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutline,
    error = RoseDanger,
    onError = ObsidianBg,
    errorContainer = RoseDangerContainer,
    onErrorContainer = SlateTextPrimary
)

val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SesliNotTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ObsidianDarkColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
