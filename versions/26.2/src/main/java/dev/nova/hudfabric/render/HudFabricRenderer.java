package dev.nova.hudfabric.render;

import dev.nova.hudfabric.HudFabricClient;
import dev.nova.hudfabric.NoteBoardLayout;
import dev.nova.hudfabric.CompassHeading;
import dev.nova.hudfabric.JumpResetTiming;
import dev.nova.hudfabric.config.HudFabricConfig;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

public final class HudFabricRenderer {
    private static final Map<String, EffectDurationState> EFFECT_DURATIONS = new HashMap<>();
    private HudFabricRenderer() {
    }

    public static void render(GuiGraphicsExtractor context, DeltaTracker tickCounter) {
        Minecraft client = Minecraft.getInstance();
        HudFabricConfig config = HudFabricClient.config;
        if (client.gui.hud.isHidden() || config == null || (config.hideHudInScreens && client.gui.screen() != null)
                || client.gui.screen() instanceof dev.nova.hudfabric.gui.HudFabricConfigScreen) { // the editor draws its own previews
            return;
        }

        if (config.statsEnabled) {
            renderStats(context, client, config);
        }
        if (config.coordsEnabled) {
            renderCoords(context, client, config);
        }
        if (config.effectsEnabled) {
            renderEffects(context, client, config);
        }
        if (config.equipmentEnabled) {
            renderEquipment(context, client, config);
        }
        if (config.inventoryCountersEnabled && client.player != null) renderInventoryCounters(context, client.font, config);
        if (config.noteBoardEnabled) renderNoteBoard(context, client.font, config);
        if (config.cpsEnabled) renderCps(context, client.font, config);
        if (HudFabricClient.jumpResetVisible()) renderJumpReset(context, client.font, config);

        if (config.scoreboardMode == HudFabricConfig.SCOREBOARD_CUSTOM) {
            renderScoreboard(context, client, config);
        }

        if (config.crosshairMode != HudFabricConfig.CROSSHAIR_VANILLA && client.gui.screen() == null && client.options.getCameraType().isFirstPerson()) {
            renderCrosshair(context, config, context.guiWidth(), context.guiHeight());
        }
        ReferenceImageOverlay.render(context, config);
    }

    private static void renderStats(GuiGraphicsExtractor context, Minecraft client, HudFabricConfig config) {
        Font textRenderer = client.font;
        int ping = 0;
        if (client.player != null && client.getConnection() != null) {
            PlayerInfo entry = client.getConnection().getPlayerInfo(client.player.getUUID());
            if (entry != null) {
                ping = entry.getLatency();
            }
        }

        context.pose().pushMatrix();
        context.pose().translate(config.statsX, config.statsY);
        context.pose().scale(config.statsScale, config.statsScale);
        drawStats(context, textRenderer, config, client.getFps(), ping);
        context.pose().popMatrix();
    }

    public static void drawStats(GuiGraphicsExtractor context, Font font, HudFabricConfig config, int fps, int ping) {
        HudUi.panel(context, 82, 32, config.statsRadius, config.statsBackground, config.statsAccent);
        boolean both = config.statsDisplayMode == 0;
        if (config.statsDisplayMode != 2) drawPair(context, font, "FPS", Integer.toString(fps), 82, both ? 6 : 12, config.statsText, config.statsText);
        if (config.statsDisplayMode != 1) drawPair(context, font, "Ping", ping + " ms", 82, both ? 18 : 12, config.statsText, HudUi.pingColor(ping));
    }

    private static void drawPair(GuiGraphicsExtractor context, Font font, String label, String value, int width, int y, int labelColor, int valueColor) {
        context.text(font, label, 8, y, HudUi.muted(labelColor));
        context.text(font, value, width - 7 - font.width(value), y, valueColor);
    }

    private static void renderCps(GuiGraphicsExtractor context, Font font, HudFabricConfig config) {
        String left = "L " + HudFabricClient.leftCps();
        String right = "R " + HudFabricClient.rightCps();
        String value = config.cpsDisplayMode == 1 ? left : config.cpsDisplayMode == 2 ? right : left + "   •   " + right;
        if (config.cpsShowKeystrokes) {
            var keys = Minecraft.getInstance().options;
            KeystrokeAnimation.update(keys.keyUp.isDown(), keys.keyLeft.isDown(), keys.keyDown.isDown(),
                    keys.keyRight.isDown(), keys.keyJump.isDown(), keys.keyAttack.isDown(), keys.keyUse.isDown());
            int width = Math.max(104, config.cpsWidth);
            int cell = (width - 20) / 3;
            context.pose().pushMatrix();
            context.pose().translate(config.cpsX, config.cpsY);
            context.pose().scale(config.cpsScale, config.cpsScale);
            HudUi.panel(context, width, 90, config.cpsRadius, config.cpsBackground, 0);
            renderKey(context, font, config, "W", 0, 10 + cell + 2, 6, cell, 18);
            renderKey(context, font, config, "A", 1, 8, 26, cell, 18);
            renderKey(context, font, config, "S", 2, 10 + cell, 26, cell, 18);
            renderKey(context, font, config, "D", 3, 12 + cell * 2, 26, cell, 18);
            renderKey(context, font, config, "SPACE", 4, 8, 46, width - 16, 18);
            if (config.cpsDisplayMode == 0) {
                int half = (width - 18) / 2;
                renderKey(context, font, config, left, 5, 8, 66, half, 18);
                renderKey(context, font, config, right, 6, 10 + half, 66, half, 18);
            } else {
                renderKey(context, font, config, value, config.cpsDisplayMode == 1 ? 5 : 6, 8, 66, width - 16, 18);
            }
            context.pose().popMatrix();
            return;
        }

        int width = Math.max(config.cpsWidth, font.width(value) + 20);
        context.pose().pushMatrix();
        context.pose().translate(config.cpsX, config.cpsY);
        context.pose().scale(config.cpsScale, config.cpsScale);
        drawCps(context, font, config, width, HudFabricClient.leftCps(), HudFabricClient.rightCps());
        context.pose().popMatrix();
    }

