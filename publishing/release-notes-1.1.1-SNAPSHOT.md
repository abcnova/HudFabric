# HudFabric 1.1.1-SNAPSHOT

Private beta. No release has been published.

## HUD editor
- Stable resizing from the corner handle and movement from the module body.
- Screen-edge positioning and consistent preview dimensions.
- The opaque editor footer and its buttons stay above HUD previews and receive clicks first.

## Scoreboard and settings
- Automatic width for long server scoreboards, with manual width available.
- Complete module settings in newly saved server profiles.
- Single-write config migration and protection for newer config schemas.

## Verification
- All 18 source targets built with Gradle 9.9.4 and JDK 21 or 25.
- Ten grouped runtime JARs checked for matching numbered Fabric metadata and SHA-256.
- Standalone settings import/export, migration and server-profile round trips passed using isolated test stubs.
- Client game-test sources compiled for 26.3 and 26.4. No live game or visual test was run for this build.
