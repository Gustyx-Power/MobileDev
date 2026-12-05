# Suki Playground

The GDGoC Study Jam submission should feel like a small wallpaper playground with its own identity. The approved direction is an expressive setup and home, connected to the existing wallpaper preview and apply flow.

## Design

- Setup keeps three pages: meet SukiWalls, try the app appearance, start exploring. A touchable collage uses bundled wallpapers; the appearance page shows a live miniature UI. Page progress, back navigation, and the primary action stay clear.
- Home uses a large editorial heading, a featured wallpaper composition, a working surprise action, search, category chips derived from the catalog, and an adaptive wallpaper grid. Search matches title, author, category, and tags, and combines with the selected category.
- Use Material color roles, rounded typography, accessible controls, restrained spring motion, and expressive shapes. Custom artwork and cards compose Material primitives. Existing dynamic color and system/light/dark modes remain available.
- Touch feedback and transitions react to input. Avoid perpetual decorative animations and automatic carousels. Respect the system animation setting.
- Setup progress, home search/filter, and scroll position survive recreation and returning from preview. Empty search results offer a working reset; an empty catalog never crashes the featured section or surprise action.

## Approaches

Suki Playground was chosen for its playful, interactive presentation. Suki Gallery would emphasize quiet exhibition layouts. Suki Studio would emphasize a more elaborate device customization workspace. The implementation uses the playground direction without expanding the existing preview/apply feature.

## Structure and constraints

Keep the existing single Android module, Compose, preferences repository, image loader, and navigation callbacks. Group setup under `ui/screens/setup`; group home-specific controls under `ui/screens/home/components`; keep shared expressive primitives under `ui/components/expressive`. Separate catalog selection from composables so its behavior can be tested without a device. Do not introduce a DI framework, networking changes, or unrelated architecture migration.

## Verification

Build the debug APK, test real catalog filtering/selection, run Android lint, and smoke-test setup/home/navigation on the attached Android device if available. Layout previews cover light/dark and empty states. Document any verification limits.
