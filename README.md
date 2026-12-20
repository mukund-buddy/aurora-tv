<div align="center">

# Aurora TV

**A fast, lightweight, D-pad-first Android TV launcher built with Kotlin & Jetpack Compose**

*Featuring the Aurora Glass design system, custom Wallpaper Engine, native Wi-Fi & Display panels, real system widgets, and smooth performance even on 1 GB RAM Android TVs.*

![Kotlin](https://img.shields.io/badge/Kotlin-2.1.20-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-BOM%202025.05.01-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)
![Min SDK](https://img.shields.io/badge/Android-7.0%2B%20(API%2024--35)-3DDC84?style=flat-square&logo=android&logoColor=white)
![Release APK](https://img.shields.io/badge/Release%20APK-2.2%20MB-38BDF8?style=flat-square)
![License](https://img.shields.io/badge/License-MIT-A855F7?style=flat-square)

</div>

---

## Screenshots

Captured directly from a real **1280×720 (`720p`) · 1 GB RAM · Android 9** TV running Aurora TV:

| Home Screen (Dark Aurora Glass) | App Drawer |
|:---:|:---:|
| ![Aurora TV Home Screen](docs/screenshots/home-dark.png) | ![Aurora TV App Drawer](docs/screenshots/apps-drawer.png) |

| Sliding Settings Panel (Live Preview) |
|:---:|
| ![Aurora TV Settings Panel](docs/screenshots/settings-appearance.png) |

> *Note: Screenshots above were captured on an early v1.0 debug run before v1.2+ polish updates (v1.2+ also fixes 16:9 App Drawer banner framing, removes dummy TV board battery readouts, adds wallpaper thumbnails to labeled sample cards, and locks D-pad focus inside Settings and Home rows).*

---

## Built-In Wallpapers

All 4 built-in 16:9 progressive JPEGs are optimized under **600 KB combined total** for low RAM usage on budget TV hardware (plus a zero-bitmap **Pure Nebula** gradient mode):

| Aurora Peaks (Default Dark) | Floating Sanctuary |
|:---:|:---:|
| ![Aurora Peaks](app/src/main/res/drawable-nodpi/wp_aurora_peaks.jpg) | ![Floating Sanctuary](app/src/main/res/drawable-nodpi/wp_floating_islands.jpg) |

| Voxel Twilight | Dawn Horizon (Default Light) |
|:---:|:---:|
| ![Voxel Twilight](app/src/main/res/drawable-nodpi/wp_voxel_aurora.jpg) | ![Dawn Horizon](app/src/main/res/drawable-nodpi/wp_dawn_horizon.jpg) |

---

## Highlights & Features

- **Aurora Glass Design System:** Translucent layered glass panels, directional gradients, hairline borders, 5 accent presets (`Aurora Violet`, `Electric Cyan`, `Cyber Orchid`, `Emerald Pulse`, `Solar Amber`), and Dark / Light / Automatic themes.
- **TV Remote & D-Pad First:**
  - Predictable row-by-row focus navigation (`focusGroup()` + explicit rail entry only on `LEFT` so vertical `DOWN` never jumps diagonally to the sidebar).
  - Focus-locked **Settings Panel** and **App Context Menu** (`OK`/`Enter` launch, `Menu` options, `Back` close/return Home).
  - Immediate frame-1 focus on launch.
- **Smart App Discovery & Organization:**
  - Auto-discovers installed Leanback TV apps (and optionally sideloaded mobile apps) with live install/uninstall broadcast updates.
  - Custom app order, Favourites row (non-duplicated from `More Apps`), Hide/Unhide apps, and Pin to Continue Watching.
  - Bounded `LruCache` artwork caching and true `16:9` aspect-ratio banners across 720p, 1080p, and 4K.
- **Legitimate Continue Watching / Watch Next:**
  - Connects to Android TV's `TvContractCompat.WatchNextPrograms` provider when permitted by OEM firmware.
  - Gracefully falls back to user-pinned apps (and optional clearly labeled `SAMPLE` preview cards). Never fabricates viewing history.
- **Built-In Aurora Wi-Fi & Display Panels:**
  - **Wi-Fi Panel:** Live signal bars, SSID/transport, IPv4, gateway, DNS, link speed (Mbps), frequency band (2.4/5 GHz), RSSI (dBm), manual Refresh, and OS network picker shortcut.
  - **Display Panel:** Live resolution/tier/DPI/Hz readout + instant Theme, Dimming, Glass Opacity, Blur, Card Size, App Drawer Columns, and Performance Mode controls + hardware Picture/HDMI shortcut.
- **Real System Widgets (Zero Fake Metrics):**
  - Displays genuine Android RAM, internal storage, network, CPU architecture/cores, display specs, and battery *only* when real hardware voltage is reported (automatically hides dummy TV board battery drivers).
  - Optional **Minecraft-inspired HUD Mode:** inventory-slot RAM bar, heart battery row, XP workspace bar, and advancement toast notifications.
- **Wallpaper Engine:**
  - Built-in 1080p wallpapers, zero-bitmap **Pure Nebula** gradient mode, separate Dark/Light wallpaper slots, live preview before applying, and custom local image import via Storage Access Framework.
- **Persistent Preferences:** Everything saves locally via Jetpack **DataStore**—no accounts, no cloud, no ads, no paid APIs.

---

## Real-Hardware Performance

Measured on a **budget Android 9 (API 28) TV (`armeabi-v7a`, 1 GB RAM, 1280×720 @ 213 dpi)**:

| Metric | Debug APK | **R8 Release APK** |
|---|---:|---:|
| **APK Size** | 19 MB | **2.2 MB** |
| **Cold Start (`ThisTime`)** | 19.6 s | **2.46 s** |
| **Total RAM (PSS)** | 92.2 MB | **33.5 MB** |

*(Enable **Performance Mode** in Settings → Display / Appearance to disable parallax, blur, and ambient glow for ultra-smooth frame rates on older TVs.)*

---

## Architecture

```text
app/src/main/java/com/auroratv/launcher/
├── MainActivity.kt               # Fullscreen TV host, Back handling, SAF image picker
├── model/LauncherModels.kt       # Immutable state/data models & enums
├── data/LauncherPreferences.kt   # DataStore schema & persistent SettingsRepository
├── theme/AuroraTheme.kt          # Dark/Light/Auto Aurora Glass tokens & accent presets
├── components/
│   ├── AuroraGlass.kt            # Glass surface, D-pad AuroraFocusCard, chip buttons
│   ├── AppCards.kt               # AppTileCard (16:9 banner + fallback icon) & media cards
│   └── MinecraftWidgets.kt       # Optional voxel HUD widgets & advancement toast
├── applications/
│   ├── AppRepository.kt          # PackageManager discovery, LruCache, package broadcasts
│   └── AppsScreen.kt             # App Drawer grid, filters & D-pad AppContextDialog
├── system/
│   ├── SystemInfoRepository.kt   # Real Android RAM/Storage/Wi-Fi/CPU/Battery/Display info
│   └── ContinueWatchingRepository.kt # Watch Next provider + pinned shortcuts
├── wallpaper/
│   ├── WallpaperCatalog.kt       # Built-in wallpapers + Pure Nebula + custom URIs
│   └── AuroraWallpaperBackground.kt # Crossfade, parallax, API 31+ RenderEffect blur
├── navigation/AuroraNavRail.kt   # Collapsible Left Rail & Top Bar (auto-hides Live TV if absent)
├── widgets/SystemInfoPanel.kt    # Toggleable hardware metric tiles
├── settings/SettingsPanel.kt     # Right-side sliding Settings (General/Appearance/Layout/Wi-Fi/Display/System)
└── launcher/
    ├── AuroraViewModel.kt        # MVVM StateFlow coordinator, minute-aligned clock, 30s metrics
    ├── AuroraApp.kt              # Root layout host & modal focus-boundary guards
    ├── TopStatusBar.kt           # Clock, date, optional manual weather label & status pills
    ├── HomeScreen.kt             # User-ordered Home sections & 720p-adaptive spacing
    ├── MediaScreen.kt            # Movies & Media hub
    └── LiveTvScreen.kt           # Native TV input launcher shortcut (when supported)
```

---

## Download (Free — No Store Required)

Grab the ready-to-install **2.2 MB R8-optimized APK** from **[GitHub Releases](https://github.com/mukund-buddy/aurora-tv/releases/latest)** — signed with a free self-signed Android SDK key (no Google Play fee required) for direct sideloading via ADB or a TV file manager.

*(Prefer building yourself? Follow **Build From Source** below.)*

---

## Build From Source

### Requirements
- **JDK 17**
- **Android SDK** (`platform-tools`, `platforms;android-35`, `build-tools;35.0.0`)
- **Gradle 8.11.1** (or Android Studio)

### Commands
1. Clone this repository and point Gradle at your Android SDK in `local.properties`:
   ```properties
   sdk.dir=/path/to/Android/Sdk
   ```
2. Run unit tests and build the APK:
   ```bash
   ./gradlew testDebugUnitTest assembleDebug
   ```
   For an optimized, R8-minified release APK (~2.2 MB):
   ```bash
   ./gradlew assembleRelease
   ```
   *(Replace the local debug `signingConfig` inside `app/build.gradle.kts` with your own release keystore before publishing to any store.)*

---

## Install on Android TV via ADB

1. On your TV: **Settings → Device Preferences → About → Build** (click 7 times to enable **Developer options**).
2. Enable **USB / Network debugging**.
3. Connect and inspect your TV (read-only):
   ```bash
   adb connect <TV_IP>:5555
   chmod +x scripts/*.sh
   ./scripts/inspect-tv.sh
   ```
4. Install Aurora TV:
   ```bash
   ./scripts/install-aurora.sh app/build/outputs/apk/release/app-release.apk
   ```
5. Press **HOME** on your TV remote and select **Aurora TV → Always** *(or use Aurora TV → Settings → System → Set Default Home Launcher)*.
6. Turn **OFF** USB debugging on your TV when done!

### Restore Original Launcher
```bash
./scripts/restore-launcher.sh
# or uninstall completely:
adb uninstall com.auroratv.launcher
```

---

## Honest Limitations & Compatibility Notes
- **Android OS Settings:** Non-system launchers cannot directly replace Android's privileged Wi-Fi password entry or hardware HDMI picture menus. Aurora TV provides native Aurora Glass telemetry/comfort panels and clean shortcuts to the system pickers when needed.
- **CPU Usage %:** Intentionally omitted because modern Android restricts `/proc/stat` for third-party apps; real ABI, core count, and hardware identifiers are displayed instead.
- **Watch Next Access:** Some OEM TV firmware restricts `READ_EPG_DATA` to system launchers; Aurora TV handles `SecurityException` gracefully.
- **Backdrop Blur:** Hardware `RenderEffect` blur runs on **Android 12+ (API 31+)** when Performance Mode is off. Android 7–11 TVs automatically use clean gradient scrims.
- **Package Visibility:** Uses targeted `<queries>` declarations in `AndroidManifest.xml` without requesting `QUERY_ALL_PACKAGES`.
- **Weather Label:** No paid API or background location tracking; users can optionally type a manual label in **Settings → General**.
- **Custom Profile Avatar:** For privacy, the public repo ships with a clean geometric **"A"** badge. Want a personal avatar? Replace the badge with your own `drawable-nodpi/profile_avatar.jpg` locally.

---

## Contributing & Security
- Contributions welcome! See [CONTRIBUTING.md](CONTRIBUTING.md) and [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md).
- For security/privacy details, see [SECURITY.md](SECURITY.md).
- Licensed under the [MIT License](LICENSE).
