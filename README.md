# Universal Glass UI

A rootless, cross-version Android customization app focused on a polished glass UI and safe integration with public Android APIs.

> **Status: Alpha 0.1 debug build verified.** The app shell, persistent appearance settings, Photo Picker import, AI subject separation, layered wallpaper compositing, system wallpaper application, Quick Settings tile and first real system control actions are implemented on the feature branch. CI validation for the latest changes is pending. Physical-device testing is still pending.

## Goals
- Liquid Glass-inspired design system with accessible blur and translucent fallbacks.
- Independent control-center experience and optional Quick Settings tile integration.
- Wallpaper Studio with on-device subject segmentation and layered depth-style composites where Google Play services model delivery is supported.
- Optional notification companion, widgets and runtime compatibility diagnostics.
- Capability-based support rather than HyperOS-version-specific assumptions.

## Non-goals
- No root, bootloader unlock, SystemUI patching or privileged permissions.
- No replacement of the OEM secure lock screen or notification shade.
- No bypassing Android privacy or permission controls.

## Reference device
Poco X6 Pro, Android 16, HyperOS 3.0.305.0.WNLMIXM.C11. This is a test target only; it is not a compatibility dependency.

## Current implementation
- Kotlin + Jetpack Compose Android application.
- Gradle modules: `:app`, `:core:designsystem`, `:core:compat`.
- Arabic-first prototype screens: Home, app-owned Control Center, Wallpaper Studio with Photo Picker import, crop preview and system wallpaper apply, plus Settings.
- Runtime capability report for blur API level, Quick Settings entry-point availability, notification permission boundary and wallpaper handoff.
- GitHub Actions workflow builds a debug APK and runs unit tests.
- Appearance preferences persist locally. Wallpaper setting uses the normal Android SET_WALLPAPER permission; no broad media permission is requested. Minimum Android API is 26, independent of HyperOS.

## Add the Quick Settings tile
After installing the app, open Settings → **إضافة إلى لوحة الاختصارات** and approve the Android system prompt. On Android versions before 13, open Quick Settings → Edit and add **Glass Control** manually. Tapping the tile opens the app-owned control center.

## Important prototype limits
The Quick Settings tile opens the app-owned control center. Wi-Fi and Bluetooth tiles open the corresponding Android settings surfaces (Android restricts direct third-party toggling). Flashlight control uses the camera permission and CameraManager. Do Not Disturb uses the special notification-policy access granted by the user in Android settings. Wallpaper Studio imports a user-selected image, uses Google ML Kit Subject Segmentation to extract foreground subjects, builds a static layered composite with a softened background and crisp foreground, and can apply that result as the system wallpaper. The model is delivered through Google Play services and may need an initial download; first use requires model availability and may need internet. This is a static depth-style composite, not a live parallax wallpaper or OEM lock-screen depth effect. Notification access is not requested. The app cannot replace OEM SystemUI or the secure lock screen.

## Documentation
- [Requirements](docs/requirements.md)
- [Architecture](docs/architecture.md)
- [Compatibility policy](docs/compatibility.md)
- [Official Android platform references](docs/platform-references.md)
- [Test plan](docs/test-plan.md)
- [Roadmap](docs/roadmap.md)
- [Security policy](SECURITY.md)

## Build
The GitHub Actions workflow at `.github/workflows/android-ci.yml` builds `:app:assembleDebug` with JDK 17, Gradle 9.3.1 and AGP 9.1.1. The first verified debug build and unit-test run completed successfully in [workflow run #48](https://github.com/morotv82-gif/Universal-Glass-UI/actions/runs/53204762158). The APK is uploaded as a temporary workflow artifact.

## Platform limits
An ordinary Android app cannot replace OEM SystemUI or silently control every protected system setting. Features that Android does not expose to third-party apps are presented as app-owned surfaces, official Quick Settings tiles, settings shortcuts or documented fallbacks.
