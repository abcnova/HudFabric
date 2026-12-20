# Snapshot verification

Build logs in final-builds/ cover all 18 source targets. Gradle 9.9.4 used JDK 21 for 1.21.x and JDK 25 for 26.x.

The ten grouped runtime artifacts in artifacts/1.1.1-11-SNAPSHOT embed version 1.1.1-11-SNAPSHOT. Fabric metadata, entrypoint and mixin files, and SHA-256 were checked. The configured Minecraft ranges are listed in publishing/jar-matrix-1.1.1-SNAPSHOT.md.

Static checks passed for footer ordering, snapshot version and German, Spanish and French key coverage relative to English across all targets.

Standalone audit passed privacy filtering, non-mutating validation, settings round trip, invalid code/JSON/schema rejection, settings file round trip, server module profile round trip, atomic file round trip and config migration. It uses isolated loader and client stubs and writes only to a temporary directory. Run standalone-audit/run.ps1 with the compiled 26.4 classes directory and a Gson JAR.

Client game-test sources compiled for 26.3 and 26.4. Runtime client game tests, live multiplayer scoreboards, actual GUI scaling and visual overlap checks were not run to avoid disturbing the running game. Grouped JARs were not runtime-tested on every patch version.
