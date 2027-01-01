# Test Plan

## Test layers
1. Unit tests: design tokens, capability decisions, permission-state mapping, wallpaper geometry and fallback selection.
2. Compose UI tests: layout, accessibility semantics, navigation, dynamic type and light/dark themes.
3. Instrumentation tests: Photo Picker import and URI read, wallpaper apply, Quick Settings tile request prompt, discovery/click/lifecycle, app widgets and notification-listener opt-in.
4. Device tests: OEM behavior, rendering performance, memory, battery and lifecycle.
5. Release tests: clean install, upgrade, uninstall, permission revocation, data clearing and offline operation.

## Acceptance criteria
- No crash in core navigation or wallpaper workflow during the smoke suite.
- All optional integrations remain disabled until the user explicitly enables them.
- Revoking a permission produces a clear fallback, not a crash or repeated prompt loop.
- No notification content, image content or device identifiers appear in logs.
- Glass surfaces retain readable contrast with blur enabled and with fallback rendering.
- Reduced-motion setting and battery-saver state reduce or disable nonessential animation.
- No persistent foreground service for decorative effects.
- Core UI and wallpaper composition work offline.
- Wallpaper import works without broad media-library permission; invalid image URIs show a recoverable error.
- Quick Settings tile launches the app-owned control center on Android 8.0+ and is never represented as a replacement for OEM SystemUI.

## Performance targets (initial engineering targets; to be validated)
- 60 FPS target on the reference device for primary app-owned UI.
- Avoid continuous frame rendering when the UI is idle.
- Measure cold start, frame jank, peak memory and battery impact on real hardware.
- Set hard budgets only after baseline measurements; do not claim performance before profiling.

## Test evidence
Store sanitized test summaries, not raw private logs. Record device/API, build, scenario, expected result, actual result, pass/fail and issue link.
