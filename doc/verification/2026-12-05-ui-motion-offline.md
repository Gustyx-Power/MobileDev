# Setup, Spotlight, About, and image recovery verification

Verification dates: 5–6 December 2026. Branch: `feat/ui-motion-offline`, based on `7e72092b0ba3e01137bc658d2477d5f734ea2bd8`. The user requested a single atomic commit and push of the current implementation on 6 December, deferring the remaining review findings and device checks.

This report covers the [approved design](../design/2026-12-05-ui-motion-offline.md) and [five-task plan](../plans/2026-12-05-ui-motion-offline.md). It supplements the existing [API integration report](2026-12-05-gdgoc-rest-api.md).

## Build and behavioral tests

The first combined debug/release/lint run was stopped after prolonged lint UAST scanning and a Gradle metaspace warning at the configured 512 MiB limit. Release packaging had completed, but that interrupted command is not a successful final build.

The revised implementation passed the following two runs with a command-local metaspace override; `gradle.properties` is unchanged:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug --no-daemon '-Dorg.gradle.jvmargs=-Xmx2048m -XX:MaxMetaspaceSize=1024m -Dfile.encoding=UTF-8' --console=plain
.\gradlew.bat :app:assembleRelease :app:lintDebug --no-daemon '-Dorg.gradle.jvmargs=-Xmx2048m -XX:MaxMetaspaceSize=1024m -Dfile.encoding=UTF-8' --console=plain
```

Both runs reported **BUILD SUCCESSFUL**, in 1m 41s and 9m 50s respectively. Release includes R8 and resource shrinking. Lint completed with **0 errors and 101 warnings**; it is not warning-free. The local logs are `refinement-green.log` and `refinement-release-lint.log`.

Before committing, `:app:testDebugUnitTest` was invoked again with the same JVM override and reported **BUILD SUCCESSFUL in 25s**, with its tasks up-to-date. Production and test sources have not changed since the successful runs above.

The XML reports contain **63 tests, 0 failures, 0 errors, 0 skipped**:

| Suite | Tests |
| --- | ---: |
| FileWallpaperCatalogCacheTest | 4 |
| CommitteeDnsTest | 1 |
| WallpaperApiTest | 11 |
| OfflineFirstWallpaperRepositoryTest | 10 |
| WallpaperDiscoveryTest | 11 |
| ContributorCatalogTest | 5 |
| ImageRetryTrackerTest | 4 |
| SpotlightAutoAdvanceTest | 3 |
| PreviewClockPreferenceTest | 4 |
| PreviewCollectionTest | 3 |
| PreviewPagerSelectionTest | 2 |
| WallpaperApplicationTest | 5 |

New behavior tests were observed failing for the missing retry tracker, clock preference rules, Spotlight selection functions, contributor merging/grouping, and autoplay timer before their implementations were added. Existing wallpaper application tests still cover missing/failed image loads, rejected system results, cancellation, and the successful application boundary without changing device wallpaper.

| Artifact | SHA-256 |
| --- | --- |
| `app/build/outputs/apk/debug/app-debug.apk` | `3cf5d4490099788b8c1b7ca01d72237358f68cb6a48792de36d85f4c99ea12b4` |
| `app/build/outputs/apk/release/app-release-unsigned.apk` | `d80ab69b1c18a6bc68b4e9c9f56e78a8c62aec255fa6d19bcb673c50ed3310ba` |

`git diff --check` passed. Git emitted working-copy LF/CRLF conversion notices; these are not whitespace-check failures.

## Device and evidence

Device: Pixel 8 `5fc99726`, Android 17, 1080 × 2400. Package: `com.gdgocwidyatama.sukiwalls`. Screenshots, raw build logs, fixtures, and the progress ledger are local, git-ignored artifacts under `.superpowers/sdd/2026-12-05-ui-motion-offline/`; filenames below are relative to that directory.

The legacy UI Automator dump executable fails on this device because `libnativeloader.so` is unavailable. Device checks use screenshots and ADB input instead.

| Area | Observed result | Evidence |
| --- | --- | --- |
| Setup order | Welcome, Appearance, playground, and Ready show the four-step progress indicator. | `setup-welcome-settled.png`, `setup-playground.png`, `setup-ready.png` |
| Theme choice | Light and Dark change the rendered palette; System remains selectable. | `setup-light.png`, `setup-dark.png` |
| Clock playground | Klasik, Rombo, Majalah, Geometri, and Minimalis render distinct clocks using bundled artwork. | `setup-playground.png`, `setup-clock-rombo.png`, `setup-clock-majalah.png`, `setup-clock-geometri.png`, `setup-clock-minimalis.png` |
| Setup restoration | Page 03/04 and Rombo selection survive landscape/portrait recreation; Back from Ready retains the clock. | `setup-landscape-restored.png`, `setup-portrait-restored.png`, `setup-back-keeps-clock.png` |
| Honest explanation | Scrolling reveals the full explanation that the saved style affects SukiWalls previews and Android's clock remains under system settings. | `setup-preview-explanation.png` |
| Navigation guard | Three rapid Next taps advance from Welcome to Appearance rather than skipping pages. | `setup-rapid-next.png` |
| Spotlight identity | The second card is Yaris Gazoo; its preview opens and returning preserves position 2/5. | `spotlight-second.png`, `spotlight-second-preview.png`, `spotlight-second-return.png` |
| Spotlight autoplay | Automatic advancement, pause holding beyond an interval, and 5/5 → 1/5 wrapping were observed on the revised APK. | `spotlight-timer-before.png`, `spotlight-timer-after.png`, `spotlight-paused-after-interval.png`, `spotlight-last-paused.png`, `spotlight-wrapped-first.png` |
| Spotlight touch and resume | The card stays at 1/5 during a held touch longer than three seconds and advances after release; background/return also resumes advancement. | `touch-baseline-paused.png`, `touch-during-hold.png`, `touch-after-release.png`, `spotlight-resumed-before-interval.png`, `spotlight-resumed-after-interval.png` |
| About credits | Pinned Gustyx-Power has exact role `Member Contributor`; instructor/core-team credits and the project card remain. | `about-offline-member.png`, `about-offline-credits-bottom.png` |
| Revised About composition | Hero includes `based by LuminaWalls`; the combined Study Jam/GDGoC story precedes the consolidated people/prototype card, followed by Member Contributor and the project link. | `about-final-top.png`, `about-final-people.png`, `about-final-member.png` |
| About avatar fallback | With the image disk cache temporarily moved aside and no active network, local names/roles and avatar initials remain visible. | `about-offline-empty-image-cache.png`, `about-offline-credits-bottom.png` |
| External links | Android activity intents show `https://github.com/Gustyx-Power` and `https://github.com/Gustyx-Power/MobileDev`. | ADB activity/log inspection |

