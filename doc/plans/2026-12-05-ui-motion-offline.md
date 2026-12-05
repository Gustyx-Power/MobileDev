# UI motion and offline images Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Ship the approved four-step setup, interactive Spotlight carousel, expressive About with Gustyx-Power, and useful offline image recovery, including the user's 6 December credit/layout and three-second autoplay corrections.

**Architecture:** Keep the existing single-module Compose and callback navigation. Share lifecycle-aware connection/retry signals across screens, preserve Coil URL identities, and isolate selection/merge/default rules in small Kotlin functions with unit tests. Store the setup clock preference in the existing DataStore repository.

**Tech Stack:** Kotlin 2.3.20, Compose BOM 2026.12.00, Material 3 1.5.0, DataStore, Coil 2.7.0, OkHttp 4.12.0, JUnit 4, Android connectivity callbacks.

**Spec:** `doc/design/2026-12-05-ui-motion-offline.md`, approved via “Setujui dan lanjut”. User has authorized implementation and verification; use native execution in this session. Follow the existing `doc/design` and `doc/plans` conventions.

**Handoff, 6 December:** The user requested “cukup,commit push saja dulu secara atomic saja”. Commit the current implementation, tests, and documentation together, then push the feature branch. Remaining manual checks and the two Important initialization findings from the completed independent review are deferred; see `doc/verification/2026-12-05-ui-motion-offline.md` for actual evidence and limitations.

## Global Constraints

- Keep minSdk 26, targetSdk 36, current dependencies, existing callback navigation, and one Android module.
- Preserve all bundled wallpapers, API metadata persistence, search/category retention, preview wallpaper selection, and target-screen application behavior.
- Four setup steps: Welcome → Appearance → Try your lockscreen → Ready. Use existing five clock styles and clarify they customize the preview.
- Use exact member name `Gustyx-Power`, role `Member Contributor`, and profile `https://github.com/Gustyx-Power`.
- Auto-advance Spotlight every 3 seconds while visible and resumed, wrap at the end, pause during touch, and offer pause/play; keep swipes/arrows. Do not predownload the catalog. Respect system animation scale.
- Do not apply a wallpaper on the user's device during verification. Restore device connectivity and accessibility/animation settings.
- The user's latest instruction authorizes one atomic commit and push of the current state, superseding the earlier no-commit/no-push restriction.

## Review Focus

- Retry signals after successful images must preserve the image; repeated signals must not create a request loop. Cover in Task 1.
- Changing metadata must retain the active Spotlight wallpaper ID, or clamp to a valid neighbor after removal. Cover in Task 3.
- Old or invalid preference values must retain the current style fallback rather than crashing or changing existing users' defaults. Cover in Task 2.
- Remote usernames differing in case or trailing URL slash must not duplicate pinned/local contributor roles. Cover in Task 4.
- An offline thumbnail does not imply the full-resolution download is cached; actual application must still reject a missing source. Keep existing application tests and verify the separate UI in Task 5.

---

### Task 1: Shared image errors and connection recovery

**Files:** Create `data/network/NetworkMonitor.kt`, `ui/components/ImageRetryTracker.kt`, and `ui/components/ImageUnavailable.kt`; modify `NetworkImage.kt`, `SukiMainApp.kt`, `AndroidManifest.xml`, the preview canvas image call, and `strings.xml`.

**Interfaces:** `ImageRetryTracker(initialSignal: Int)` exposes `markFailed()`, `markSucceeded()`, `consumeSignal(signal: Int): Boolean`, and `retry(): Boolean`. `NetworkImage` retains its current arguments and adds an optional compact/expanded failure presentation and a composable error fallback. Connection and refresh signals are supplied above all app screens. Each image retries using its own request generation.

- [ ] Reproduce a remote image failure on the current debug APK; record an uncached failing image, connectivity, and the blank error UI before editing the component.
- [ ] Add `ImageRetryTrackerTest`: failed request consumes a new signal once; success ignores new signals; a signal cannot be replayed by a newly composed image; an explicit retry consumes failure and does not loop after a second error without another trigger.
- [ ] Run `:app:testDebugUnitTest --tests '*ImageRetryTrackerTest'` and confirm the tests fail because the tracker does not exist.
- [ ] Implement the tracker and shared `NetworkImage` error UI, per-image retry, and a fallback slot. Keep URL/cache identity and cached/bundled loading while offline. Missing models have no retry.
- [ ] Implement a callbackFlow network monitor with initial state, `ACCESS_NETWORK_STATE`, lifecycle collection, safe callback disposal, and a single reconnect signal per unavailable→available transition. Move image signals above Home/Preview/About.
- [ ] Use an expanded error in preview, compact thumbnail/Spotlight errors, and contributor initials on avatar errors. Keep retry controls outside scrim interception and parent click propagation.
- [ ] Re-run tracker tests and compile debug. Inspect a failed image, a successful cached image, and retry recovery on the device.

