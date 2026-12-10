# HudFabric 1.0.9 build verification

- Source fix applied to all 17 maintained Minecraft version projects.
- All 17 Gradle `build` tasks succeeded: Minecraft 1.21 through 1.21.11, 26.1, 26.1.1, 26.1.2, 26.2, and 26.3.
- No compiler warnings or Gradle deprecation warnings appeared in the build logs.
- The standalone regression harness passed 9 inputs, including `resistance]`, `levitation]`, valid vanilla/modded paths, empty input, and null.
- All nine grouped JARs include the new guard class and declare version 1.0.9 with the expected Minecraft compatibility range. SHA-256 values are in `artifacts/1.0.9/SHA256SUMS.txt`.

The fix skips an icon when a registry path contains characters Minecraft rejects, while preserving effect names and durations. Full in-game validation against the server/mod that supplied the malformed effect key remains outstanding; builds and the isolated regression test do not prove that live scenario by themselves.

For local retest, replace the installed 1.0.8 JAR with the matching 1.0.9 file. Enable the effects HUD in the selected local client profile when validating the displayed icons.
