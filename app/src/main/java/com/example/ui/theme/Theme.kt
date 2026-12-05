package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DragDriveColorScheme = darkColorScheme(
    primary = TurboAmber,
    onPrimary = AsphaltDark,
    primaryContainer = TurboAmberDark,
    onPrimaryContainer = TextPrimary,
    secondary = NitroCyan,
    onSecondary = AsphaltDark,
    tertiary = PalmEmerald,
    onTertiary = AsphaltDark,
    background = AsphaltDark,
    onBackground = TextPrimary,
    surface = AsphaltSurface,
    onSurface = TextPrimary,
    surfaceVariant = CarbonPanel,
    onSurfaceVariant = TextSecondary,
    outline = CarbonBorder,
    error = SirenCrimson,
    onError = TextPrimary
)

@Composable
fun DragDriveCityTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DragDriveColorScheme,
        typography = AppTypography,
        content = content
    )
}
