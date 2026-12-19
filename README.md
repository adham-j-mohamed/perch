# Perch

A tiny system monitor that perches in your Android status bar.

Perch shows live CPU, GPU, RAM and temperature right next to the battery icon, so you can see what your device is
doing without opening anything. No ads, no tracking. Perch never talks to the internet. The only network permission is used for Power mode's local connection to your own device.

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

## What it shows

- CPU frequency (per core when available)
- GPU frequency
- RAM usage as a percentage
- Battery temperature
- Optional: refresh rate when available

Note: when Power mode is connected, the overlay also shows CPU and GPU load in percent in addition to frequencies.
## Keep Perch running (HyperOS)

HyperOS (Xiaomi) may stop background services unless the app is exempted from battery optimizations and Autostart is enabled. Perch includes a small in-app guide under "Keep Perch running" that opens the following settings screens:

1. Battery: opens "Ignore battery optimizations" for Perch, or falls back to the app details settings.
2. Autostart (HyperOS / Xiaomi only): opens Xiaomi's Autostart management screen, or falls back to the app details settings.
3. Overlay permission: opens the system overlay permission screen for Perch.

Open the guide from the main screen and follow the three steps. Autostart is shown only on Xiaomi-family devices.

## Power mode (optional)

Power mode is an optional feature that, when enabled, opens a local ADB-over-TLS connection to your device's own
adbd (wireless debugging). It is used only to read more accurate CPU/GPU load and per-app RAM usage. Power mode requires
Android 11 (API 30) or newer and a Wi‑Fi connection (the local ADB connection uses the device's wireless debugging).

- Apps by RAM: when Power mode is connected Perch can list apps ordered by memory usage and offer a Close button to
  force-stop selected apps (requires QUERY_ALL_PACKAGES on Android 11+).

Pairing from the device: open Settings → Perch → Power mode and follow the three-step guide:

1. Enable Developer options (tap Build number 7 times).
2. Enable Wireless debugging.
3. Tap "Pair device with pairing code" and enter the six-digit code shown in the system pairing dialog (or use the
   notification reply field provided by Perch).

If pairing succeeds Perch will store that Power mode is enabled in the app preferences. Once paired the app can
re-enable Wireless debugging and reconnect automatically after a reboot or Wi‑Fi change; if automatic reconnect fails
after a few attempts a Reconnect button will appear in the overlay notification so you can retry manually. If pairing
fails you will be prompted to try again. See the app's Settings → Power mode screen for details.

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

Releasing: use `scripts/release.sh <version>` to produce a signed release APK and (optionally) create a GitHub Release. Agents must run only the dry-run mode: `PERCH_KEYSTORE_DIR=$(mktemp -d) scripts/release.sh --dry-run <version>`. To perform a real release (create a git tag and GitHub release) explicitly set `ALLOW_REAL_RELEASE=1` and run the script from the `main` branch; automation should avoid this and prefer `--dry-run`.

## License

Apache-2.0. See [LICENSE](LICENSE).

## Requirements

Android 8.0 or newer. Developed and tested on a Xiaomi Redmi Pad 2 (HyperOS).
