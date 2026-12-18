![Gas banner](README banner.png)

# Gas – Football Sprint & Fatigue Tracker

Android app (Kotlin, Jetpack Compose) that turns a phone into a football fitness tracker. It records a training session with GPS and motion sensors and shows distance, speed, high-speed running, sprints and the point where performance drops (fatigue).

Mobile Development (BSCH-MD), Griffith College Dublin, Milestone 3.
Student: Vitor Lopes Medeiros (3143310)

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

## Optimization

- **LazyColumn with keys:** Home only draws the visible cards, and the session id as key lets Compose reuse them.
- **Room Flow:** the saved list updates by itself when a session is saved, with no refresh code.
- **One database:** created once in `MainActivity`; only the DAO is passed to the screens.
- **Save once:** a `savedThisSession` flag in the ViewModel prevents duplicate saves, and 0-second sessions are not saved.
- **Off the main thread:** the insert is a suspend function, so saving never freezes the screen.
- **Battery:** GPS updates once per second and fixes worse than 20 m are skipped. Only the gyroscope uses the fast sampling rate, and all sensor listeners are removed when the session stops or the screen is left.
- **Raw units stored:** speeds in m/s and distances in metres are converted only for display, so the unit switch also works on old sessions.
- **Small data:** only session totals are stored, never GPS points.
- **Release build:** R8 optimisation is enabled.

## Data and privacy

Only session totals are stored (duration, distance, speeds, sprints, fatigue point, steps, direction changes). GPS coordinates are never saved and nothing is sent to a server. Data stays in the app's private storage and is removed when the app is uninstalled.

## Repository

https://github.com/valm10/Android-Project-3143310

The full design documentation is submitted separately with this source code.
