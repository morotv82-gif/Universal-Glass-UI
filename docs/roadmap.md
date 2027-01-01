# Roadmap

## Phase 0 — Requirements and feasibility
- [x] Define rootless scope and non-goals.
- [x] Define capability-based compatibility policy.
- [x] Define module boundaries and initial test plan.
- [x] Validate initial API constraints against official Android documentation.
- [x] Select minimum API and a conservative, pinned build toolchain for Alpha 0.1.

## Phase 1 — Build foundation
- [x] Create Gradle multi-module Android project.
- [x] Add CI debug build and unit-test workflow.
- [x] Add app shell, navigation and diagnostics prototype.
- [x] Add design tokens and initial glass surfaces.
- [x] Obtain a successful CI debug build and inspect build/test output (workflow run #48 succeeded).
- [ ] Install and smoke-test on Poco X6 Pro.

## Phase 2 — Glass UI MVP
- [x] Implement reusable translucent glass surfaces and contrast-aware fallback.
- [x] Implement initial app-owned control-center screen and local demo cards.
- [x] Add initial theme controls for glass intensity, glow and motion preference.
- [x] Connect theme controls to persistent settings.
- [ ] Implement measured blur/effect selection and accessibility tuning.
- [ ] Profile on Poco X6 Pro.

## Phase 3 — Wallpaper Studio
- [x] Add initial visual preview screen.
- [x] Implement Photo Picker image import and preview crop modes.
- [x] Integrate Google ML Kit Subject Segmentation for foreground/background separation.
- [x] Generate a static layered composite with softened background and crisp foreground.
- [ ] Add depth-strength controls and optimize bitmap memory for large source images.
- [ ] Evaluate model availability and quality across OEMs and Play services configurations.
- [x] Apply selected image as system wallpaper through WallpaperManager.

## Phase 4 — System integrations
- [x] Add official Quick Settings tile that opens the app-owned control center.
- [x] Add Android 13+ system-mediated request to add the tile, with manual fallback.
- [ ] Add optional notification listener with privacy controls.
- [ ] Add widgets.
- [x] Implement Wi-Fi/Bluetooth settings handoff, flashlight via CameraManager and Do Not Disturb via user-granted notification-policy access.
- [ ] Add device-specific error handling and verify each action on Poco X6 Pro.
- [ ] Test permission revocation and OEM differences.

## Phase 5 — Beta and release
- [ ] Complete device matrix and performance profiling.
- [ ] Publish signed release artifacts and checksums.
- [ ] Document permissions, limitations, privacy and rollback.
