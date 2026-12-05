# GDGoC session 5 REST API integration

Status: approved on December 5, 2026. The user selected **Gabungkan katalog** and authorized implementation of the accompanying design.

## Intent and evidence

Use the committee's required REST API in SukiWalls while retaining the existing expressive home and preview experience. The required source is documented at <https://doc-mobiledev.pages.dev/sesi-5/> and serves wallpapers from <https://lumiwalls.pavelc4.workers.dev/wallpapers>.

On December 5, 2026, the live endpoint returned an object with `revision`, `items` (20 wallpapers), and `nextCursor: null`. The documentation's example also wraps the list in `items`, although it shows `total` instead of the live metadata. Parsing must depend on `items` and tolerate optional metadata. Each wallpaper carries `id`, `title`, `author`, `category`, `thumbUrl`, `imageUrl`, and `downloadUrl`.

Existing OkHttp 4.12.0, Coil 2.7.0, permissions, and release shrinking already satisfy those parts of the session. The repository currently calls `JSONArray(body)` on an object response, catches the resulting exception, and silently keeps its initial collection. Coil uses a different client without the committee's DNS handling. Preview also maps content categories to fixed clock styles and falls back to the first five wallpapers, which can lose the selected API wallpaper.

## Approaches

1. **Recommended: committee catalog as the main collection.** Successful requests display the real API catalog and its categories. A previously loaded catalog is retained on refresh failure; bundled HyperOS wallpapers provide a usable first-run fallback when the API is unavailable. This makes the required source apparent and keeps offline use practical.
2. **Combined collection.** Keep all existing curated entries mixed with the API results. This preserves the current collection but makes the committee's catalog harder to identify and mixes unrelated category systems.

The user selected approach 2: combine the committee API wallpapers with the entire existing collection. Put API entries first and deduplicate by ID, preserving all existing entries with other IDs. Existing drawable assets and the setup collage stay available. On offline refresh failure, keep the last successful API entries together with the entire existing collection; on first launch without a cache, use the existing collection (its eight bundled HyperOS images work without a network).

## Proposed behavior and implementation

- Keep the existing Kotlin, Compose, StateFlow, OkHttp, and Coil stack. No Retrofit/Ktor, Room, DI framework, or toolchain upgrade is needed for this integration.
- Separate the bundled catalog, HTTP/API parsing, and observable repository state. Parse the `items` envelope, preserve the three distinct image URLs, map category into searchable metadata, and reject unusable records rather than creating blank cards. Build query parameters with OkHttp's URL builder. Honor pagination if the service provides a next cursor.
- Share one configured OkHttp client between JSON requests, Coil cards/previews, and full-resolution bitmap loading. Include the session's Cloudflare DNS handling scoped to the required host, sensible timeouts, and JSON request headers. Keep normal DNS resolution for other hosts.
- Preserve the last successful API catalog on disk using a small catalog cache consistent with this single-endpoint app, and merge it with all existing entries. A successful empty `items` response clears the API portion while retaining the existing collection; it is not a network failure. Avoid overlapping refresh requests and preserve coroutine cancellation.
- Expose loading, refreshing, and failure states to the home screen. Provide a visible retry/refresh action while preserving search, selected category, and scroll state. Cached/fallback content stays usable when a refresh fails.
- Keep home cards on `thumbUrl`, preview on `imageUrl`, and wallpaper application on `downloadUrl`. Every selected API wallpaper must open as the initial preview item, independently of its category or chosen clock style. Clock styles remain available for the same content.
- Preserve wallpaper target selection. An unavailable bitmap must report a failure; show success only after `WallpaperManager` succeeds.

The resulting flow is: open home -> load committee catalog -> search or filter real categories -> open the tapped wallpaper -> preview the matching image -> choose an existing application target. On request failure, a short message and retry action accompany usable cached or bundled content.

## Scope and validation

This is a focused integration into existing screens. Reworking contributors, signing/distributing a release, and submitting to the committee are separate from connecting this API.

Use deterministic tests for the real response envelope, URL mapping, HTTP/malformed-response failures, cached fallback, valid empty responses, and selected-preview identity. Retain the existing discovery tests. Build debug and shrunk release APKs and run lint. If the connected device remains available, install the debug APK and check live catalog images, search/categories, matching preview, refresh, and offline fallback. Device smoke checks open/dismiss application targets without changing the user's wallpaper.

## Process checklist

- [x] Read the committee documentation and relevant current code.
- [x] Probe the live response and identify the integration failures.
- [x] Explain viable catalog approaches and the recommendation.
- [x] Write the short design with explicit implementation assumptions.
- [x] User selects the catalog behavior and approves this design: Gabungkan katalog.
- [x] Load writing-plans and prepare the implementation checklist.
- [x] Implement, test, review, and document actual results in [the verification report](../verification/2026-12-05-gdgoc-rest-api.md).