Settings replay, saved preview default, offscreen/refresh behavior, the complete final-APK smoke check, large fonts, and disabled animations remain incomplete. At the user's request, verification stopped for commit/push. The Pixel 8 was no longer connected through ADB during cleanup, so the original preference backup could not be restored and final device settings could not be rechecked. The backup remains at `files/datastore/suki_user_prefs.preferences_pb.verification-backup`; setup-testing preferences may still be live. Original catalog and image cache restoration had already completed.

## Image availability matrix

Catalog metadata, thumbnail, preview, and download availability were checked separately. Temporary debug-device catalog entries were used only for verification; no fixture URLs or cache-busting behavior were added to production code.

| Condition | Observed result | Evidence |
| --- | --- | --- |
| Bundled artwork | Setup artwork and its playground work independently of the image network. | Setup screenshots above |
| Previously cached network image | Suoming thumbnail and preview remained visible during the earlier offline check. | `asuka-search-offline.png` and earlier cached-image inspection; the selected cached entry was Suoming |
| Uncached thumbnail offline | Both verification entries show “Gambar belum tersedia offline” and “Coba lagi”. Android reports `Active default network: none`. | `uncached-thumbnails-offline.png` |
| Individual thumbnail retry | Tapping “Coba lagi” stays on Home and retries only that image. | `individual-retry-stays-home.png` |
| Uncached preview offline | Expanded preview presents the offline message and retry action. | `uncached-preview-offline.png` |
| Connection recovery | The active failed preview enters loading when the default network returns, then displays the original image; the recovery thumbnail also loads. | `preview-reconnected.png`, `preview-online-settled.png`, `thumbnails-online-settled.png` |
| HTTP failure online | The separate 404 entry displays “Gambar belum bisa dimuat” while connectivity is available. | `preview-online-404.png`, `thumbnails-online-settled.png` |
| Retry beside success | Retrying the failed thumbnail leaves the successfully loaded neighbor visible. | `retry-missing-preserves-success.png` |
| Preview versus download | Recovery thumbnail/preview URLs return HTTP 200; that entry's download URL returns HTTP 404. The application boundary rejects unavailable images in unit tests. | Host HTTP HEAD checks and `WallpaperApplicationTest` |

The recovery fixture reused an existing API wallpaper with distinct query identities to ensure an uncached request. Production retries keep the original URLs/cache identities. The original device catalog was restored after the fixture checks; the original disk image cache was restored after checking avatar fallback.

No wallpaper was applied during these checks. The successful WallpaperManager path is covered at its injectable unit-test boundary; real system application and a device Apply-error toast were deliberately not exercised.

## Independent review

One read-only, fresh-context review of the complete implementation finished with assessment **With fixes**, two Important findings, and no Critical findings. It covered tracked changes and all newly added production/test source files. The user requested commit/push before these findings were fixed:

1. **Delayed preference initialization:** DataStore initially emits a null clock preference. Setup and Preview can initialize their remembered clock selection before the persisted value arrives. An interrupted setup followed by a fresh launch can therefore replace a saved choice with Klasik. Distinguish loading from a loaded absent value, and cover delayed preference loading and interrupted-setup relaunch.
2. **Temporary Spotlight fallback:** The carousel can publish a fallback selection before cached catalog metadata is loaded, overwriting a restored remote wallpaper ID. Preserve the saved identity until the initial catalog load resolves, and cover fallback → cached catalog restoration without an existing pager.

No production changes were made after this review. These initialization scenarios are not covered by the current passing tests and remain follow-up work.

## Limitations and implementation decisions

- A pre-change uncached-image device reproduction was attempted but inconclusive because cached content and initial connectivity were not sufficiently controlled. The blank failure branch was confirmed in source; no screenshot is claimed as a proven pre-change failure. Post-change uncached failure and recovery used explicit connectivity evidence and fresh fixture identities.
- Settings did not previously contain the replay entry assumed by the design. A Settings action was added; it resets only setup completion and preserves the other preferences.
- Changes stay in the approved existing workspace and callback architecture, without a module/DI/MVI migration or dependency changes. The ledger records these workflow/architecture decisions.
- The unsigned release APK was built with R8 and resource shrinking. Runtime device checks use the debug APK; release runtime behavior is not claimed.
- Device checks used only the Pixel 8. Large-font and zero-animation-scale checks remain unverified.
