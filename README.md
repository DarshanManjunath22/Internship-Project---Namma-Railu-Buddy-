NammaRailu Buddy

NammaRailu Buddy is an Android application developed for Karnataka local and passenger train commuters. The app provides realtime train platform updates, crowd reporting, coach guidance, and destination alarms to improve daily railway travel experience.

Features

  Realtime Platform Information Board
  Crowd-Sourced Platform Confirmation
  Crowd Density Reporting
  Coach Position Guide
  Destination Alarm using Geofencing
  Firebase Realtime Database Integration
  Material 3 UI Design
  English & Kannada Support


## Project layout

```
app/src/main/java/com/nammarailu/buddy/
├── NammaRailuApp.kt
├── data/
│   ├── local/   (Room DB, DAOs, SeedData)
│   ├── model/   (District, Station, Train, CoachLayout, PlatformInfo)
│   ├── prefs/   (UserPrefs DataStore)
│   ├── remote/  (FirebasePlatformSource)
│   └── repository/ (TrainRepository)
├── service/
│   ├── AlarmForegroundService.kt
│   └── GeofenceHelper.kt
├── receiver/GeofenceBroadcastReceiver.kt
├── ui/
│   ├── SplashActivity.kt
│   ├── MainActivity.kt
│   ├── login/LoginActivity.kt
│   ├── onboarding/  (Activity + 4 fragments + shared ViewModel)
│   ├── home/HomeFragment.kt
│   ├── platform/    (PlatformBoardFragment + Adapter)
│   ├── coach/CoachPositionFragment.kt
│   ├── alarm/       (SetAlarmFragment + ActiveAlarmActivity)
│   └── profile/ProfileFragment.kt
└── util/   (Constants, PermissionHelper)
```

## Tech stack

- **IDE**: Android Studio Hedgehog or newer
- **Min SDK**: 24 • **Target SDK**: 34
- **Kotlin**: 1.9.22 • **AGP**: 8.2.2 • **Gradle**: 8.5
- **Room** 2.6.1 (KSP), **Navigation** 2.7.7, **DataStore** 1.0, **Material3** 1.11
- **Firebase BoM** 32.7.4 (Auth + RTDB + Messaging)
- **Play Services Location** 21.2.0 (FusedLocation + Geofencing)

## Setting up

1. Open the project in Android Studio (`File → Open` → root folder).
2. Let Gradle sync. Wrapper is configured for Gradle 8.5; AS will download it.
3. **(Optional but required for live Firebase features)** create a Firebase project,
   register the app with the package `com.nammarailu.buddy`, download
   `google-services.json`, and drop it into `app/`. The project's
   `app/build.gradle.kts` will auto-detect it and enable the Firebase Gradle plugin.
   Without it the app still runs end-to-end using the local Room data + mock platform
   board entries.
4. Run the **app** configuration on a device or emulator with **Google Play Services**
   (geofencing requires it).

### Permissions

On first launch the app requests fine + coarse location and POST_NOTIFICATIONS.
Android 10+ requires the user to additionally grant **background location** for the
geofence to fire when the screen is off — the app prompts for this separately.

## Firebase Realtime Database schema

platform_info/<station_code>/<train_number>      (live PlatformInfo)
platform_pings/<station_code>/<train_number>     (crowd-sourced platform votes)
crowd_reports/<train_number>/<coach_segment>     (crowd density)
users/<uid>                                      (profile)
```
Minimum Requirements

    Android Studio Hedgehog or newer
    Min SDK 24
    Target SDK 34
    Developed As

Internship Project – Smart Railway Companion Application