# Building HudFabric 1.1.1

Each Minecraft source target lives in its own Gradle project under versions/.

- Run Java 25 for these builds. Minecraft 1.21 targets compile to Java 21 bytecode.
- Build and verify all exact Minecraft targets with tools/build-release.ps1.
- The script stores the 19 independently built target JARs and logs under verification/1.1.1-release/exact-target-builds.
- Package only adjacent targets with identical compiled payloads using tools/package-release-groups.ps1.
- The final twelve release JARs and SHA256SUMS.txt are in artifacts/1.1.1.
- See publishing/jar-matrix-1.1.1.md for the compatibility groups.

Both scripts refuse to overwrite existing output. Keep the 1.1.1-SNAPSHOT artifacts in their historical folder.