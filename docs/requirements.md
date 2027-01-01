# Product Requirements

## Product
Universal Glass UI is a rootless Android customization app. It provides its own glass-styled surfaces and integrates with supported Android system extension points. It does not replace or patch OEM SystemUI.

## Product goals
- Deliver a polished Liquid Glass-inspired visual language with configurable blur, translucency, highlights, depth, typography and motion.
- Provide an independently launchable control-center experience and optional launcher/home experience.
- Integrate with Android through public APIs and explicit user-granted permissions.
- Detect capabilities at runtime rather than branching on Xiaomi/HyperOS version strings.
- Remain usable when optional permissions or integrations are unavailable.
- Keep the app modular, testable, reversible and conservative with battery, memory and privacy.

## Non-goals
- Root, bootloader unlocking, privileged/system permissions or modification of system partitions.
- Replacing the OEM lock screen, notification shade or SystemUI.
- Bypassing secure lock-screen or notification privacy controls.
- Promising identical behavior across every Android OEM or API level.

## Functional requirements
1. Glass design system: reusable surfaces, blur/fallback treatment, tint, border, highlight, elevation and motion tokens.
2. Control Center: app-owned panel with configurable quick actions; use official Quick Settings tile APIs for supported system entry points.
3. Wallpaper Studio: import via Android Photo Picker/Storage Access Framework; crop and compose layered wallpapers; support a depth effect when segmentation is available.
4. Notification companion: optional Notification Listener integration, clearly disclosed and user-enabled; respect sensitive-content and lock-screen visibility settings.
5. Widgets: provide app widgets for clock, battery and other data only where supported and permission-appropriate.
6. Compatibility: feature-level capability checks, graceful fallbacks and a diagnostics screen.
7. Settings: theme, blur intensity, animation intensity, privacy controls, permission status, backup/export of app settings.

## Quality requirements
- No network access required for core UI and wallpaper composition.
- No analytics or collection of notification content by default.
- No secrets, personal data, device identifiers or private logs in the public repository.
- Avoid persistent background work unless a user-enabled feature requires it.
- Support reduced-motion and battery-saver behavior.
- Provide an in-app way to disable optional integrations and revoke/clear locally stored data.

## Initial reference device
Poco X6 Pro, Android 16, HyperOS 3.0.305.0.WNLMIXM.C11. This is a test target only, not a runtime compatibility dependency.
