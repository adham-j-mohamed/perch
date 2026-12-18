# Perch

A tiny system monitor that perches in your Android status bar.

Perch shows live CPU, GPU, RAM and temperature right next to the battery icon, so you can see what your device is
doing without opening anything. No ads, no tracking, no internet permission.

```
CPU 1.8GHz · GPU 0.65GHz · RAM 62% · 34°C
```

## Status

v1 (overlay) available — prebuilt APKs are published on the Releases page. See Install below for how to install and
grant the required permissions.

## Install

- Download an APK named `perch-<version>.apk` from https://github.com/adham-j-mohamed/perch/releases
- On your device allow installs from unknown sources for the app you used to download the APK (browser or file manager).
- Open the APK to install Perch.
- Open Perch and grant the overlay permission when prompted, then tap Start in the app.

## Permissions and why

The README lists the exact `<uses-permission>` entries from `app/src/main/AndroidManifest.xml` and why each one is needed:

- android.permission.RECEIVE_BOOT_COMPLETED: restart the overlay after a reboot if the user enabled that behaviour.
- android.permission.POST_NOTIFICATIONS: show the overlay's notification on modern Android so users can access controls.
- android.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS: guide the user to exempt Perch from battery optimizations on systems that may stop background services.
- android.permission.SYSTEM_ALERT_WINDOW: allow Perch to draw the overlay into the status bar.
- android.permission.FOREGROUND_SERVICE: run the overlay as a foreground service so it keeps running while visible.
- android.permission.FOREGROUND_SERVICE_SPECIAL_USE: declare the special-use subtype for the foreground service (status-bar overlay).
- io.github.adhamjmohamed.perch.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION: an app-declared permission used internally to protect dynamically registered receivers and avoid accidental access from other apps.

## What it shows

- CPU frequency (per core when available)
- GPU frequency
- RAM usage as a percentage
- Battery temperature
- Optional: refresh rate when available

## Keep Perch running (HyperOS)

HyperOS (Xiaomi) may stop background services unless the app is exempted from battery optimizations and Autostart is enabled. Perch includes a small in-app guide under "Keep Perch running" that opens the following settings screens:

1. Battery: opens "Ignore battery optimizations" for Perch, or falls back to the app details settings.
2. Autostart (HyperOS / Xiaomi only): opens Xiaomi's Autostart management screen, or falls back to the app details settings.
3. Overlay permission: opens the system overlay permission screen for Perch.

Open the guide from the main screen and follow the three steps. Autostart is shown only on Xiaomi-family devices.

## Power mode (Planned)

A future "power mode" will expose a wireless debugging connection (no extra apps) for measuring real CPU and GPU load in
percent and a list of apps by RAM usage with Close controls. This feature is planned and not present in the current release.

## Build from source

Once per machine run:

```
./scripts/setup-toolchain.sh
```

To build locally:

```
./scripts/build.sh
```

Run tests:

```
./gradlew test --console=plain
```

Releasing: use `scripts/release.sh <version>` to produce a signed release APK and (optionally) create a GitHub Release. Agents must run only the dry-run mode: `PERCH_KEYSTORE_DIR=$(mktemp -d) scripts/release.sh --dry-run <version>`.

## License

Apache-2.0. See [LICENSE](LICENSE).

## Requirements

Android 8.0 or newer. Developed and tested on a Xiaomi Redmi Pad 2 (HyperOS).
