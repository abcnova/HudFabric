# Building HudFabric 1.1.1 Snapshot Beta

The source tree contains an independent Gradle project per Minecraft target under versions/.

- Use JDK 21 for Minecraft 1.21.x and JDK 25 for Minecraft 26.x.
- Build a target with gradle -p versions/<target> clean build. For example, gradle -p versions/26.4 clean build.
- See [the current JAR matrix](publishing/jar-matrix-1.1.1-SNAPSHOT.md) for the representative source target of each group.
- The ten verified beta JARs and checksums are in [artifacts/1.1.1-SNAPSHOT-grouped](artifacts/1.1.1-SNAPSHOT-grouped).

Use one sequential group index in both the filename and fabric.mod.json, followed by -SNAPSHOT for beta builds. Verify the embedded version, Minecraft range and SHA-256 before publishing. Keep stable and beta artifacts separate.

All 18 source targets built. Ten grouped JARs were checked for Fabric metadata and SHA-256. Standalone import/export, migration and server-profile checks passed with isolated stubs. Client game-test sources compiled for 26.3 and 26.4. Live client, visual and multiplayer tests remain outstanding.
