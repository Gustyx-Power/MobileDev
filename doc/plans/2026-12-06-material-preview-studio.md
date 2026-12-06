# Material preview studio implementation plan

> **For agentic workers:** Use executing-plans to implement this plan in the current session. Track completion with the checkboxes below.

**Goal:** Replace the HyperOS preview with the approved Studio Material layout and an explicit, recoverable wallpaper application flow.

**Architecture:** Retain the public PreviewScreen callback entry point as the effectful wrapper. Use one Compose wallpaper pager, saveable visual preferences, stateless Material components, and a small application controller tested through an injected suspend boundary.

**Tech Stack:** Kotlin, Jetpack Compose, existing Material 3 Expressive, coroutines, JUnit 4. No dependency additions.

**Spec:** `doc/design/2026-12-06-material-preview-studio.md`

## Global constraints

- Reuse SukiTheme light/dark colors and Dynamic Color.
- Preserve callback navigation, original image URLs, retries, all five clocks, colors, and the preview gradient option.
- Preview styling does not change Android's clock or launcher.
- Do not apply wallpaper during device verification.
- Work in the existing clean feature checkout; leave changes reviewable without automatic commit/push.

## Review focus

- A moving pager must not install a different wallpaper from the displayed settled selection.
- Late preference loading must not override an explicit clock choice.
- Rotation must retain visual selections and must not replay a wallpaper mutation.
- Large text and short/wide viewports must retain accessible controls and confirmation.
- Missing images and failed original-image downloads must preserve retry and truthful error copy.

## Tasks

### Task 1: Confirmed application state and regression coverage

**Files:** Add `preview/WallpaperApplyController.kt` and `preview/WallpaperApplyControllerTest.kt`; retain `WallpaperApplication.kt` and its existing tests.

**Interfaces:** Produce `WallpaperTarget`, `WallpaperApplyStatus`, and `WallpaperApplyController` with `open(Wallpaper)`, `selectTarget(WallpaperTarget)`, `dismiss()`, and `suspend confirm(apply: suspend (Wallpaper, WallpaperTarget) -> Unit)`. Opening captures the image; selection cannot mutate the system; confirming snapshots the target and blocks duplicate operations. Keep progress, success, error, and cancellation explicit.

- [x] Write behavioral tests for selection without an operation, exact confirmation capture, duplicate confirmation, busy-state immutability, failure/retry, cancellation, and no confirmation after success/dismissal.
- [x] Run the focused tests and observe the missing controller fail.
- [x] Implement the controller and run its focused tests to green.

### Task 2: Material studio and customization

**Files:** Rewrite `PreviewScreen.kt`, `components/PreviewTopBar.kt`, `components/ApplyWallpaperBottomSheet.kt`, and the existing customizer/card components. Add focused stateless studio and preview-mode components as needed. Update `values/strings.xml`. Remove obsolete two-axis pager/selection components only after checking references.

**Interfaces:** Consume the application controller from Task 1, existing `previewWallpapers`, `initialPreviewClockStyle`, `NetworkImage`, and `LockscreenClockWidget`. Keep `PreviewScreen(wallpaper, wallpapers, onBackClick, modifier, preferredClockStyle)` callable unchanged.

- [x] Wire one saveable wallpaper pager, lock/home mode, explicit clock draft, and saved color/shading choices into stateless Material content.
- [x] Build a centered preview, accessible paging, wallpaper details, persistent application button, and adaptive/scrollable layout.
- [x] Build visual style choices, labeled color choices, shading switch, and simulation explanation in Material sheets.
- [x] Wire radio-only target selection, explicit confirmation, progress, success, failure/retry, and guarded dismissal to Task 1's controller.
- [x] Add light and dark Compose previews. Run full unit tests and assembleDebug; inspect compiler output.

### Task 3: Review and verification

**Files:** Update README's preview description and add `doc/verification/2026-12-06-material-preview-studio.md` with actual evidence and limitations.

- [x] Run `:app:testDebugUnitTest :app:assembleDebug :app:lintDebug` with the previously established command-local JVM override. Expected: BUILD SUCCESSFUL; record lint counts honestly.
- [x] If ADB is available, inspect the UI, sheets, restoration, and large-text behavior without installing wallpaper; restore any altered preferences/settings.
- [x] Obtain one independent review of the complete change, address material findings, and rerun only the checks warranted by fixes.
- [x] Run `git diff --check`, update this checklist, and report results and any remaining limits.
