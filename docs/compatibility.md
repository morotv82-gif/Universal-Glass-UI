# Compatibility Policy

## Policy
The app is not tied to a specific HyperOS release. Compatibility is determined by Android public API availability, runtime capability probes, permission state, device performance and OEM behavior.

## Current build baseline
- Minimum SDK: Android 8.0 / API 26.
- Compile SDK: API 37.
- Target SDK: API 36 (kept separate from compile SDK to avoid opting into new runtime behavior without a separate review).
- JDK: 17.
- Android Gradle Plugin: 9.1.1.
- Gradle: 9.3.1.
- AGP built-in Kotlin: 2.2.10.
- Kotlin Compose compiler plugin: 2.2.10.
- Jetpack Compose BOM: 2026.12.00.

AGP 9.1.1 is used because the selected Compose BOM resolves AndroidX artifacts that require AGP 9.1+ and compile SDK 37. Built-in Kotlin is enabled; the legacy `org.jetbrains.kotlin.android` plugin is intentionally not applied. These are pinned Alpha 0.1 build settings; re-evaluate them deliberately when upgrading.

## Support tiers
- Tier A — Full: core app UI, wallpaper composition and app-owned control center work.
- Tier B — Integrated: official Quick Settings tiles, widgets and optional notification access work where the platform exposes them.
- Tier C — Fallback: unsupported effects (for example platform blur) degrade to translucent surfaces; unavailable system actions open the relevant settings page or show a clear explanation.

## Device matrix
| Device / OS | Role | Status |
|---|---|---|
| Poco X6 Pro / Android 16 / HyperOS 3.0.305.0.WNLMIXM.C11 | Primary reference device | Not yet tested |
| AOSP emulator, API 26 | Minimum API validation | Pending |
| AOSP emulator, API 37 | Current compile API regression | Pending |
| Samsung / Pixel physical device | OEM variation | Pending |

## Required runtime probes
- API and feature availability for blur/rendering effects.
- Quick Settings tile lifecycle and availability (TileService API 24+; user must add the tile).
- Notification listener enabled state.
- Overlay permission only if a feature genuinely requires it.
- Photo Picker / document-provider availability.
- Wallpaper set/export support and the declared SET_WALLPAPER permission.
- Battery saver and reduced-motion state.

## Reporting
Every compatibility report must identify device model, Android API level, app version, tested feature, permission state, expected behavior, observed behavior and logs with personal data removed. Never use build fingerprint as a compatibility key.
