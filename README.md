<p align="center">
  <img src="versions/1.21.11/src/main/resources/assets/hudfabric/icon/icon.png" width="128" height="128" alt="HudFabric icon">
</p>

# HudFabric

HudFabric is a client-side Fabric HUD mod by **Nova (ABC_Nova)**. It provides a configurable in-game editor, local HUD profiles, customizable modules and privacy-safe settings sharing. No server installation is required.

[HudFabric 1.1.1](https://github.com/abcnova/HudFabric/releases/tag/v1.1.1) · [Stable 1.1.0](https://github.com/abcnova/HudFabric/releases/tag/v1.1.0) · [Modrinth](https://modrinth.com/mod/hudfabric) · [CurseForge](https://www.curseforge.com/minecraft/mc-mods/hudfabric) · [Report an issue](https://github.com/abcnova/HudFabric/issues)

## 1.1.1 Release

The release update improves scoreboard rendering and adds support for Minecraft 26.4.1. Scoreboard text uses the active Minecraft font, preserves custom glyphs and font styling when server colors are disabled, and fits names and scores without drawing outside the screen.

## Download and compatibility

Choose the JAR matching your Minecraft version. Eleven JARs cover 19 targets from Minecraft 1.21 through 26.4.1. Version groups share one JAR when compiled code/assets match; translation JSON is compared by key/value content, regardless of key order.

| Minecraft | JAR |
| --- | --- |
| 1.21–1.21.1 | [HudFabric-1.1.1-1-1.21-1.21.1.jar](artifacts/1.1.1/HudFabric-1.1.1-1-1.21-1.21.1.jar) |
| 1.21.2–1.21.5 | [HudFabric-1.1.1-2-1.21.2-1.21.5.jar](artifacts/1.1.1/HudFabric-1.1.1-2-1.21.2-1.21.5.jar) |
| 1.21.6 | [HudFabric-1.1.1-3-1.21.6.jar](artifacts/1.1.1/HudFabric-1.1.1-3-1.21.6.jar) |
| 1.21.7 | [HudFabric-1.1.1-4-1.21.7.jar](artifacts/1.1.1/HudFabric-1.1.1-4-1.21.7.jar) |
| 1.21.8 | [HudFabric-1.1.1-5-1.21.8.jar](artifacts/1.1.1/HudFabric-1.1.1-5-1.21.8.jar) |
| 1.21.9–1.21.10 | [HudFabric-1.1.1-6-1.21.9-1.21.10.jar](artifacts/1.1.1/HudFabric-1.1.1-6-1.21.9-1.21.10.jar) |
| 1.21.11 | [HudFabric-1.1.1-7-1.21.11.jar](artifacts/1.1.1/HudFabric-1.1.1-7-1.21.11.jar) |
| 26.1–26.1.2 | [HudFabric-1.1.1-8-26.1-26.1.2.jar](artifacts/1.1.1/HudFabric-1.1.1-8-26.1-26.1.2.jar) |
| 26.2 | [HudFabric-1.1.1-9-26.2.jar](artifacts/1.1.1/HudFabric-1.1.1-9-26.2.jar) |
| 26.3 | [HudFabric-1.1.1-10-26.3.jar](artifacts/1.1.1/HudFabric-1.1.1-10-26.3.jar) |
| 26.4–26.4.1 | [HudFabric-1.1.1-11-26.4-26.4.1.jar](artifacts/1.1.1/HudFabric-1.1.1-11-26.4-26.4.1.jar) |

[SHA256SUMS](artifacts/1.1.1/SHA256SUMS.txt) · [JAR matrix](publishing/jar-matrix-1.1.1.md) · [Release notes](publishing/release-notes-1.1.1.md)

Fabric Loader and Fabric API are required. Mod Menu is optional. Use Java 21 for Minecraft 1.21.x and Java 25 for Minecraft 26.x.

## Verification

All 19 exact-version targets built successfully. Eleven final JARs were verified for their embedded version, Minecraft range, entrypoint, mixin metadata and SHA-256. Language JSON and translation-key parity passed across all targets. Client GameTests passed for 26.3, 26.4 and 26.4.1. Visual, multiplayer, and live resource-pack checks remain unrun.
## Source and building

The version-specific Gradle projects are under [versions](versions). The [artifact index](artifacts/README.md) lists current and historical builds. See [BUILDING.md](BUILDING.md) for build commands and [CHANGELOG.md](CHANGELOG.md) for release history.

## Privacy and license

Shared settings exclude server-specific profiles and personal notes. The note board is stored locally. HudFabric is licensed under MIT, copyright **Nova (ABC_Nova)**. See [LICENSE](LICENSE) and [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).

