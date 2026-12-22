# Building HudFabric 1.1.0

The source tree contains one independent Gradle project per Minecraft target under `versions/`.

- Use JDK 21 for Minecraft 1.21.x and JDK 25 for Minecraft 26.x.
- Build one target with `gradle -p versions/<target> clean build` (for example, `gradle -p versions/26.2 clean build`).
- See `publishing/jar-matrix-1.1.0.md` for the nine grouped release artifacts and their representative source targets.

The supported target source projects were built successfully during the 1.1.0 integration pass. Runtime GUI checks are separate from Gradle builds.

## Grouped snapshot naming and handoff

For each Minecraft group, use exactly one sequential group number in both the
JAR filename and the version embedded in fabric.mod.json. Append -SNAPSHOT for
beta builds. Never add a separate global group suffix such as -11.
The 1.1.1 reference is 1.1.1-1-SNAPSHOT through 1.1.1-10-SNAPSHOT.

Use the current publishing/jar-matrix-*.md to verify the Minecraft ranges.
Before handing off, check every JAR's embedded metadata against its filename
and matrix, and verify SHA256SUMS.txt. Give the upload team the exact artifact
paths, source commit and verification results. Keep stable and beta artifacts
separate. Do not publish from this workflow.
