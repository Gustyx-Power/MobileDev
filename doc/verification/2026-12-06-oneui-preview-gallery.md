# One UI preview and gallery verification

Historical report: the immersive sizing and three-option application sheet below are superseded by the approved [inset 9:16 and dual-target revision](../design/2026-12-06-preview-9x16-dual-target.md). Results here describe the earlier implementation and do not certify the newer layout.

This report covers the [approved design](../design/2026-12-06-oneui-preview-gallery.md) and [implementation plan](../plans/2026-12-06-oneui-preview-gallery.md) on `feat/ui-motion-offline`, based on `2aa5f3556639a3f4d8237ecb54a12f57439c294e`. The earlier Material studio was already uncommitted; a pre-redesign ZIP preserves that starting point. All work remains uncommitted.

## Behavior covered

- Large rounded phone preview, horizontal wallpaper browsing, previous/next actions, top Terapkan, below-preview Kunci/Beranda capsule, and Jam/Warna/Bayangan/Simpan dock. At font scale above 1.3 the dock uses two columns.
- Gallery export captures the selected wallpaper before permission or I/O. It uses `downloadUrl`, with `imageUrl` only as a blank-value fallback, and retains the original encoded bytes, MIME and resolution. Preview clocks, colors, shading and launcher icons are simulations; export and application use the image only.
- Originals are staged in app cache with a 64 MiB limit and image validation. MediaStore output is closed before publication, and incomplete output and staging files are removed on failure or cancellation. Android 10+ uses pending publication to `Pictures/SukiWalls/`; Android 8/9 uses a version-limited legacy write permission.
- Duplicate saves are blocked. Retry retains the failed image even when browsing changes. Permission denial must return through the permission check; permanent denial offers Buka pengaturan with instructions, then requires an explicit retry after granting. Recreation and returning from Settings do not automatically repeat save or application. Successful export offers Buka with a read grant and handles unavailable viewers.
- The existing application capture, Home/Lock/Both target flags and separate confirmation remain. No test confirms wallpaper installation.

## Build and regression evidence

The gallery controller/transaction interfaces first failed the new tests before implementation (`gallery-red.log`), then passed. A follow-up permission-denial regression reproduced a retry bypass (`permission-red.log`); the controller now prevents that path from bypassing `request()`.

