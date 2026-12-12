package com.catchup.campusassassin.domain

/**
 * Represents a static prey coordinate on campus.
 * Replace [DEFAULT_PREY] coordinates with your exact campus landmark if needed.
 */
data class PreyTarget(
    val name: String,
    val latitude: Double,
    val longitude: Double
)

object CampusTargets {
    /**
     * Hardcoded campus coordinate for Phase 2 (Main Campus Quad / Library Lawn).
     */
    val DEFAULT_PREY = PreyTarget(
        name = "Campus Quad (Prey)",
        latitude = 28.5450,
        longitude = 77.1926
    )
}
