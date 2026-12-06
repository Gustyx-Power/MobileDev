# Preview 9:16 and Dual Target Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Track the steps below inline; the user authorized immediate execution.

**Goal:** Deliver the approved inset 9:16 preview, compact toolbar, transient save toast, and two independently selectable application previews.

**Architecture:** Reuse the existing stateless Compose components, save/apply controllers, callback navigation, and saved local drafts. Keep system side effects behind explicit controller confirmation; introduce no ViewModel, navigation migration, or dependencies.

**Tech Stack:** Kotlin, Jetpack Compose Material 3, existing JVM JUnit/coroutines tests, native accessibility instrumentation.

**Spec:** `doc/design/2026-12-06-preview-9x16-dual-target.md`.

## Global Constraints

Addendum penyerahan: setelah verifikasi selesai, pengguna meminta “sip sekarang commit dan push,hasilkan 20 commit”. Instruksi lanjutan ini mengizinkan tepat 20 commit dan push pada branch yang sama, menggantikan batas tanpa commit/push di bawah. Batas tanpa PR, merge, atau pembersihan checkout tetap berlaku.

- Continue inline in `D:\MobileGDGOC` on `feat/ui-motion-offline`, preserving all preceding uncommitted work.
- No commit, push, PR, merge, new dependencies, architecture migration, blur, crop, or unrelated Setup/Spotlight edits.
- Preserve catalog/API/search/categories, five clocks, color/shading drafts, restoration, and protected About credits.
- Preview ratio is width:height 9:16, within safe system insets with an initial 16dp margin. Metadata/actions/modes stay inside; navigation/dock stay below.
- Keep touch targets at least 48dp; compact normal-text toolbar targets 56–64dp. Preserve landscape and 200% text access with scrolling.
- Never confirm system wallpaper installation, export media, or write/restore DataStore during layout verification. Compare captured preferences/wallpaper before/after and restore only changed settings.
- Preserve the previous overlay-safe retry and height-aware clock fixes. Earlier incomplete build logs are not a GREEN result.

## Review Focus

1. Both preview cards unselected must disable confirmation and never cross the system boundary, including after recreation.
2. A target/image captured before a failed operation remains the target/image used by explicit retry; restoration never replays it.
3. Metadata/controls remain readable within an inset 9:16 card at 200% text and in short landscape; retry is reachable.
4. A toast appearing/disappearing must not change preview geometry, falsely announce success, or lose access to permission recovery.
5. Two application previews stay simultaneously visible and independently clickable without checkbox controls; returning preserves the settled wallpaper and customization. Image retry remains accessible independently.

## Task 1: Independent target selection and state safety

**Files:** modify `app/src/main/kotlin/com/gdgocwidyatama/sukiwalls/ui/screens/preview/WallpaperApplyController.kt`; extend its existing JVM test file.

**Interfaces:** `selectedTarget: WallpaperTarget?` (initial BOTH); `selectTarget(target: WallpaperTarget?)`; `confirm(apply: suspend (Wallpaper, WallpaperTarget) -> Unit)` remains non-null at the system boundary. Saver stores an explicit empty-selection sentinel and reads previous enum names.

- [x] Add tests for no selection blocking confirm, empty selection surviving Saver, and HOME/LOCK/BOTH mapping with captured-image behavior. Existing duplicate/cancellation/recreation tests remain.
- [x] Run `:app:testDebugUnitTest --tests '*WallpaperApplyControllerTest'` to RED; expected failure is unsupported empty selection.
- [x] Implement nullable selection, early confirm guard, and backward-compatible Saver handling.
- [x] Run the targeted tests to GREEN (`targets-green-layout-red-build.log`: 10 tests, 0 failures/errors).

## Task 2: Inset preview and dual-preview application page

**Files:** modify `PreviewStudioContent.kt`, `PreviewCustomization.kt`, `PreviewTopBar.kt`, `PreviewScreen.kt`, `PreviewCanvasCard.kt` only as needed; replace the sheet implementation with `ApplyWallpaperScreen.kt`; extend `PreviewAccessibilityInstrumentation.kt` and strings.

**Interfaces:** keep `PreviewStudioContent` public callback shape. `ApplyWallpaperScreen(wallpaper: Wallpaper, config: LockscreenConfig, selectedTarget: WallpaperTarget?, status: WallpaperApplyStatus, onSelectTarget: (WallpaperTarget?) -> Unit, onConfirm: () -> Unit, onDismissRequest: () -> Unit, modifier: Modifier = Modifier)` renders both cards and uses Task 1's guarded controller.

