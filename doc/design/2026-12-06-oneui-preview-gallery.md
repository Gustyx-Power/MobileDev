# One UI inspired preview and gallery export

The user selected the One UI direction from their reference, asked to retain swipe browsing, discussed saving originals to `Pictures/SukiWalls/`, and authorized implementation with “kalau gitu redesign ulang”. This supersedes the Material studio's visual layout; its application and restoration guarantees remain authoritative.

## Selected approach

A large rounded phone canvas sits on a softly tinted Material theme surface. Back and an explicit Terapkan action sit in the top bar. The wallpaper remains horizontally pageable, with accessible previous/next controls and position. The Layar kunci / Layar utama capsule moves below the canvas. Wallpaper title/author become compact details. A compact dock exposes Jam, Warna, Bayangan and Simpan; customization opens only when requested. An information action explains simulation. On short screens the content scrolls; on wide screens the canvas and controls share two columns. Light/dark themes and Dynamic Color remain driven by SukiTheme.

The alternatives considered in conversation were the existing information-heavy studio and an immersive full-screen image. The chosen direction emphasizes the phone preview while retaining readable theme-backed controls. “Swipe” means switching wallpapers; image crop/pan is excluded.

## Behavior

- Retain the existing wallpaper collection snapshot, settled-page selection, five clock styles, color/shading drafts and restoration.
- Disable Apply and Save while paging. Opening Apply still captures a wallpaper, then requires target selection and separate confirmation. No automatic wallpaper installation.
- Save exports original image bytes, never a screenshot or simulated clock/icons. Use downloadUrl, falling back to imageUrl only when downloadUrl is blank. Validate a complete decodable image before publishing it; preserve its format and resolution.
- Publish via MediaStore to Pictures/SukiWalls. Android 10+ uses RELATIVE_PATH and IS_PENDING. Android 8/9 uses a narrowly version-limited legacy write permission and a Pictures/SukiWalls file path. Denial is actionable; no broad media read permission.
- Capture the selected wallpaper before permission or I/O. Block duplicate Save taps, display progress, expose a retry bound to the failed image, and only report success after the destination is closed and published. A success action opens the returned content URI with a temporary read grant; missing gallery viewers are handled.
- Configuration recreation must never automatically repeat a save or wallpaper application. Interrupted operations return to a user-actionable state. Remove partial/pending gallery output on failure/cancellation, and temporary downloads in all cases.

## Scope and verification

Keep callback navigation, current dependencies, catalog/search/categories and protected About credits. Do not migrate architecture or fix unrelated Setup/Spotlight findings. Keep all changes uncommitted on the current feature branch, as previously requested.

Use JVM tests for captured selection, duplicate prevention, cancellation, retry/restoration, stream validation and transactional publication. Extend native stateless Compose instrumentation for action callbacks, accessible compact controls, paging and large text; add an isolated MediaStore export/cleanup test if a device is attached. Run unit tests, debug app/test APK builds and lint. Inspect light/dark layouts and 200% text without installing wallpaper. Snapshot device preferences/settings first and restore them after verification.

## User correction: immersive wallpaper preview

The user explicitly requested removing the separate Apply header: the wallpaper should occupy almost the whole screen, with Selesai and Kunci/Beranda inside the wallpaper preview and navigation/customization underneath. This supersedes the top bar and below-canvas capsule placement described above. Horizontal swiping continues to change wallpapers only.

Use the existing stateless Compose screen and callbacks. The pager fills the available preview area instead of fitting a narrow, fixed-aspect phone inside it. Back, Info and Selesai float over the top of the wallpaper, safely below system insets; Kunci/Beranda floats at its bottom. Keep readable themed surfaces behind these controls. Compact title/author, accessible previous/next and position, and the Jam/Warna/Bayangan/Simpan dock sit directly beneath. Portrait gives remaining height to the wallpaper; landscape keeps the existing two-column adaptation. Large text keeps full-sized controls and the two-column dock, with scrolling limited to details when needed.

Keeping the separate header would contradict the requested placement; a full-screen image behind the customization dock would reduce readability. The selected approach keeps the dock below the image while maximizing the image area. All existing save/application capture, confirmation, restoration and simulation guarantees remain unchanged. Reuse `lockscreen_action_done` for Selesai; it still opens the existing target/confirmation sheet.
