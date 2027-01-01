# Roadmap

## Phase 0 — Requirements and feasibility
- [x] Define rootless scope and non-goals.
- [x] Define capability-based compatibility policy.
- [x] Define module boundaries and initial test plan.
- [ ] Validate API constraints against official Android documentation.
- [ ] Select minimum supported API and pin a compatible build toolchain.

## Phase 1 — Build foundation
- [ ] Create Gradle multi-module Android project.
- [ ] Add CI build and static checks.
- [ ] Add app shell, navigation and diagnostics.
- [ ] Add design tokens and accessibility baseline.

## Phase 2 — Glass UI MVP
- [ ] Implement reusable glass surfaces with blur and fallback.
- [ ] Implement control-center screen and configurable cards.
- [ ] Add theme editor and motion controls.
- [ ] Profile on Poco X6 Pro.

## Phase 3 — Wallpaper Studio
- [ ] Implement Photo Picker import and crop.
- [ ] Implement layered wallpaper composition.
- [ ] Evaluate local segmentation engines and model licenses.
- [ ] Export wallpaper through supported Android APIs.

## Phase 4 — System integrations
- [ ] Add official Quick Settings tile.
- [ ] Add optional notification listener with privacy controls.
- [ ] Add widgets.
- [ ] Test permission revocation and OEM differences.

## Phase 5 — Beta and release
- [ ] Complete device matrix and performance profiling.
- [ ] Publish signed release artifacts and checksums.
- [ ] Document permissions, limitations, privacy and rollback.
