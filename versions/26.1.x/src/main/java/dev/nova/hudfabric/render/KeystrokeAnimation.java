package dev.nova.hudfabric.render;

/** Press feedback shared by the HUD and its live preview, without per-frame allocations. */
public final class KeystrokeAnimation {
    private static final float[] LEVELS = new float[7];
    private static long lastFrame;

    private KeystrokeAnimation() { }

    public static void update(boolean up, boolean left, boolean down, boolean right,
                              boolean jump, boolean attack, boolean use) {
        long now = System.nanoTime();
        float step = lastFrame == 0 ? 1.0f : Math.min(1.0f, (now - lastFrame) / 90_000_000.0f);
        lastFrame = now;
        for (int i = 0; i < LEVELS.length; i++) {
            boolean pressed = switch (i) {
                case 0 -> up;
                case 1 -> left;
                case 2 -> down;
                case 3 -> right;
                case 4 -> jump;
                case 5 -> attack;
                default -> use;
            };
            LEVELS[i] += ((pressed ? 1.0f : 0.0f) - LEVELS[i]) * step;
        }
    }

    public static int color(int index, int idle, int pressed) {
        float t = LEVELS[index];
        int a = Math.round(((idle >>> 24) & 255) * (1 - t) + ((pressed >>> 24) & 255) * t);
        int r = Math.round(((idle >>> 16) & 255) * (1 - t) + ((pressed >>> 16) & 255) * t);
        int g = Math.round(((idle >>> 8) & 255) * (1 - t) + ((pressed >>> 8) & 255) * t);
        int b = Math.round((idle & 255) * (1 - t) + (pressed & 255) * t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}
