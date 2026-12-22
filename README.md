<p align="center">
  <img src="versions/1.21.11/src/main/resources/assets/hudfabric/icon/icon.png" width="128" height="128" alt="HudFabric icon">
</p>

# HudFabric

HudFabric is a client-side Fabric HUD mod by **Nova** (**ABC_Nova**). It provides a clean,
modular editor for the scoreboard, FPS/ping, coordinates and biome, potion
effects, CPS, crosshair, block outline, armor/tool durability, an inventory
counter, and a movable in-game note board.

[Download on Modrinth](https://modrinth.com/mod/hudfabric) ·
[Download on CurseForge](https://www.curseforge.com/minecraft/mc-mods/hudfabric) ·
[HudFabric 1.1.0](https://github.com/abcnova/HudFabric/releases/tag/v1.1.0) ·
[Source code](https://github.com/abcnova/HudFabric) ·
[Report an issue](https://github.com/abcnova/HudFabric/issues)


## 1.1.1 Snapshot Beta

The optional [1.1.1 Snapshot Beta](https://github.com/abcnova/HudFabric/releases/tag/v1.1.1-SNAPSHOT) improves HUD editor dragging and resizing, screen-edge positioning, scoreboard sizing and server-profile persistence. The stable release remains 1.1.0.

Download one of the ten grouped JARs matching your Minecraft version. The exact mapping and checksums are listed in the [JAR matrix](publishing/jar-matrix-1.1.1-SNAPSHOT.md) and [SHA256SUMS](artifacts/1.1.1-SNAPSHOT-grouped/SHA256SUMS.txt). Fabric Loader and Fabric API are required. Use Java 21 for Minecraft 1.21.x and Java 25 for 26.x.

All 18 source targets built. Standalone import/export, migration and profile checks passed with isolated stubs. Live client, visual and multiplayer tests remain outstanding.
## Highlights

- Redesigned, responsive HUD editor with local named HUD profiles
- Privacy-safe JSON settings import/export and share codes that exclude server details and personal notes
- Pixel-art crosshair editor with local image import, plus an optional building-reference image HUD
- New Coordinates/Biome readouts, configurable HUD modules, optional quick-toggle keys, and expanded CPS/keystrokes
- Scoreboard editor dragging keeps the board width stable; resize only through its corner handle.
- Ten grouped JARs cover 18 Minecraft targets from 1.21 through 26.4

See the [1.1.0 changelog](https://github.com/abcnova/HudFabric/releases/tag/v1.1.0) for the full feature list.

- Movable and scalable HUD modules
- Reset controls for individual modules, the crosshair, extra settings, and the full configuration
- Compact color editing for narrower GUI sizes
- Per-module colors, width, scale, and corner radius
- Custom scoreboard with server formatting support
- Potion effect timers and optional vanilla-effect suppression
- CPS display and custom crosshair
- Jump Reset Indicator with combat-only timing feedback
- Armor/tool durability panel
- Optional hotbar-style armor widget with left/right placement
- Bar, numeric, or percentage durability display
- Low-durability warning threshold
- Optional armor-break warning (disabled by default)
- Totem and active-arrow counter
- Editable, movable in-game note board with a Minecraft-style wood frame, cork backing, pinned paper and ruled writing lines (personal/client-side)
- Server-specific profiles and settings migration
- Auto-respawn and auto-reconnect helpers
- Copyable, privacy-safe settings codes for sharing in Discord; imports preserve local server profiles
- Repositionable pause-menu HUD Editor button with a pencil control and configurable Right Alt keybind
- Independent armor hotbar slots use Minecraft's vanilla hotbar sprite, including resource-pack overrides
- Fixed Minecraft 26.3 HUD dragging by matching SDL3's left mouse-button value; the automated client test verifies the updated module coordinates
- Replaced the generic note panel with a Minecraft-inspired pinned noticeboard design across the supported versions
- Fixed effects HUD crashes when a modded status-effect icon path contains characters Minecraft rejects; the icon is skipped while the effect name and duration remain visible

## Supported Minecraft versions

All ten artifacts are **HudFabric 1.1.0** release builds. The number after `1.1.0-` identifies the build group.

| Minecraft versions | Release artifact |
| --- | --- |
| 1.21–1.21.1 | `HudFabric-1.1.0-1-1.21-1.21.1.jar` |
| 1.21.2–1.21.5 | `HudFabric-1.1.0-2-1.21.2-1.21.5.jar` |
| 1.21.6–1.21.7 | `HudFabric-1.1.0-3-1.21.6-1.21.7.jar` |
| 1.21.8 | `HudFabric-1.1.0-4-1.21.8.jar` |
| 1.21.9–1.21.10 | `HudFabric-1.1.0-5-1.21.9-1.21.10.jar` |
| 1.21.11 | `HudFabric-1.1.0-6-1.21.11.jar` |
| 26.1–26.1.2 | `HudFabric-1.1.0-7-26.1-26.1.2.jar` |
| 26.2 | `HudFabric-1.1.0-8-26.2.jar` |
| 26.3 | `HudFabric-1.1.0-9-26.3.jar` |
| 26.4 | `HudFabric-1.1.0-10-26.4.jar` |

## Source layout

- `versions/` – version-specific source projects for every supported game version
- `artifacts/1.1.0` – the ten grouped release JARs and `SHA256SUMS.txt`
- `publishing/jar-matrix-1.1.0.md` – compatibility and package verification notes

## Building

Use Java 21 for Minecraft 1.21.x and Java 25 for Minecraft 26.x. Run the
Gradle `build` task inside the matching version directory.

## Privacy

The public creator name is **Nova**; the public account handle is **ABC_Nova**. No private
profile information is required by the mod.

The note board is personal and saved in the local client configuration; it is
not synchronized to other players or the server.

## License

HudFabric is available under the MIT License, with copyright credited to **Nova (ABC_Nova)**. See `THIRD_PARTY_NOTICES.md` for
credits related to referenced open-source projects.
