# HudFabric 1.1.1 Snapshot Beta

This prerelease improves HUD editor movement, scoreboard sizing and settings persistence. Stable remains 1.1.0.

## Highlights

- Move modules by dragging their body. Resize from the corner handle.
- Position previews at screen edges with consistent dimensions. The editor footer and buttons stay above previews and receive clicks first.
- Automatically size long server scoreboards, with manual width available.
- Save complete module settings in new server profiles.
- Apply config migration in a single write and protect newer config schemas.

## Compatibility

Ten grouped JARs cover 18 Minecraft targets. Choose the file for your Minecraft version using the [JAR matrix](../publishing/jar-matrix-1.1.1-SNAPSHOT.md). Fabric Loader and Fabric API are required. Java 21 is used for Minecraft 1.21.x and Java 25 for 26.x. Mod Menu is optional.

## Verification

All 18 source targets built and the ten grouped JARs were checked for Fabric metadata and SHA-256. Standalone settings import/export, migration and server-profile round trips passed using isolated test stubs. Client game-test sources compiled for 26.3 and 26.4. Live client, visual and multiplayer tests remain outstanding.

## Links

[GitHub source](https://github.com/abcnova/HudFabric) · [Beta downloads](https://github.com/abcnova/HudFabric/releases/tag/v1.1.1-SNAPSHOT) · [Report an issue](https://github.com/abcnova/HudFabric/issues)

MIT License · Nova (ABC_Nova)
