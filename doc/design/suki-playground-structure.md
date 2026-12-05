# Reading the redesigned screens

The visual components use the app's existing Compose and callback architecture. There is no new data source or dependency injection framework.

```text
ui/
  components/
    expressive/
      ExpressiveClickable.kt  # Material ripple and spring press feedback
      SukiEmblem.kt           # Material clover mark used across the two screens
      WallpaperCollage.kt     # Touchable, finite wallpaper remix animation
  screens/
    setup/
      SetupScreen.kt         # Saveable step/artwork state and page transitions
      SetupPages.kt          # Page-specific copy and compositions
      components/
        SetupHeader.kt       # Intro typography
        SetupBottomBar.kt    # Progress, back, and primary action
        ThemeModePicker.kt   # Accessible appearance selection
        ThemePreview.kt      # Miniature gallery that follows the active theme
    home/
      HomeScreen.kt          # Stateless discovery layout and callbacks
      WallpaperDiscovery.kt  # Pure search, category, featured, and random selection
      components/
        HomeHeader.kt
        FeaturedWallpaper.kt
        DiscoveryControls.kt
        CollectionHeader.kt
        EmptyCollection.kt
        WallpaperCard.kt
theme/
  Theme.kt                   # MaterialExpressiveTheme and expressive motion
  Shape.kt                   # Shared rounded shape scale
```

`SukiMainApp` owns the home query, selected category, and lazy grid state above screen navigation. These remain available when returning from a wallpaper preview. `UserPreferencesRepository` continues to own persistent appearance and onboarding completion.

Search treats space-separated terms as an intersection across title, author, category, and tags. Category selection narrows the same results. Surprise chooses from the visible collection; the featured wallpaper prefers a bundled drawable for an immediately usable first view.

To check the implementation, run:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug :app:assembleRelease :app:lintDebug :app:dependencies --configuration debugRuntimeClasspath --console=plain
```

Compose libraries now follow stable BOM `2026.12.00`: core Compose `1.13.1` and Material 3 `1.5.0`. Material 3 no longer has a separate alpha version override. The toolchain uses AGP `9.5.3`, Gradle `9.6.0`, JDK 17, and compile SDK `37.1`; `minSdk = 26` and `targetSdk = 36` are retained. AAR metadata checks are enabled so incompatible dependencies fail during the build.

The debug runtime dependency report confirms `ui-android`, `runtime-android`, `animation-android`, and `foundation-android` at `1.13.1`, with `material3-android` at `1.5.0`. Miuix's transitive window-size-class request for `1.5.0-alpha22` resolves to the BOM's stable `1.5.0`.

The upgrade follows the [November 2026 Compose release blog](https://developer.android.com/blog/posts/jetpack-compose-november-2026-release), [Compose release notes](https://developer.android.com/jetpack/androidx/releases/compose), and official BOM mapping retrieved with Android CLI `docs search` / `docs fetch`.

`MaterialExpressiveTheme`, `MotionScheme`, and expressive button shapes are stable in this release, so their callers no longer need the expressive opt-in. `MaterialShapes` still needs `ExperimentalMaterial3ExpressiveApi`, and sheets still need `ExperimentalMaterial3Api`. The apply sheet now uses `rememberBottomSheetState` with `Hidden` and `Expanded` as its enabled values, preserving its full-height opening behavior while replacing the deprecated factory.

## Verified on December 5, 2026

The complete command above passed on the final source in 8m 54s: all 6 unit tests passed, debug and shrunk release APKs were built, and lint reported 0 errors with 98 warnings. The warning count includes spelling, unused resources, icon placement, dependency suggestions, and existing code advisories; those are outside this dependency upgrade. The compiler no longer reports the deprecated modal sheet factory. The release APK is unsigned.

The debug APK was installed over the existing app on a Pixel 8 running Android 17. Cold launch, home search and category filtering, preview navigation, search preservation on return, and sheet dismissal by Back, scrim, and swipe were checked visually. The app stayed alive without fatal or linkage errors in the captured runtime log. Onboarding was not reset, and no wallpaper target was selected during the check. Screenshots are in `doc/asset/suki-playground/upgrade-{home,search,preview,apply-sheet}.png`.

Build artifacts: `app/build/outputs/apk/debug/app-debug.apk` and `app/build/outputs/apk/release/app-release-unsigned.apk`. Lint reports are under `app/build/reports/lint-results-debug.*`.
