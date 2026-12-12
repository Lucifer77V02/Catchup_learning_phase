package com.catchup.campusassassin.domain

/**
 * Proximity zone thresholds defined for Campus Assassin:
 * - Hot: < 100 m
 * - Warm: 100 m .. 500 m
 * - Cold: > 500 m
 */
enum class ProximityZone(val label: String, val rangeHint: String) {
    HOT("HOT", "< 100 m"),
    WARM("WARM", "100–500 m"),
    COLD("COLD", "> 500 m");

    companion object {
        fun fromDistanceMeters(distanceMeters: Double): ProximityZone {
            return when {
                distanceMeters < 100.0 -> HOT
                distanceMeters <= 500.0 -> WARM
                else -> COLD
            }
        }
    }
}
