# Campus Assassin — GPS Radar App (Learning Phase 2)

An Android mini-project built with **Kotlin** and **Jetpack Compose** that turns your phone into a map-free tactical GPS radar for Campus Assassin.

---

## Features Implemented

- **Runtime Location & Notification Permissions (`PermissionGate.kt`)**
  - Requests `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`, and `POST_NOTIFICATIONS` (Android 13+) at runtime.
  - Handles denied and permanently-denied states gracefully with clear rationale UI, a retry trigger, and an **Open App Settings** fallback.
- **High-Accuracy Live GPS (`HuntingController.kt`)**
  - Uses Google Play Services `FusedLocationProviderClient` with `Priority.PRIORITY_HIGH_ACCURACY` (2 s interval, 1 s min interval).
- **Map-Free Tactical Radar (`RadarCanvas.kt`)**
  - Pure Jetpack Compose `Canvas` radar with concentric distance rings (`100 m`, `300 m`, `500 m`, `600 m+`), animated sweep beam, and N/E/S/W markers.
  - **You** are the pulsing green dot at the centre; **Prey** is plotted by distance and bearing using a hardcoded campus coordinate (`CampusTargets.DEFAULT_PREY`).
- **Haversine Distance & Bearing (`GeoMath.kt`)**
  - Computes great-circle distance in meters/km and initial forward bearing (`0°–360°` + 8-wind cardinal direction `N`, `NE`, `E`, `SE`, `S`, `SW`, `W`, `NW`).
- **Proximity Zones (`ProximityZone.kt`)**
  - **Cold**: `> 500 m` (sky blue)
  - **Warm**: `100–500 m` (amber)
  - **Hot**: `< 100 m` (crimson)
- **Bonus — Compass Rotation & GPS Jitter Smoothing**
  - **Compass Rotation (`CompassTracker.kt`)**: Uses `TYPE_ROTATION_VECTOR` (with Accelerometer + Magnetometer fallback) and circular low-pass filtering so the radar rotates smoothly with your phone's heading (toggleable between **Compass-Up** and **North-Up**).
  - **GPS Smoothing (`LocationSmoother.kt`)**: Sliding-window **Moving Average** filter (`windowSize = 5`) behind a `LocationSmoother` interface, ready to swap in a 2D Kalman filter later.
- **Level 2 — Foreground Service (`LocationTrackingService.kt`)**
  - Runs live GPS tracking inside an Android `location` Foreground Service so tracking continues when the app is minimized.
  - Displays a persistent notification (`"Hunting active – prey 120 m NE"`) with live zone metadata and a **Stop** action button.

---

## Project Structure

```text
app/src/main/java/com/catchup/campusassassin/
├── MainActivity.kt                  # Compose host, lifecycle & compass wiring
├── domain/
│   ├── GeoMath.kt                   # Haversine distance, initial bearing, cardinals
│   ├── LocationSmoother.kt          # MovingAverageLocationSmoother (Kalman-ready interface)
│   ├── PreyTarget.kt                # Hardcoded campus prey coordinate
│   └── ProximityZone.kt             # Cold (>500m), Warm (100-500m), Hot (<100m)
├── location/
│   ├── HuntingController.kt         # FusedLocationProviderClient + state updates
│   └── RadarState.kt                # Immutable RadarUiState & notification text formatter
├── sensor/
│   └── CompassTracker.kt            # Rotation vector / accel+magnet compass azimuth
├── service/
│   └── LocationTrackingService.kt   # Level 2 Foreground Service + Stop notification action
└── ui/
    ├── PermissionGate.kt            # Runtime permission flow + denied fallback
    ├── RadarCanvas.kt               # Pure Compose Canvas radar (no map)
    ├── RadarScreen.kt               # Telemetry cards, zone badge, service toggle
    └── theme/                       # Tactical dark radar colors & theme
```

---

## Changing the Hardcoded Prey Coordinate

Edit `CampusTargets.DEFAULT_PREY` in [`PreyTarget.kt`](app/src/main/java/com/catchup/campusassassin/domain/PreyTarget.kt):

```kotlin
val DEFAULT_PREY = PreyTarget(
    name = "Campus Quad (Prey)",
    latitude = 28.5450,
    longitude = 77.1926
)
```

---

## Build, Test & APK

### Run Unit Tests

```bash
./gradlew testDebugUnitTest
```

### Build Debug APK

```bash
./gradlew assembleDebug
```

The generated APK is output to:

```text
app/build/outputs/apk/debug/app-debug.apk
```

---

## Permissions Explained

| Permission | Purpose |
| --- | --- |
| `ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION` | Live GPS fixes via `FusedLocationProviderClient` |
| `FOREGROUND_SERVICE` / `FOREGROUND_SERVICE_LOCATION` | Keep GPS radar active when minimized (Android 14+ `location` type) |
| `POST_NOTIFICATIONS` | Display persistent `"Hunting active – prey ..."` notification on Android 13+ |