    public static void drawCps(GuiGraphicsExtractor context, Font font, HudFabricConfig config, int width, int left, int right) {
        HudUi.panel(context, width, 22, config.cpsRadius, config.cpsBackground, HudUi.CYAN);
        int parts = config.cpsDisplayMode == 0 ? 2 : 1, cell = width / parts;
        for (int i = 0; i < parts; i++) {
            boolean isLeft = parts == 2 ? i == 0 : config.cpsDisplayMode == 1;
            String label = isLeft ? "L" : "R", value = Integer.toString(isLeft ? left : right);
            int start = i * cell + (cell - font.width(label) - 5 - font.width(value)) / 2;
            context.text(font, label, start, 7, HudUi.muted(config.cpsText));
            context.text(font, value, start + font.width(label) + 5, 7, config.cpsText);
        }
        if (parts == 2) context.fill(cell, 6, cell + 1, 16, 0x30FFFFFF);
    }

    private static void renderKey(GuiGraphicsExtractor context, Font font, HudFabricConfig config,
                                  String label, int index, int x, int y, int width, int height) {
        drawKey(context, font, config, label, x, y, width, height,
                KeystrokeAnimation.color(index, config.cpsKeyIdleColor, config.cpsKeyPressedColor));
    }

    public static void drawKey(GuiGraphicsExtractor context, Font font, HudFabricConfig config,
                               String label, int x, int y, int width, int height, int color) {
        int radius = Math.min(config.cpsRadius, 4);
        HudUi.round(context, x, y, width, height, radius, color);
        HudUi.outline(context, x, y, width, height, radius, 0x38FFFFFF);
        context.fill(x + radius, y + height - 1, x + width - radius, y + height, 0x60000000);
        context.text(font, label, x + (width - font.width(label)) / 2, y + 5, config.cpsText);
    }

    private static void renderInventoryCounters(GuiGraphicsExtractor context, Font font, HudFabricConfig config) {
        Player player = Minecraft.getInstance().player;
        boolean showArrow = !config.inventoryCountersHideArrowWithoutBow || player == null
                || isRanged(player.getMainHandItem()) || isRanged(player.getOffhandItem());
        int panelWidth = showArrow ? 106 : 52;
        int x = config.inventoryCountersX;
        int y = config.inventoryCountersY;
        context.pose().pushMatrix();
        context.pose().translate(x, y);
        context.pose().scale(config.inventoryCountersScale, config.inventoryCountersScale);
        drawCounters(context, font, panelWidth, HudFabricClient.totalTotems(), HudFabricClient.activeArrow(), HudFabricClient.activeArrowCount());
        context.pose().popMatrix();
    }

    /** Real inventory slots with the amount next to them: green from 6, amber at 4 and 5, red up to 3. */
    public static void drawCounters(GuiGraphicsExtractor context, Font font, int width, int totems, ItemStack arrow, int arrows) {
        HudUi.panel(context, width, 24, 4, 0xC80A1020, 0);
        drawCounter(context, font, 3, new ItemStack(Items.TOTEM_OF_UNDYING), totems);
        if (width > 52) drawCounter(context, font, 55, arrow.isEmpty() ? new ItemStack(Items.ARROW) : arrow, arrow.isEmpty() ? 0 : arrows);
    }

    private static void drawCounter(GuiGraphicsExtractor context, Font font, int x, ItemStack stack, int count) {
        HudUi.slot(context, x, 3);
        context.item(stack, x + 1, 4);
        String value = Integer.toString(count);
        context.text(font, value, x + 34 - font.width(value) / 2, 8, HudUi.countColor(count));
    }

    private static boolean isRanged(ItemStack stack) {
        return stack.getItem() == Items.BOW || stack.getItem() == Items.CROSSBOW;
    }

