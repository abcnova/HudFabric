package dev.nova.hudfabric.render;

import dev.nova.hudfabric.config.HudFabricConfig;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

/** Draws sample HUD modules for any configuration, used by the profile and settings previews. */
public final class HudPreview {
    public static final List<String> MODULES = List.of("scoreboard", "stats", "coords", "effects", "equipment", "cps", "inventory_counters", "note_board", "jump_reset", "crosshair");

    private HudPreview() {
    }

    public static boolean enabled(HudFabricConfig c, String id) {
        return switch (id) {
            case "scoreboard" -> c.scoreboardMode == HudFabricConfig.SCOREBOARD_CUSTOM;
            case "stats" -> c.statsEnabled;
            case "coords" -> c.coordsEnabled && !coordLines(c).isEmpty();
            case "effects" -> c.effectsEnabled;
            case "equipment" -> c.equipmentEnabled;
            case "cps" -> c.cpsEnabled;
            case "inventory_counters" -> c.inventoryCountersEnabled;
            case "note_board" -> c.noteBoardEnabled;
            case "jump_reset" -> c.jumpResetEnabled && c.jumpResetMode == 1;
            case "crosshair" -> c.crosshairMode != HudFabricConfig.CROSSHAIR_VANILLA;
            default -> false;
        };
    }

    public static int count(HudFabricConfig c) {
        int count = 0;
        for (String id : MODULES) if (!id.equals("crosshair") && !id.equals("jump_reset") && enabled(c, id)) count++;
        return c.jumpResetEnabled ? count + 1 : count;
    }

    /** x, y, unscaled width, unscaled height and scale. */
    private static float[] place(HudFabricConfig c, String id, int screenW, int screenH) {
        return switch (id) {
            case "scoreboard" -> new float[] {c.scoreboardX, c.scoreboardY, c.scoreboardWidth, 68, c.scoreboardScale};
            case "stats" -> new float[] {c.statsX, c.statsY, 82, 32, c.statsScale};
            case "coords" -> new float[] {c.coordsX, c.coordsY, coordsWidth(c), 8 + coordLines(c).size() * 11, c.coordsScale};
            case "effects" -> new float[] {c.effectsX, c.effectsY, Math.max(110, c.effectsWidth), c.effectsDurationBars ? 86 : 74, c.effectsScale};
            case "equipment" -> c.equipmentMode == 1
                    ? new float[] {c.equipmentHotbarX < 0 ? Math.max(0, screenW / 2 - 208) : c.equipmentHotbarX, c.equipmentHotbarY < 0 ? screenH - 22 : c.equipmentHotbarY, 82, 22, 1}
                    : new float[] {c.equipmentX, c.equipmentY, c.equipmentWidth, 96, c.equipmentScale};
            case "cps" -> new float[] {c.cpsX, c.cpsY, c.cpsPanelWidth(), c.cpsPanelHeight(), c.cpsScale};
            case "inventory_counters" -> new float[] {c.inventoryCountersX, c.inventoryCountersY, 106, 24, c.inventoryCountersScale};
            case "note_board" -> new float[] {c.noteBoardX, c.noteBoardY, 180, 72, c.noteBoardScale};
            case "jump_reset" -> new float[] {c.jumpResetX, c.jumpResetY, c.jumpResetWidth, 24, c.jumpResetScale};
            default -> new float[] {screenW / 2f - 12, screenH / 2f - 12, 24, 24, 1};
        };
    }

