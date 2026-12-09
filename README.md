# CatchUp – GPS Radar

A small Android app for the catch_up Learning Phase 2 task (Campus Assassin mini project, ACM NITK).

There is no map. The screen is a radar: you are the dot in the middle, and the prey is a dot placed by how far away it is and in which direction. The prey is a fixed campus point for now (NITK, 13.011846, 74.794848).

## Download

The APK is on the [Releases](https://github.com/n0b07/CatchUp/releases) page. Install it on an Android 8.0+ phone (you may need to allow installing from unknown sources).

## Features

- **Location permission** asked at runtime, with a separate screen for every answer: never asked, approximate only, denied, and denied twice (opens Settings). Coming back from Settings is picked up automatically.
- **Live GPS** from `FusedLocationProviderClient`, high accuracy, about every 2 seconds.
- **Distance and direction** to the prey, using the Haversine formula and the initial bearing, shown in metres or km plus a compass direction (for example `NE (47°)`).
- **Radar** drawn on a Compose `Canvas`, with rings at 100 m, 500 m and 1 km. A square-root scale gives close distances more room; anything past 1 km sits on the edge.
- **Zones**: Cold (> 500 m, blue), Warm (100–500 m, orange), Hot (< 100 m, red). The zone word and the prey dot take the zone colour.
- **Compass rotation (bonus)**: the radar turns with the phone using the rotation vector sensor, with a full dial (ticks, N/E/S/W, degrees) and a fixed marker for the way you face. The heading is smoothed and has a 2° dead zone so the dial stays still when the phone does.
- **GPS smoothing (bonus)**: a 4-point moving average evens out GPS jitter. A Kalman filter is left for later.
- **Level 2, Foreground Service**: "Start hunting" runs tracking in a foreground service with a persistent notification such as "Hunting active – prey 120 m NE" and a Stop button. It keeps working when the app is minimised.

## How it works

```
Google location service
  → LocationUpdates.kt   callbackFlow: a Flow<Location>, one update about every 2 s
  → Smoothing.kt         moving average of the last 4 points
  → RadarViewModel.kt    StateFlow of the latest location (and compass heading)
  → RadarScreen.kt       distance, bearing, zone → RadarView + text
```

`LocationPermission.kt` sits in front of all of it: nothing runs until precise location is allowed. `TrackingService.kt` runs the same location flow on its own while hunting, so it keeps going when the app is in the background.

## Project structure

| File | What it does |
| --- | --- |
| `MainActivity.kt` | Entry point; wraps the app in the permission gate |
| `LocationPermission.kt` | Runtime location permission and its five states |
| `LocationUpdates.kt` | Fused location updates as a Flow |
| `Smoothing.kt` | Moving average for GPS points |
| `Compass.kt` | Compass heading from the rotation vector sensor, plus smoothing and dead zone |
| `RadarViewModel.kt` | Holds the latest location and heading across rotations |
| `GeoMath.kt` | Haversine distance, bearing, compass direction names |
| `Zone.kt` | Hot / Warm / Cold from a distance |
| `Prey.kt` | The hardcoded prey coordinate |
| `RadarScreen.kt` | The main screen layout |
| `RadarView.kt` | The radar and compass dial drawing |
| `HuntButton.kt` | Start / Stop hunting, and the notification permission on Android 13+ |
| `TrackingService.kt` | Foreground service, live notification and Stop action |

## Build and run

1. Open the project in Android Studio and let Gradle sync.
2. Run the `app` configuration on a phone or emulator (Android 8.0, API 26, or newer).
3. On the emulator, set a location from Extended Controls → Location, and turn the phone from Extended Controls → Virtual sensors to test the compass.

Unit tests (run on the computer, no emulator): `GeoMathTest`, `ZoneTest`, `MovingAverageTest`, `HeadingSmootherTest`. Right-click a test file → Run, or `./gradlew test`.

## Tech

Kotlin, Jetpack Compose, Material 3, Google Play services location, Kotlin coroutines and Flow, AndroidX ViewModel and Lifecycle, Android sensors, foreground service with notifications.

## AI assistance

I used AI assistance while building this, mainly to explain concepts used throughout the project and to help write and review code step by step. I went through and tested every part myself.
