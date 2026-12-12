package com.catchup.campusassassin.domain

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Pure geodesic math helpers using the spherical Earth model.
 */
object GeoMath {

    private const val EARTH_RADIUS_METERS = 6_371_000.0
    private val CARDINALS = arrayOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")

    /**
     * Calculates great-circle distance in meters between two WGS84 coordinates
     * using the Haversine formula.
     */
    fun haversineDistanceMeters(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double
    ): Double {
        val phi1 = Math.toRadians(lat1)
        val phi2 = Math.toRadians(lat2)
        val deltaPhi = Math.toRadians(lat2 - lat1)
        val deltaLambda = Math.toRadians(lon2 - lon1)

        val a = sin(deltaPhi / 2.0).pow(2) +
            cos(phi1) * cos(phi2) * sin(deltaLambda / 2.0).pow(2)
        val c = 2.0 * atan2(sqrt(a), sqrt(1.0 - a))

        return EARTH_RADIUS_METERS * c
    }

    /**
     * Calculates the initial forward azimuth (bearing) from point 1 to point 2,
     * normalized to [0.0, 360.0) degrees clockwise from true North.
     */
    fun initialBearingDegrees(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double
    ): Double {
        val phi1 = Math.toRadians(lat1)
        val phi2 = Math.toRadians(lat2)
        val deltaLambda = Math.toRadians(lon2 - lon1)

        val y = sin(deltaLambda) * cos(phi2)
        val x = cos(phi1) * sin(phi2) -
            sin(phi1) * cos(phi2) * cos(deltaLambda)

        val rawDegrees = Math.toDegrees(atan2(y, x))
        return (rawDegrees + 360.0) % 360.0
    }

    /**
     * Converts a bearing in degrees [0, 360) into an 8-wind compass direction.
     */
    fun bearingToCardinal(degrees: Double): String {
        val normalized = ((degrees % 360.0) + 360.0) % 360.0
        val index = ((normalized + 22.5) / 45.0).toInt() % CARDINALS.size
        return CARDINALS[index]
    }

    /**
     * Formats distance cleanly for both radar readout and persistent notifications.
     */
    fun formatDistance(meters: Double): String {
        return if (meters < 1000.0) {
            "${meters.roundToInt()} m"
        } else {
            val km = meters / 1000.0
            String.format(java.util.Locale.US, "%.2f km", km)
        }
    }

    /**
     * Computes shortest signed angular difference (target - current) in [-180, +180].
     */
    fun shortestAngleDelta(currentDegrees: Float, targetDegrees: Float): Float {
        var delta = (targetDegrees - currentDegrees) % 360f
        if (delta > 180f) delta -= 360f
        if (delta < -180f) delta += 360f
        return delta
    }
}