- [x] Replace superseded immersive-size assertions with rendered 9:16/margin/safe-inset/metadata assertions; add compact-dock and independent-target/empty-confirm/captured-wallpaper cases. Use fake apply callbacks only.
- [x] Build test APK and run `layoutOnly=true` to RED against current product code; expected failures identify old geometry, metadata, dock, and sheet (`layout-red-device.log`: 10 cases, 7 failures).
- [x] Fit the inset 9:16 pager, move metadata into the lower overlay, compact toolbar, and use a full application page with two 9:16 preview cards. Retain all customization/simulation and error/retry protections.
- [x] Run rendered layout cases to GREEN; inspect light/dark, 200% text, and short landscape screenshots (`layout-device-3.log`: 10/10; latest amendment: 12/12).

### Task 2 amendment: Tap preview cards directly (latest user request)

**Files:** `ApplyWallpaperScreen.kt`, `PreviewAccessibilityInstrumentation.kt`, `app/src/main/res/values/strings.xml`; update this spec/plan and verification report. Controller interfaces and target mapping stay unchanged.

- [x] Extend dual-target device cases at 100% and 200% text: two selected actionable cards, image-area tap toggles only that destination, BOTH → LOCK → NONE → HOME, disabled empty confirmation, and captured image/target only on explicit fake confirmation. Add an accessibility retry case with a controlled missing image; retry must not select a target or apply.
- [x] Build/install only the test APK and run `layoutOnly=true` against the unchanged application to RED (`cards-red-device.log`: 3 failures). Subsequent diagnosis identified two invalid Android state/class assertions; only the missing retry action was a valid behavioral RED. Checkbox removal is also checked in rendered screenshots and by the absence of separate CheckBox nodes.
- [x] Remove the visual Checkbox. Use a selectable card with button role and selected state, retain selected border/background, center the plain label, remove whole-image semantics clearing, and change instructions from checking boxes to tapping previews. Decorative clock/icons already clear their own semantics. On the verified Android host, selection is exported as checkable/checked on the parent View.
- [x] Run the full JVM/app/test/lint command and layout-only instrumentation to GREEN, inspect current screenshots and safely probe production card taps; restore settings and audit protected state (`cards-verified-build.log`, `cards-verified-device.log`, `cards-verified-production.log`, `cards-verified-protected-audit.log`).

## Task 3: Transient save toast

**Files:** modify `WallpaperSaveFeedback.kt` and its host in `PreviewScreen.kt`/`PreviewStudioContent.kt`; extend native layout cases.

**Interfaces:** preserve captured save controller/export boundary. `WallpaperSaveFeedback` becomes a transient custom overlay with result/error actions, using a stable event key and accessibility-aware timeout; its slot must occupy no layout height.

- [x] Add rendered tests that a success toast can expire without moving the image, and permission-settings/retry actions still invoke their bound callbacks. No real export.
- [x] Observe RED against persistent feedback layout before implementing the overlay (`layout-red-device.log`).
- [x] Render save status as a custom floating toast above the dock; expose progress on Simpan, announce results, dismiss after timeout, retain explicit retry/settings paths, and avoid automatic replay on recreation.
- [x] Run all layout-only tests to GREEN. The latest 12-case run also retains the toast/recovery cases; image pixels and pre/post-expiry geometry remain unchanged.

## Task 4: Verification and handoff

**Files:** update README, the approved design/plan, a focused verification report, and this plan's `.superpowers/sdd/2026-12-06-preview-9x16-dual-target/progress.md` ledger.

- [x] Run `:app:testDebugUnitTest :app:assembleDebug :app:assembleDebugAndroidTest :app:lintDebug --no-daemon` with the existing bounded JVM memory settings. Final result: 90 tests in 16 suites, no failures/errors/skips; lint has 122 warnings, 1 hint, no errors/fatals.
- [x] Install verified APKs, run layout-only instrumentation, inspect production light/dark, portrait/landscape, 200% text, swipe and clickable dual-card page without saving/applying wallpaper; restore settings and compare preferences/wallpaper/crashes. Final audit matches all baselines and reports no new app crash.
- [x] Perform one fresh independent review of this revision only, resolve Important/Critical findings in one covered fix pass; do not repeat the prior Task 4 review. The review recorded in the ledger found no Critical/Important; its retry-accessibility Minor is covered by the latest user-requested amendment and regression. No duplicate review.
- [x] Read back edits, update evidence/checklists, and run `git diff --check`. Keep source and evidence uncommitted.

Plan self-review: every spec section maps to Tasks 1–4. Tasks 2/3 share the preview host and are executed sequentially; nullable selection never reaches the system operation. User authorization to proceed overrides additional plan approval and generic commit/cleanup instructions.
