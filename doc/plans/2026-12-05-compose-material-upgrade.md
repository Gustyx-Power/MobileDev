# Compose and Material stable upgrade

**Goal:** Update the existing Suki Playground implementation to the current stable Compose and Material releases using official release notes, the Android Developers blog, and Android CLI documentation lookup.

**Approach:** Use the stable Compose BOM to align UI, runtime, animation, foundation, and Material 3. Upgrade only the Android build tools needed to compile that release. Keep the existing minSdk 26, targetSdk 36, app behavior, project structure, and unrelated dependency versions. Avoid the 1.6 Material / 1.14 Compose alpha track for this submission.

## Tasks

- [x] Read the current blog/release documentation and confirm artifact metadata. Prepare the official Android CLI locally and search/fetch its Knowledge Base.
- [x] Upgrade to Compose BOM 2026.12.00 / Material 3 1.5.0; align AGP, wrapper, and compile SDK. Restore AAR metadata checks instead of bypassing library requirements.
- [x] Compile and adapt APIs that changed between Material 3 alpha15 and stable. Remove obsolete opt-ins only where the resolved API has graduated.
- [x] Run unit tests, debug/release APK builds, lint, and dependency reports. Update the structural guide with actual versions and verification results.

## Evidence

- Official November 18, 2026 Compose blog: Compose 1.13, Kotlin >= 2.2, compileSdk 37.1; Material 3 1.5.0 stable and expressive components graduated. https://developer.android.com/blog/posts/jetpack-compose-november-2026-release
- Compose release page as of December 2, 2026: core modules 1.13.1; BOM mapping lists 2026.12.00. https://developer.android.com/jetpack/androidx/releases/compose
- AGP 9.5 compatibility: Gradle 9.6.0, JDK 17. https://developer.android.com/build/releases/gradle-plugin
- Android CLI downloaded from the official Windows direct-download URL; no global PATH/profile modification needed.
- Android CLI `1.1.17123800` successfully built its documentation index (5720 articles) and searched the official Knowledge Base. First-time concurrent indexing failed; preserve the failed generated index in task temp storage and rebuild serially.
- Downloaded BOM POM confirms Material 3 `1.5.0` and core Compose `1.13.1`. Official Gradle `9.6.0` distribution checksum verified; wrapper runs on existing JDK 17.
- Removed the AAR metadata task bypass. Compile SDK uses the explicit `release(37) { minorApiLevel = 1 }` DSL.

## Continuation

- Implementation continued in the existing `feat/suki-playground` checkout, preserving the UI work and the user's README/build scripts. The original no-commit instruction was superseded by the user's subsequent request for ten atomic commits and publication to `origin/main`.
- The interrupted compile returned a harness `Shell.NotFoundError`, with no Gradle compiler diagnostic. No wrapper process remains; reproduce with `:app:assembleDebug --stacktrace --console=plain` before changing source.
- Re-read the BOM POM: animation, foundation, and UI are `1.13.1`; Material 3 is `1.5.0`.
- Source inspection: `MaterialExpressiveTheme`, `MotionScheme`, and expressive button shapes are stable. `MaterialShapes` and bottom-sheet APIs still require their respective opt-ins. The modal sheet state factory is deprecated in favor of `rememberBottomSheetState` with explicit enabled values.
- Android CLI fetched the AGP 9.5 release page and compatibility table: Gradle `9.6.0`, JDK `17`, SDK Build Tools `36.0.0`; the page includes the `9.5.3` patch release.
- First upgraded `:app:assembleDebug --stacktrace --console=plain` passed in 5m 23s with `checkDebugAarMetadata` enabled. It compiled the source before the API cleanup and confirmed the deprecated modal sheet factory diagnostic. The full suite now recompiles the final API migration.
- Independent read-only review found no critical, important, or minor issues in the upgrade. It verified the wrapper checksum, toolchain matrix, opt-in removal, and equivalent bottom-sheet enabled values. The final dependency report must confirm the BOM upgrades Miuix's transitive Material alpha requests to stable `1.5.0`.
- The debug runtime dependency report confirms core Android Compose artifacts at `1.13.1` and Material 3 at `1.5.0`. Miuix's transitive `material3-window-size-class:1.5.0-alpha22` request resolves to stable `1.5.0`.

## Final verification — December 5, 2026

- Final-source command: `:app:testDebugUnitTest :app:assembleDebug :app:assembleRelease :app:lintDebug :app:dependencies --configuration debugRuntimeClasspath --stacktrace --console=plain` — `BUILD SUCCESSFUL in 8m 54s`, 101 actionable tasks. Both debug and release AAR metadata checks are enabled. No Kotlin compiler warnings remain in this run.
- Unit tests: 6 tests, 0 failures, 0 errors, 0 skipped. Lint: 0 errors and 98 warnings; the largest categories are spelling (41), unused resources (26), and icon location (9). No unrelated cleanup was added to this upgrade.
- APKs: `app/build/outputs/apk/debug/app-debug.apk` (29,363,009 bytes) and `app/build/outputs/apk/release/app-release-unsigned.apk` (7,986,558 bytes). Release shrinking completed; distribution signing remains unconfigured.
- Pixel 8 (`5fc99726`, Android 17): installed the final debug APK with `adb install -r`; cold launch returned `Status: ok`. Visually checked home, search `golden` (2 results), category `Klasik` (1 result), preview navigation, and the migrated sheet. Back, scrim tap, and swipe all dismissed the sheet, which could reopen; returning from preview preserved the search results.
- App process remained alive throughout the smoke check. Runtime logs since launch contained no fatal exception, missing method/class error, or illegal state/argument exception. Restored the home screen to All walls with an empty query afterward.
- Scope of device verification: existing completed-setup state; onboarding was not reset. Sheet targets were displayed but not selected, so wallpaper application itself was not exercised. Screenshots: `doc/asset/suki-playground/upgrade-{home,search,preview,apply-sheet}.png`.
- Non-blocking native packaging diagnostic: `libandroidx.graphics.path.so` and `libdatastore_shared_counter.so` could not be stripped and were packaged as provided.
- `git diff --check -- app gradle doc` passed. Work initially remained uncommitted on `feat/suki-playground`; the subsequent publication request includes this upgrade in the ten commits to `origin/main`.
