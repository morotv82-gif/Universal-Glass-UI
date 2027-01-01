# Compatibility Policy

## Policy
The app is not tied to a specific HyperOS release. Compatibility is determined by Android public API availability, runtime capability probes, permission state, device performance and OEM behavior.

## Current build baseline
- Minimum SDK: Android 8.0 / API 26.
- Compile and target SDK: API 36.
- JDK: 17.
- Android Gradle Plugin: 8.13.2.
- Gradle: 8.13.
- Kotlin: 2.2.21.
- Jetpack Compose BOM: 2026.12.00.

These are pinned Alpha 0.1 build settings. Re-evaluate them deliberately when upgrading; do not use ROM names or build fingerprints as compatibility gates.

## Support tiers
- Tier A — Full: core app UI, wallpaper composition and app-owned control center work.
- Tier B — Integrated: official Quick Settings tiles, widgets and optional notification access work where the platform exposes them.
- Tier C — Fallback: unsupported effects (for example platform blur) degrade to translucent surfaces; unavailable system actions open the relevant settings page or show a clear explanation.

## Device matrix
| Device / OS | Role | Status |
|---|---|---|
| Poco X6 Pro / Android 16 / HyperOS 3.0.305.0.WNLMIXM.C11 | Primary reference device | Not yet tested |
| AOSP emulator, API 26 | Minimum API validation | Pending |
| AOSP emulator, API 36 | Current target API regression | Pending |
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
