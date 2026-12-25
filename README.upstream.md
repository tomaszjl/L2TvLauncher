# L2TvLauncher

<picture>
  <source media="(prefers-color-scheme: dark)" srcset=".github/assets/banner_dark.svg">
  <source media="(prefers-color-scheme: light)" srcset=".github/assets/banner_light.svg">
  <img alt="L2TvLauncher Banner" src=".github/assets/banner_light.svg">
</picture>

<div align="center">

[![Latest Release](https://img.shields.io/github/v/release/LeanBitLab/L2TvLauncher?style=flat-square&color=4f46e5&label=Release)](https://github.com/LeanBitLab/L2TvLauncher/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/LeanBitLab/L2TvLauncher/total?style=flat-square&color=059669&label=Downloads)](https://github.com/LeanBitLab/L2TvLauncher/releases)
[![Stars](https://img.shields.io/github/stars/LeanBitLab/L2TvLauncher?style=flat-square&color=dc2626&label=Stars)](https://github.com/LeanBitLab/L2TvLauncher/stargazers)
[![License: GPL v3](https://img.shields.io/badge/License-GPL_v3-blue.svg?style=flat-square)](https://www.gnu.org/licenses/gpl-3.0)
[![Sponsor](https://img.shields.io/badge/Sponsor-LeanBitLab-db2777?style=flat-square&logo=githubsponsors&logoColor=white)](https://github.com/sponsors/LeanBitLab)
[![Donate on Open Collective](https://img.shields.io/badge/Donate-Open_Collective-1f6feb?style=flat-square&logo=opencollective&logoColor=white)](https://opencollective.com/leanbitlab-org)

**An ultra-lightweight, private and customizable open-source launcher for Android TV.**<br>
[LTvLauncher](https://github.com/leanbitlab-org/LtvLauncher) rebuilt fully in Kotlin: a 0.5 MB app that starts faster and uses less memory. No ads and no tracking.

[What is different](#what-is-different-from-ltvlauncher) • [Download](#download) • [Features](#features) • [Setup](#setup) • [More LeanBitLab apps](#more-leanbitlab-apps) • [Support](#support)

</div>

<p align="center">
  <img src="docs2/images/screenshot_1.webp" width="15%" alt="Home screen"/>
  <img src="docs2/images/screenshot_2.webp" width="15%" alt="Apps at the bottom"/>
  <img src="docs2/images/screenshot_3.webp" width="15%" alt="Settings"/>
  <img src="docs2/images/screenshot_4.webp" width="15%" alt="Appearance settings"/>
  <img src="docs2/images/screenshot_5.webp" width="15%" alt="Status bar settings"/>
  <img src="docs2/images/screenshot_6.webp" width="15%" alt="OLED screensaver"/>
</p>

## Why L2TvLauncher

- **Ultra lightweight**: a 0.5 MB download, written fully in Kotlin with standard Android views. It draws nothing while the home screen sits idle.
- **Private and ad-free**: no analytics, tracking or ads. It goes online only for weather, Continue Watching posters and the update checks you start.
- **Continue Watching**: resume shows and films from the apps that share them, with their posters, right on the home screen.
- **Built-in weather**: pick your city and see the temperature in the status bar, with no other app needed.
- **Your layout and look**: rows, grids and categories, or a large clock with your apps at the bottom of the screen, in 6 themes.
- **Built-in updates**: check for a new version, then download and install it from the settings.
- **Easy move from LTvLauncher**: it installs beside it and restores its backup file.

## What is different from LTvLauncher

| | L2TvLauncher | LTvLauncher |
| :--- | :--- | :--- |
| **Download** (universal APK) | 0.5 MB | 18.7 MB |
| **Memory** on the home screen | about 59 MB | about 88 MB |
| **Cold start** | about 0.35 s | about 0.65 s |
| **Built with** | Kotlin and standard Android views | Flutter |
| **Updates** | Built in: check, download and install from the settings | Download each new version yourself |
| **Continue Watching** | Cards with the thumbnail of the show or film | Text cards |
| **Weather** | Built in: pick your city, no other app needed (Breezy Weather works too) | Needs the Breezy Weather app |
| **Settings** | Redesigned side panel with icons, current values and a live preview of the home screen | Original panel |
| **Home layout** | Also a large clock with your apps at the bottom of the screen | Rows and grids |

<sub>Memory and start time measured on the same TCL TV with Android 11 and 1.5 GB of memory, L2TvLauncher 1.0.0 and LTvLauncher 2026.12.17, December 2026. Results depend on the TV, wallpaper and number of apps.</sub>

## Download

<p>
  <a href="https://github.com/LeanBitLab/L2TvLauncher/releases/latest"><img alt="Get it on GitHub" src=".github/assets/get_it_on_github.png" height="70"></a>
  <a href="https://aftv.news/6854991"><img alt="Downloader Code: 6854991" src=".github/assets/get_it_on_downloader.png" height="70"></a>
</p>

Get `L2TvLauncher-universal-release.apk`: one file for every Android TV, Google TV and Fire TV device with Android 5.0 or newer.

Install directly on TV devices using the Downloader app with quick code **6854991**.

## Features

| Area | Highlights |
| :--- | :--- |
| **Home screen** | Categories as rows or grids, sorting by name, recent use or by hand, favorites, hidden apps, spacers, apps at the bottom with a large clock |
| **Look & feel** | 6 card themes, any accent color, gradients or your own picture, day and night wallpapers, custom app banners, icon opacity, focus effects |
| **Continue Watching** | Progress bar and percentage, episode details, card size and item limit, hide single programs or whole apps (Android 8.0 or newer) |
| **Status bar** | Clock and date formats, built-in weather for your city (Open-Meteo), or Breezy Weather with rain and snow warnings, HDMI and other inputs, network status and speed, daily, weekly or monthly data usage |
| **Notifications** | Bell with a remote-friendly list, block notifications per app, hide persistent ones |
| **Screensaver** | Black background for OLED screens, time and date in 4 clock styles and 4 sizes, 3 moving animations |
| **System** | Default launcher setting, Home button fix, start on boot, Back button action, backup and restore, in-app updates, 16 languages including right-to-left layouts |

## Setup

| Task | Where |
| :--- | :--- |
| **Make it your launcher** | Press Home and choose L2TvLauncher, or use **Settings → System → Set as default launcher** |
| **Home button opens another launcher** | Turn on **Settings → System → Home button fix** (Google TV and Fire TV) |
| **Move from LTvLauncher** | Export a backup in LTvLauncher, then choose that file in **Settings → Backup & Restore → Restore Backup** |
| **Weather** | Turn it on in **Settings → Status bar → Weather** and set a location, or share it from [Breezy Weather](https://github.com/breezy-weather/breezy-weather) |
| **Notifications** | Allow access in **Settings → Notifications → Notification Access** |

If the Home button fix is not enough, you can disable the stock launcher with ADB. First check that L2TvLauncher works as your launcher.

<details>
<summary><b>Disable stock launcher via ADB</b></summary>

Disabling system packages carries risks, so proceed with care. Connect your computer to your TV via ADB (`adb connect <tv-ip-address>`) and run:

```shell
adb shell pm disable-user --user 0 com.google.android.apps.tv.launcherx
adb shell pm disable-user --user 0 com.google.android.tungsten.setupwraith
```

To re-enable at any time:

```shell
adb shell pm enable com.google.android.apps.tv.launcherx
adb shell pm enable com.google.android.tungsten.setupwraith
```

</details>

<details>
<summary><b>Build from source</b></summary>

Needs JDK 17 or newer and the Android SDK (`ANDROID_HOME`, or `sdk.dir` in `local.properties`).

```shell
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest :app:lintDebug
```

Debug builds install next to the release, as `com.leanbitlab.l2tvlauncher.debug`.

</details>

## More LeanBitLab apps

| App | What it is |
| :--- | :--- |
| [LeanFiles](https://github.com/LeanBitLab/LeanFiles) | Fast, ultra-lightweight offline file manager for Android |
| [LeanType](https://github.com/LeanBitLab/LeanType) | Private, smart and customizable keyboard with AI, voice and offline options |
| [LtvLauncher](https://github.com/leanbitlab-org/LtvLauncher) | Fast, private and ad-free launcher for Android TV |
| [Lwidget](https://github.com/LeanBitLab/Lwidget) | Material You information widget with no internet permission |
| [RdTube](https://github.com/LeanBitLab/RdTube) | Private, fast video client for Reddit |

See [all LeanBitLab projects](https://github.com/LeanBitLab#-android-apps).

## Community

[Issues](https://github.com/LeanBitLab/L2TvLauncher/issues) • [Discussions](https://github.com/LeanBitLab/L2TvLauncher/discussions)

<p align="center">
  <a href="https://discord.gg/StrXS7PZqm"><img src="https://raw.githubusercontent.com/LeanBitLab/LeanBitLab/main/badges/social-discord.svg" alt="Discord"></a>
  &nbsp;
  <a href="https://t.me/LeanBitLab"><img src="https://raw.githubusercontent.com/LeanBitLab/LeanBitLab/main/badges/social-telegram.svg" alt="Telegram"></a>
  &nbsp;
  <a href="https://www.youtube.com/@LeanBitLab"><img src="https://raw.githubusercontent.com/LeanBitLab/LeanBitLab/main/badges/social-youtube.svg" alt="YouTube"></a>
  &nbsp;
  <a href="https://www.reddit.com/r/LeanBitLab_/"><img src="https://raw.githubusercontent.com/LeanBitLab/LeanBitLab/main/badges/social-reddit.svg" alt="Reddit"></a>
  &nbsp;
  <a href="https://x.com/LeanBitLab"><picture><source media="(prefers-color-scheme: dark)" srcset="https://raw.githubusercontent.com/LeanBitLab/LeanBitLab/main/badges/social-x-dark.svg"><img src="https://raw.githubusercontent.com/LeanBitLab/LeanBitLab/main/badges/social-x-light.svg" alt="X (Twitter)"></picture></a>
</p>

## Support

L2TvLauncher is community-funded. If it improves your daily TV experience, consider backing it on [GitHub Sponsors](https://github.com/sponsors/LeanBitLab) or [Open Collective](https://opencollective.com/leanbitlab-org).

## Credits and license

A rewrite of [LTvLauncher](https://github.com/leanbitlab-org/LtvLauncher), which is forked from [FLauncher](https://github.com/osrosal/flauncher) by [osrosal](https://github.com/osrosal), originally created as [FLauncher](https://gitlab.com/flauncher/flauncher) by [etienn01](https://github.com/etienn01).

The mountain photo in the screenshots is [Silverthorne peak at dusk](https://commons.wikimedia.org/wiki/File:Silverthorne_peak_at_dusk_%28Unsplash%29.jpg), CC0.

Licensed under [GPL-3.0](LICENSE).
