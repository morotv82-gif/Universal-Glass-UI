# Universal Glass UI

A rootless, cross-version Android customization app focused on a polished glass UI and safe integration with public Android APIs.

> **Status: planning / feasibility.** No installable APK is available yet.

## Goals
- Liquid Glass-inspired design system with accessible blur and translucent fallbacks.
- Independent control-center experience and optional Quick Settings tile integration.
- Wallpaper Studio with layered depth effects where on-device segmentation is supported.
- Optional notification companion, widgets and runtime compatibility diagnostics.
- Capability-based support rather than HyperOS-version-specific assumptions.

## Non-goals
- No root, bootloader unlock, SystemUI patching or privileged permissions.
- No replacement of the OEM secure lock screen or notification shade.
- No bypassing Android privacy or permission controls.

## Reference device
Poco X6 Pro, Android 16, HyperOS 3.0.305.0.WNLMIXM.C11. This is a test target only; it is not a compatibility dependency.

## Documentation
- [Requirements](docs/requirements.md)
- [Architecture](docs/architecture.md)
- [Compatibility policy](docs/compatibility.md)
- [Official Android platform references](docs/platform-references.md)
- [Test plan](docs/test-plan.md)
- [Roadmap](docs/roadmap.md)
- [Security policy](SECURITY.md)

## Current limitations
An ordinary Android app cannot replace OEM SystemUI or silently control every protected system setting. Features that Android does not expose to third-party apps will be presented as app-owned surfaces, official Quick Settings tiles, settings shortcuts or documented fallbacks.

## Contributions
The project is in early planning. Implementation choices, minimum Android API and dependency versions will be pinned only after feasibility checks against official documentation.
