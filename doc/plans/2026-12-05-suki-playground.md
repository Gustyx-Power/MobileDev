# Suki Playground Implementation Plan

> Implement inline with executing-plans. Track progress here; keep the user's existing README and build script edits intact.

**Goal:** Give setup and home a cohesive, interactive Material expressive identity for the GDGoC Study Jam submission.

**Architecture:** Retain callback-driven screens and the existing repositories. Move setup alongside the other screens; extract visual components and pure catalog behavior. Hoist saveable home state above navigation transitions.

**Tech Stack:** Kotlin, Jetpack Compose, Material 3, Coil, DataStore, JUnit.

**Spec:** `doc/design/suki-playground.md`

## Global constraints

- Existing single module and navigation callbacks; no DI or data-layer migration.
- Dynamic color and all three appearance modes continue to work.
- Interactive controls use Material color roles, semantics, and at least 48 dp touch targets.
- No perpetual animation; setup and home state restore across recreation/navigation.
- Preserve user edits to README.md and build-debug scripts.

## Review focus

- Empty catalog: no invalid indexing, disabled surprise, informative empty state.
- Search plus category: intersect constraints, normalize whitespace/case, reset both.
- Catalog refresh: invalid category falls back to all without trapping the user.
- Small display/large font/keyboard: scrollable content, safe insets, reachable actions.
- Recreation/preview return: keep setup progress, query, category, and list position.

## Tasks

- [x] 1. Add and run catalog behavior tests before implementing `WallpaperDiscovery.kt`: search over all display metadata, category intersection, normalization, empty lists, featured/surprise membership. Configure JUnit only.
- [x] 2. Add shared expressive artwork/press feedback and explicit theme shapes/motion. Use supported Material APIs confirmed from resolved dependencies. Verify by compiling.
- [x] 3. Move setup to `ui/screens/setup`. Split progress/action bar, artwork, appearance picker, page copy, and orchestration. Save page/artwork state and add light/dark previews.
- [x] 4. Split home into header, featured composition, search/category controls, collection state, and cards. Wire real search/filter/surprise and saveable state/scroll in SukiMainApp. Add representative previews.
- [x] 5. Run unit tests, assembleDebug, lintDebug, review the diff, and inspect setup/home on the attached device. Record results and fix material issues.

## Progress

- Baseline: `:app:assembleDebug` succeeds. No pre-existing tests. Attached Pixel 8 is available.
- Workspace: implementation used `feat/suki-playground` in the existing checkout so local SDK configuration and current user changes remained available. The original no-commit instruction was superseded by the subsequent publication request.
- Scope: use existing callback architecture instead of introducing ViewModels, DI, and a navigation library for a visual redesign.
- Dependency finding: the BOM resolves Material 3 1.4.0, whose expressive APIs are internal. Pin Material 3 1.5.0-alpha15 (AAR metadata requires SDK 35 / AGP 8.6, within this project's SDK 36 / AGP 9.0.1). Avoid the cached alpha22, which requires SDK 37 / AGP 9.1.
- Catalog tests first failed because discovery functions did not exist; implementation now provides the tested search/category/featured/surprise boundary.
- Independent source review found restored-tab mismatch and a fixed-height featured-card overflow with large fonts; initialize the screen from the restored tab and let featured foreground content determine its minimum height. Add stable accessible names to remix/search controls.
- Unit result: all 6 `WallpaperDiscoveryTest` tests passed, 0 failures/errors. APK compiled with the expressive dependency and the source-review fixes.
- Lint uncovered one blocking existing `NonObservableLocale` call in the preview clock. Read locale from observable `LocalConfiguration` and key hour/minute formatters by it; retain the original explicit US date format. Remove obsolete strings from the replaced setup/home UI.
- Final Gradle verification: `:app:testDebugUnitTest :app:assembleDebug :app:lintDebug --console=plain` succeeded. 6 unit tests passed; lint reports 0 errors and 99 nonblocking warnings (legacy resources, dependency versions, and existing code).
- Device: debug APK installed successfully and MainActivity launched on the attached Pixel 8. Captures confirm the new welcome, ready page, and home layout render. Full automated UI coverage is not claimed: the device's built-in `uiautomator` fails to load `libnativeloader.so`, and no emulator is configured. Font-scale/recreation/preview-return checks were source-reviewed, not fully exercised by automation.
- Independent review: both important findings and both accessibility findings addressed; no review findings deferred. Existing preview route restoration/image-loading behavior remains outside this visual change.
- Delivery: the redesign initially remained uncommitted in `feat/suki-playground`, preserving the user's README/build script changes. The subsequent publication request includes the completed redesign, toolchain upgrade, scripts, and API integration in ten atomic commits to `origin/main`.
