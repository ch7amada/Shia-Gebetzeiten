# Shia Gebetszeiten

An offline Shia prayer-times app for Android, built with Kotlin and Jetpack Compose. It combines Hamburg-compatible astronomical calculations, a monthly calendar, and a Qibla compass in a Material 3 Expressive interface.

## Features

- **Today at a glance** — next obligatory prayer, live countdown, interval progress, and all daily prayer events.
- **Monthly calendar** — compare Fajr, Dhuhr, Asr, Maghrib, and Isha times and open any day in detail.
- **Qibla direction** — numeric bearing, distance to the Kaaba, live compass support, calibration guidance, and a static fallback for devices without sensors.
- **Offline location catalog** — select a city without geocoding or a network connection.
- **Manual locations** — enter coordinates and an IANA time zone, or explicitly request the device's current position.
- **Calculation controls** — high-latitude rule, Asr shadow factor, Imsak margin, and per-prayer minute corrections.
- **Personalization** — light, dark, and system themes, optional Android dynamic color, and 12/24-hour time formats.
- **Localization** — English, German, and Arabic, including RTL layouts.
- **Responsive navigation** — bottom navigation on compact screens and a navigation rail on wider screens.

## Calculation method

The local calculation engine uses a Hamburg compatibility profile:

| Parameter | Value |
| --- | --- |
| Fajr angle | 17.7° |
| Maghrib angle | 4.5° |
| Isha angle | 15.0° |
| Sunrise/sunset horizon | 0.833° |
| Altitude | 0 m |
| Iteration passes | 2 |

Available high-latitude rules are Middle of Night, Angle-Based, One Seventh, and None. Times are rounded to the nearest full minute after calculation and manual corrections are validated for chronological consistency.

> **Notice:** This is not an officially authorized calendar of the Islamic Centre Hamburg (IZH). Full seasonal identity with third-party calendars is not claimed until all seasonal reference checks are complete.

## Privacy

The app is designed to work entirely on-device:

- No `INTERNET` permission, backend, analytics, or tracking.
- No background location access, notifications, alarms, or background services.
- Location permission is optional and requested only after an explicit user action.
- Settings and the selected location are stored locally with Android DataStore.

## Tech stack

- Kotlin
- Jetpack Compose and Material 3 Expressive
- Navigation Compose with typed routes
- Android DataStore Preferences
- Kotlin coroutines and serialization
- Pure Kotlin calculation module with no Android or HTTP dependency
- JUnit and Compose UI tests

## Project structure

```text
app/                    Android app, UI, navigation, repositories, and resources
core/calculation/       Offline prayer-time and Qibla calculation engine
gradle/                 Version catalog and Gradle wrapper
```

## Requirements

- JDK 21
- Android SDK 37
- Android 8.0 (API 26) or newer to run the app

Set `ANDROID_HOME` to your Android SDK, or create `local.properties` with:

```properties
sdk.dir=/path/to/Android/Sdk
```

`local.properties` is intentionally ignored by Git.

## Build and run

```bash
./gradlew assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

Install it on a connected device or emulator:

```bash
adb install -r -t app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n de.gebetszeiten.hamburg/.MainActivity
```

## Checks

```bash
# JVM unit tests
./gradlew testDebugUnitTest

# Android lint
./gradlew lintDebug

# Instrumented Compose tests; requires a running device or emulator
./gradlew connectedDebugAndroidTest
```

## Contributing

Keep changes focused, preserve offline behavior and calculation compatibility, and run the relevant unit tests, lint, and build checks before opening a pull request. UI changes should consider light/dark themes, large text, RTL, reduced motion, and compact/expanded window sizes.

## License

This project is licensed under the [MIT License](LICENSE). Copies and substantial portions of the code must retain the copyright and license notice.
