# Changelog


## 1.1.1

- Improved scoreboard clipping, screen-edge positioning, and resource-pack glyph and font-style handling.
- Added a Minecraft 26.4.1 build. The independently compiled 26.4 and 26.4.1 payloads match and use one JAR.
- Built 19 exact targets and packaged 11 payload-verified compatibility groups after normalizing locale JSON key order.
## 1.1.1 Snapshot Beta

- Move HUD modules from their body and resize from the corner handle.
- Keep previews within screen edges and give the opaque editor footer and buttons click priority.
- Automatically size long server scoreboards while retaining manual width control.
- Preserve full module settings in newly saved server profiles.
- Apply config migration in one write and protect newer config schemas.

Ten grouped builds cover Minecraft 1.21 through 26.4. All 18 source targets built; standalone checks passed using isolated stubs. Live client, visual and multiplayer tests remain outstanding.

[Beta downloads](https://github.com/abcnova/HudFabric/releases/tag/v1.1.1-SNAPSHOT) · [JAR matrix](publishing/jar-matrix-1.1.1-SNAPSHOT.md) · [Report an issue](https://github.com/abcnova/HudFabric/issues)
## 1.1.0

HudFabric 1.1.0 is the stable release of the redesigned HUD editor. The same changelog applies to all ten grouped JARs; choose the file matching your Minecraft version.

### Fixed since the 1.1.0 beta

- Settings export and import now open the Windows/operating-system file dialog inside Minecraft. Exported files land in the chosen folder; imports restore settings, layouts, keybindings, and full/module profiles. Cancelling, invalid files, and folders without write access show a clear message and change nothing. The current configuration is backed up before an import is applied.
- Crosshair and reference-image import open the file dialog again (it could not open inside Minecraft before). Minecraft 26.3 uses SDL's file dialog.
- HUD profiles save reliably: position, size, visibility, and module options stay with each profile across switching and restarts. The active profile saves itself; existing beta profiles are kept.
- The held item in the Armor/Durability HUD shows the same percentage as armor, with aligned icon, value, percentage, and bar. Items without durability no longer leave an old value behind.
- The scoreboard aligns title, names, and right-aligned scores, grows with long or changing entries, and uses the same rounding and spacing as the other modules.
- Settings pages were checked one by one at several window sizes and GUI scales: labels that do not fit are shortened with the full name as a tooltip, module tiles use short names, the color page and pixel editor no longer collapse or overlap in small windows, and scrolled settings stay below their heading.
- Added a separately compiled Minecraft 26.4 build for Mojang's updated GUI, text, texture, and HUD APIs.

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
- Includes ten grouped JARs for 18 Minecraft targets, 1.21 through 1.21.11 and 26.1 through 26.4. Match the filename to your Minecraft version.

### Links

[GitHub source](https://github.com/abcnova/HudFabric) · [GitHub release 1.1.0](https://github.com/abcnova/HudFabric/releases/tag/v1.1.0) · [Report an issue](https://github.com/abcnova/HudFabric/issues)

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
