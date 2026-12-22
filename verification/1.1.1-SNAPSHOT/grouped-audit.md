# Corrected grouped snapshot audit

The ten previous artifacts in artifacts/1.1.1-11-SNAPSHOT all embedded 1.1.1-11-SNAPSHOT. They were left unchanged.

The corrected artifacts in artifacts/1.1.1-SNAPSHOT-grouped embed exactly 1.1.1-1-SNAPSHOT through 1.1.1-10-SNAPSHOT, matching the group number in each filename. See publishing/jar-matrix-1.1.1-SNAPSHOT.md.

All 18 source targets were clean-built with Gradle 9.9.4 and JDK 21 or 25. Client game-test sources compiled for 26.3 and 26.4. The 10 runtime JARs were checked for Fabric ID, version, Minecraft range, loader dependency, entrypoint and mixin files. SHA-256 hashes were independently verified. Standalone import/export, config migration and server-profile round-trip tests passed with isolated stubs.

No live Minecraft, multiplayer or visual tests were run. Existing game sessions were not interrupted. No upload or publication was performed.

The guarded build script tools/build-snapshot.ps1 validates source versions and embedded metadata, refuses an existing output path, and stages output before moving it into place.
