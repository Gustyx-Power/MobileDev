# Material preview studio

The user asked to apply the Studio Material direction described in the conversation. The preview and wallpaper application flow should match SukiWalls' existing Material 3 Expressive theme and make the selected image, customization controls, and final application action easy to understand.

## Approaches

- **Studio Material (selected):** one large phone preview, explicit lock/home selector, visible customization controls, and a persistent bottom action. This matches Home and Settings and avoids the existing two-axis carousel.
- **Immersive preview:** a full-screen image with controls over it. The image is larger, but contrast and discoverability vary with the wallpaper.
- **Side-by-side previews:** compare both screens together. Each preview becomes too small on a phone.

## Layout and interaction

- Use the existing SukiTheme, including light/dark appearance, Dynamic Color, typography, and Material motion. Keep callback navigation and existing dependencies.
- Show a Material top app bar with Back, “Pratinjau”, and an information action explaining simulation versus system behavior.
- Place a segmented Layar kunci / Layar utama selector above one centered, rounded phone preview. A single horizontal wallpaper pager replaces the five synchronized horizontal pagers and vertical style pager. Previous/next controls and a position label make browsing accessible without swipes.
- Keep the wallpaper originally opened from Home first and snapshot the collection for this preview session. Use the settled page for the title and application; disable application while a page is moving.
- The lockscreen shows the existing five clock styles and selected clock color. The home screen shows a clearly described sample launcher with decorative icons. Changing mode/style/color must retain wallpaper identity.
- Show wallpaper title, creator, and category below the preview. Put clock style/color controls in a Material surface, opening scrollable bottom sheets with visual style samples and labeled color choices. Retain the existing gradient option with the accurate label “Bayangan pratinjau”.
- Explain beside customization: clock styling is a SukiWalls simulation; applying changes the image and Android controls the actual clock/icons. A late saved clock preference may update the default until the user explicitly chooses a style.
- Keep the bottom “Terapkan wallpaper” action visible while content scrolls. On short/wide screens allow scrolling and an adaptive two-column arrangement. Respect insets, large text, and 48 dp touch targets.

## Application

- Opening the application sheet captures the currently settled wallpaper. Choosing Layar utama, Layar kunci, or Keduanya only changes a radio selection. Default to Keduanya.
- A separate “Pasang wallpaper” button starts the operation using the existing original-image loading and WallpaperManager boundary. A double tap must not start multiple operations.
- Keep progress in the sheet. Disable target changes and dismissal while applying. On success show confirmation and “Selesai”; on failure show the existing actionable failure copy and allow retry. Cancellation is propagated rather than shown as failure.
- Preserve visual choices across recreation. Restore an interrupted application as ready to retry; never automatically replay a system side effect.

## Constraints and exclusions

- No new dependency, account, download library, crop feature, or automatic wallpaper rotation.
- No navigation, DI, or ViewModel architecture migration. Split effectful orchestration from stateless Compose content using the project's callback style.
- Preserve NetworkImage error/retry handling and original image/cache URLs.
- Do not apply device wallpaper during verification. Use the injectable application boundary to verify system mutations.
- Unrelated deferred Setup and Spotlight initialization findings remain separate follow-up work.

## Validation

Exercise target selection without application, explicit confirmation, duplicate protection, immutable wallpaper/target capture, error retry, and cancellation with JVM tests. Run the full unit suite, debug build, and lint. If a device is connected, inspect both preview modes, customization, theme, sheet selection, rotation, and large text without confirming wallpaper installation.
