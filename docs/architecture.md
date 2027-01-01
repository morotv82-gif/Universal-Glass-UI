# Architecture

## Principles
- Public Android SDK first; no hidden APIs, reflection into SystemUI, privileged permissions or OEM-private interfaces.
- Capability-based behavior: test the actual API and permission available at runtime; never infer support solely from a ROM/build string.
- Independent modules with stable contracts and graceful fallbacks.
- User consent for every sensitive integration.

## Proposed modules
- `:app`: application shell, navigation, dependency wiring and settings.
- `:core:designsystem`: Glass tokens, components, typography, shapes, motion and accessibility variants.
- `:feature:controlcenter`: app-owned control-center UI and action routing.
- `:feature:wallpaperstudio`: image import, crop, layer composition and export.
- `:core:depth`: pluggable subject-segmentation interface; local implementation selected after model/runtime evaluation.
- `:feature:notifications`: optional NotificationListenerService adapter and local presentation.
- `:feature:widgets`: app widgets and data providers.
- `:core:compat`: runtime capability probes and fallback policies.
- `:core:privacy`: permission explanations, local-data lifecycle and diagnostics.

## Integration boundaries
- Quick Settings: publish app tiles through the official TileService API. The tile is an entry point/action, not a replacement for the OEM shade.
- Notifications: NotificationListenerService is optional and requires the user to explicitly enable notification access in Android settings. Do not upload or log notification content.
- Overlay: avoid a global overlay by default. If a specific feature requires SYSTEM_ALERT_WINDOW, explain why and request it only at the point of use; provide an in-app alternative.
- Lock screen: export a wallpaper for the system wallpaper picker. Do not claim to replace the secure lock screen or draw over authentication UI.
- System toggles: use supported intents/settings panels and public APIs. Some radios and protected settings cannot be silently toggled by ordinary apps.

## Rendering strategy
Use Jetpack Compose for app-owned surfaces. Use platform blur only when available and performant; otherwise use a deterministic translucent/tinted fallback. Keep content contrast and accessibility independent of blur.

## Compatibility strategy
A compatibility capability is represented as supported, unsupported or permission-required. Each feature consumes capabilities rather than checking manufacturer or OS version strings. OEM-specific workarounds, if ever needed, must be isolated, documented, opt-in and backed by device tests.

## Open decisions
- Minimum supported Android API: determine after API-by-API feature review and CI setup.
- Build toolchain versions: pin only after checking current official Android/Gradle/Compose compatibility.
- Segmentation engine/model: benchmark local options for latency, memory, offline operation and licensing before selection.
