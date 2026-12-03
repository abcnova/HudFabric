# HudFabric 1.1.0-SNAPSHOT — Beta release notes

Status: Beta snapshot. This is a pre-release for testing, not the stable 1.1.0 release. Features or compatibility may change before stable 1.1.0. Back up existing Minecraft configuration before testing. The same changelog applies to all nine grouped builds.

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

- Includes nine grouped snapshot JARs covering all 17 Minecraft source targets: 1.21–1.21.1; 1.21.2–1.21.5; 1.21.6–1.21.7; 1.21.8; 1.21.9–1.21.10; 1.21.11; 26.1–26.1.2; 26.2; and 26.3.
- Migrates existing 1.0.9 settings and saves configuration safely.
- Prevents unbound optional HudFabric shortcuts from being queried as SDL key codes during 26.x key synchronization.

## Beta testing focus

- Check Settings and HUD visually at GUI scales 1–4, including native image dialogs on supported operating systems, profile create/load flows, long color labels, text overflow, drag bounds, and the Note Board.
- Exercise share-code and local JSON import/export, saved keybindings, module toggles, profiles, and 1.0.9 migration in-game.
- Continue world and gameplay checks on representative older and 26.x clients.

## Follow-up — Independent FPS/Ping and CPS selection

- Choose FPS and Ping together, FPS only, or Ping only. Choose both mouse buttons, left CPS only, or right CPS only, including when Keystrokes is enabled. Both values remain the defaults.
- These settings are saved in full HUD, per-module, and per-server profiles, and migrate to the default combined display for existing configs. The editor preview matches the selected mode.

## Startup verification — 2026-12-01

- After fixing strict JSON trailing-comma handling, all 17 targets rebuilt and the 26.3 dev client loaded HudFabric 1.1.0 and entered a singleplayer world without a HudFabric or language-load error. Manual control/profile interaction remains to be verified before release.

## Translation hard fix — 2026-12-01

- Fixed malformed language JSON that made Minecraft display translation IDs instead of labels, and added both Minecraft key-category ID variants across English, German, French, and Spanish. All 17 targets rebuilt and packaged locale files passed strict parsing.

- Final 26.3 launch after the translation repair loaded HudFabric 1.1.0 with no language JSON error; visual navigation and control interaction remain open before release.

## Snapshot packaging check — 2026-12-03

- All 17 version targets passed Gradle `check`; all nine grouped representative JAR builds succeeded.
- Snapshot artifacts embed their matching `1.1.0-N-SNAPSHOT` version and Minecraft range. Each group uses the latest target in its listed range, except the 26.1 group, whose metadata explicitly accepts 26.1 through 26.1.2.
- This confirms compilation and packaging. Full live play testing remains part of beta feedback; this is not a stable-release claim.
