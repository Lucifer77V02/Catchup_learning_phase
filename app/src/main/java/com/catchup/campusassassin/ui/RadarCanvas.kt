package com.catchup.campusassassin.ui

import android.graphics.Paint
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import com.catchup.campusassassin.domain.ProximityZone
import com.catchup.campusassassin.ui.theme.RadarColors
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

private const val MAX_RADAR_RANGE_METERS = 600.0

/**
 * Pure Compose Canvas radar (no map).
 * - Center dot = You.
 * - Outer rings = 100 m (Hot boundary), 300 m, 500 m (Warm/Cold boundary), 600 m rim.
 * - Prey dot = placed by Haversine distance & bearing, rotated with phone compass if enabled.
 */
@Composable
fun RadarCanvas(
    distanceMeters: Double?,
    bearingDegrees: Double?,
    proximityZone: ProximityZone?,
    compassAzimuth: Float?,
    rotateWithCompass: Boolean,
    isTrackingActive: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "radar_anim")
    val sweepAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sweep_angle"
    )
    val pulseProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "prey_pulse"
    )

    val labelPaint = remember {
        Paint().apply {
            isAntiAlias = true
            color = android.graphics.Color.parseColor("#94A3B8")
            textSize = 28f
            textAlign = Paint.Align.CENTER
            typeface = android.graphics.Typeface.MONOSPACE
        }
    }
    val ringPaint = remember {
        Paint().apply {
            isAntiAlias = true
            color = android.graphics.Color.parseColor("#475569")
            textSize = 22f
            textAlign = Paint.Align.LEFT
            typeface = android.graphics.Typeface.MONOSPACE
        }
    }

    val compassRotation = if (rotateWithCompass && compassAzimuth != null) -compassAzimuth else 0f
    val zoneColor = RadarColors.forZone(proximityZone)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
    ) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val maxRadius = (min(size.width, size.height) / 2f) * 0.86f

        // Subtle radar dial background
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF0C1D16), Color(0xFF070B10)),
                center = center,
                radius = maxRadius
            ),
            radius = maxRadius,
            center = center
        )

        // Concentric distance rings: 100m (Hot), 300m, 500m (Warm/Cold), 600m (Rim)
        val ringSpecs = listOf(
            100.0 to "100m",
            300.0 to "300m",
            500.0 to "500m",
            MAX_RADAR_RANGE_METERS to "600m+"
        )
        for ((meters, label) in ringSpecs) {
            val r = (meters / MAX_RADAR_RANGE_METERS).toFloat() * maxRadius
            val ringColor = when (meters) {
                100.0 -> RadarColors.ZoneHot.copy(alpha = 0.35f)
                500.0 -> RadarColors.ZoneWarm.copy(alpha = 0.35f)
                else -> RadarColors.RadarGreen.copy(alpha = 0.25f)
            }
            drawCircle(
                color = ringColor,
                radius = r,
                center = center,
                style = Stroke(width = if (meters == MAX_RADAR_RANGE_METERS) 2.5f else 1.5f)
            )
            drawContext.canvas.nativeCanvas.drawText(
                label,
                center.x + 6f,
                center.y - r + 20f,
                ringPaint
            )
        }

        // Crosshairs & cardinal labels rotated by phone's compass heading
        rotate(degrees = compassRotation, pivot = center) {
            drawLine(
                color = RadarColors.RadarGreen.copy(alpha = 0.22f),
                start = Offset(center.x - maxRadius, center.y),
                end = Offset(center.x + maxRadius, center.y),
                strokeWidth = 1.5f
            )
            drawLine(
                color = RadarColors.RadarGreen.copy(alpha = 0.22f),
                start = Offset(center.x, center.y - maxRadius),
                end = Offset(center.x, center.y + maxRadius),
                strokeWidth = 1.5f
            )

            val cardinals = listOf("N" to 0f, "E" to 90f, "S" to 180f, "W" to 270f)
            val labelRadius = maxRadius + 24f
            for ((text, deg) in cardinals) {
                val rad = Math.toRadians((deg - 90f).toDouble())
                val lx = center.x + (labelRadius * cos(rad)).toFloat()
                val ly = center.y + (labelRadius * sin(rad)).toFloat() + 10f
                labelPaint.color = if (text == "N") {
                    android.graphics.Color.parseColor("#4ADE80")
                } else {
                    android.graphics.Color.parseColor("#94A3B8")
                }
                drawContext.canvas.nativeCanvas.drawText(text, lx, ly, labelPaint)
            }
        }

        // Animated radar sweep wedge while tracking
        if (isTrackingActive) {
            rotate(degrees = sweepAngle, pivot = center) {
                drawArc(
                    brush = Brush.sweepGradient(
                        0.0f to Color.Transparent,
                        0.82f to Color.Transparent,
                        0.96f to RadarColors.RadarGreen.copy(alpha = 0.22f),
                        1.0f to RadarColors.RadarGreenBright.copy(alpha = 0.45f),
                        center = center
                    ),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = true,
                    topLeft = Offset(center.x - maxRadius, center.y - maxRadius),
                    size = Size(maxRadius * 2f, maxRadius * 2f)
                )
            }
        }

        // Device forward heading cone when compass lock is active
        if (rotateWithCompass) {
            val conePath = Path().apply {
                moveTo(center.x, center.y)
                lineTo(center.x - 16f, center.y - 44f)
                lineTo(center.x + 16f, center.y - 44f)
                close()
            }
            drawPath(
                path = conePath,
                color = RadarColors.RadarGreenBright.copy(alpha = 0.22f)
            )
        }

        // Prey blip placed by distance & bearing relative to radar orientation
        if (distanceMeters != null && bearingDegrees != null) {
            val clampedFraction = (distanceMeters / MAX_RADAR_RANGE_METERS).coerceAtMost(1.0).toFloat()
            val blipRadius = clampedFraction * maxRadius
            val relativeAngleDeg = bearingDegrees.toFloat() + compassRotation
            val mathAngleRad = Math.toRadians((relativeAngleDeg - 90f).toDouble())

            val preyPos = Offset(
                x = center.x + (blipRadius * cos(mathAngleRad)).toFloat(),
                y = center.y + (blipRadius * sin(mathAngleRad)).toFloat()
            )

            // Line of bearing from center to prey
            drawLine(
                color = zoneColor.copy(alpha = 0.35f),
                start = center,
                end = preyPos,
                strokeWidth = 2f
            )

            // Pulsing halo around prey
            drawCircle(
                color = zoneColor.copy(alpha = (1f - pulseProgress) * 0.55f),
                radius = 12f + pulseProgress * 22f,
                center = preyPos
            )

            // Prey core dot
            drawCircle(
                color = zoneColor,
                radius = 10f,
                center = preyPos
            )
            drawCircle(
                color = Color.White,
                radius = 3.5f,
                center = preyPos
            )
        }

        // You (center dot)
        drawCircle(
            color = RadarColors.RadarGreen.copy(alpha = 0.28f),
            radius = 16f,
            center = center
        )
        drawCircle(
            color = RadarColors.RadarGreenBright,
            radius = 8.5f,
            center = center
        )
        drawCircle(
            color = RadarColors.Background,
            radius = 3f,
            center = center
        )
    }
}
