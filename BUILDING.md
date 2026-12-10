# Building HudFabric 1.1.0

The source tree contains one independent Gradle project per Minecraft target under `versions/`.

- Use JDK 21 for Minecraft 1.21.x and JDK 25 for Minecraft 26.x.
- Build one target with `gradle -p versions/<target> clean build` (for example, `gradle -p versions/26.2 clean build`).
- See `publishing/jar-matrix-1.1.0.md` for the nine grouped release artifacts and their representative source targets.

The supported target source projects were built successfully during the 1.1.0 integration pass. Runtime GUI checks are separate from Gradle builds.
