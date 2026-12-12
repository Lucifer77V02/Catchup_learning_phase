package com.catchup.campusassassin.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkRadarScheme = darkColorScheme(
    primary = RadarColors.RadarGreen,
    onPrimary = RadarColors.Background,
    secondary = RadarColors.ZoneCold,
    background = RadarColors.Background,
    surface = RadarColors.Surface,
    surfaceVariant = RadarColors.SurfaceVariant,
    onBackground = RadarColors.TextPrimary,
    onSurface = RadarColors.TextPrimary,
    onSurfaceVariant = RadarColors.TextSecondary,
    error = RadarColors.ZoneHot
)

@Composable
fun CampusAssassinTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkRadarScheme,
        content = content
    )
}
