package com.catchup.campusassassin.ui.theme

import androidx.compose.ui.graphics.Color
import com.catchup.campusassassin.domain.ProximityZone

object RadarColors {
    val Background = Color(0xFF070B10)
    val Surface = Color(0xFF0E1621)
    val SurfaceVariant = Color(0xFF152030)
    val Border = Color(0xFF1E2D42)
    val TextPrimary = Color(0xFFE2E8F0)
    val TextSecondary = Color(0xFF94A3B8)

    val RadarGreen = Color(0xFF22C55E)
    val RadarGreenBright = Color(0xFF4ADE80)
    val RadarGrid = Color(0xFF193529)

    val ZoneCold = Color(0xFF38BDF8)
    val ZoneWarm = Color(0xFFF59E0B)
    val ZoneHot = Color(0xFFEF4444)

    fun forZone(zone: ProximityZone?): Color = when (zone) {
        ProximityZone.HOT -> ZoneHot
        ProximityZone.WARM -> ZoneWarm
        ProximityZone.COLD -> ZoneCold
        null -> TextSecondary
    }
}
