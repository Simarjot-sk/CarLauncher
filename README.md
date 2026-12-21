# Car Launcher

A clean, lightweight landscape Android home launcher designed for car head units and mounted tablets. Built with Kotlin, ViewBinding, and Material You expressive custom shapes.

## Features

- **Immersive Dashboard** — Fullscreen landscape `HOME` launcher that hides system bars across resume transitions and blocks the back button on the root screen.
- **Digital Clock & Date Widget** — High-contrast `HH:mm` clock and `EEE, d MMM` date pill set inside a custom squircle widget (`PixelShapeView`).
- **Live GPS Speedometer** — Circular arc gauge (`SpeedArcView`, `0–140 km/h`) powered by Android `LocationManager` (`500 ms` update interval) with:
  - Low-speed GPS drift filtering (`< 2.0 km/h` clamped to `0 km/h`).
  - Live status pill: *Waiting for permission…*, *GPS Permission Denied*, *GPS Disabled*, *Searching for GPS…*, and *GPS Connected*.
- **Bottom Quick Dock** — Fast access to **Car Play** (`com.shihab.diplay`) and **All Apps**.
- **App Drawer** — Fullscreen 5-column grid (tailored for `1024×600` landscape displays) listing all launchable installed apps alphabetically alongside a built-in **Launcher Settings** shortcut.
- **Default Launcher Management** — Dedicated **Launcher Settings** screen to set or remove Car Launcher as the default Home app:
  - Uses `RoleManager` (`ROLE_HOME`) on Android 10+ (API 29+).
  - Falls back to `ACTION_HOME_SETTINGS`, app details, and general Settings (plus `clearPackagePreferredActivities` on pre-Android 10 head units).
  - Displays the current app version name and version code.
- **Direct Boot Aware** — Declared with `directBootAware="true"` and waits for `ACTION_USER_UNLOCKED` before requesting location permissions or launching apps.

## Custom Views

| View | Purpose |
| --- | --- |
| `PixelShapeView` | Renders custom filled vector shapes (`wavy_circle`, `clover`, `pebble`, `squircle`) configurable via XML attributes. |
| `SpeedArcView` | Draws a `270°` rounded speed arc gauge against a configurable `maxSpeed` (default `140f` km/h). |

## Project Structure

```text
app/src/main/java/com/simarjot/carlauncher/
├── core/
│   ├── launcher/          # AppLauncher, DefaultLauncherManager
│   ├── location/          # GpsSpeedTracker, GpsStatus, SpeedCalculator
│   └── ui/                # ImmersiveActivity base class
├── data/
│   ├── model/             # AppInfo, AppLaunchTarget
│   └── repository/        # InstalledAppsRepository
└── ui/
    ├── dashboard/         # MainActivity, DashboardViewModel, PixelShapeView, SpeedArcView
    ├── drawer/            # AppDrawerActivity, AppDrawerViewModel, AppGridAdapter
    └── settings/          # LauncherSettingsActivity, LauncherSettingsViewModel
```

## Tech Stack

- **Language:** Kotlin (Java 11 target)
- **UI:** XML Layouts + ViewBinding + Material Components (`1.10.0`) + ConstraintLayout (`2.1.4`)
- **Architecture:** MVVM with `ViewModel`, `StateFlow`, and `repeatOnLifecycle`
- **Build:** Gradle `9.6.0` · Android Gradle Plugin `9.4.1` · Min SDK `26` (Android 8.0) · Compile / Target SDK `37`

## Getting Started

### Prerequisites
- Android Studio (with JDK 11+ / Gradle 9.6 compatible JBR)
- Android SDK 37
- An Android device, emulator, or head unit running Android 8.0+ (API 26+)

### Build & Run
1. Clone the repository:
   ```bash
   git clone https://github.com/Simarjot-sk/CarLauncher.git
   cd CarLauncher
   ```
2. Open the project in Android Studio and let Gradle sync, or build from the command line:
   ```bash
   ./gradlew assembleDebug
   ```
3. Run unit tests:
   ```bash
   ./gradlew test
   ```

## Permissions

| Permission | Reason |
| --- | --- |
| `ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION` | Reading GPS speed updates for the dashboard speedometer. |
| `QUERY_ALL_PACKAGES` | Listing installed launchable applications in the app drawer. |

## Customization

- **Car Play dock target:** Update `PKG_CARPLAY` in [`MainActivity.kt`](app/src/main/java/com/simarjot/carlauncher/ui/dashboard/MainActivity.kt) if your CarPlay/projection app uses a different package name.
- **Speedometer range:** Adjust `maxSpeed` in [`SpeedArcView.kt`](app/src/main/java/com/simarjot/carlauncher/ui/dashboard/SpeedArcView.kt) (default `140f` km/h).
- **Drift threshold:** Adjust `MIN_SPEED_THRESHOLD_KMH` in [`SpeedCalculator.kt`](app/src/main/java/com/simarjot/carlauncher/core/location/SpeedCalculator.kt) (default `2.0f` km/h).
- **App drawer grid:** Adjust `GRID_COLUMNS` in [`AppDrawerActivity.kt`](app/src/main/java/com/simarjot/carlauncher/ui/drawer/AppDrawerActivity.kt) (default `5`).
