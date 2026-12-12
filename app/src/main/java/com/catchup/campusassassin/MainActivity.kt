package com.catchup.campusassassin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.catchup.campusassassin.location.HuntingController
import com.catchup.campusassassin.sensor.CompassTracker
import com.catchup.campusassassin.service.LocationTrackingService
import com.catchup.campusassassin.ui.PermissionGate
import com.catchup.campusassassin.ui.RadarScreen
import com.catchup.campusassassin.ui.theme.CampusAssassinTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            CampusAssassinTheme {
                val compassTracker = remember { CompassTracker(applicationContext) }
                val uiState by HuntingController.state.collectAsStateWithLifecycle()
                val azimuth by compassTracker.azimuthDegrees.collectAsStateWithLifecycle()
                val compassAvailable by compassTracker.isAvailable.collectAsStateWithLifecycle()

                DisposableEffect(compassTracker) {
                    compassTracker.start()
                    onDispose { compassTracker.stop() }
                }

                LaunchedEffect(azimuth) {
                    HuntingController.updateCompassAzimuth(azimuth)
                }

                PermissionGate(
                    onLocationGranted = {
                        if (!HuntingController.state.value.isTrackingActive) {
                            LocationTrackingService.start(applicationContext)
                        }
                    }
                ) { hasNotificationPermission ->
                    RadarScreen(
                        state = uiState,
                        compassAvailable = compassAvailable,
                        hasNotificationPermission = hasNotificationPermission,
                        onToggleCompassRotation = { enabled ->
                            HuntingController.setRotateWithCompass(enabled)
                        },
                        onStartHunt = {
                            LocationTrackingService.start(applicationContext)
                        },
                        onStopHunt = {
                            LocationTrackingService.stop(applicationContext)
                        }
                    )
                }
            }
        }
    }
}