    private static void renderNoteBoard(GuiGraphicsExtractor context, Font font, HudFabricConfig config) {
        String note = config.noteBoardText == null ? "" : config.noteBoardText;
        String[] source = note.split("\\n", -1);
        int width = 180;
        for (String line : source) width = Math.max(width, Math.min(320, font.width(line) + 30));
        List<String> lines = NoteBoardLayout.lines(note, width - 30, font::width, font);
        int height = NoteBoardLayout.height(lines);
        context.pose().pushMatrix();
        context.pose().translate(config.noteBoardX, config.noteBoardY);
        context.pose().scale(config.noteBoardScale, config.noteBoardScale);
        context.fill(3, 4, width, height, 0x88000000);
        context.fill(0, 0, width - 2, height - 2, 0xFF382317);
        context.fill(2, 2, width - 4, height - 4, 0xFF9A6036);
        context.fill(4, 4, width - 6, height - 6, 0xFF52321E);
        for (int y = 6; y < height - 7; y += 9) {
            context.fill(4, y, width - 6, y + 1, (y / 9 % 2 == 0) ? 0x557F4D2D : 0x55613720);
        }
        context.fill(7, 7, width - 9, height - 9, 0xFF986A43);
        for (int y = 10; y < height - 11; y += 8) {
            int offset = (y / 8 % 2) * 5;
            for (int x = 11 + offset; x < width - 12; x += 13) context.fill(x, y, x + 1, y + 1, 0x55754B30);
        }
        context.fill(10, 10, width - 12, height - 12, 0xFFFFE9B7);
        context.fill(11, 11, width - 13, height - 13, 0xFFFFF3D4);
        context.fill(width / 2 - 2, 7, width / 2 + 2, 11, 0xFF7D211B);
        context.fill(width / 2 - 1, 7, width / 2 + 1, 9, 0xFFE35D44);
        String title = Component.translatable("hudfabric.module.note_board").getString();
        context.text(font, title, 15, 14, 0xFF56351F, false);
        if (note.isBlank()) {
            context.text(font, Component.translatable("hudfabric.note.empty").getString(), 15, 31, 0xFF806C55, false);
        } else {
            for (int i = 0; i < lines.size(); i++) {
                int lineY = 31 + i * 12;
                context.fill(14, lineY + 10, width - 14, lineY + 11, 0x557B6547);
                context.text(font, lines.get(i), 15, lineY, 0xFF3D3023, false);
            }
        }
        context.pose().popMatrix();
    }
    private static void renderJumpReset(GuiGraphicsExtractor context, Font font, HudFabricConfig config) {
        int d = HudFabricClient.jumpResetDelta();
        JumpResetTiming.Result result = JumpResetTiming.classify(d); String key = "hudfabric.jump_reset." + result.name().toLowerCase(java.util.Locale.ROOT);
        Component line = result == JumpResetTiming.Result.PERFECT || result == JumpResetTiming.Result.MISSED ? Component.translatable(key) : Component.translatable(key, Math.abs(d));
        int w = Math.max(config.jumpResetWidth, font.width(line) + 20); int x = config.jumpResetMode == 0 ? (context.guiWidth() - font.width(line)) / 2 : config.jumpResetX; int y = config.jumpResetMode == 0 ? context.guiHeight() / 2 - 38 : config.jumpResetY;
        context.pose().pushMatrix(); context.pose().translate(x, y); context.pose().scale(config.jumpResetScale, config.jumpResetScale);
        int color = result == JumpResetTiming.Result.PERFECT ? 0xFF65E58A : result == JumpResetTiming.Result.EARLY || result == JumpResetTiming.Result.LATE ? 0xFFFFC857 : 0xFFFF647C;
        if (config.jumpResetMode == 1) { HudUi.panel(context, w, 24, config.jumpResetRadius, config.jumpResetBackground, color); context.text(font, line, (w - font.width(line)) / 2, 8, config.jumpResetText); } else context.text(font, line, 0, 0, color); context.pose().popMatrix();
    }

    private static String formatWorldTime(long ticks) {
        int minutes = (int) (Math.floorMod(ticks, 24_000L) * 1_440L / 24_000L);
        int clockMinutes = (minutes + 360) % 1_440;
        int hour = clockMinutes / 60;
        int minute = clockMinutes % 60;
        return (hour < 10 ? "0" : "") + hour + ":" + (minute < 10 ? "0" : "") + minute;
    }

