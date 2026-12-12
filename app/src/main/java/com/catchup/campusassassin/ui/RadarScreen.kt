package com.catchup.campusassassin.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.catchup.campusassassin.domain.GeoMath
import com.catchup.campusassassin.domain.ProximityZone
import com.catchup.campusassassin.location.RadarUiState
import com.catchup.campusassassin.ui.theme.RadarColors
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun RadarScreen(
    state: RadarUiState,
    compassAvailable: Boolean,
    hasNotificationPermission: Boolean,
    onToggleCompassRotation: (Boolean) -> Unit,
    onStartHunt: () -> Unit,
    onStopHunt: () -> Unit
) {
    val zoneColor = RadarColors.forZone(state.proximityZone)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RadarColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "CAMPUS ASSASSIN",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = RadarColors.TextPrimary
                )
                Text(
                    text = if (state.isTrackingActive) "GPS Radar Active (Background Ready)" else "Radar Standby",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (state.isTrackingActive) RadarColors.RadarGreenBright else RadarColors.TextSecondary
                )
            }

            ProximityBadge(zone = state.proximityZone, color = zoneColor)
        }

        if (!hasNotificationPermission) {
            Card(
                colors = CardDefaults.cardColors(containerColor = RadarColors.SurfaceVariant),
                border = BorderStroke(1.dp, RadarColors.ZoneWarm.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsOff,
                        contentDescription = null,
                        tint = RadarColors.ZoneWarm,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Notifications disabled: background GPS still runs, but the persistent notification is hidden.",
                        style = MaterialTheme.typography.bodySmall,
                        color = RadarColors.TextSecondary
                    )
                }
            }
        }

        if (state.errorMessage != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = RadarColors.ZoneHot.copy(alpha = 0.14f)),
                border = BorderStroke(1.dp, RadarColors.ZoneHot)
            ) {
                Text(
                    text = state.errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = RadarColors.TextPrimary,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        // Radar Display (No Map)
        Card(
            colors = CardDefaults.cardColors(containerColor = RadarColors.Surface),
            border = BorderStroke(1.dp, RadarColors.Border),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                RadarCanvas(
                    distanceMeters = state.distanceMeters,
                    bearingDegrees = state.bearingDegrees,
                    proximityZone = state.proximityZone,
                    compassAzimuth = state.compassAzimuth,
                    rotateWithCompass = state.rotateWithCompass,
                    isTrackingActive = state.isTrackingActive,
                    modifier = Modifier.fillMaxWidth(0.92f)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        LegendDot(color = RadarColors.RadarGreenBright, label = "You")
                        LegendDot(color = zoneColor, label = "Prey")
                    }

                    FilterChip(
                        selected = state.rotateWithCompass && compassAvailable,
                        onClick = {
                            if (compassAvailable) {
                                onToggleCompassRotation(!state.rotateWithCompass)
                            }
                        },
                        enabled = compassAvailable,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Explore,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = {
                            Text(
                                text = when {
                                    !compassAvailable -> "No Compass"
                                    state.rotateWithCompass -> "Compass: ON"
                                    else -> "North-Up"
                                },
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RadarColors.RadarGreen.copy(alpha = 0.18f),
                            selectedLabelColor = RadarColors.RadarGreenBright,
                            selectedLeadingIconColor = RadarColors.RadarGreenBright
                        )
                    )
                }
            }
        }

        // Haversine Distance & Bearing Readout
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TelemetryCard(
                title = "HAVERSINE DISTANCE",
                value = state.distanceMeters?.let { GeoMath.formatDistance(it) } ?: "—",
                subtitle = state.proximityZone?.let { "${it.label} (${it.rangeHint})" } ?: "Waiting for GPS…",
                accent = zoneColor,
                modifier = Modifier.weight(1f)
            )
            TelemetryCard(
                title = "BEARING TO PREY",
                value = if (state.bearingDegrees != null && state.cardinalDirection != null) {
                    "${state.bearingDegrees.roundToInt()}° ${state.cardinalDirection}"
                } else {
                    "—"
                },
                subtitle = state.compassAzimuth?.let { "Phone heading: ${it.roundToInt()}°" } ?: "Compass N/A",
                accent = RadarColors.RadarGreenBright,
                modifier = Modifier.weight(1f)
            )
        }

        // GPS Coordinates & Smoothing Metadata
        Card(
            colors = CardDefaults.cardColors(containerColor = RadarColors.Surface),
            border = BorderStroke(1.dp, RadarColors.Border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "TARGET & GPS TELEMETRY",
                    style = MaterialTheme.typography.labelSmall,
                    color = RadarColors.TextSecondary,
                    fontWeight = FontWeight.Bold
                )
                TelemetryLine(
                    label = "Prey (${state.prey.name})",
                    value = formatLatLon(state.prey.latitude, state.prey.longitude)
                )
                TelemetryLine(
                    label = "Your GPS (Smoothed)",
                    value = if (state.userLat != null && state.userLon != null) {
                        formatLatLon(state.userLat, state.userLon)
                    } else {
                        "Acquiring fix…"
                    }
                )
                TelemetryLine(
                    label = "Jitter Filter & Accuracy",
                    value = if (state.accuracyMeters != null) {
                        "Moving Avg (${state.smoothedSamples}/5) • ±${state.accuracyMeters.roundToInt()} m"
                    } else {
                        "Moving Avg (window = 5)"
                    }
                )
            }
        }

        // Foreground Service Hunt Toggle
        Button(
            onClick = { if (state.isTrackingActive) onStopHunt() else onStartHunt() },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (state.isTrackingActive) RadarColors.ZoneHot else RadarColors.RadarGreen,
                contentColor = if (state.isTrackingActive) Color.White else RadarColors.Background
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Icon(
                imageVector = if (state.isTrackingActive) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                contentDescription = null
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text(
                text = if (state.isTrackingActive) "Stop Hunting Service" else "Start Hunting Service",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ProximityBadge(zone: ProximityZone?, color: Color) {
    Surface(
        color = color.copy(alpha = 0.18f),
        border = BorderStroke(1.dp, color),
        shape = RoundedCornerShape(999.dp)
    ) {
        Text(
            text = zone?.let { "${it.label} • ${it.rangeHint}" } ?: "NO FIX",
            color = color,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun TelemetryCard(
    title: String,
    value: String,
    subtitle: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = RadarColors.Surface),
        border = BorderStroke(1.dp, RadarColors.Border),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = RadarColors.TextSecondary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Monospace,
                color = accent
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = RadarColors.TextSecondary
            )
        }
    }
}

@Composable
private fun TelemetryLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = RadarColors.TextSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontFamily = FontFamily.Monospace,
            color = RadarColors.TextPrimary
        )
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = RadarColors.TextSecondary
        )
    }
}

private fun formatLatLon(lat: Double, lon: Double): String {
    return String.format(Locale.US, "%.5f, %.5f", lat, lon)
}
