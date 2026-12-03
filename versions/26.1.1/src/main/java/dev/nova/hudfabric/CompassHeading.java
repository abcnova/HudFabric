package dev.nova.hudfabric;

/** Maps Minecraft yaw (zero points south) to one of eight compass sectors. */
public final class CompassHeading {
    private static final String[] KEYS = {"south", "southwest", "west", "northwest", "north", "northeast", "east", "southeast"};

    private CompassHeading() { }

    public static String translationKey(float yaw) {
        return "hudfabric.direction." + KEYS[Math.floorMod(Math.round(yaw / 45.0f), KEYS.length)];
    }
}