The complete command was:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug :app:assembleDebugAndroidTest :app:lintDebug --no-daemon '-Dorg.gradle.jvmargs=-Xmx2048m -XX:MaxMetaspaceSize=1024m -Dfile.encoding=UTF-8' --console=plain
```

The pre-review run exited 0 with `BUILD SUCCESSFUL in 4m 11s` (`final-green-build-lint.log`). Test XML reported **84 tests in 15 suites, 0 failures/errors/skips**. Lint XML reported **0 errors/fatal issues and 120 warnings**. A post-review run is recorded separately below. The exporter uses a deprecated coroutine continuation overload; this is not a warning-free result.

After the single review fix pass, the same four-task command exited **0**, with `BUILD SUCCESSFUL in 4m 21s` (`post-review-build-lint.log`). Fresh XML reports **87 tests in 16 suites, 0 failures/errors/skips**, and lint reports **0 errors/fatal issues and 121 warnings** (`post-review-counts.json`). Both the app and instrumentation APKs built. Warnings include KTX suggestions and deprecated APIs; the instrumentation also reports deprecated accessibility checked-state accessors.

The first lint run failed on `ResourceType` at `Resources.openRawResource(drawableId)`. The Android framework's `Resources.java` documentation explicitly permits file-backed drawable, sound and raw assets. A narrowly scoped suppression on the staging function explains why this encoded-byte path is intentional; the device export test checks the resulting bytes.

Native instrumentation first reproduced the old Apply placement at the bottom of the screen. After the layout change, `oneui-green-device.log` reports **6 tests, 0 failures**: accessible shading, compact top Apply/Save actions, 200% text, narrow-canvas image retry, original-image export and invalid-source rejection. It renders the real stateless Compose components and invokes platform accessibility actions without adding dependencies. Review identified a stale-screen match in the isolated 200% dock case; that case alone is not reliable proof of the large-text dock. Separate production captures provide visual evidence, and the automated-case repair is deferred.

The post-review native run reports **8 cases, 0 failures** (`post-review-device.log`), adding truncated-original rejection and actionable permanent-denial feedback. Every case has a start status of 1 followed by a success status of 0. The shell wrapper initially failed because it additionally expected `INSTRUMENTATION_CODE: -1`, a line this runner does not print in its normal output; the earlier successful run has the same format. The existing log was validated using all eight status pairs and the final `Tests run: 8, Failures: 0` summary, and its screenshots/export evidence were retrieved without repeating the tests or export. The deferred 200% dock reliability caveat still applies.

## Device export evidence

The isolated export test serves the bundled JPEG bytes through an OkHttp interceptor, provides distinct preview and original URLs, and exports through the actual platform adapter. It verifies byte equality, MIME `image/jpeg`, `Pictures/SukiWalls/`, and `IS_PENDING=0`, then deletes that exact media URI. Invalid and truncated-image cases check staging cleanup. JVM transaction tests cover write/close/publication failure, rollback, bounded copying and cancellation without mutating device wallpaper.

The final device export preserved **611,185 bytes**, SHA-256 `e0ccb19789478567e39c62f074bd7f3832acf606aacce450b637411c4327eb85`, and published URI ending in `1000002184` with `pending=0` (`post-review-gallery-regression.txt`). The test deleted that exact URI. The final album query returned `No result found.` (`post-review-media-after-cleanup.txt`). Device evidence covers valid export and invalid/truncated input cleanup; cancellation timing and rollback are exercised deterministically by JVM transaction tests rather than by interrupting a physical-device export.

## Production UI and restoration

Production captures cover dark/light lock and home simulations, wallpaper swiping, all three target choices, five clock styles, color selection, landscape, rotation restoration, and controls/application confirmation at 200% text. Rotation preserved the pager position and visually retained Rombo/Cyan customization. No wallpaper installation confirmation was tapped. Evidence is retained in `.superpowers/sdd/2026-12-06-oneui-preview-gallery/`, including `production-dark-lock.png`, `production-light-home.png`, `production-text-200-controls.png`, `production-text-200-apply.png`, and `production-restored-clock.png`.

The production Simpan action published `SukiWalls_Yaris_Gazoo_c16d8bab-1860-4f61-879e-6a20bb81c0ff.jpg` as MediaStore ID `1000002181`, with `is_pending=0`. The first automation timed out waiting for off-screen feedback; scrolling revealed success and Buka, so no second save was started. Buka reached Android's ResolverActivity. That exact URI was removed and the album query returned `No result found` (`production-open.log`, `production-media-after-cleanup.txt`). A particular gallery application's rendering was not exercised.

The first production script was interrupted by a heads-up notification covering Terapkan. A screenshot identified the interception; this was a verification issue, not a SukiWalls navigation defect. Further checks guard the foreground package before input and temporarily disable heads-up notifications, with the original value captured for restoration. Sheet assertions use the actual Beranda/Kunci/Keduanya labels.

**Correction after the startup-crash report:** the original restoration claim was wrong. The 79-byte capture (SHA-256 `2492db9297a78f7878a0976e916f9efe7a91379ef26ae74e1cab4c6a8866b86c`) was a command error, not a valid DataStore file. Byte equality did not establish a valid backup, and restoring it caused the crash described below. The invalid capture and `post-review-device-restoration.log` remain incident evidence; the old JSON report is preserved as `invalid-device-restored-report.json`. The current `device-restored.json` records the validated recovery instead.

## Startup crash and recovery — December 6, 2026

The preserved crash buffer (`crash-after-handoff.log`) shows SukiWalls failing at 16:57:50 and 16:57:52 with `CorruptionException: Unable to parse preferences proto`, caused by `InvalidWireTypeException`. Inspection of the live preferences file and the supposed backup found the same text: `cat: files/datastore/app_preferences.preferences_pb: No such file or directory`. The actual application uses `files/datastore/suki_user_prefs.preferences_pb`. The capture used the wrong filename, and the restoration script copied the resulting stdout error into the real file. The script's byte-count/hash comparisons accepted the same invalid bytes on both sides.

The last valid backup is the earlier Material preview session's **61-byte** file, SHA-256 `fe16bb3827e2e0b73be379faea447081493716e78a7f1403380f1bde43870676`. After validating its protobuf map structure and field types, recovery restored `preferred_clock_style=KLASIK` and `is_setup_completed=true`. It contains no theme override, so the application follows the system theme. The immediate pre-redesign preferences were never captured successfully; this is recovery from the last valid backup, not proof of exact restoration to that later point. No app-data reset or reinstall was performed.

`restore_device.py` now validates the backup before any device operation and accepts an explicit `--preferences-backup` path. The malformed default capture is retained for evidence and is rejected. Three regression tests exercise the real restoration script with a recorded device boundary: command-error rejection before device access, truncated-protobuf rejection before device access, and preservation of preferences from an explicit valid backup. All three failed before the fix (`crash-restore-red.log`) and pass after it (`crash-restore-green.log`).

`crash-recovery-restoration.log` and the current `device-restored.json` record the valid backup source, parsed values and matching bytes. Font scale is 1.0; animation scales are 1; automatic rotation and user rotation are 0; night mode is 2; heads-up notifications are 1. Density override remains 440. Export staging is empty, and wallpaper identity/history match the original baseline.

Device verification beginning at **17:02:24** cold-started the installed production app twice, reached an interactive Home screen each time, opened the One UI preview with Terapkan and Simpan, and returned Home. The fresh crash-buffer interval contains **0 new SukiWalls crashes**. Preferences remained the validated 61-byte file afterward. Evidence: `crash-recovery-smoke.json`, `crash-recovery-logcat.log`, `crash-recovered-home-1.png`, `crash-recovered-home-2.png`, `crash-recovered-preview.png`, and `crash-recovered-home-final.png`. Recovery changes only the verification scripts and documentation; the installed APK is unchanged, so the earlier Gradle results above are historical build evidence rather than a newly repeated build.

Final recovery checks reran the three restoration regressions: **3 tests, 0 failures, exit 0**. `git diff --check` exited 0 with existing LF/CRLF conversion warnings. The final device read-back again matched the valid backup, restored system settings and heads-up value, and found no new SukiWalls crashes since 17:02:24; the app process remained alive. Evidence: `crash-recovery-final-checks.json`, `crash-recovery-final-device.json` and `crash-recovery-final-logcat.log`.

## Independent review

One independent read-only review completed once using the pre-redesign snapshot to distinguish this redesign from earlier uncommitted Material work. Verdict: **With fixes**, with two Important findings and one deferred minor. No second review is planned.

- Truncated originals: `review-image-red-device.log` reproduced a partially decodable three-quarter JPEG being published despite a matching shortened transfer length. Android 9+ now uses ImageDecoder with partial-image rejection; Android 8/8.1 combines sampled BitmapFactory decoding with encoded-container completion checks for JPEG, PNG, GIF, WebP and BMP. Newer formats require the newer platform decoder. This validates supported decodable input and container completeness, rather than guaranteeing every possible corruption can be detected.
- Permanent legacy permission denial: `review-permission-runtime-red.log` ran 87 tests with one expected failure because denial lacked a settings-recovery state. The fix retains that state and captured wallpaper across restoration, provides an actionable settings link, and prevents export until an explicit authorized retry. Returning from Settings alone has no side effect.
- Deferred minor: the isolated 200% dock instrumentation can accept accessibility semantics from the preceding screen. Production 200% captures remain separate supporting evidence; the automated test is not counted as conclusive large-text validation.

Both Important findings completed RED→GREEN in this one fix pass: the previously failing truncated-original device case now passes, and `permanent denial survives recreation and requires an explicit authorized retry` now passes in the full **87/87** JVM suite. Native status is **8/8**, subject to the disclosed dock-case caveat. No second independent review was requested.

## Scope and limitations

The connected physical device runs API 37; Android 8/9 permission and legacy storage branches are covered by controller/container tests and build inspection, not by a legacy-device run. Cancellation rollback has JVM coverage. Catalog metadata caching is unchanged and does not guarantee preview/download image availability. Setup/Spotlight follow-ups remain outside this redesign. `scope-check.json` confirms dependency configuration, 27 protected About strings, and ContributorCatalog match the pre-redesign baseline after line-ending normalization: modified files use the ZIP snapshot, while files absent from that snapshot use the unchanged base HEAD. Callback navigation, catalog/search/categories and the existing application confirmation are preserved.

`git diff --check` passes. The checkout remains `feat/ui-motion-offline`, HEAD `2aa5f3556639a3f4d8237ecb54a12f57439c294e`. No commit, push, PR or merge was performed. The snapshot, ledger and verification evidence are retained locally while changes remain uncommitted.
