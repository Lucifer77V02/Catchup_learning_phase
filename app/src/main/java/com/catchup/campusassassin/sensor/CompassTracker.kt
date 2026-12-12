package com.catchup.campusassassin.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.catchup.campusassassin.domain.GeoMath
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Tracks the phone's magnetic/rotation compass azimuth in degrees [0, 360).
 * Uses TYPE_ROTATION_VECTOR when available and falls back to Accelerometer + Magnetometer.
 */
class CompassTracker(context: Context) : SensorEventListener {

    private val sensorManager =
        context.applicationContext.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    private val rotationSensor: Sensor? =
        sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    private val accelSensor: Sensor? =
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val magnetSensor: Sensor? =
        sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

    private val _azimuthDegrees = MutableStateFlow<Float?>(null)
    val azimuthDegrees: StateFlow<Float?> = _azimuthDegrees.asStateFlow()

    private val _isAvailable = MutableStateFlow(
        rotationSensor != null || (accelSensor != null && magnetSensor != null)
    )
    val isAvailable: StateFlow<Boolean> = _isAvailable.asStateFlow()

    private val rotationMatrix = FloatArray(9)
    private val orientationAngles = FloatArray(3)
    private val lastAccel = FloatArray(3)
    private val lastMagnet = FloatArray(3)
    private var hasAccel = false
    private var hasMagnet = false
    private var smoothedAzimuth: Float? = null

    fun start() {
        if (rotationSensor != null) {
            sensorManager.registerListener(this, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        } else if (accelSensor != null && magnetSensor != null) {
            sensorManager.registerListener(this, accelSensor, SensorManager.SENSOR_DELAY_UI)
            sensorManager.registerListener(this, magnetSensor, SensorManager.SENSOR_DELAY_UI)
        } else {
            _isAvailable.value = false
        }
    }

    fun stop() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        val rawAzimuth: Float = when (event.sensor.type) {
            Sensor.TYPE_ROTATION_VECTOR -> {
                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                SensorManager.getOrientation(rotationMatrix, orientationAngles)
                normalizeDegrees(Math.toDegrees(orientationAngles[0].toDouble()).toFloat())
            }

            Sensor.TYPE_ACCELEROMETER -> {
                System.arraycopy(event.values, 0, lastAccel, 0, 3)
                hasAccel = true
                if (!hasMagnet) return
                computeFallbackAzimuth() ?: return
            }

            Sensor.TYPE_MAGNETIC_FIELD -> {
                System.arraycopy(event.values, 0, lastMagnet, 0, 3)
                hasMagnet = true
                if (!hasAccel) return
                computeFallbackAzimuth() ?: return
            }

            else -> return
        }

        // Circular low-pass filter to eliminate compass jitter across 0°/360°.
        val previous = smoothedAzimuth
        val next = if (previous == null) {
            rawAzimuth
        } else {
            val delta = GeoMath.shortestAngleDelta(previous, rawAzimuth)
            normalizeDegrees(previous + ALPHA * delta)
        }
        smoothedAzimuth = next
        _azimuthDegrees.value = next
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private fun computeFallbackAzimuth(): Float? {
        val ok = SensorManager.getRotationMatrix(rotationMatrix, null, lastAccel, lastMagnet)
        if (!ok) return null
        SensorManager.getOrientation(rotationMatrix, orientationAngles)
        return normalizeDegrees(Math.toDegrees(orientationAngles[0].toDouble()).toFloat())
    }

    private fun normalizeDegrees(deg: Float): Float {
        return ((deg % 360f) + 360f) % 360f
    }

    private companion object {
        const val ALPHA = 0.18f
    }
}
