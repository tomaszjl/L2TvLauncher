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

This fork disables hardware acceleration for the launcher activity:

```xml
<activity
    android:name=".ui.LauncherActivity"
    android:hardwareAccelerated="false"
    ... />
```

Measured on the same Shield with the same six Favorites:

| Build | Total PSS | Native heap | EGL / graphics |
|---|---:|---:|---:|
| Upstream release | ~137 MB | ~70 MB | ~32 MB |
| Fork baseline (same source, new id) | 143 MB | 67.7 MB | 35 MB |
| **Fork, software-rendered** | **37.4 MB** | **6.6 MB** | **8.8 MB** |

After opening and closing the settings drawer, the fork settles around ~53 MB
PSS — still well below the README's 59 MB target and ~74% below upstream on
this Shield. The home screen is a static card row, so software rendering is
visually indistinguishable here; D-pad navigation, settings and backup restore
were verified on-device.

If software rendering ever feels sluggish on a busier home screen, the change is
a single manifest attribute and easy to revert or gate behind a product flavor.

## Changes from upstream

- `applicationId = "dev.tjl.l2shield"`, label **L2TvLauncher Shield**
- `versionCode = 10001`, `versionName = "1.0.0-shield.1"`
- `android:hardwareAccelerated="false"` on `LauncherActivity`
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
