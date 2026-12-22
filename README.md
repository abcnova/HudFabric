<p align="center">
  <img src="versions/1.21.11/src/main/resources/assets/hudfabric/icon/icon.png" width="128" height="128" alt="HudFabric icon">
</p>

# HudFabric

HudFabric is a client-side Fabric HUD mod by **Nova (ABC_Nova)**. It provides a configurable in-game editor, local HUD profiles, customizable modules and privacy-safe settings sharing. No server installation is required.

[1.1.1 Snapshot Beta](https://github.com/abcnova/HudFabric/releases/tag/v1.1.1-SNAPSHOT) · [Stable 1.1.0](https://github.com/abcnova/HudFabric/releases/tag/v1.1.0) · [Modrinth](https://modrinth.com/mod/hudfabric) · [CurseForge](https://www.curseforge.com/minecraft/mc-mods/hudfabric) · [Report an issue](https://github.com/abcnova/HudFabric/issues)

## 1.1.1 Snapshot Beta

The optional beta improves editor movement, scoreboard sizing and settings persistence.

- Move HUD modules by dragging their body and resize them using the corner handle.
- Keep previews within screen edges with consistent dimensions and give the editor footer and buttons click priority.
- Automatically size long server scoreboards or set the width manually.
- Save complete module settings in new server profiles and protect newer config schemas during migration.
- Use the redesigned editor, local profile import/export, share codes, pixel-art crosshair editor, reference image HUD, Coordinates/Biome readouts, CPS/keystrokes, armor and tool durability, totem and arrow counters, and the personal note board.

## Download and compatibility

Choose the JAR matching your Minecraft version. These are beta builds. Each group has one numbered snapshot version.

| Minecraft | JAR |
| --- | --- |
| 1.21–1.21.1 | [HudFabric-1.1.1-1-SNAPSHOT-1.21-1.21.1.jar](artifacts/1.1.1-SNAPSHOT-grouped/HudFabric-1.1.1-1-SNAPSHOT-1.21-1.21.1.jar) |
| 1.21.2–1.21.5 | [HudFabric-1.1.1-2-SNAPSHOT-1.21.2-1.21.5.jar](artifacts/1.1.1-SNAPSHOT-grouped/HudFabric-1.1.1-2-SNAPSHOT-1.21.2-1.21.5.jar) |
| 1.21.6–1.21.7 | [HudFabric-1.1.1-3-SNAPSHOT-1.21.6-1.21.7.jar](artifacts/1.1.1-SNAPSHOT-grouped/HudFabric-1.1.1-3-SNAPSHOT-1.21.6-1.21.7.jar) |
| 1.21.8 | [HudFabric-1.1.1-4-SNAPSHOT-1.21.8.jar](artifacts/1.1.1-SNAPSHOT-grouped/HudFabric-1.1.1-4-SNAPSHOT-1.21.8.jar) |
| 1.21.9–1.21.10 | [HudFabric-1.1.1-5-SNAPSHOT-1.21.9-1.21.10.jar](artifacts/1.1.1-SNAPSHOT-grouped/HudFabric-1.1.1-5-SNAPSHOT-1.21.9-1.21.10.jar) |
| 1.21.11 | [HudFabric-1.1.1-6-SNAPSHOT-1.21.11.jar](artifacts/1.1.1-SNAPSHOT-grouped/HudFabric-1.1.1-6-SNAPSHOT-1.21.11.jar) |
| 26.1–26.1.2 | [HudFabric-1.1.1-7-SNAPSHOT-26.1-26.1.2.jar](artifacts/1.1.1-SNAPSHOT-grouped/HudFabric-1.1.1-7-SNAPSHOT-26.1-26.1.2.jar) |
| 26.2 | [HudFabric-1.1.1-8-SNAPSHOT-26.2.jar](artifacts/1.1.1-SNAPSHOT-grouped/HudFabric-1.1.1-8-SNAPSHOT-26.2.jar) |
| 26.3 | [HudFabric-1.1.1-9-SNAPSHOT-26.3.jar](artifacts/1.1.1-SNAPSHOT-grouped/HudFabric-1.1.1-9-SNAPSHOT-26.3.jar) |
| 26.4 | [HudFabric-1.1.1-10-SNAPSHOT-26.4.jar](artifacts/1.1.1-SNAPSHOT-grouped/HudFabric-1.1.1-10-SNAPSHOT-26.4.jar) |

[SHA256SUMS](artifacts/1.1.1-SNAPSHOT-grouped/SHA256SUMS.txt) · [JAR matrix](publishing/jar-matrix-1.1.1-SNAPSHOT.md) · [Release notes](publishing/release-notes-1.1.1-SNAPSHOT.md)

Fabric Loader and Fabric API are required. Mod Menu is optional. Use Java 21 for Minecraft 1.21.x and Java 25 for 26.x.

## Verification

All 18 source targets built. Ten grouped JARs were checked for Fabric metadata and SHA-256. Standalone import/export, migration and server-profile checks passed with isolated stubs. Client game-test sources compiled for 26.3 and 26.4. Live client, visual and multiplayer tests remain outstanding.

## Source and building

The version-specific Gradle projects are under [versions](versions). The [artifact index](artifacts/README.md) lists current and historical builds. See [BUILDING.md](BUILDING.md) for build commands and [CHANGELOG.md](CHANGELOG.md) for release history.

## Privacy and license

Shared settings exclude server-specific profiles and personal notes. The note board is stored locally. HudFabric is licensed under MIT, copyright **Nova (ABC_Nova)**. See [LICENSE](LICENSE) and [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
