# Perch

A tiny system monitor that perches in your Android status bar.

Perch shows live CPU, GPU, RAM and temperature right next to the battery icon, so you can see what your device is
doing without opening anything. No ads, no tracking, no internet permission.

```
CPU 1.8GHz · GPU 0.65GHz · RAM 62% · 34°C
```

## Status

Early development. Nothing to install yet.

## Planned

- **v1 – overlay:** CPU and GPU frequency, RAM usage and battery temperature in the status bar, updated every
  second and paused while the screen is off. Pause/Close from the notification. Follows the system theme.
- **v2 – power mode:** a built-in wireless debugging connection (no extra apps) for real CPU and GPU load in
  percent, plus a list of apps by RAM usage with a Close button.

## License

Apache-2.0. See [LICENSE](LICENSE).

## Requirements

Android 8.0 or newer. Developed and tested on a Xiaomi Redmi Pad 2 (HyperOS).

## Build from source

CI runs `./gradlew test assembleDebug` on every pull request. To build locally run:

```
./gradlew test assembleDebug --console=plain
```

Releasing: use `scripts/release.sh <version>` to produce a signed release APK and (optionally) create a GitHub Release. Agents must run only the dry-run mode: `PERCH_KEYSTORE_DIR=$(mktemp -d) scripts/release.sh --dry-run <version>`.

## Permissions

Perch does not request INTERNET. It requires the following permissions:

- android.permission.RECEIVE_BOOT_COMPLETED: to optionally restart the overlay after a reboot.
- android.permission.POST_NOTIFICATIONS: to show the overlay notification on modern Android.
- android.permission.SYSTEM_ALERT_WINDOW: to draw the overlay.
- android.permission.FOREGROUND_SERVICE and android.permission.FOREGROUND_SERVICE_SPECIAL_USE: to run the overlay as a foreground service.
- android.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS: to request that the system exempts Perch from battery optimizations on devices (HyperOS) that kill background services. This is not requested automatically; Perch shows a guide to open the right settings screens.

## Keep Perch running (HyperOS)

HyperOS (Xiaomi) may stop background services unless the app is exempted from battery optimizations and Autostart is enabled. Perch includes a small in-app guide under "Keep Perch running" that opens the following settings screens:

1. Battery: opens "Ignore battery optimizations" for Perch, or falls back to the app details settings.
2. Autostart (HyperOS / Xiaomi only): opens Xiaomi's Autostart management screen, or falls back to the app details settings.
3. Overlay permission: opens the system overlay permission screen for Perch.

Open the guide from the main screen and follow the three steps. Autostart is shown only on Xiaomi-family devices.
