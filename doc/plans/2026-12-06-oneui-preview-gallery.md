# One UI preview and gallery implementation plan

Spec: `doc/design/2026-12-06-oneui-preview-gallery.md`.

Global constraints: preserve the existing uncommitted work and feature branch; no commit/push/PR/merge, dependency additions, architecture migration, crop tool, or wallpaper installation during testing. Preserve protected credits. Use inline execution with one independent final review. Store evidence in `.superpowers/sdd/2026-12-06-oneui-preview-gallery/`.

## Task 1: Save originals safely

- [x] Write and run failing JVM tests for captured wallpaper/permission selection, duplicate saves, successful URI, failure/retry, cancellation, and no automatic replay on restore.
- [x] Write failing transaction/source tests for byte preservation, MIME/extension matching, invalid/empty or failed downloads, close-before-publish, rollback and cleanup.
- [x] Implement an injectable gallery transaction and original-image source using existing OkHttp, bounded staging files, and MediaStore publication; add maxSdkVersion=28 write permission.
- [x] Implement a saveable export controller that keeps progress/results and failed-image retries separate from the moving pager.
- [x] Run targeted JVM tests, then full unit suite. Expected: all pass.

Interfaces: `WallpaperSaveController` captures `Wallpaper` and accepts a suspend save boundary returning `SavedWallpaper(uri, mimeType)`; `WallpaperGalleryExporter` performs original staging and transactional output; platform adapter returns content URIs only after publication.

## Task 2: One UI inspired preview and save wiring

- [x] Add native accessibility regressions for top Apply, Save, capsule modes, compact customization and 200% text. Run RED before production UI changes.
- [x] Replace the studio layout with top Apply, large phone pager, below-preview mode capsule, compact metadata and rounded customization/save dock. Retain previous/next access and themed light/dark previews.
- [x] Wire save progress, legacy permission, bound retry, success/open and missing-viewer feedback into PreviewScreen. Keep existing Apply confirmation and saved drafts.
- [x] Run unit tests, compile app/test APKs and run native UI regressions. Expected: all pass; no wallpaper installation.

Interfaces: stateless studio receives save state/callbacks; controller owns captured export selection. Existing PreviewScreen public signature remains unchanged. Existing customization sheet APIs and apply controller remain compatible.

## Task 3: Verification and handoff

- [x] Verify real MediaStore export using an intercepted bundled original and remove that exact test output. Check bytes/MIME/path and invalid/truncated-input cleanup on device; verify cancellation rollback with deterministic JVM tests (ledger ruling).
- [x] Inspect light/dark, swipe, target sheet, rotation and large text; never confirm wallpaper installation. Device settings are restored. The initial preferences restoration caused a startup crash; the follow-up below recovers the last valid backup and documents the missing immediate baseline.
- [x] Run `:app:testDebugUnitTest :app:assembleDebug :app:assembleDebugAndroidTest :app:lintDebug`; read test XML/lint results. Result: 87/87 JVM tests, APK builds successful, lint 0 errors/fatal and 121 warnings; native runner 8/8 with the documented dock-case reliability limitation.
- [x] Perform one independent review, grade findings, make one covered fix pass if needed; no re-review. Both Important findings completed RED→GREEN; the minor dock-test reliability issue is deferred.
- [x] Update README, verification report and ledger; run final `git diff --check` and read back docs. Leave changes uncommitted.

Review focus: permission result after pager change/recreation; rapid taps and retry capture; cancellation between stream close and MediaStore publication; false success/empty media; raw-byte MIME correctness; top action and dock at 200% text; overlays not obscuring retry; unchanged apply confirmation/restoration and protected About credits.

## Follow-up: Reported startup crash

- [x] Preserve device crash logs and the failing preferences bytes before changing device data; trace the DataStore exception to an error-message backup written by the verification restoration script.
- [x] Reproduce unsafe restoration with failing tests, then reject malformed/truncated backup files before any device operation and allow an explicitly selected valid backup. Three regressions pass after the fix.
- [x] Restore the validated earlier 61-byte backup, preserving setup completion and Klasik clock selection; document that the immediate pre-redesign preferences were not captured successfully.
- [x] Cold-start the installed app twice, open preview, return Home, and inspect the fresh crash interval: zero new SukiWalls crashes; no wallpaper application.
- [x] Correct verification/ledger claims and run final checks: three restoration regressions pass, preferences/settings read back correctly, no new app crashes, and `git diff --check` exits 0. Leave work uncommitted.

## Task 4: User correction — controls inside an immersive preview

Files: `PreviewStudioContent.kt` owns the adaptive preview/dock arrangement; `PreviewCanvasCard.kt` fills its allotted image area and reserves space for overlays; `PreviewTopBar.kt` becomes floating in-preview actions; `PreviewAccessibilityInstrumentation.kt` verifies rendered placement and browsing. Public screen/controller interfaces and dependencies stay unchanged.

- [x] Add native rendered regressions for in-image Done/mode controls, a near-full-width portrait image, navigation/save below the image, and current-wallpaper callbacks after a real swipe. Include light/dark and 200% text. A layout-only runner argument must skip MediaStore exports.
- [x] Build the app/test APKs and run the new cases against the current layout. Expected: geometry assertions fail because Apply/mode controls are outside the small canvas. Observed three failures specifically reporting Done outside the image; preferences unchanged.
- [ ] Remove the Scaffold header, expand the pager, place floating actions/modes inside it and compact the below-image details/navigation. Reserve space for overlays around simulated clock/icons, preserve accessible controls and disable Save/Done during paging.
- [ ] Cover the independent review's short-landscape findings with failing rendered regressions: error/retry must occupy the overlay-safe area and ROMBO must fit its available height. Apply the smallest fixes after RED and verify GREEN; no second review.
- [ ] Run the layout cases to GREEN, JVM suite, debug app/test builds, and lint. Inspect production portrait/landscape, light/dark and 200% text without applying or saving wallpaper. Restore only settings actually changed; never rewrite DataStore for layout verification.
- [ ] Read back affected files, update verification/ledger and run `git diff --check`. Keep every change uncommitted on `feat/ui-motion-offline`.

Review focus: controls remain inside the image at 200% text; image retry is not covered; landscape cutouts are respected; swipe selects the correct image for Done/Save; save feedback can scroll without hiding the floating Done action. Continue existing inline execution and preserve incident evidence.
