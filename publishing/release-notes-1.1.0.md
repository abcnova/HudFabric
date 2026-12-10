# HudFabric 1.1.0 — Release notes

The same changelog applies to all ten grouped builds.

## Fixed since the 1.1.0 beta

- Settings export and import now open the Windows/operating-system file dialog inside Minecraft. Exported files land in the chosen folder; imports restore settings, layouts, keybindings, and full/module profiles. Cancelling, invalid files, and folders without write access show a clear message and change nothing. The current configuration is backed up before an import is applied.
- Crosshair and reference-image import open the file dialog again (it could not open inside Minecraft before). Minecraft 26.3 uses SDL's file dialog.
- HUD profiles save reliably: position, size, visibility, and module options stay with each profile across switching and restarts. The active profile saves itself; existing beta profiles are kept.
- The held item in the Armor/Durability HUD shows the same percentage as armor, with aligned icon, value, percentage, and bar. Items without durability no longer leave an old value behind.
- The scoreboard aligns title, names, and right-aligned scores, grows with long or changing entries, and uses the same rounding and spacing as the other modules.
- Settings pages were checked one by one at several window sizes and GUI scales: labels that do not fit are shortened with the full name as a tooltip, module tiles use short names, the color page and pixel editor no longer collapse or overlap in small windows, and scrolled settings stay below their heading.
- Added a separate 26.4 build for Mojang's updated GUI, text, texture, and HUD APIs.

- Fixed scoreboard editor dragging: moving the board no longer changes its available width; only the resize handle changes its size, and the board can be positioned flush against the screen edge.

## HUD editor redesign

- Rebuilt the settings experience with a modern dark settings layout, rounded panels and controls, clearer navigation, and responsive spacing.
- Added local named profiles and privacy-safe local JSON settings import/export. JSON presets omit server profiles, active profile selection, schema version, and personal Note Board text; imports validate and clamp data before applying it. The export folder can be opened directly from the screen, and nothing is sent to Discord or uploaded.
- Added independently selectable X, Y, Z, and biome rows, plus an optional eight-way direction indicator.
- Added nine configurable quick-toggle keybindings for Scoreboard, FPS/Ping, Coordinates/Biome, Effects, Armor/Tools, CPS/Keystrokes, Totem/Arrow Counter, Note Board, and Jump Reset Indicator. They start unbound and can be assigned in Minecraft Controls.

## HUD and usability

- Expanded CPS with optional WASD and Space keystrokes, animated pressed states, and configurable idle/pressed colors.
- Added optional Smart Hide for undamaged armor/tools and arrows when no bow or crossbow is held.
- Improved the Note Board editor's wrapping, row navigation, narrow-window layout, and handling of in-progress edits.
- Kept effect icons connected to Minecraft's loaded sprite system so resource-pack icons can be used.
- Added optional effect-duration bars, configurable scoreboard row limits, resource-pack glyph preservation, and screen-fit text trimming.
- Fixed Auto Reconnect to retain the latest attempted server, with a configurable retry count and optional capped backoff.
- New servers inherit the most-used server profile as a starting point, then save independent HUD settings.
- Includes complete English, German, French, and Spanish coverage for all HudFabric translation keys. Other Minecraft locales use the English fallback for HudFabric text.
- Added a pixel-art crosshair editor with a localized pencil button, HUD color palette, mouse paint/erase, size/outline controls, and image import. PNG, JPG/JPEG, GIF, and BMP images are fitted into a transparent 17×17 canvas; GIF imports use the first frame. The source file path is not stored.
- Added a Profiles tab between Crosshair and Extras. Save, load, duplicate, rename, or delete either a full HUD profile or an independent profile for each module, including custom Crosshair pixels. Module profiles can optionally include that module's position and size. Server profiles and private Note Board text are excluded from module presets.
- Fixed compact editor navigation overlap and made the module grid calculate its scroll range from the actual number of rows. The module list stays fully visible when it fits and scrolls only for rows outside the available panel. Profile and share screens use the localized Back label.

