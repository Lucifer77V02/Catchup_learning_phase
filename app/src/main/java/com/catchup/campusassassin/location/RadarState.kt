package com.catchup.campusassassin.location

import com.catchup.campusassassin.domain.CampusTargets
import com.catchup.campusassassin.domain.GeoMath
import com.catchup.campusassassin.domain.PreyTarget
import com.catchup.campusassassin.domain.ProximityZone

/**
 * Immutable UI state shared between [com.catchup.campusassassin.service.LocationTrackingService]
 * and the Jetpack Compose radar screen.
 */
data class RadarUiState(
    val prey: PreyTarget = CampusTargets.DEFAULT_PREY,
    val isTrackingActive: Boolean = false,
    val userLat: Double? = null,
    val userLon: Double? = null,
    val rawLat: Double? = null,
    val rawLon: Double? = null,
    val accuracyMeters: Float? = null,
    val smoothedSamples: Int = 0,
    val distanceMeters: Double? = null,
    val bearingDegrees: Double? = null,
    val cardinalDirection: String? = null,
    val proximityZone: ProximityZone? = null,
    val compassAzimuth: Float? = null,
    val rotateWithCompass: Boolean = true,
    val lastFixEpochMs: Long? = null,
    val errorMessage: String? = null
) {
    fun notificationSummary(): String {
        val dist = distanceMeters?.let { GeoMath.formatDistance(it) } ?: "acquiring GPS…"
        val dir = cardinalDirection ?: ""
        return if (dir.isNotEmpty()) {
            "Hunting active – prey $dist $dir"
        } else {
            "Hunting active – $dist"
        }
    }
}