    private static void renderCoords(GuiGraphicsExtractor context, Minecraft client, HudFabricConfig config) {
        if (client.player == null || client.level == null) {
            return;
        }
        BlockPos pos = client.player.blockPosition();
        String biome = "unknown";
        try {
            String key = client.level.getBiome(pos).unwrapKey().map(value -> value.identifier().getPath()).orElse("unknown");
            biome = cleanName(resourcePath(key));
        } catch (RuntimeException ignored) {
        }

        List<String> lines = new ArrayList<>(7);

        if (config.coordsShowX) lines.add("X: " + pos.getX());

        if (config.coordsShowY) lines.add("Y: " + pos.getY());

        if (config.coordsShowZ) lines.add("Z: " + pos.getZ());

        if (config.coordsShowBiome) lines.add("Biome: " + biome);
        if (config.coordsShowLight) {
            int blockLight = client.level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, pos);
            int skyLight = client.level.getBrightness(net.minecraft.world.level.LightLayer.SKY, pos);
            lines.add(Component.translatable("hudfabric.coords.light", blockLight, skyLight).getString());
        }
        if (config.coordsShowTime) lines.add(Component.translatable("hudfabric.coords.time", formatWorldTime(client.level.getDefaultClockTime())).getString());
        if (config.coordsShowDirection) lines.add(Component.translatable("hudfabric.coords.direction", Component.translatable(CompassHeading.translationKey(client.player.getYRot()))).getString());
        if (!lines.isEmpty()) renderTextPanel(context, client.font, config.coordsX, config.coordsY, config.coordsScale, Math.max(config.coordsWidth, (config.coordsShowLight || config.coordsShowTime) ? 116 : 92), config.coordsRadius, config.coordsBackground, config.coordsText, lines);
    }

    private static void renderEffects(GuiGraphicsExtractor context, Minecraft client, HudFabricConfig config) {
        if (client.player == null || client.player.getActiveEffects().isEmpty()) {
            EFFECT_DURATIONS.clear();
            return;
        }
        List<EffectLine> lines = new ArrayList<>();
        Set<String> activeEffects = new HashSet<>();
        for (MobEffectInstance effect : client.player.getActiveEffects()) {
            if (lines.size() >= 6) {
                break;
            }
            String name = Component.translatable(effect.getDescriptionId()).getString();
            if (effect.getAmplifier() > 0) {
                name += " " + roman(effect.getAmplifier() + 1);
            }
            int color = 0xFF000000 | (effect.getEffect().value().getColor() & 0x00FFFFFF);
            activeEffects.add(name);
            float progress = durationProgress(name, effect.getDuration());
            lines.add(new EffectLine(name, formatDuration(effect.getDuration()), color, Hud.getMobEffectSprite(effect.getEffect()), progress, effect.getDuration()));
        }
        EFFECT_DURATIONS.keySet().removeIf(key -> !activeEffects.contains(key));
        renderEffectsPanel(context, client.font, config, lines);
    }

    private static void renderEquipment(GuiGraphicsExtractor context, Minecraft client, HudFabricConfig config) {
        if (client.player == null) {
            return;
        }
        if (config.equipmentMode == 1) {
            List<ItemStack> armor = new ArrayList<>();
            armor.add(client.player.getItemBySlot(EquipmentSlot.HEAD)); armor.add(client.player.getItemBySlot(EquipmentSlot.CHEST));
            armor.add(client.player.getItemBySlot(EquipmentSlot.LEGS)); armor.add(client.player.getItemBySlot(EquipmentSlot.FEET));
            if (armor.stream().anyMatch(s -> !s.isEmpty() && s.isDamageableItem() && (!config.equipmentHideUndamaged || s.getDamageValue() > 0))) renderEquipmentHotbar(context, client.font, config, armor);
            return;
        }
        List<ItemStack> lines = new ArrayList<>();
        addDurability(lines, config.equipmentHideUndamaged, client.player.getMainHandItem());
        addDurability(lines, config.equipmentHideUndamaged, client.player.getItemBySlot(EquipmentSlot.HEAD));
        addDurability(lines, config.equipmentHideUndamaged, client.player.getItemBySlot(EquipmentSlot.CHEST));
        addDurability(lines, config.equipmentHideUndamaged, client.player.getItemBySlot(EquipmentSlot.LEGS));
        addDurability(lines, config.equipmentHideUndamaged, client.player.getItemBySlot(EquipmentSlot.FEET));
        if (lines.isEmpty()) {
            return;
        }
        renderEquipmentPanel(context, client.font, config, lines);
    }

    private static void addDurability(List<ItemStack> lines, boolean hideUndamaged, ItemStack stack) {
        if (stack == null || stack.isEmpty() || !stack.isDamageableItem()) {
            return;
        }
        if (hideUndamaged && stack.getDamageValue() == 0) return;
        lines.add(stack);
    }

    private static void renderEquipmentHotbar(GuiGraphicsExtractor context, Font font, HudFabricConfig config, List<ItemStack> stacks) {
        int width = 22 + (stacks.size() - 1) * 20;
        boolean offhandOnLeft = Minecraft.getInstance().player == null || Minecraft.getInstance().player.getMainArm() == net.minecraft.world.entity.HumanoidArm.RIGHT;
        int defaultX = context.guiWidth() / 2 - 91 - width - 6 - (offhandOnLeft ? 29 : 0);
        int x = config.equipmentHotbarX < 0 ? defaultX : Math.min(config.equipmentHotbarX, Math.max(0, context.guiWidth() - width));
        int y = config.equipmentHotbarY < 0 ? context.guiHeight() - 22 : Math.min(config.equipmentHotbarY, Math.max(0, context.guiHeight() - 22));
        context.pose().pushMatrix(); if (!config.equipmentHotbarSeparate) context.pose().translate(x, y);
        if (config.equipmentHotbarBackground && !config.equipmentHotbarSeparate) {
            Identifier hotbar = Identifier.withDefaultNamespace("hud/hotbar");
            context.blitSprite(RenderPipelines.GUI_TEXTURED, hotbar, 182, 22, 0, 0, 0, 0, width - 3, 22, 0xFFFFFFFF);
            context.blitSprite(RenderPipelines.GUI_TEXTURED, hotbar, 182, 22, 179, 0, width - 3, 0, 3, 22, 0xFFFFFFFF);
        }
        for (int i = 0; i < stacks.size(); i++) {
            ItemStack stack = stacks.get(i);
            int slotX = config.equipmentHotbarSeparate ? (config.equipmentSlotX[i] < 0 ? x + i * 20 : config.equipmentSlotX[i]) : i * 20;
            int slotY = config.equipmentHotbarSeparate ? (config.equipmentSlotY[i] < 0 ? y : config.equipmentSlotY[i]) : 0;
            if (config.equipmentHotbarBackground && config.equipmentHotbarSeparate) drawIndependentVanillaSlot(context, slotX, slotY);
            if (stack.isEmpty() || !stack.isDamageableItem()) continue;
            float fraction = (stack.getMaxDamage() - stack.getDamageValue()) / (float) Math.max(1, stack.getMaxDamage());
            context.item(stack, slotX + 3, slotY + 3);
            int barWidth = Math.max(0, Math.min(13, Math.round(13.0f * fraction)));
            if (stack.getDamageValue() > 0) {
                context.fill(slotX + 5, slotY + 18, slotX + 18, slotY + 20, 0xFF000000);
                context.fill(slotX + 5, slotY + 18, slotX + 5 + barWidth, slotY + 19, durabilityColor(fraction));
            }
            if (config.equipmentDurabilityDisplay != 0) {
                int left = Math.max(0, stack.getMaxDamage() - stack.getDamageValue());
                String value = config.equipmentDurabilityDisplay == 1 ? String.valueOf(left) : Math.round(fraction * 100.0f) + "%";
                context.text(font, value, slotX + 11 - font.width(value) / 2, slotY - 9, durabilityColor(fraction));
            }
            if (config.equipmentBreakWarningEnabled && fraction * 100.0f <= config.equipmentWarningPercent) {
                if ((System.currentTimeMillis() / 250L & 1L) == 0L) context.fill(slotX + 3, slotY + 3, slotX + 19, slotY + 19, 0x88FF2020);
                context.text(font, "!", slotX + 16, slotY + 1, 0xFFFF5555);
            }
        }
        context.pose().popMatrix();
    }

    private static void drawIndependentVanillaSlot(GuiGraphicsExtractor context, int x, int y) {
        Identifier hotbar = Identifier.withDefaultNamespace("hud/hotbar");
        context.blitSprite(RenderPipelines.GUI_TEXTURED, hotbar, 182, 22, 20, 0, x, y, 20, 22, 0xFFFFFFFF);
    }

    private static String roman(int level) {
        String[] values = {"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};
        return level > 0 && level < values.length ? values[level] : Integer.toString(level);
    }

    /** Sample effects for the editor, drawn exactly like the live panel. */
    public static void previewEffects(GuiGraphicsExtractor context, Font font, HudFabricConfig config) {
        List<EffectLine> lines = new ArrayList<>();
        var samples = List.of(net.minecraft.world.effect.MobEffects.HASTE, net.minecraft.world.effect.MobEffects.SPEED, net.minecraft.world.effect.MobEffects.STRENGTH);
        int[] ticks = {1680, 420, 160};
        for (int i = 0; i < ticks.length; i++) {
            var effect = samples.get(i);
            lines.add(new EffectLine(effect.value().getDisplayName().getString(), formatDuration(ticks[i]), 0xFF000000 | effect.value().getColor() & 0xFFFFFF, Hud.getMobEffectSprite(effect), ticks[i] / 1800.0f, ticks[i]));
        }
        renderEffectsPanel(context, font, config, lines);
    }

    /** Sample equipment for the editor, drawn exactly like the live panel. */
    public static void previewEquipment(GuiGraphicsExtractor context, Font font, HudFabricConfig config) {
        if (!HudUi.itemsReady()) {
            context.pose().pushMatrix();
            context.pose().translate(config.equipmentX, config.equipmentY);
            context.pose().scale(config.equipmentScale, config.equipmentScale);
            HudUi.panel(context, config.equipmentWidth, 96, config.equipmentRadius, config.equipmentBackground, HudUi.CYAN);
            context.pose().popMatrix();
            return;
        }
        List<ItemStack> stacks = new ArrayList<>();
        var items = List.of(Items.DIAMOND_SWORD, Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS);
        float[] used = {0.1f, 0.25f, 0.5f, 0.8f};
        for (int i = 0; i < used.length; i++) {
            ItemStack stack = new ItemStack(items.get(i));
            stack.setDamageValue(Math.round(stack.getMaxDamage() * used[i]));
            stacks.add(stack);
        }
        renderEquipmentPanel(context, font, config, stacks);
    }

    private static void renderEffectsPanel(GuiGraphicsExtractor context, Font textRenderer, HudFabricConfig config, List<EffectLine> lines) {
        int width = Math.max(110, config.effectsWidth);
        int rowHeight = config.effectsDurationBars ? 26 : 22;
        int height = 8 + lines.size() * rowHeight;
        context.pose().pushMatrix();
        context.pose().translate(config.effectsX, config.effectsY);
        context.pose().scale(config.effectsScale, config.effectsScale);
        HudUi.panel(context, width, height, config.effectsRadius, config.effectsBackground, HudUi.VIOLET);
        int y = 6;
        for (EffectLine line : lines) {
            HudUi.round(context, 7, y - 1, 20, 20, 3, 0x70000000);
            HudUi.outline(context, 7, y - 1, 20, 20, 3, HudUi.withAlpha(line.color, 0xA0));
            context.blitSprite(RenderPipelines.GUI_TEXTURED, line.icon, 8, y, 18, 18);
            context.text(textRenderer, trimToWidth(textRenderer, line.name, width - 39), 31, y + 1, config.effectsText);
            context.text(textRenderer, trimToWidth(textRenderer, line.duration, width - 39), 31, y + 11, line.ticks < 0 || line.ticks >= 600 ? HudUi.muted(config.effectsText) : line.ticks >= 200 ? HudUi.AMBER : HudUi.RED);
            if (config.effectsDurationBars) {
                int barWidth = Math.max(0, width - 38);
                HudUi.bar(context, 31, y + 21, barWidth, 3, line.progress, line.color);
            }
            y += rowHeight;
        }
        context.pose().popMatrix();
    }

    /** Wide enough for value and percent of every row, but never narrower than the configured width. */
    public static int equipmentPanelWidth(Font font, HudFabricConfig config, List<ItemStack> stacks) {
        return config.equipmentWidth;
    }

    private static void renderEquipmentPanel(GuiGraphicsExtractor context, Font textRenderer, HudFabricConfig config, List<ItemStack> stacks) {
        int width = equipmentPanelWidth(textRenderer, config, stacks);
        int rowHeight = 22;
        int height = 8 + stacks.size() * rowHeight;
        context.pose().pushMatrix();
        context.pose().translate(config.equipmentX, config.equipmentY);
        context.pose().scale(config.equipmentScale, config.equipmentScale);
        HudUi.panel(context, width, height, config.equipmentRadius, config.equipmentBackground, HudUi.CYAN);
        int y = 6;
        for (ItemStack stack : stacks) {
            HudUi.slot(context, 7, y - 1);
            context.item(stack, 8, y);
            int max = Math.max(1, stack.getMaxDamage());
            int left = Math.max(0, max - stack.getDamageValue());
            float fraction = left / (float) max;
            int barW = width - 38;
            String percent = Math.round(fraction * 100) + "%";
            context.text(textRenderer, trimToWidth(textRenderer, left + "/" + max, width - 46 - textRenderer.width(percent)), 30, y + 1, config.equipmentText);
            context.text(textRenderer, percent, width - 8 - textRenderer.width(percent), y + 1, durabilityColor(fraction));
            HudUi.bar(context, 30, y + 12, barW, 4, fraction, durabilityColor(fraction));
            y += rowHeight;
        }
        context.pose().popMatrix();
    }

    public static void renderTextPanel(GuiGraphicsExtractor context, Font textRenderer, int x, int y, float scale, int preferredWidth, int radius, int background, int textColor, List<String> lines) {
        if (lines.isEmpty()) {
            return;
        }
        int width = Math.max(76, preferredWidth);
        int height = 8 + lines.size() * 11;
        context.pose().pushMatrix();
        context.pose().translate(x, y);
        context.pose().scale(scale, scale);
        HudUi.panel(context, width, height, radius, background, HudUi.CYAN);
        int lineY = 5;
        for (String line : lines) {
            line = trimToWidth(textRenderer, line, width - 16);
            int colon = line.indexOf(':');
            if (colon > 0) {
                String label = line.substring(0, colon);
                int labelColor = label.equals("X") ? 0xFFFF7B7B : label.equals("Y") ? 0xFF7BE38B : label.equals("Z") ? 0xFF7BB4FF : HudUi.muted(textColor);
                context.text(textRenderer, label, 8, lineY, labelColor);
                context.text(textRenderer, line.substring(colon + 1).strip(), 8 + textRenderer.width(label) + 5, lineY, textColor);
            } else context.text(textRenderer, line, 8, lineY, textColor);
            lineY += 11;
        }
        context.pose().popMatrix();
    }

    private static int durabilityColor(float fraction) {
        if (fraction > 0.65f) {
            return HudUi.GREEN;
        }
        if (fraction > 0.3f) {
            return HudUi.AMBER;
        }
        return HudUi.RED;
    }

    private record BoardRow(Component name, Component score) { }

    private static List<BoardRow> boardRows(Minecraft client, HudFabricConfig config) {
        List<BoardRow> rows = new ArrayList<>();
        if (client.level == null) return rows;
        Scoreboard scoreboard = client.level.getScoreboard();
        Objective objective = scoreboard.getDisplayObjective(DisplaySlot.SIDEBAR);
        if (objective == null) return rows;
        var format = objective.numberFormatOrDefault(net.minecraft.network.chat.numbers.StyledFormat.SIDEBAR_DEFAULT);
        List<PlayerScoreEntry> entries = new ArrayList<>(scoreboard.listPlayerScores(objective));
        entries.removeIf(PlayerScoreEntry::isHidden);
        entries.sort(Comparator.comparingInt(PlayerScoreEntry::value).reversed().thenComparing(PlayerScoreEntry::owner, String.CASE_INSENSITIVE_ORDER));
        for (int i = 0; i < Math.min(config.scoreboardMaxRows, entries.size()); i++) {
            PlayerScoreEntry entry = entries.get(i);
            Component name = entry.display() == null ? PlayerTeam.formatNameForTeam(scoreboard.getPlayersTeam(entry.owner()), Component.literal(entry.owner())) : entry.display();
            rows.add(new BoardRow(name, entry.formatValue(format)));
        }
        return rows;
    }

    private static Component boardTitle(Minecraft client) {
        Objective objective = client.level == null ? null : client.level.getScoreboard().getDisplayObjective(DisplaySlot.SIDEBAR);
        return objective == null ? Component.empty() : cleanScoreboardTitle(objective.getDisplayName());
    }

    /** Unscaled width and height; 0,0 when the server shows no sidebar. */
    public static int[] scoreboardSize(Minecraft client, HudFabricConfig config, int guiWidth) {
        List<BoardRow> rows = boardRows(client, config);
        if (rows.isEmpty()) return new int[] {0, 0};
        Font font = client.font;
        int available = Math.max(1, (int) Math.floor(guiWidth / Math.max(0.5f, config.scoreboardScale)));
        int preferred = config.scoreboardWidth;
        if (config.scoreboardAutoWidth) {
            preferred = Math.max(preferred, font.width(boardTitle(client)) + 20);
            for (BoardRow row : rows) preferred = Math.max(preferred, font.width(row.name()) + font.width(row.score()) + 30);
        }
        return new int[] {Math.min(available, preferred), 22 + rows.size() * 11};
    }

    public static void renderBoardAt(GuiGraphicsExtractor context, Minecraft client, HudFabricConfig config) { renderScoreboard(context, client, config); }

    private static void renderScoreboard(GuiGraphicsExtractor context, Minecraft client, HudFabricConfig config) {
        List<BoardRow> rows = boardRows(client, config);
        if (rows.isEmpty()) return;
        Font font = client.font;
        int[] size = scoreboardSize(client, config, context.guiWidth());
        int width = size[0], height = size[1];
        context.pose().pushMatrix();
        float scale = Math.max(0.5f, Math.min(2.5f, config.scoreboardScale));
        int maxX = Math.max(0, context.guiWidth() - (int) Math.ceil(width * scale));
        int maxY = Math.max(0, context.guiHeight() - (int) Math.ceil(height * scale));
        context.pose().translate(Math.max(0, Math.min(config.scoreboardX, maxX)), Math.max(0, Math.min(config.scoreboardY, maxY)));
        context.pose().scale(scale, scale);
        drawBoard(context, config, width, height);
        Component title = trimComponentToWidth(font, boardTitle(client), width - 16);
        context.text(font, title, (width - font.width(title)) / 2, 5, config.scoreboardTitle);
        int y = 20;
        for (BoardRow row : rows) {
            Component score = trimComponentToWidth(font, row.score(), Math.max(1, width / 2 - 8));
            int scoreW = font.width(score);
            if (scoreW > 0) context.text(font, score, width - 8 - scoreW, y, config.scoreboardText);
            int nameSpace = Math.max(0, width - 16 - scoreW - 8);
            Component name = config.scoreboardServerColors ? row.name() : withoutTextColors(row.name());
            if (nameSpace > 0) context.text(font, trimComponentToWidth(font, name, nameSpace), 8, y, config.scoreboardText);
            y += 11;
        }
        context.pose().popMatrix();
    }

    public static void drawBoard(GuiGraphicsExtractor context, HudFabricConfig config, int width, int height) {
        HudUi.panel(context, width, height, config.scoreboardRadius, config.scoreboardBackground, 0);
        if (config.scoreboardBackground >>> 24 == 0) return;
        int pad = Math.max(1, config.scoreboardRadius);
        context.fill(pad, 1, width - pad, 16, 0x24000000);
        context.fill(8, 16, width - 8, 17, HudUi.withAlpha(config.scoreboardAccent, 0x90));
    }

    private static Component cleanScoreboardTitle(Component original) {
        String originalText = original.getString();
        String cleaned = originalText.codePoints()
                .filter(cp -> cp != 0xFFFD)
                .collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append).toString()
                .stripTrailing();
        if (cleaned.equals(originalText)) return original;
        net.minecraft.network.chat.MutableComponent result = Component.empty();
        int[] written = {0};
        original.visit((style, segment) -> {
            String filtered = segment.codePoints()
                    .filter(cp -> cp != 0xFFFD)
                    .collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append).toString();
            int count = Math.min(filtered.length(), cleaned.length() - written[0]);
            if (count > 0) {
                result.append(Component.literal(filtered.substring(0, count)).withStyle(style));
                written[0] += count;
            }
            return java.util.Optional.<Void>empty();
        }, net.minecraft.network.chat.Style.EMPTY);
        return result;
    }

    private static Component withoutTextColors(Component original) {
        net.minecraft.network.chat.MutableComponent result = Component.empty();
        original.visit((style, segment) -> {
            if (!segment.isEmpty()) result.append(Component.literal(segment).withStyle(style.withColor((net.minecraft.network.chat.TextColor) null)));
            return java.util.Optional.<Void>empty();
        }, net.minecraft.network.chat.Style.EMPTY);
        return result;
    }

    private static Component trimComponentToWidth(Font font, Component value, int maxWidth) {
        if (font.width(value) <= maxWidth) return value;
        net.minecraft.network.chat.MutableComponent result = Component.empty();
        if (maxWidth <= 0) return Component.empty();
        int[] remaining = {maxWidth};
        value.visit((style, segment) -> {
            if (remaining[0] <= 0) return java.util.Optional.empty();
            String part = font.width(segment) <= remaining[0] ? segment : trimToWidth(font, segment, remaining[0]);
            if (!part.isEmpty()) { result.append(Component.literal(part).withStyle(style)); remaining[0] -= font.width(part); }
            return java.util.Optional.<Void>empty();
        }, net.minecraft.network.chat.Style.EMPTY);
        return result;
    }

    public static void drawCrosshairPreview(GuiGraphicsExtractor context, HudFabricConfig config, int x, int y) { renderCrosshair(context, config, x * 2, y * 2); }

    private static void renderCrosshair(GuiGraphicsExtractor context, HudFabricConfig config, int width, int height) {
        if (config.crosshairMode == HudFabricConfig.CROSSHAIR_PIXELS) {
            int cell = Math.max(1, config.crosshairSize / 4);
            int left = width / 2 - 8 * cell, top = height / 2 - 8 * cell;
            for (int y = 0; y < 17; y++) for (int x = 0; x < 17; x++) {
                int color = config.crosshairPixel(x, y); if ((color >>> 24) == 0) continue;
                int x0 = left + x * cell, y0 = top + y * cell;
                if (config.crosshairOutline) context.fill(x0 - config.crosshairOutlineThickness, y0 - config.crosshairOutlineThickness, x0 + cell + config.crosshairOutlineThickness, y0 + cell + config.crosshairOutlineThickness, config.crosshairOutlineColor);
                context.fill(x0, y0, x0 + cell, y0 + cell, color);
            }
            return;
        }
        if (config.crosshairOutline && config.crosshairMode != HudFabricConfig.CROSSHAIR_VANILLA) {
            drawCrosshair(context, config, width / 2, height / 2,
                    config.crosshairThickness + config.crosshairOutlineThickness * 2,
                    config.crosshairOutlineColor);
        }
        drawCrosshair(context, config, width / 2, height / 2, config.crosshairThickness, config.crosshairColor);
    }

    private static void drawCrosshair(GuiGraphicsExtractor context, HudFabricConfig config, int centerX, int centerY, int thickness, int color) {
        int size = config.crosshairSize;
        int gap = config.crosshairGap;

        if (config.crosshairMode == HudFabricConfig.CROSSHAIR_DOT) {
            drawCenteredRect(context, centerX, centerY, Math.max(thickness, 2), Math.max(thickness, 2), color);
            return;
        }
        if (config.crosshairMode == HudFabricConfig.CROSSHAIR_CIRCLE) {
            int r = Math.max(3, size + gap);
            int inner = Math.max(0, r - thickness);
            for (int x = -r; x <= r; x++) for (int y = -r; y <= r; y++) {
                int distance = x * x + y * y;
                if (distance <= r * r && distance >= inner * inner) context.fill(centerX + x, centerY + y, centerX + x + 1, centerY + y + 1, color);
            }
            return;
        }

        int half = thickness / 2;
        context.fill(centerX - gap - size, centerY - half, centerX - gap, centerY - half + thickness, color);
        context.fill(centerX + gap + 1, centerY - half, centerX + gap + size + 1, centerY - half + thickness, color);
        context.fill(centerX - half, centerY - gap - size, centerX - half + thickness, centerY - gap, color);
        context.fill(centerX - half, centerY + gap + 1, centerX - half + thickness, centerY + gap + size + 1, color);
        if (config.crosshairDot) {
            drawCenteredRect(context, centerX, centerY, thickness, thickness, color);
        }
    }

    private static void drawCenteredRect(GuiGraphicsExtractor context, int centerX, int centerY, int width, int height, int color) {
        int left = centerX - width / 2;
        int top = centerY - height / 2;
        context.fill(left, top, left + width, top + height, color);
    }

    private static String trimToWidth(Font textRenderer, String value, int maxWidth) {
        if (textRenderer.width(value) <= maxWidth) {
            return value;
        }
        return textRenderer.plainSubstrByWidth(value, Math.max(8, maxWidth - textRenderer.width("..."))) + "...";
    }

    private static String cleanName(String value) {
        String[] words = value.replace('_', ' ').split(" ");
        StringBuilder builder = new StringBuilder();
        for (String word : words) {
            if (word.isEmpty()) {
                continue;
            }
            if (!builder.isEmpty()) {
                builder.append(' ');
            }
            builder.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return builder.isEmpty() ? value : builder.toString();
    }

    private static String resourcePath(String key) {
        int slash = key.lastIndexOf('/');
        int colon = key.lastIndexOf(':');
        int start = Math.max(slash, colon) + 1;
        return start > 0 && start < key.length() ? key.substring(start) : key;
    }

    private static String formatDuration(int ticks) {
        if (ticks < 0) return "∞";
        long seconds = ticks / 20L;
        long days = seconds / 86400L, hours = seconds % 86400L / 3600L, minutes = seconds % 3600L / 60L, secs = seconds % 60L;
        if (days > 0) return String.format(java.util.Locale.ROOT, "%dd %02d:%02d:%02d", days, hours, minutes, secs);
        if (hours > 0) return String.format(java.util.Locale.ROOT, "%d:%02d:%02d", hours, minutes, secs);
        return String.format(java.util.Locale.ROOT, "%d:%02d", minutes, secs);
    }

    private record EffectLine(String name, String duration, int color, Identifier icon, float progress, int ticks) {
    }

    private static float durationProgress(String key, int duration) {
        if (duration < 0) return 0.0f;
        EffectDurationState state = EFFECT_DURATIONS.get(key);
        if (state == null || duration > state.lastDuration + 1) {
            state = new EffectDurationState(duration, duration);
            EFFECT_DURATIONS.put(key, state);
        }
        state.lastDuration = duration;
        return Math.max(0.0f, Math.min(1.0f, duration / (float) Math.max(1, state.totalDuration)));
    }

    private static final class EffectDurationState {
        private final int totalDuration;
        private int lastDuration;
        private EffectDurationState(int totalDuration, int lastDuration) { this.totalDuration = totalDuration; this.lastDuration = lastDuration; }
    }


}