### Task 2: Four-step setup and live appearance motion

**Files:** Create `ui/screens/setup/SetupStep.kt`, `ui/screens/setup/components/LockscreenPlayground.kt`, and `theme/AnimatedColorScheme.kt`; modify `SetupScreen.kt`, `SetupPages.kt`, `SetupBottomBar.kt`, `ThemeModePicker.kt`, `ThemePreview.kt`, `Theme.kt`, `UserPreferencesRepository.kt`, `SukiMainApp.kt`, `PreviewScreen.kt`, and strings.

**Interfaces:** `SetupStep` defines the four steps once. `UserPreferencesRepository.preferredClockStyle: StateFlow<LockscreenClockStyle?>` and `setPreferredClockStyle(style)` persist the optional new preference. `initialPreviewClockStyle(preferred: LockscreenClockStyle?, category: String): LockscreenClockStyle` prioritizes an explicit preference and otherwise preserves the existing category/Klasik fallback. `parsePreferredClockStyle(raw: String?): LockscreenClockStyle?` accepts valid enum names and returns null for old/unknown values.

- [ ] Add `PreviewClockPreferenceTest`: explicit Rombo overrides unrelated API category; absent preference preserves a recognized bundled category; absent/unrecognized category falls back to Klasik; invalid/null persisted values return null.
- [ ] Run the focused tests and observe missing-function failures.
- [ ] Implement the nullable preference and default functions, wire them to setup and preview, then pass the tests.
- [ ] Implement the four-step enum, new bundled-image playground with all five existing clock styles, persistent selection, honest preview explanation, and state restoration. Guard Next/Back during page transitions so repeated taps do not skip pages.
- [ ] Animate theme color roles together, keeping interactive content in one composition. Animate mode icons, selection, mini-gallery pose, and finite entrance artwork. Keep system animation settings effective.
- [ ] Compile debug and inspect all four pages, theme changes, saved preview default, recreation, and replay from Settings on the device.

### Task 3: Spotlight carousel and component motion

**Files:** Extend `ui/screens/home/WallpaperDiscovery.kt`; create `ui/screens/home/components/SpotlightCarousel.kt` and a small page-indicator component if needed; modify `FeaturedWallpaper.kt`, `HomeScreen.kt`, and `SukiMainApp.kt`.

**Interfaces:** `List<Wallpaper>.spotlightWallpapers(limit: Int = 5): List<Wallpaper>` returns unique IDs, starts with a bundled entry when available, prioritizes distinct categories, and fills from stable catalog order. `spotlightPage(items: List<Wallpaper>, selectedId: String?, previousPage: Int): Int` preserves the selected ID or returns a bounded neighbor. Hoist the active ID/page to saveable root state so returning from preview restores it.

- [ ] Add selection tests for empty/single catalogs, five-item limit, duplicate IDs, deterministic category variety, bundled-first behavior, active ID after insert/reorder, and removed-ID clamping.
- [ ] Run focused discovery tests; confirm missing-function failures.
- [ ] Implement selection functions and pass the tests.
- [ ] Build the `HorizontalPager`, visible neighbor edges, active scale, image parallax, accessible position indicator, and finite settled-page text/button motion. Use the actual page wallpaper for clicks. The 6 December refinement adds automatic paging and pause/play to this same pager.
- [ ] Preserve the current search/filter condition for Spotlight. Synchronize pager data updates without reporting a transient different ID as the new selection.
- [ ] Compile and verify swipe, tapping the second/last wallpaper, returning from preview, catalog refresh, and font scaling on the device.

### Task 4: Expressive About and stable member credit

**Files:** Create `data/repository/ContributorCatalog.kt`, `ui/screens/contributors/components/AboutHero.kt`, `AboutCommunityCards.kt`, and `MemberContributorCard.kt`; modify `ContributorRepository.kt`, `ContributorsScreen.kt`, `ContributorItem.kt`, existing team block as needed, and strings. Reuse a finite motion wrapper in `ui/components/expressive` for About/setup where helpful.

