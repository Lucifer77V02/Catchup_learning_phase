package com.catchup.campusassassin.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.os.Looper
import com.catchup.campusassassin.domain.GeoMath
import com.catchup.campusassassin.domain.LocationSmoother
import com.catchup.campusassassin.domain.MovingAverageLocationSmoother
import com.catchup.campusassassin.domain.ProximityZone
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Coordinates high-accuracy [FusedLocationProviderClient] updates, GPS jitter smoothing,
 * and Haversine/bearing calculations. Owned by [com.catchup.campusassassin.service.LocationTrackingService]
 * during active hunting so updates continue when the app is minimized.
 */
object HuntingController {

    private const val UPDATE_INTERVAL_MS = 2_000L
    private const val MIN_UPDATE_INTERVAL_MS = 1_000L

    private val _state = MutableStateFlow(RadarUiState())
    val state: StateFlow<RadarUiState> = _state.asStateFlow()

    private val smoother: LocationSmoother = MovingAverageLocationSmoother(windowSize = 5)
    private var fusedClient: FusedLocationProviderClient? = null
    private var locationCallback: LocationCallback? = null

    fun updateCompassAzimuth(azimuthDegrees: Float?) {
        _state.update { it.copy(compassAzimuth = azimuthDegrees) }
    }

    fun setRotateWithCompass(enabled: Boolean) {
        _state.update { it.copy(rotateWithCompass = enabled) }
    }

    fun setError(message: String?) {
        _state.update { it.copy(errorMessage = message) }
    }

    @SuppressLint("MissingPermission")
    fun startLocationUpdates(
        context: Context,
        onFixProcessed: (RadarUiState) -> Unit
    ) {
        val appContext = context.applicationContext
        val client = fusedClient ?: LocationServices.getFusedLocationProviderClient(appContext).also {
            fusedClient = it
        }

        // Avoid registering duplicate callbacks if already active.
        if (locationCallback != null) {
            _state.update { it.copy(isTrackingActive = true, errorMessage = null) }
            return
        }

        smoother.reset()
        _state.update { it.copy(isTrackingActive = true, errorMessage = null) }

        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, UPDATE_INTERVAL_MS)
            .setMinUpdateIntervalMillis(MIN_UPDATE_INTERVAL_MS)
            .setWaitForAccurateLocation(false)
            .build()

        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val location = result.lastLocation ?: return
                val updated = processLocation(location)
                onFixProcessed(updated)
            }
        }
        locationCallback = callback

        // Seed quickly with last known location while awaiting fresh high-accuracy GPS fix.
        client.lastLocation.addOnSuccessListener { lastKnown ->
            if (lastKnown != null && _state.value.userLat == null) {
                val updated = processLocation(lastKnown)
                onFixProcessed(updated)
            }
        }

        client.requestLocationUpdates(request, callback, Looper.getMainLooper())
            .addOnFailureListener { ex ->
                _state.update {
                    it.copy(errorMessage = ex.localizedMessage ?: "Failed to start GPS updates")
                }
            }
    }

    fun stopLocationUpdates() {
        val callback = locationCallback
        if (callback != null) {
            fusedClient?.removeLocationUpdates(callback)
            locationCallback = null
        }
        smoother.reset()
        _state.update { it.copy(isTrackingActive = false) }
    }

    private fun processLocation(location: Location): RadarUiState {
        val smoothed = smoother.smooth(
            latitude = location.latitude,
            longitude = location.longitude,
            accuracyMeters = location.accuracy
        )

        val prey = _state.value.prey
        val distanceMeters = GeoMath.haversineDistanceMeters(
            lat1 = smoothed.latitude,
            lon1 = smoothed.longitude,
            lat2 = prey.latitude,
            lon2 = prey.longitude
        )
        val bearingDegrees = GeoMath.initialBearingDegrees(
            lat1 = smoothed.latitude,
            lon1 = smoothed.longitude,
            lat2 = prey.latitude,
            lon2 = prey.longitude
        )
        val cardinal = GeoMath.bearingToCardinal(bearingDegrees)
        val zone = ProximityZone.fromDistanceMeters(distanceMeters)

        val next = _state.value.copy(
            isTrackingActive = true,
            userLat = smoothed.latitude,
            userLon = smoothed.longitude,
            rawLat = location.latitude,
            rawLon = location.longitude,
            accuracyMeters = smoothed.accuracyMeters,
            smoothedSamples = smoothed.sampleCount,
            distanceMeters = distanceMeters,
            bearingDegrees = bearingDegrees,
            cardinalDirection = cardinal,
            proximityZone = zone,
            lastFixEpochMs = location.time,
            errorMessage = null
        )
        _state.value = next
        return next
    }
}
