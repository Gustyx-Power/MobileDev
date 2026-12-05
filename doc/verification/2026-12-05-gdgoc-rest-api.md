# GDGoC REST API verification — 2026-12-05

SukiWalls integrates the [committee's session 5 API](https://doc-mobiledev.pages.dev/sesi-5/) at `https://lumiwalls.pavelc4.workers.dev/wallpapers`. Device checks confirmed 20 API wallpapers combined with all 32 original entries. The original entries were compared against the implementation base and remain verbatim, including eight bundled drawable entries.

## Build and unit tests

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug :app:assembleRelease :app:lintDebug --console=plain
```

The final implementation build completed successfully in 3m 30s, including release R8. XML reports contain 42 tests with zero failures, errors, or skips. Debug lint reports zero errors and 101 warnings; the warnings remain.

| Suite | Tests |
| --- | ---: |
| FileWallpaperCatalogCacheTest | 4 |
| CommitteeDnsTest | 1 |
| WallpaperApiTest | 11 |
| OfflineFirstWallpaperRepositoryTest | 10 |
| WallpaperDiscoveryTest | 6 |
| PreviewCollectionTest | 3 |
| PreviewPagerSelectionTest | 2 |
| WallpaperApplicationTest | 5 |
| Total | 42 |

Generated reports are available after building at `app/build/reports/tests/testDebugUnitTest/index.html` and `app/build/reports/lint-results-debug.html`. Build outputs and local raw execution logs are not committed.

## APK artifacts

| Artifact | Bytes | SHA-256 |
| --- | ---: | --- |
| `app/build/outputs/apk/debug/app-debug.apk` | 29332048 | `cc5f8dae57f1c5a8acf63ecca65b3bc707d19bd372c668fc744a3a8df9159f7e` |
| `app/build/outputs/apk/release/app-release-unsigned.apk` | 8008982 | `5ada6338e0f44f3acb6b8dc7386c54bd820a0efd1026fd9217d4e499b22610a7` |

The installed debug APK's SHA-256 matched the local artifact on Pixel 8. The unsigned release APK was built with R8 but was not installed, so release networking has not been exercised on a device.

## Device checks

Checks used the final debug APK on Pixel 8, Android 17. No wallpaper was applied. Wi-Fi and mobile data were restored, and the app was left on Home with cleared filters and a ready catalog.

| Check | Result / evidence |
| --- | --- |
| Combined catalog and loaded API images | [Home with 52 wallpapers](../asset/gdgoc-rest-api/home-ready.png) |
| Persisted API metadata | App-private cache contained 20 unique API IDs, nonblank titles/categories, and all three image URLs |
| Offline process restart | [Saved catalog and bundled artwork retained](../asset/gdgoc-rest-api/offline-restart.png) |
| Exact selected entry beyond the first five | [Asuka preview](../asset/gdgoc-rest-api/asuka-preview.png) |
| Browsed image retained across vertical and picker style changes | Yaris Gazoo remained selected through Klasik → Rombo → Geometri; [final style selection](../asset/gdgoc-rest-api/style-selection.png) |
| Clock color customization | [Yellow clock with Yaris Gazoo retained](../asset/gdgoc-rest-api/customization.png) |
| Depth control | Active → Inactive retained the bundled preview; restored before exit |
| API categories | [wrc shows Yaris Gazoo and Hyundai I20n](../asset/gdgoc-rest-api/wrc-filter.png) |
| Refresh and Retry preserve query/category | A filtered refresh displayed connection-failure feedback; another Retry returned ready with `Yaris` and `wrc` retained; [recovered state](../asset/gdgoc-rest-api/filter-retry.png) |
| Failed image with unchanged URL | Original APK stayed blank after Retry; amended APK recovered the same composed card and search; [before](../asset/gdgoc-rest-api/image-retry-before.png) / [after](../asset/gdgoc-rest-api/image-retry-after.png) |
| Process logs | No fatal, linkage, or captured network exceptions in the final app process log |

Catalog persistence does not predownload all images. Offline image availability follows Coil caching; only the bundled drawable assets are guaranteed on a fresh offline installation.

## Review findings

The independent integration review reported four Important findings and no Critical findings. All four were addressed and verified:

| Finding | Fix and verification |
| --- | --- |
| Refresh could be lost when its owner was cancelled | Waiting refreshes serialize through the mutex. Only completed attempts coalesce; cancellation lets a waiting replacement perform the request. The regression failed before the fix and passed afterward; repository suite: 10 tests. |
| A failed image painter could remain blank after Retry | Explicit Home refresh changes a composition-local generation while retaining URL/cache identity and filters. The device regression recovered the unchanged card; thumbnail deviation changed from 0.00 to 46.67. |
| Clock style changes could revert the browsed wallpaper | All style pagers synchronize the shared wallpaper selection. Two tests use actual Compose PagerState instances; device checks retain Yaris Gazoo across vertical and picker changes. |
| A zero system wallpaper ID could report success | The application boundary requires an available image and a positive system ID, and preserves cancellation. Five tests cover positive/zero IDs, missing images, platform exceptions, and cancellation without changing device wallpaper. |

The completed independent review and regression evidence close the planned review. No second independent review was run.