**Interfaces:** Local contributor catalog includes the Study Jam speaker/core team plus Gustyx-Power. `mergeContributors(local: List<Contributor>, remote: List<Contributor>): List<Contributor>` deduplicates normalized GitHub identities and prioritizes local metadata. UI shows the pinned member separately; the speaker and other people share one card above it, and the organization joins the story card (6 December refinement).

- [ ] Add `ContributorCatalogTest`: member always exists offline with exact role/profile; case/trailing slash variants deduplicate; local role wins; remote-only contributors remain; existing instructor and core team remain.
- [ ] Run the focused test and confirm missing-function failures.
- [ ] Implement catalog and merging; preserve the upstream GitHub source and existing dynamic refresh behavior. Pass focused tests.
- [ ] Build hero, adaptive community/story cards, pinned member card, varied contributor rows, project link, finite entrance and press feedback. Avatar errors display initials, with no dependency on network for names/roles.
- [ ] Verify profile/project links, offline member visibility, no duplicate member, and scrolling/large text on the device.

### Task 5: Integrated review and evidence

**Files:** Update `README.md` and create `doc/verification/2026-12-05-ui-motion-offline.md` with actual results and evidence paths.

- [ ] Run `:app:testDebugUnitTest :app:assembleDebug :app:assembleRelease :app:lintDebug --console=plain`, verify reports and R8 output, and run `git diff --check`.
- [ ] Install the new debug APK on Pixel 8 `5fc99726`. Verify the approved setup, carousel, About, offline/online image matrix, per-image retry, reconnection, and separate preview/download availability without applying wallpaper.
- [ ] Verify large font and zero animation scale, then restore original device settings and online connectivity. Check app logs for fatal/linkage failures.
- [ ] Request one independent whole-change review using the approved design and diff. Resolve material findings and re-run checks affected by any fixes.
- [ ] Record actual test counts, build/lint status, device outcomes, screenshots, artifact hashes, and limitations. Update README with four setup steps, carousel, contributor, and offline image semantics.
- [ ] Commit the current implementation, tests, and documentation atomically and push `feat/ui-motion-offline`, as requested in the user's latest instruction.

### Requested refinement, 6 December: credits and Spotlight autoplay

**Files:** Modify `ContributorCatalog.kt`, `ContributorsScreen.kt`, `AboutHero.kt`, `AboutCommunityCards.kt`, `MemberContributorCard.kt`, `SpotlightCarousel.kt`, and strings. Create `contributors/components/PeopleBehindCard.kt` and `home/SpotlightAutoAdvance.kt`; update `ContributorCatalogTest.kt` and create `SpotlightAutoAdvanceTest.kt`.

**Interfaces:** Local `studyJamSpeaker` and `gdgocTeam` credits remain available offline. `prototypeContributors(remote: List<Contributor>): List<Contributor>` returns normalized, deduplicated speaker/upstream credits excluding the pinned member and organization, with the speaker first. `autoAdvanceSpotlight(pageCount: Int, currentPage: () -> Int, onAdvance: suspend (Int) -> Unit)` waits 3,000 ms between advances, wraps, returns immediately for fewer than two items, and follows coroutine cancellation.

- [ ] Update contributor tests before implementation: exact speaker role/profile, case/slash pavelc4 dedup, one grouping excluding organization/member while retaining upstream people, and existing offline credits. Add virtual-time tests: no advance at 2,999 ms, advance at 3,000 ms, last→first wrapping, cancelled/restarted timer waits a fresh interval, and zero/single item never advances.
- [ ] Run focused tests and observe failures, implement the local metadata/grouping and timer, then run focused tests to green.
- [ ] Consolidate About to hero with `based by LuminaWalls` → combined Study Jam/GDGoC story → one large people/prototype card → Member Contributor → project link. Keep all links/initials and natural-height text. Verify visually; no tests mirroring decorative layout.
- [ ] Wire timer to resumed lifecycle, pause while touched, and add labeled pause/play alongside the position; preserve manual controls and identity restoration. Verify a timed advance, wrap, manual selection, pause, and background/return on Pixel 8.
- [ ] Re-run integrated checks for the revised implementation, finish pending setup/font/animation/restoration checks, then request one independent review of the resulting complete change. The first review was cancelled before returning findings.

## Plan self-review

The five tasks cover every approved screen and failure mode, keep existing library versions and repository behavior, and define shared interfaces before their consumers. New unit tests target selection, persistence parsing, identity merging, and retry state transitions. Visual changes are verified through device behavior rather than decorative snapshot assertions. Native execution is chosen because the changes share root preferences, image signals, and navigation state, and the user has already authorized implementation.