    /** Whole HUD, shrunk into the given box. */
    public static void screen(DrawContext context, TextRenderer textRenderer, HudFabricConfig c, int x, int y, int w, int h, int screenW, int screenH) {
        float scale = Math.min(w / (float) screenW, h / (float) screenH);
        int boxW = Math.round(screenW * scale), boxH = Math.round(screenH * scale);
        int left = x + (w - boxW) / 2, top = y + (h - boxH) / 2;
        context.fillGradient(left, top, left + boxW, top + boxH, 0xFF2B4A6B, 0xFF1A2B2A);
        context.fill(left, top + boxH * 2 / 3, left + boxW, top + boxH, 0xFF23351F);
        context.enableScissor(left, top, left + boxW, top + boxH);
        Draw.pushMatrix(context);
        Draw.translate(context, left, top);
        Draw.scale(context, scale, scale);
        context.fill(screenW / 2 - 91, screenH - 22, screenW / 2 + 91, screenH, 0x90000000);
        for (int i = 0; i < 9; i++) HudUi.outline(context, screenW / 2 - 90 + i * 20, screenH - 21, 20, 20, 0, 0x60FFFFFF);
        for (String id : MODULES) {
            if (!enabled(c, id)) continue;
            float[] p = place(c, id, screenW, screenH);
            Draw.pushMatrix(context);
            Draw.translate(context, p[0], p[1]);
            Draw.scale(context, p[4], p[4]);
            draw(context, textRenderer, c, id);
            Draw.popMatrix(context);
        }
        Draw.popMatrix(context);
        context.disableScissor();
        HudUi.outline(context, left - 1, top - 1, boxW + 2, boxH + 2, 2, 0xFF2B3749);
    }

    /** One module, centered in the given box; only shrunk when it does not fit. */
    public static void single(DrawContext context, TextRenderer textRenderer, HudFabricConfig c, String id, int x, int y, int w, int h) {
        float[] p = place(c, id, 640, 360);
        float scale = Math.min(Math.min(w / p[2], h / p[3]), Math.min(1.5f, p[4]));
        Draw.pushMatrix(context);
        Draw.translate(context, x + (w - p[2] * scale) / 2, y + (h - p[3] * scale) / 2);
        Draw.scale(context, scale, scale);
        draw(context, textRenderer, c, id);
        Draw.popMatrix(context);
    }

