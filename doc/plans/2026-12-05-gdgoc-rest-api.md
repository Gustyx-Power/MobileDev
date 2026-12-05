# GDGoC REST API Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task by task. Steps use checkbox syntax for tracking.

**Goal:** Display the committee's actual wallpaper catalog together with all existing SukiWalls entries, with working images, reliable preview selection, refresh, and offline caching.

**Architecture:** Keep the existing Compose/callback/StateFlow architecture. Separate the initial catalog, shared OkHttp client, JSON/API boundary, file cache, and observable offline repository. Home consumes one catalog state; preview receives its catalog through a parameter and preserves the initially selected wallpaper.

**Tech Stack:** Kotlin 2.3.20, Compose 1.13.1, Material 3 1.5.0, existing OkHttp 4.12.0 and Coil 2.7.0, JUnit 4; add JVM-only JSON, MockWebServer, and coroutine test dependencies as needed.

**Spec:** `doc/design/2026-12-05-gdgoc-rest-api.md` (approved; user selected combined catalog).

## Global constraints

- Required API: `https://lumiwalls.pavelc4.workers.dev/wallpapers`, per `https://doc-mobiledev.pages.dev/sesi-5/`.
- Preserve the entire existing collection; API entries precede existing entries and IDs are unique.
- Keep OkHttp 4.12.0, Coil 2.7.0, current toolchain, screen appearance, setup, and wallpaper targets.
- Use `thumbUrl` for home, `imageUrl` for preview, `downloadUrl` for applying wallpaper.
- No Room, Retrofit/Ktor, or DI framework for this single catalog integration.
- Preserve existing work in `D:/MobileGDGOC` on `feat/suki-playground`. Implementation initially remained uncommitted; the user's subsequent instruction authorizes ten atomic commits and publication to `origin/main`. Signing and device wallpaper changes remain outside scope.

## Review focus

- Live payload uses `items` inside an object, with optional `revision`, `total`, and `nextCursor`; metadata changes must not empty the catalog (task 1 tests).
- Missing/blank image variants, malformed items, repeated cursors, and failed later pages must not publish a partial or unusable catalog (task 1 tests).
- Failed refresh, corrupted cache, write failure, successful empty catalog, and cancellation must preserve coherent combined content and stop loading (task 2 tests).
- API categories differ from clock styles; opening an item outside the first five must preview that exact item (task 3 regression test).
- Null image download must not report successful application; shared image client must reach the same host in debug and shrunk release (task 3 code review/device checks).

## Task 1: API contract and shared networking

**Files:** create `data/network/SukiHttpClient.kt`, `data/remote/WallpaperApi.kt`, `data/remote/WallpaperJson.kt`, `data/remote/WallpaperRemoteSource.kt`; add `data/remote/WallpaperApiTest.kt` under unit tests; modify version catalog and test dependencies.

**Interfaces:** `WallpaperRemoteSource.fetch(): List<Wallpaper>` is suspending. `WallpaperApi(client: OkHttpClient, baseUrl: HttpUrl, ioDispatcher: CoroutineDispatcher)` implements it and also accepts an optional category via `fetchWallpapers(category: String? = null)`. `WallpaperJson.decode(text: String): WallpaperPage` and `encode(items: List<Wallpaper>): String` define the API/cache codec. `WallpaperPage` contains `items: List<Wallpaper>` and `nextCursor: String?`. Shared `SukiHttpClient.client` is used by API and images.

- [x] Add deterministic tests for the actual object envelope and all three literal URLs; blank optional variants fall back to the main image; invalid required fields are excluded; all-invalid nonempty payload is an error.
- [x] Test encoded category/cursor queries, multi-page accumulation and ID deduplication, repeated-cursor rejection, and HTTP/invalid-JSON failure without partial success.
- [x] Run the focused unit test command and record the expected failure before implementing.
- [x] Implement the codec, cancellable OkHttp call, HTTP/payload errors, and shared client with the committee's DNS handling limited to the required host and 15-second connection/read timeouts.
- [x] Run the API tests and existing discovery suite until all pass (18 tests, task-1-tests.log).

## Task 2: Combined repository and persisted catalog

**Files:** create `data/catalog/BundledWallpapers.kt`, `data/cache/WallpaperCatalogCache.kt`, `data/repository/OfflineFirstWallpaperRepository.kt`; replace the singleton's internals in `data/repository/WallpaperRepository.kt`; add cache/repository unit tests.

**Interfaces:** `WallpaperCatalogCache.read(): List<Wallpaper>?`, `write(items: List<Wallpaper>)`; `FileWallpaperCatalogCache(file: File)` implements it. `WallpaperCatalogState(wallpapers, isRefreshing, remoteCount, isCached, error)` is exposed as `StateFlow` by `OfflineFirstWallpaperRepository(remote, cache, initialWallpapers, ioDispatcher)`, with `suspend fun refresh()`. `WallpaperRepository.getInstance(context)` creates the application singleton without retaining an activity.

