# HudFabric 1.1.1

HudFabric 1.1.1 refines scoreboard rendering and adds Minecraft 26.4.1 support.

## Highlights

- Measure scoreboard text with Minecraft's active font, including resource-pack glyph widths and spacing.
- When server colors are disabled, remove text colors while preserving custom font selection and other text styles.
- Fit long score values and player names into separate columns and keep the board within the visible GUI.
- Support Minecraft 26.4.1 with the same compiled payload as Minecraft 26.4.

## Minecraft builds

| Minecraft | Version | File |
| --- | --- | --- |
| 1.21–1.21.1 | 1.1.1-1 | HudFabric-1.1.1-1-1.21-1.21.1.jar |
| 1.21.2–1.21.5 | 1.1.1-2 | HudFabric-1.1.1-2-1.21.2-1.21.5.jar |
| 1.21.6 | 1.1.1-3 | HudFabric-1.1.1-3-1.21.6.jar |
| 1.21.7 | 1.1.1-4 | HudFabric-1.1.1-4-1.21.7.jar |
| 1.21.8 | 1.1.1-5 | HudFabric-1.1.1-5-1.21.8.jar |
| 1.21.9–1.21.10 | 1.1.1-6 | HudFabric-1.1.1-6-1.21.9-1.21.10.jar |
| 1.21.11 | 1.1.1-7 | HudFabric-1.1.1-7-1.21.11.jar |
| 26.1–26.1.2 | 1.1.1-8 | HudFabric-1.1.1-8-26.1-26.1.2.jar |
| 26.2 | 1.1.1-9 | HudFabric-1.1.1-9-26.2.jar |
| 26.3 | 1.1.1-10 | HudFabric-1.1.1-10-26.3.jar |
| 26.4–26.4.1 | 1.1.1-11 | HudFabric-1.1.1-11-26.4-26.4.1.jar |

Fabric Loader and Fabric API are required. Mod Menu is optional. Use Java 21 for Minecraft 1.21.x and Java 25 for Minecraft 26.x.

## Verification

All 19 exact-version targets built successfully. The eleven release JARs were checked for embedded versions, Minecraft ranges, entrypoints, mixin metadata, and SHA-256. Language-file parity checks passed, and client GameTests passed for 26.3, 26.4, and 26.4.1. Visual, multiplayer, and live resource-pack checks were not run.

## Links

[GitHub source](https://github.com/abcnova/HudFabric) · [Release](https://github.com/abcnova/HudFabric/releases/tag/v1.1.1) · [Report an issue](https://github.com/abcnova/HudFabric/issues) · [Modrinth](https://modrinth.com/mod/hudfabric) · [CurseForge](https://www.curseforge.com/minecraft/mc-mods/hudfabric)

HudFabric is licensed under MIT. Copyright Nova (ABC_Nova).
