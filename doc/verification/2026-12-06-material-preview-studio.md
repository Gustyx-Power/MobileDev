# Studio Material preview verification

This report covers the [approved design](../design/2026-12-06-material-preview-studio.md) and [implementation plan](../plans/2026-12-06-material-preview-studio.md) on `feat/ui-motion-offline`, based on `2aa5f3556639a3f4d8237ecb54a12f57439c294e`.

## Behavior covered

- One wallpaper pager replaces the five synchronized style pagers. Screen mode, clock style, color, and shading are independent visual choices.
- A sheet captures the settled wallpaper. Target radio selection does not apply anything; a separate confirmation starts the original-image loading/application boundary.
- Controller tests cover target flags, duplicate confirmation, immutable capture while busy, error/retry, cancellation, dismissal, success, and recreation without automatic replay.
- The preview keeps using the app's Material 3 theme, shared NetworkImage retry, and separate preview/original URLs.

## Build evidence

The pre-change unit suite passed. The new controller tests first failed because the controller did not exist, then passed (7 tests; `BUILD SUCCESSFUL in 51s`).

The first UI compile found unavailable `AutoMirrored.ChevronLeft/ChevronRight` icons. Replacing them with the available `AutoMirrored.ArrowBack/ArrowForward` family fixes the compile references without dependency changes.

The complete implementation run of `:app:testDebugUnitTest :app:assembleDebug :app:lintDebug` exited 0 (`BUILD SUCCESSFUL in 3m36s`): **71 tests in 13 suites, 0 failures/errors/skips; lint 0 errors/fatal issues and 111 warnings**. The preceding baseline had 63 tests. Seven controller cases and three saved-state cases were added; two obsolete carousel-selection cases were removed with that component. Saved-state tests also failed for the missing navigation/collection savers before their implementation.

The command used the established command-local JVM override (`-Xmx2048m -XX:MaxMetaspaceSize=1024m -Dfile.encoding=UTF-8`), leaving project JVM settings unchanged. Logs and device captures are retained in the ignored `.superpowers/sdd/2026-12-06-material-preview-studio/` workspace.

After the accessibility fixes, `:app:testDebugUnitTest :app:assembleDebug :app:assembleDebugAndroidTest :app:lintDebug` exited 0 (`BUILD SUCCESSFUL in 3m24s`; `final-verification.log`). The result XML contains **71 tests in 13 suites, 0 failures/errors/skips**. The lint XML contains **0 errors/fatal issues and 111 warnings**; this is not a warning-free result. A subsequent `:app:assembleDebugAndroidTest :app:lintDebug` run for screenshot-frame synchronization also exited 0 (`BUILD SUCCESSFUL in 1m40s`; `accessibility-capture-verification.log`). Dependencies were not added.

## Device checks

ADB reconnected to serial `5fc99726`, reporting model `SM-S948B`, Android 17, and a 1080×2400 display. The debug APK installed successfully. Current app preferences (61 bytes), settings, and wallpaper IDs were backed up before interaction. Wallpaper installation is excluded from these checks.

Observed on the device:

- Lock/home mode changes retain the image; the home canvas shows simulated launcher icons. Next-wallpaper navigation updates the image, title, and counter together.
- Target selection opens a separate confirmation sheet. Changing the target and rotating portrait → landscape → portrait retain the captured wallpaper and target. Confirmation stays reachable in landscape; the confirmation button was never pressed.
- The five clock choices and seven labeled colors are available. Rombo and Cyan selections, disabled shading, the current wallpaper, and the customization scroll position survive rotation.
- At font scale 1.5, clock choices become one scrollable column; the last choice and Done remain reachable. The application sheet remains scrollable with its confirmation visible.
- Theme-light lock/home canvases and the application sheet render with the app's Dynamic Color palette. Earlier dark-theme captures show the same Material hierarchy. The info dialog explicitly explains what is simulated.
- At font scale 2.0, the full preview and application sheet were inspected in portrait and landscape. In landscape, target choices and the simulation explanation can be scrolled while confirmation remains visible. The last clock choice and Done remain reachable. Evidence includes `final-preview-200.png`, `final-apply-200.png`, `final-apply-landscape-200-explanation.png`, and `final-clock-landscape-200-last.png`.

UI Automator produced fresh hierarchy/screenshot evidence during the first checks, then intermittently failed with `could not get idle state` after theme switching, including with animations disabled. The helper now rejects a stale hierarchy rather than interacting from it. Later light-theme inspection used fresh screenshots. No SukiWalls crash appears in the captured crash buffer; the exact idle failure cause was not established.

The device-side preferences backup mentioned in the previous report is absent from the current app data. This session can restore its own starting preferences exactly; it cannot establish that those match the preferences from the previous disconnected verification session.

After the final device tests, the app was stopped and this session's **61-byte preferences backup was restored and compared byte for byte**. Font scale was restored to `1.0`, all three animation scales to `1`, accelerometer rotation to `0`, and user rotation to `0`; each setting was read back and matched `device-before.json`. The final wallpaper-ID list exactly matches `wallpaper-ids-before.json` (`S|20261206020028`). Confirmation was never pressed. The comparison is recorded in `device-restoration.json` and `wallpaper-ids-after.json`.

## Independent review

One independent reviewer inspected the complete uncommitted change against the spec, plan, and five review-focus scenarios. It found no application/restoration defect and raised two Important accessibility issues: an unnamed shading switch and a potentially clipped image-retry button at 200% text in a short, narrow canvas. No Critical or Minor findings were reported. The reviewer excluded only the already documented Setup/Spotlight initialization follow-ups.

Device regression checks use native Android Instrumentation and the real stateless Compose components, without adding test dependencies. They inspect the platform accessibility tree and invoke its actual click actions; they do not require network access or wallpaper installation.

Both findings were addressed in one regression/fix pass:

- **Shading:** the original test failed on an unnamed checkable node. The labeled row now owns the toggle action with Switch semantics, and the child Switch is passive. The test verifies its accessible name and a state change through the actual accessibility click.
- **Retry:** the regression reproduced clipping at a **157×340 dp canvas and 200% text**. The visible label was only 26 px high, below the test's 77 px minimum for one line; `retry-200-before.png` confirms the clipping. Expanded failure content now uses 12 dp vertical padding and can scroll. The final test verifies the visible label, enabled click action, and retry callback. `retry-200-final.png` shows the complete two-line “Coba lagi” label. This is the final visual evidence; the earlier `retry-200-after.png` captured the preceding test screen and must not be used as Retry evidence.

The installed final runner reports **Tests run: 2, Failures: 0** in `accessibility-final-green.log`. Screenshot capture waits for two animation frames so the screenshot reflects the newly rendered content. The application APK, test APK, full unit suite, and lint results above cover the fixes. No second review was dispatched. `git diff --check` passes, and the redesign remains uncommitted on `feat/ui-motion-offline` for review.

## Scope and limitations

Setup and Spotlight initialization follow-ups from the previous review remain outside this preview redesign. Catalog metadata caching is unchanged and does not imply preview/download image availability. Device wallpaper mutation is verified through the injected JVM boundary, not by changing the device wallpaper.
