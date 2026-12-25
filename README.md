# L2TvLauncher Shield (fork)

[![CI](https://github.com/tomaszjl/L2TvLauncher/actions/workflows/ci.yml/badge.svg)](https://github.com/tomaszjl/L2TvLauncher/actions/workflows/ci.yml)
[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](LICENSE)

An NVIDIA Shield-optimized fork of
[LeanBitLab/L2TvLauncher](https://github.com/LeanBitLab/L2TvLauncher), the
ultra-lightweight Kotlin Android TV launcher. GPL-3.0, no ads, no tracking.

This fork installs **alongside** the official app (`dev.tjl.l2shield` vs
`com.leanbitlab.l2tvlauncher`) so it can be tested without losing the original.
Layouts/backups are fully compatible.

## Shield optimization

On the Shield (Android 11, 4K panel, 33 installed apps, six Favorites), upstream
L2TvLauncher used **~137–143 MB PSS** on the home screen. Most of that was not
the app's Java heap (~4–9 MB), but hardware-rendered graphics: ~68 MB native
heap plus ~32 MB EGL/GPU buffers.

This fork disables hardware acceleration for both the home screen activity and
the built-in OLED clock screensaver:

```xml
<activity
    android:name=".ui.LauncherActivity"
    android:hardwareAccelerated="false"
    ... />
<activity
    android:name=".ui.OledScreensaverActivity"
    android:hardwareAccelerated="false"
    ... />
```

Measured on the same Shield with the same six Favorites:

| Build | Total PSS | Native heap | EGL / graphics |
|---|---:|---:|---:|
| Upstream release | ~137 MB | ~70 MB | ~32 MB |
| Fork baseline (same source, new id) | 143 MB | 67.7 MB | 35 MB |
| **Fork, software-rendered home (gradient, shield.2)** | **37–43 MB steady** | **6.5–6.8 MB** | **8.8–10.3 MB** |
| Fork, screen saver left hardware-accelerated | ~113 MB after idle | ~67.7 MB | 8.8 MB |
| **Fork shield.3+, 1080p wallpaper, after screensaver** | **46–48 MB** | **10.6–11.8 MB** | **8.8 MB** |

The fork is ~66% lighter in PSS than upstream on this Shield and beats the
README's 59 MB target. The launcher activity uses software rendering because the
home screen is a static card row. The OLED clock is only a few text views, so it
is also software-rendered: otherwise starting the screensaver once initializes
HWUI's ~65 MB native heap in the same process and it does not drop back after
the clock exits. The shield.3 numbers include a 1080p RGB_565 day/night
wallpaper (~4 MB native), one activity, D-pad navigation, settings, backup
restore and a start/exit cycle of the software-rendered screensaver.

Wallpaper decoding follows the current window size, capped at 4K
(3840×2160), and the cache records the target size so switching a display
between 1080p and 4K decodes the picture again for the new size. A 1080p window
still decodes at 1080p; a 4K window decodes a 4K source at full resolution
(RGB_565, ~16.6 MB instead of ~4.1 MB). On the Shield's 1080p logical UI
(`wm size` override) a 4K picture is therefore downscaled to 1080p; set the UI
to 3840×2160 (with density 640 to keep the same layout scale) to show it at 4K.

If software rendering ever feels sluggish on a busier home screen, the change is
two manifest attributes and easy to revert or gate behind a product flavor.

## Changes from upstream

- `applicationId = "dev.tjl.l2shield"`, label **L2TvLauncher Shield**
- `versionCode = 10004`, `versionName = "1.0.0-shield.4"`
- `android:hardwareAccelerated="false"` on `LauncherActivity` and
  `OledScreensaverActivity`
- Wallpapers decode at the window's resolution, up to 3840×2160 (4K), instead
  of being capped at 1920×1080
- Official `com.leanbitlab.l2tvlauncher` / `.debug` packages are excluded from
  the fork's app grid so installing alongside does not add a stray card
  (covered by `AppRepositoryTest`)
- Fork CI workflow and Dependabot config
- Everything else (UI, features, backup format, Home button fix, etc.) is
  unchanged upstream L2TvLauncher 1.0.0.

## Install

Build the signed release APK locally (no official LeanBitLab signing key needed):

```bash
export ANDROID_HOME="$HOME/Android/Sdk"
export KEYSTORE_FILE="$PWD/.signing/shield.keystore"
export KEYSTORE_PASSWORD=android
export KEY_ALIAS=shield
export KEY_PASSWORD=android
./gradlew :app:assembleRelease
adb install -r app/build/outputs/apk/release/app-release.apk
```

A debug build is also available with `./gradlew :app:assembleDebug` (package id
`dev.tjl.l2shield.debug`).

To migrate a layout from the official app, export a backup in L2TvLauncher
(**Settings → Backup & Restore → Export Backup**) and restore that JSON in this
fork (**Settings → Backup & Restore → Restore Backup**).

## Moving from official L2 on the Shield

1. Install the fork APK.
2. Grant it **Home button fix** (accessibility) or set
   `dev.tjl.l2shield` as the HOME role.
3. Restore the official backup.
4. Disable/uninstall the official `com.leanbitlab.l2tvlauncher` when ready.

```bash
# Example: Home role to the fork
adb shell cmd role add-role-holder --user 0 android.app.role.HOME dev.tjl.l2shield

# Enable the fork's Home button fix alongside other accessibility services
adb shell settings put secure enabled_accessibility_services \
  "com.leanbitlab.l2tvlauncher/com.leanbitlab.ltvL.LauncherAccessibilityService:dev.tjl.l2shield/com.leanbitlab.ltvL.LauncherAccessibilityService"
```

## Build and tests

Requirements: JDK 17+ (CI uses Temurin 21), Android SDK platform 36, build-tools
36.0.0.

```bash
python3 tools/check-strings.py
./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug :app:assembleRelease
```

Upstream documentation, features and screenshots remain in
[`README.upstream.md`](README.upstream.md) and
[LeanBitLab/L2TvLauncher](https://github.com/LeanBitLab/L2TvLauncher).

## Credits and license

Forked from [LeanBitLab/L2TvLauncher](https://github.com/LeanBitLab/L2TvLauncher),
which is a Kotlin rewrite of LTvLauncher (forked from FLauncher by osrosal,
originally by etienn01). Licensed under **GPL-3.0**; see [`LICENSE`](LICENSE).
Upstream copyright and attribution remain with the LeanBitLab contributors.
