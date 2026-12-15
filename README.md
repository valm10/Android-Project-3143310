# Gas – Football Sprint & Fatigue Tracker

Android app (Kotlin, Jetpack Compose) that turns a phone into a football fitness tracker. It records a training session with GPS and motion sensors and shows distance, speed, high speed running, sprints and the point where performance drops (fatigue).

Mobile Development (BSCH-MD), Griffith College Dublin.

## Features

- **Live session:** timer, speed, distance and peak speed, with start, pause and stop.
- **Sensors:** GPS (fused location), step counter and gyroscope (changes of direction).
- **Summary:** distance, duration, average and peak speed, high-speed running, sprints, fatigue point, steps, direction changes and a speed graph. Can be shared.
- **Saved sessions (new):** every finished session is stored in a Room database and listed on Home, newest first.
- **Comparison arrows (new):** green up / red down arrows for distance, peak speed and sprints against the previous session.
- **Records (new):** best peak speed, distance, sprints and high-speed distance, with dates.
- **Settings:** high-speed threshold (10–35 km/h) and speed unit (km/h and km, or mph and miles).

## Tech

| Area | Choice |
| --- | --- |
| Language / UI | Kotlin, Jetpack Compose, Material 3 |
| Navigation | Navigation Compose (Settings is a separate activity) |
| Storage | Room (`gas.db`, table `sessions`), SharedPreferences (`gas_settings`) |
| Sensors | Fused Location Provider, `TYPE_STEP_COUNTER`, `TYPE_GYROSCOPE` |
| Build | Android Gradle Plugin 9, Kotlin 2.2.10, KSP, R8 optimisation in release |
| SDK | minSdk 24, targetSdk 37 |

## Project structure

```
app/src/main/java/com/griffith/gas/
├── MainActivity.kt        # creates the database, hosts navigation
├── SettingsActivity.kt    # saves settings to SharedPreferences
├── data/                  # SessionEntity, SessionDao, GasDatabase (Room)
└── ui/
    ├── screen/            # Home, LiveSession, Summary, Records, Settings, analysis, units
    └── theme/             # colours, theme, typography
```

## How to run

1. Open the project in Android Studio.
2. Let Gradle sync (needs internet for dependencies).
3. Run on a phone or emulator with Android 7.0 (API 24) or newer.
4. Allow location and physical activity permissions when the app asks on Start. A real phone is needed for real GPS, steps and gyroscope data.

## Data and privacy

Only session totals are stored (duration, distance, speeds, sprints, fatigue point, steps, direction changes). GPS coordinates are never saved and nothing is sent to a server. Data stays in the app's private storage and is removed when the app is uninstalled.

## Repository

https://github.com/valm10/Android-Project-3143310

The full design documentation is submitted separately with this source code.