    /** Draws at 0,0 without the module's own position and scale. */
    private static void draw(DrawContext context, TextRenderer textRenderer, HudFabricConfig c, String id) {
        switch (id) {
            case "scoreboard" -> {
                HudFabricRenderer.drawBoard(context, c, c.scoreboardWidth, 68);
                String title = "Server";
                Draw.text(context, textRenderer, title, (c.scoreboardWidth - textRenderer.getWidth(title)) / 2, 5, c.scoreboardTitle);
                String[] rows = {"VIP", "Kills: 12", "Coins: 1200", "Online: 24"};
                for (int i = 0; i < rows.length; i++) Draw.text(context, textRenderer, rows[i], 9, 18 + i * 11, c.scoreboardText);
            }
            case "stats" -> HudFabricRenderer.drawStats(context, textRenderer, c, 120, 32);
            case "coords" -> HudFabricRenderer.renderTextPanel(context, textRenderer, 0, 0, 1, coordsWidth(c), c.coordsRadius, c.coordsBackground, c.coordsText, coordLines(c));
            case "effects" -> at(context, c.effectsX, c.effectsY, c.effectsScale, () -> HudFabricRenderer.previewEffects(context, textRenderer, c));
            case "equipment" -> {
                if (c.equipmentMode == 1) {
                    for (int i = 0; i < 4; i++) {
                        if (c.equipmentHotbarBackground) HudUi.round(context, i * 20, 0, 21, 22, 2, 0xC0101218);
                        if (HudUi.itemsReady()) context.drawItem(new ItemStack(List.of(Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS).get(i)), 3 + i * 20, 3);
                    }
                } else at(context, c.equipmentX, c.equipmentY, c.equipmentScale, () -> HudFabricRenderer.previewEquipment(context, textRenderer, c));
            }
            case "cps" -> {
                if (!c.cpsShowKeystrokes) { HudFabricRenderer.drawCps(context, textRenderer, c, c.cpsWidth, 8, 4); return; }
                int width = c.cpsPanelWidth(), cell = (width - 20) / 3, half = (width - 18) / 2;
                HudUi.panel(context, width, 90, c.cpsRadius, c.cpsBackground, 0);
                HudFabricRenderer.drawKey(context, textRenderer, c, "W", 12 + cell, 6, cell, 18, c.cpsKeyPressedColor);
                HudFabricRenderer.drawKey(context, textRenderer, c, "A", 8, 26, cell, 18, c.cpsKeyIdleColor);
                HudFabricRenderer.drawKey(context, textRenderer, c, "S", 10 + cell, 26, cell, 18, c.cpsKeyIdleColor);
                HudFabricRenderer.drawKey(context, textRenderer, c, "D", 12 + cell * 2, 26, cell, 18, c.cpsKeyIdleColor);
                HudFabricRenderer.drawKey(context, textRenderer, c, "SPACE", 8, 46, width - 16, 18, c.cpsKeyIdleColor);
                if (c.cpsDisplayMode == 0) {
                    HudFabricRenderer.drawKey(context, textRenderer, c, "L 8", 8, 66, half, 18, c.cpsKeyPressedColor);
                    HudFabricRenderer.drawKey(context, textRenderer, c, "R 4", 10 + half, 66, half, 18, c.cpsKeyIdleColor);
                } else HudFabricRenderer.drawKey(context, textRenderer, c, c.cpsDisplayMode == 1 ? "L 8" : "R 4", 8, 66, width - 16, 18, c.cpsKeyPressedColor);
            }
            case "inventory_counters" -> {
                if (HudUi.itemsReady()) HudFabricRenderer.drawCounters(context, textRenderer, 106, 3, new ItemStack(Items.ARROW), 16);
                else HudUi.panel(context, 106, 24, 4, 0xC80A1020, 0);
            }
            case "note_board" -> {
                context.fill(0, 0, 180, 72, 0xFF52321E);
                context.fill(4, 4, 176, 68, 0xFFFFF3D4);
                Draw.text(context, textRenderer, Text.translatable("hudfabric.module.note_board"), 12, 12, 0xFF56351F, false);
                for (int i = 0; i < 3; i++) context.fill(12, 34 + i * 11, 160 - i * 24, 35 + i * 11, 0xFF9C8C6C);
            }
            case "jump_reset" -> {
                Text text = Text.translatable("hudfabric.jump_reset.perfect");
                HudUi.panel(context, c.jumpResetWidth, 24, c.jumpResetRadius, c.jumpResetBackground, HudUi.GREEN);
                Draw.text(context, textRenderer, text, (c.jumpResetWidth - textRenderer.getWidth(text)) / 2, 8, c.jumpResetText);
            }
            default -> HudFabricRenderer.drawCrosshairPreview(context, c, 12, 12);
        }
    }

    /** These renderers apply their own position and scale, so cancel it first. */
    private static void at(DrawContext context, int x, int y, float scale, Runnable painter) {
        Draw.pushMatrix(context);
        Draw.scale(context, 1 / scale, 1 / scale);
        Draw.translate(context, -x, -y);
        painter.run();
        Draw.popMatrix(context);
    }

    private static int coordsWidth(HudFabricConfig c) {
        return Math.max(c.coordsWidth, c.coordsShowLight || c.coordsShowTime ? 116 : 92);
    }

    private static List<String> coordLines(HudFabricConfig c) {
        List<String> lines = new ArrayList<>(7);
        if (c.coordsShowX) lines.add("X: -129");
        if (c.coordsShowY) lines.add("Y: 68");
        if (c.coordsShowZ) lines.add("Z: -76");
        if (c.coordsShowBiome) lines.add("Biome: Plains");
        if (c.coordsShowLight) lines.add(Text.translatable("hudfabric.coords.light", "12", "15").getString());
        if (c.coordsShowTime) lines.add(Text.translatable("hudfabric.coords.time", "06:00").getString());
        if (c.coordsShowDirection) lines.add(Text.translatable("hudfabric.coords.direction", Text.translatable("hudfabric.direction.north")).getString());
        return lines;
    }
}
