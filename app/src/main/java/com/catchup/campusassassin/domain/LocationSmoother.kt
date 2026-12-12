package com.catchup.campusassassin.domain

/**
 * Represents a smoothed GPS coordinate along with sample metadata.
 */
data class SmoothedCoordinate(
    val latitude: Double,
    val longitude: Double,
    val accuracyMeters: Float,
    val sampleCount: Int
)

/**
 * Abstraction for GPS jitter reduction so a 2D Kalman filter can later replace
 * the moving-average implementation without touching callers.
 */
interface LocationSmoother {
    fun smooth(latitude: Double, longitude: Double, accuracyMeters: Float): SmoothedCoordinate
    fun reset()
}

/**
 * Sliding-window moving average filter over the last [windowSize] GPS fixes.
 * Reduces high-frequency GPS jitter while keeping latency low for walking speeds.
 */
class MovingAverageLocationSmoother(
    private val windowSize: Int = 5
) : LocationSmoother {

    init {
        require(windowSize > 0) { "windowSize must be positive" }
    }

    private data class Fix(val lat: Double, val lon: Double, val accuracy: Float)

    private val window = ArrayDeque<Fix>(windowSize)

    @Synchronized
    override fun smooth(
        latitude: Double,
        longitude: Double,
        accuracyMeters: Float
    ): SmoothedCoordinate {
        if (window.size >= windowSize) {
            window.removeFirst()
        }
        window.addLast(Fix(latitude, longitude, accuracyMeters))

        var sumLat = 0.0
        var sumLon = 0.0
        for (fix in window) {
            sumLat += fix.lat
            sumLon += fix.lon
        }

        val count = window.size
        return SmoothedCoordinate(
            latitude = sumLat / count,
            longitude = sumLon / count,
            accuracyMeters = accuracyMeters,
            sampleCount = count
        )
    }

    @Synchronized
    override fun reset() {
        window.clear()
    }
}