- [x] Write tests proving remote-first merged order, unique IDs, and preservation of old entries; a newly constructed repository reloads cached API entries when offline.
- [x] Write tests for cache corruption/write failure, failed refresh retaining prior content, valid empty API clearing only remote entries, cancellation propagation/loading reset, and concurrent refresh exclusion.
- [x] Run tests before implementation to record missing behavior.
- [x] Move the entire original initial catalog verbatim; implement the file cache with atomic replacement, observable repository state, typed failure mapping, and serialized refresh (32 original entries verified identical).
- [x] Run the complete unit suite and confirm the previous API/discovery tests remain green (31 tests, task-2-tests.log).

## Task 3: Home state, image loading, and selected preview

**Files:** modify `ui/SukiMainApp.kt`, `ui/screens/home/HomeScreen.kt`, `ui/components/NetworkImage.kt`, `ui/screens/preview/PreviewScreen.kt`, `MainActivity.kt` if initialization requires it, and string resources; create `ui/screens/home/components/CatalogStatusCard.kt` and `ui/screens/preview/PreviewCollection.kt`; add preview selection tests.

**Interfaces:** `previewWallpapers(selected: Wallpaper, catalog: List<Wallpaper>): List<Wallpaper>` returns a stable unique list starting with the selected object. Home adds `catalogState` and `onRefresh` inputs. `ImageCacheManager.getImageLoader(context): ImageLoader` shares the API client and application context. Preview takes `wallpapers: List<Wallpaper>` as input.

- [x] Reproduce the API-category preview regression with an item beyond index five and a selected item missing from a refreshed catalog; run and observe failure.
- [x] Wire repository refresh/collection at the app root; show loading, cached/failure feedback, and a refresh/retry action while keeping all discovery state.
- [x] Configure Coil once with the shared client for cards, previews, contributor images, and bitmap downloads; preserve cancellation and drawable support.
- [x] Make clock-style layers use the selected-first preview collection rather than API category matching; snapshot the preview catalog so an in-flight refresh cannot move the selected image.
- [x] Report an apply failure for null bitmap; success requires a successful `WallpaperManager.setBitmap` call.
- [x] Run full unit tests, `:app:assembleDebug :app:assembleRelease :app:lintDebug`, then device checks for actual API images, API title search/category, selected preview, refresh, offline restart, and retry recovery without applying a wallpaper (42 tests; final-verification.log; device-checks.md).
- [x] Complete an independent final code review, fix findings, record actual results and artifact paths, and check the final diff (four Important findings addressed; no Critical findings; review-disposition.md).

## Self-review

All approved requirements map to the three tasks. Repository and API interfaces above are consistent; the cache uses the same codec without reflection, and preview takes the combined catalog explicitly. Implementation ran inline in the existing workspace, followed by an independent code review and fixes. Publication follows the user's subsequent ten-commit instruction.

## Final verification — 2026-12-05

`./gradlew :app:testDebugUnitTest :app:assembleDebug :app:assembleRelease :app:lintDebug --console=plain` completed successfully in 3m 30s, including release R8. The final reports contain 42 tests with zero failures/errors/skips and lint with zero errors and 101 warnings.

Pixel 8 checks confirmed 20 API entries plus all 32 original entries, persisted API metadata and image variants, offline restart/retry recovery, exact Asuka preview selection, retained Yaris Gazoo selection across clock styles, clock color/depth controls, and `wrc`/search preservation during refresh. The unchanged-URL thumbnail regression passed with the same card kept composed. Final connectivity is restored and Home has no test filters; no wallpaper was applied.

The independent review's four Important findings were fixed: refresh handoff after cancellation, retrying failed image painters with unchanged URLs, retaining a browsed wallpaper across clock styles, and rejecting nonpositive system wallpaper IDs. Regression evidence and the review disposition are retained in the local execution ledger; no second independent review was run.

- Debug APK: `app/build/outputs/apk/debug/app-debug.apk` (installed; SHA-256 matches the device).
- Unsigned release APK: `app/build/outputs/apk/release/app-release-unsigned.apk`.
- Detailed results, artifact hashes, manual checks, and review closure: [verification report](../verification/2026-12-05-gdgoc-rest-api.md).
- Selected device evidence: [integration screenshots](../asset/gdgoc-rest-api/).

The verified changes include the previous redesign/toolchain work. The subsequent publication request groups them into ten atomic commits from base `6c96474280d8b03b0838c3530886513e56b5d980`, with `main` as the push target.
