# Changelog

## 1.1.0-SNAPSHOT (Beta)

This is a pre-release build of HudFabric 1.1.0. It is published as a beta snapshot for testing; compatibility, configuration, and features may change before stable 1.1.0. Back up your Minecraft configuration before installing. The same changelog applies to all nine grouped JARs; choose the file matching your Minecraft version.

### Editor and profiles

- Redesigned the HUD editor with responsive navigation, rounded surfaces, clearer controls, and layouts for compact windows.
- Added local named full-HUD and per-module profiles with create, save, load, duplicate, rename, and confirmed delete actions. Profile settings can include module size and position.
- Added validated local JSON settings import/export and share codes. Shared presets exclude server addresses/profiles, active profile selection, private Note Board text, and local image data.
- Added a 17×17 pixel-art crosshair editor with paint/erase, size and outline controls, and local PNG/JPG/GIF/BMP import. GIF imports use the first frame; source paths are not saved.
- Added an optional building-reference image HUD. Imported image data remains in the local client configuration and can be positioned and resized in-game.

### HUD features and fixes

- Coordinates/Biome can show independently selected X, Y, Z, and biome rows, optional eight-way direction, block/sky light, and world time.
- Expanded CPS with optional WASD/Space keystrokes, pressed-state colors, independent FPS/Ping selection, and left/right CPS display controls.
- Added nine optional, initially unbound keybindings for quick HUD-module toggles.
- Added optional Smart Hide for undamaged equipment and inactive arrows, plus a setting to hide HudFabric overlays while screens are open.
- Improved effect-duration bars, scoreboard row limits, resource-pack glyph handling, screen-fit text, Auto Reconnect retry/backoff, and default settings for new server profiles.
- Improved the personal Note Board's narrow-window layout, row navigation, translated hints, and preservation of in-progress edits.
- Made image selection use the operating system's native file dialog and improved profile, color-picker, crosshair, and compact-screen navigation.

### Compatibility and data

- Migrates settings from 1.0.9 and saves configuration with safer validation, temporary-file replacement, and backups for malformed local settings.
- Includes English, German, French, and Spanish translations across the maintained targets. Other Minecraft languages use HudFabric's English fallback.
- Includes nine grouped JARs for 17 Minecraft targets, 1.21 through 1.21.11 and 26.1 through 26.3. Match the filename to your Minecraft version.

### Links

[GitHub source](https://github.com/abcnova/HudFabric) · [Snapshot release](https://github.com/abcnova/HudFabric/releases/tag/v1.1.0-SNAPSHOT) · [Report an issue](https://github.com/abcnova/HudFabric/issues)

## 1.0.9

HudFabric 1.0.9 fixes effects HUD crashes caused by invalid characters in modded status-effect icon paths. The invalid icon is skipped while the effect name and duration remain visible. The fix is included in all nine builds for Minecraft 1.21–1.21.11 and 26.1–26.3. [Source code](https://github.com/abcnova/HudFabric) · [GitHub release 1.0.9](https://github.com/abcnova/HudFabric/releases/tag/v1.0.9) · [Report an issue](https://github.com/abcnova/HudFabric/issues).

## 1.0.8

- Fixed HUD module dragging on Minecraft 26.3 by using SDL3's left-button constant instead of the old GLFW value.
- Updated the 26.3 drag regression test to use Minecraft's native left-button constant and confirm the moved module position is saved.
- Refreshed all nine grouped compatibility JARs with the corrected 1.0.8 build.
- Reworked 26.x mouse-drag handling after reports that the pause-menu HUD Editor button remained immovable on Minecraft 26.3.
- Redesigned the personal note board for every supported version with a blocky wood frame, cork-like backing, pinned paper, ruled lines, and a matching editor.
- Expanded the note editor for clearer writing and easier line-by-line editing.
- Added privacy-safe settings export/import codes that can be copied into Discord; server-specific profiles are not included or overwritten.
- Added a pencil control and configurable Right Alt drag mode for repositioning the HUD Editor button in the pause menu.
- Added the sharing screen and movable pause-menu button to all 17 supported Minecraft source targets.
- Matched independent armor durability slots to Minecraft's vanilla hotbar sprite so resource-pack slot textures are used.
- Kept the compact 1.0.6-style editor layout and existing reset behavior.
- Built nine grouped JARs for Minecraft 1.21 through 26.3.
- Added an editable, movable in-game note board.
- Added a HUD counter for carried totems and the next active arrow type.
- Added an optional armor-break warning; it is disabled by default.
- Added per-module and full-configuration reset controls with saved defaults.
- Updated HUD editor input and rendering integrations for version-specific APIs.
- Grouped compatible Minecraft versions into nine clearly named JARs.
- Standardized the embedded mod version to 1.0.8 and added matching Minecraft compatibility ranges.
- Released as 1.0.8 with a note that live-client interaction still needs broader verification.

## 1.0.7

- Added an initial module-drag fix for Minecraft 26.3. Later reports showed drag input still failed in some 26.3 client interactions; the 1.0.8 follow-up reworks that input path.
- Restored the familiar settings layout and improved narrow-window handling.
- Added per-module, crosshair, extra-settings, and full configuration resets.
- Kept HUD elements inside the visible canvas when window dimensions change.
- Cleaned unsupported glyphs from custom scoreboard titles.
- Clarified the Jump Reset Indicator Background and Text color controls.

## 1.0.6

- Added full Minecraft 26.3 support.
- Reworked the Jump Reset Indicator to react only to real local jump events
  during active player combat.
- Prevented normal movement and unrelated incoming damage from triggering the
  indicator.
- Added early, perfect, late, and missed timing feedback.
- Renamed every public setting from “Jump Reset” to “Jump Reset Indicator”.
- Updated Fabric Loader, Fabric API, and Mod Menu compatibility for every
  supported Minecraft version.
- Rebuilt and verified all six release artifacts.

## 1.0.5

- Added CPS, crosshair indicator, hotbar-style armor durability, and the first
  Jump Reset Indicator implementation.
- Improved the HUD editor, module settings, defaults, and localization.
