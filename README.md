# Car Launcher

A clean, lightweight landscape Android home launcher designed for car head units and mounted tablets. Built with Kotlin, ViewBinding, and Material You expressive custom shapes.

## Screenshots

| Dashboard | App Drawer |
| --- | --- |
| ![Dashboard screenshot showing analog clock, digital time/date pill, GPS status, speedometer, and quick dock](docs/screenshots/dashboard.png) | ![App Drawer screenshot showing the 5-column grid of installed apps and Launcher Settings](docs/screenshots/app-drawer.png) |

## Motivation

Many budget and older Android car head units have limited RAM and CPU, so heavy launchers feel sluggish or waste the home screen on cluttered widgets and empty icon grids. Car Launcher was built to be a lightweight, no-bloat alternative that runs smoothly on less capable hardware while putting useful at-a-glance driving information—time, date, GPS status, and live speed—front and center.

## Features

- **Immersive Dashboard** — Fullscreen landscape `HOME` launcher that hides system bars across resume transitions and blocks the back button on the root screen.
- **Analog Clock & At-a-Glance Pill** — Scalloped 12-lobed analog clock (`PixelAnalogClockView`) with rounded Material You hands, an orbiting seconds dot, and a compact day-date label (`EEE d`), paired with a top-left `HH:mm` digital clock and `EEE, d MMM` date pill.
- **Live GPS Speedometer** — Rounded-square speedometer card (`PixelShapeView`) with a circular `270°` arc gauge (`SpeedArcView`, `0–140 km/h`), scale pips, lavender gradient sweep, and orbiting tip dot powered by Android `LocationManager` (`500 ms` update interval) with:
  - Low-speed GPS drift filtering (`< 2.0 km/h` clamped to `0 km/h`).
  - Live status pill: *Waiting for permission…*, *GPS Permission Denied*, *GPS Disabled*, *Searching for GPS…*, and *GPS Connected*.
- **Bottom Floating Quick Dock** — Fast access to **Car Play** (`com.shihab.diplay`) and **All Apps**.
- **App Drawer** — Fullscreen 5-column grid (tailored for `1024×600` landscape displays) listing all launchable installed apps alphabetically alongside a built-in **Launcher Settings** shortcut.
- **Default Launcher Management** — Dedicated **Launcher Settings** screen to set or remove Car Launcher as the default Home app:
  - Uses `RoleManager` (`ROLE_HOME`) on Android 10+ (API 29+).
  - Falls back to `ACTION_HOME_SETTINGS`, app details, and general Settings (plus `clearPackagePreferredActivities` on pre-Android 10 head units).
  - Displays the current app version name and version code.
- **Direct Boot Aware** — Declared with `directBootAware="true"` and waits for `ACTION_USER_UNLOCKED` before requesting location permissions or launching apps.

## Custom Views

| View | Purpose |
| --- | --- |
| `PixelAnalogClockView` | Renders a scalloped 12-lobed analog clock with rounded hands, an orbiting seconds dot, and a compact day-date label. |
| `PixelShapeView` | Renders custom filled vector shapes (`wavy_circle`, `clover`, `pebble`, `squircle`, `rounded_square`) configurable via XML attributes. |
| `SpeedArcView` | Draws a `270°` rounded speed arc gauge with scale pips, a gradient sweep, and an orbiting tip dot against a configurable `maxSpeed` (default `140f` km/h). |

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
    ├── dashboard/         # MainActivity, DashboardViewModel, PixelAnalogClockView, PixelShapeView, SpeedArcView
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