- Added direct Mod Menu links for Modrinth, CurseForge, and GitHub Issues; GitHub source is linked once through Fabric metadata.

- Added an optional Extras toggle to hide HudFabric HUD elements while menus or other screens are open.
- Added an optional Coordinates/Biome light row showing block light and sky light. It is off by default, localizable, included in saved HUD profiles, and its preview/drag sizing adapts when enabled.
- Added an optional building-reference image HUD module. Import PNG/JPG/GIF/BMP locally, then enable, position, and resize the overlay; GIF uses its first frame. Image data stays in the local Minecraft config and is not shared in presets.
- Both crosshair and reference-image imports now open the operating system's native file dialog. Import feedback clears after cancellation and does not remain over the settings screen.
- Added a separate profile-creation view and a clear empty state when no profiles exist. Module color controls now wrap long labels and keep the color values clear of the reset/footer area.
- Fixed missing Reference Image translations in the maintained English, German, French, and Spanish language files.
- Expanded Profiles into a responsive wider view with up to seven entries per page, the active full-HUD profile pinned and marked, and an always-available Create action that opens a separate form. Profile names accept Unicode letters and digits. The heading divider no longer collides with fields; short screens show fewer entries so all actions stay within the viewport.
- Added an optional World Time row to Coordinates/Biome. It shows the world's 24-hour time, defaults off, and is included in previews and saved profile/settings data.

## Compatibility and data

- Includes ten grouped JARs covering all 18 Minecraft source targets: 1.21–1.21.1; 1.21.2–1.21.5; 1.21.6–1.21.7; 1.21.8; 1.21.9–1.21.10; 1.21.11; 26.1–26.1.2; 26.2; 26.3; and 26.4.
- Migrates existing 1.0.9 settings and saves configuration safely.
- Prevents unbound optional HudFabric shortcuts from being queried as SDL key codes during 26.x key synchronization.

## Release verification — 2026-12-04

- All 17 targets built with Gradle `build`; the nine release JARs were built fresh from the sources in this package and carry `1.1.0-1` through `1.1.0-9` without a snapshot suffix.
- Windows, in-game (development clients): full settings export and import through the system file dialog on 26.1, 26.2 and 26.3 — export, cancelled export, invalid file, cancelled import, import and apply, restart, and comparison of two different HUD profiles (positions, sizes, visibility, module options). A backup of the previous configuration was written before the import.
- Export through the file dialog, profiles, module tiles, HUD and settings screens were also checked in game on 1.21.1, 1.21.4, 1.21.8, 1.21.10 and 1.21.11.
- Settings pages, the HUD editor, profiles, sharing and note screens were checked on 26.2 at 1920×1080 (GUI scale 2, 3, 4), 1366×768 and 1024×600.
- A folder without write permission is already refused by the Windows file dialog itself, so nothing is written; HudFabric's own message for write errors was not triggered in these tests.
- Not tested: macOS and Linux file dialogs, and versions 1.21, 1.21.2–1.21.3, 1.21.5–1.21.7, 1.21.9, 26.1.1 and 26.1.2 in game (built and packaged only).

## Minecraft 26.4 verification — 2026-12-10

- The dedicated 26.4 target compiled and passed Gradle `build` with Java 25, Fabric Loader 0.20.1, and Fabric API 0.169.3+26.4.
- A development client launched to the Minecraft 26.4 title screen with HudFabric 1.1.0-10 loaded. The old Crosshair mixin descriptor was corrected after the first launch exposed Mojang's changed method signature.
- The 26.4 in-game settings screens, HUD interaction, and file dialogs still need a full interactive pass; this smoke check does not claim those flows were exhaustively tested.

## Scoreboard drag correction — 2026-12-10

- Scoreboard width no longer depends on its horizontal position. Dragging from the panel moves it without changing its size; only the bottom-right resize handle changes its dimensions.
- All ten grouped release JARs were rebuilt from the corrected sources. The same change is included for all 18 maintained Minecraft targets.

## Links

[GitHub source](https://github.com/abcnova/HudFabric/tree/v1.1.0) · [Report an issue](https://github.com/abcnova/HudFabric/issues)
