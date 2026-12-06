# Wallpaper Apply Popup Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Show a 9:16 wallpaper installation popup with real stage feedback, blur/shimmer, retry, and automatic return to SukiWalls Home after success.

**Architecture:** Extend the existing saved Compose controller without changing its confirmation contract. Keep visual effects in a stateless Material 3 dialog, report image-ready events from the existing system boundary, and consume success once before navigating Home.

**Tech Stack:** Kotlin, Jetpack Compose/Material 3, coroutines, JUnit, existing accessibility instrumentation; no new dependencies.

**Spec:** `docs/superpowers/specs/2026-12-06-wallpaper-apply-popup-design.md`

## Global Constraints

- Work on `main` as requested. Preserve README, screenshots, 44 intentional deletions, credits, and gallery saving.
- Implementation was initially kept uncommitted. On 2026-12-06, the user subsequently authorized atomic commits and pushing to `main`. Tests must not change the device wallpaper.
- Keep the captured wallpaper/target, duplicate prevention, cancellation, and non-replaying restoration behavior.
- Use the app's current controller and navigation conventions; do not introduce a new architecture for one dialog.
- Effects are decorative only; success requires the real setter to return a positive ID.

## Review Focus

- Recreation while preparing or installing returns to explicit confirmation, never replays installation (Task 1).
- A failed operation keeps the selected image/target; Back returns to selection and retry cannot duplicate operations (Tasks 1, 2).
- Slow/failing image loads must never announce installation or success early (Task 1).
- Short landscape and 200% font scale keep the card at 9:16 with scrollable, accessible actions (Task 2).
- Success navigation is consumed once and cannot become an install replay after recreation (Tasks 1, 2).

### Task 1: Real stage feedback and consumable success

**Files:**
- Modify: `app/src/main/kotlin/com/gdgocwidyatama/sukiwalls/ui/screens/preview/WallpaperApplyController.kt`
- Modify: `app/src/main/kotlin/com/gdgocwidyatama/sukiwalls/ui/screens/preview/WallpaperApplication.kt`
- Test: matching `WallpaperApplyControllerTest.kt` and `WallpaperApplicationTest.kt` under `app/src/test/kotlin/`.

**Interfaces:**
- Preserve `confirm(apply: suspend (Wallpaper, WallpaperTarget) -> Unit)`.
- Produce `WallpaperApplyStage { PREPARING, INSTALLING }`, `stage`, `markInstalling()`, `returnToSelection()`, and `consumeSuccess(): Boolean` on the controller.
- Add optional `onImageReady: suspend () -> Unit = {}` to `applyWallpaper`.

- [x] Add failing tests for stage reset/transition, selection preservation, one-time success consumption, restoration of installing state, and image-ready ordering/absence on failure or cancellation.
- [x] Run `./gradlew.bat :app:testDebugUnitTest --tests '*WallpaperApplyControllerTest' --tests '*WallpaperApplicationTest' --console=plain`; failed for missing interfaces as expected (`task1-red.log`).
- [x] Implement the interfaces; invoke image-ready only after loading and cancellation check, before the system setter. Check cancellation after callback and before success.
- [x] Run the same focused tests; all 22 tests passed (`task1-green.log`).

### Task 2: Popup, failure recovery, and Home integration

**Files:**
- Create: `app/src/main/kotlin/com/gdgocwidyatama/sukiwalls/ui/screens/preview/components/WallpaperApplyFeedbackDialog.kt`
- Modify: sibling `ApplyWallpaperScreen.kt`, parent `PreviewScreen.kt`, `ui/SukiMainApp.kt`, and `app/src/main/res/values/strings.xml`.
- Test: `app/src/androidTest/kotlin/com/gdgocwidyatama/sukiwalls/PreviewAccessibilityInstrumentation.kt`.

**Interfaces:**
- Consume Task 1's stage and success methods; pass `onWallpaperApplied: () -> Unit` from MainApp to PreviewScreen.
- Extend `ApplyWallpaperScreen` with optional stage, popup-dismiss, and success callbacks to preserve existing call sites.
- Dialog takes wallpaper, target, status, stage, retry/dismiss/success callbacks and optional modifier.

- [x] Add device regressions using fake operations for blocked Back/duplicate confirms, preparing/installing text, error recovery/retry, success-to-Home once, 9:16 geometry, and 200% font/short viewport actions. Initial compile failed for missing dialog interfaces/resources as expected (`task2-red.log`).
- [x] Implement a centered safe-area 9:16 rounded card over dimmed selection, wallpaper-only blur (API 31+) with translucent fallback, theme-colored shimmer, sharp scrollable text/actions and polite announcements. Respect disabled animation.
- [x] Keep selection disabled while feedback is active; error Back returns to selection. On success delay 900 ms, consume controller success, then set current tab and active screen to Home without resetting Home data.
- [x] Compile app and instrumentation; all 3 focused popup cases passed after font-density and compact-padding regressions were reproduced and fixed. Tests used fake operations without touching WallpaperManager (`short-width-green-build.log`, `short-width-green.log`).

### Task 3: Verification and review

**Files:** Only feature files above and this plan's verification ledger.

**Interfaces:** Review all Task 1 and Task 2 integrations together.

- [x] Run `./gradlew.bat :app:testDebugUnitTest :app:assembleDebug :app:assembleDebugAndroidTest :app:lintDebug --console=plain`; BUILD SUCCESSFUL, 97 unit tests with zero failures/errors/skips. Lint: 124 Warning, 1 Hint, no Error/Fatal (`verification-reviewed.log`). Full device suite: 21 tests, zero failures (`device-reviewed.log`).
- [x] Inspect preparing, installing, success, large-font error, and short-card recovery screenshots. Labels are readable and actions remain inside the 9:16 card at injected 200% font scale. Device coverage: API 37; older-Android fallback and actual system font configuration were not separately tested.
- [x] Run `git diff --check`; README and all 18 screenshot hashes match baseline, and all 44 intentional deletions remain deleted. Main and HEAD are unchanged (`verification-summary.json`).
- [x] Obtain one fresh review of this feature diff; no Critical findings. Its one Important compact-width finding was reproduced RED, fixed with responsive padding, and verified GREEN with the complete suite. Reviewer confirmed closure; no remaining material findings or deferred minors.
- [x] Record outcomes in this plan's ignored verification ledger; implementation was left locally on main before the user's subsequent commit/push request. Retain the local verification artifacts.

## Integration Follow-up

On 2026-12-06, the user requested: "bagus sekarang commit dan push dengan commit atomic". Group the existing changes by purpose: README and screenshot gallery, intentional removal of retired documentation/assets, installation-stage logic with unit tests, popup/Home integration with UI tests, and this feature's design/verification documentation.

Pre-commit verification: the complete unit-test, app APK, instrumentation APK, and lint command returned BUILD SUCCESSFUL (`commit-verification.log`). Gradle reused unchanged task outputs; the existing reports contain 97 unit tests with no failures/errors/skips. The earlier API 37 device run remains 21/21 passing; it was not repeated for the commit-only follow-up.
