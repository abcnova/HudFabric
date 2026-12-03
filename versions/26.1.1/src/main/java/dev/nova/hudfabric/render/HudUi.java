package dev.nova.hudfabric.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/** Shared look of the HUD panels and the settings screens. */
public final class HudUi {
    public static final int CYAN = 0xFF66E3FF;
    public static final int VIOLET = 0xFF7C5CFF;
    public static final int GREEN = 0xFF5BE584;
    public static final int AMBER = 0xFFFFC04D;
    public static final int RED = 0xFFFF5F6D;
    private static final Identifier SLOT = Identifier.withDefaultNamespace("container/slot");

    private HudUi() {
    }

    /** Items have no data before a world was loaded, for example in the title screen. */
    public static boolean itemsReady() { return Minecraft.getInstance().level != null; }

    /** Window shared by all settings pages. */
    public static void frame(GuiGraphicsExtractor context, Font font, int left, int top, int w, int h, String title, String subtitle, int subtitleColor) {
        for (int i = 4; i > 0; i--) round(context, left - i, top - i, w + i * 2, h + i * 2, 10 + i, 0x26000000);
        round(context, left, top, w, h, 10, 0xF40D121C);
        outline(context, left, top, w, h, 10, 0xFF2B3749);
        int step = Math.max(1, (w - 20) / 48);
        for (int i = 0; i < 48 && 10 + i * step < w - 10; i++) context.fill(left + 10 + i * step, top, i == 47 ? left + w - 10 : Math.min(left + w - 10, left + 10 + (i + 1) * step), top + 1, mix(CYAN, VIOLET, i / 47.0f));
        round(context, left + 6, top + 6, 116, h - 12, 7, 0xA0080C14);
        int contentLeft = left + 132, contentW = w - 142;
        round(context, contentLeft, top + 48, contentW, h - 86, 6, 0x90141B28);
        context.blit(RenderPipelines.GUI_TEXTURED, Identifier.fromNamespaceAndPath("hudfabric", "icon/icon.png"), left + 14, top + 14, 0, 0, 26, 26, 128, 128, 128, 128);
        context.text(font, "HudFabric", left + 48, top + 17, 0xFFF2F8FA);
        context.text(font, "by ABC_Nova", left + 48, top + 29, 0xFF6C7A8C);
        context.text(font, title, contentLeft + 10, top + 18, 0xFFF2F8FA);
        context.text(font, subtitle, contentLeft + 10, top + 31, subtitleColor);
    }

    public static int mix(int a, int b, float t) {
        int r = Math.round((a >> 16 & 255) * (1 - t) + (b >> 16 & 255) * t);
        int g = Math.round((a >> 8 & 255) * (1 - t) + (b >> 8 & 255) * t);
        int blue = Math.round((a & 255) * (1 - t) + (b & 255) * t);
        return 0xFF000000 | r << 16 | g << 8 | blue;
    }

    /** Rounded rectangle without overlapping fills, so translucent colors stay even. */
    public static void round(GuiGraphicsExtractor context, int x, int y, int width, int height, int radius, int color) {
        if (width <= 0 || height <= 0) return;
        int r = Math.max(0, Math.min(radius, Math.min(width, height) / 2));
        for (int i = 0; i < r; i++) {
            int inset = inset(r, i);
            context.fill(x + inset, y + i, x + width - inset, y + i + 1, color);
            context.fill(x + inset, y + height - i - 1, x + width - inset, y + height - i, color);
        }
        context.fill(x, y + r, x + width, y + height - r, color);
    }

    private static int inset(int r, int row) {
        double dy = r - row - 0.5;
        return (int) Math.round(r - Math.sqrt(Math.max(0, r * r - dy * dy)));
    }

    /** One pixel outline that follows the rounded corners. */
    public static void outline(GuiGraphicsExtractor context, int x, int y, int width, int height, int radius, int color) {
        int r = Math.max(0, Math.min(radius, Math.min(width, height) / 2));
        if (r == 0) {
            context.fill(x, y, x + width, y + 1, color);
            context.fill(x, y + height - 1, x + width, y + height, color);
            context.fill(x, y + 1, x + 1, y + height - 1, color);
            context.fill(x + width - 1, y + 1, x + width, y + height - 1, color);
            return;
        }
        int first = inset(r, 0);
        context.fill(x + first, y, x + width - first, y + 1, color);
        context.fill(x + first, y + height - 1, x + width - first, y + height, color);
        int previous = first;
        for (int i = 1; i < r; i++) {
            int inset = inset(r, i);
            int end = Math.max(inset + 1, previous);
            context.fill(x + inset, y + i, x + end, y + i + 1, color);
            context.fill(x + width - end, y + i, x + width - inset, y + i + 1, color);
            context.fill(x + inset, y + height - i - 1, x + end, y + height - i, color);
            context.fill(x + width - end, y + height - i - 1, x + width - inset, y + height - i, color);
            previous = inset;
        }
        context.fill(x, y + r, x + 1, y + height - r, color);
        context.fill(x + width - 1, y + r, x + width, y + height - r, color);
    }

    /** HUD panel: background in the configured color, a fine edge and an accent strip on the left. */
    public static void panel(GuiGraphicsExtractor context, int width, int height, int radius, int background, int accent) {
        round(context, 0, 0, width, height, radius, background);
        int alpha = background >>> 24;
        if (alpha == 0) return;
        outline(context, 0, 0, width, height, radius, Math.max(16, alpha / 4) << 24 | 0xFFFFFF);
        int pad = Math.max(3, radius);
        if (accent != 0 && height > pad * 2) context.fillGradient(0, pad, 2, height - pad, accent, withAlpha(accent, 0x70));
    }

    public static void slot(GuiGraphicsExtractor context, int x, int y) {
        context.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT, x, y, 18, 18);
    }

    /** Progress bar with a light upper edge. */
    public static void bar(GuiGraphicsExtractor context, int x, int y, int width, int height, float fraction, int color) {
        round(context, x, y, width, height, 1, 0x90000000);
        int filled = Math.round(width * Math.max(0, Math.min(1, fraction)));
        if (filled <= 0) return;
        round(context, x, y, filled, height, 1, color);
        if (height > 2 && filled > 2) context.fill(x + 1, y, x + filled - 1, y + 1, 0x50FFFFFF);
    }

    public static void toggle(GuiGraphicsExtractor context, int x, int y, boolean on) {
        round(context, x, y, 22, 12, 6, on ? CYAN : 0xFF3A4757);
        round(context, on ? x + 11 : x + 1, y + 1, 10, 10, 5, on ? 0xFF0B1420 : 0xFFB9C4D2);
    }

    public static int withAlpha(int color, int alpha) {
        return alpha << 24 | color & 0xFFFFFF;
    }

    /** Softer version of a text color for labels. */
    public static int muted(int color) {
        return withAlpha(color, Math.max(8, (color >>> 24) * 2 / 3));
    }

    public static int countColor(int count) {
        return count <= 3 ? RED : count <= 5 ? AMBER : GREEN;
    }

    public static int pingColor(int ping) {
        return ping < 80 ? GREEN : ping < 150 ? AMBER : RED;
    }
}
