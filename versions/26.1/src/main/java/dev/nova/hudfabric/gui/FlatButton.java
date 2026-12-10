package dev.nova.hudfabric.gui;

import dev.nova.hudfabric.render.HudUi;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Button in the HudFabric look for the smaller screens. */
final class FlatButton extends Button {
    private enum Look { NORMAL, PRIMARY, DANGER }

    private Look look = Look.NORMAL;
    private boolean selected;
    private Boolean toggle;
    private Item icon;
    private String subtitle;
    private int subtitleColor;

    private FlatButton(int x, int y, int width, int height, Component message, OnPress onPress) {
        super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
    }

    static FlatBuilder flat(Component message, OnPress onPress) { return new FlatBuilder(message, onPress); }

    FlatButton primary() { look = Look.PRIMARY; return this; }
    FlatButton danger() { look = Look.DANGER; return this; }
    FlatButton selected(boolean value) { selected = value; return this; }
    FlatButton toggle(boolean value) { toggle = value; return this; }
    FlatButton icon(Item value) { icon = value; return this; }
    FlatButton card(String text, int color) { subtitle = text; subtitleColor = color; return this; }

    @Override
    protected void extractContents(GuiGraphicsExtractor context, int mouseX, int mouseY, float deltaTicks) {
        boolean hot = active && (isHovered() || isFocused());
        int x = getX(), y = getY(), w = getWidth(), h = getHeight();
        boolean primary = look == Look.PRIMARY && active;
        int background = primary ? hot ? 0xFF8CECFF : HudUi.CYAN : look == Look.DANGER ? hot ? 0xFF5C3941 : 0xFF392733 : selected || hot ? 0xFF273449 : 0xFF1B2432;
        int edge = primary ? hot ? 0xFFFFFFFF : HudUi.CYAN : look == Look.DANGER ? 0xFFB77888 : selected || hot ? HudUi.CYAN : 0xFF2B3749;
        HudUi.round(context, x, y, w, h, 4, background);
        HudUi.outline(context, x, y, w, h, 4, edge);
        if (selected && (icon != null || subtitle != null)) context.fill(x + 1, y + 4, x + 3, y + h - 4, HudUi.CYAN);
        Font font = Minecraft.getInstance().font;
        anyCut = false;
        int color = !active ? 0xFF6C7A8C : primary ? 0xFF0B1420 : 0xFFF2F8FA, textY = y + (h - 8) / 2;
        if (toggle != null) {
            context.text(font, fit(font, getMessage().getString(), w - 42), x + 8, textY, color);
            HudUi.toggle(context, x + w - 29, y + (h - 12) / 2, toggle);
        } else if (subtitle != null) {
            context.text(font, fit(font, getMessage().getString(), w - 16), x + 8, y + h / 2 - 10, color);
            context.text(font, plainFit(font, subtitle, w - 16), x + 8, y + h / 2 + 2, subtitleColor);
        } else if (icon != null) {
            boolean draw = HudUi.itemsReady() && h >= 16;
            if (draw) context.fakeItem(new ItemStack(icon), x + 7, y + (h - 16) / 2);
            context.text(font, fit(font, getMessage().getString(), w - (draw ? 34 : 14)), x + (draw ? 28 : 8), textY, color);
        } else {
            String label = fit(font, getMessage().getString(), w - 8);
            context.text(font, label, x + (w - font.width(label)) / 2, textY, color, !primary);
        }
    }

    private boolean autoTip;

    /** Shortens a label that does not fit and shows the full text as a tooltip instead. */
    private String fit(Font font, String label, int available) {
        int width = Math.max(8, available);
        boolean cut = font.width(label) > width;
        if (cut && !autoTip) { setTooltip(net.minecraft.client.gui.components.Tooltip.create(net.minecraft.network.chat.Component.literal(label))); autoTip = true; }
        else if (!cut && autoTip && !anyCut) { setTooltip(null); autoTip = false; }
        anyCut |= cut;
        return cut ? font.plainSubstrByWidth(label, Math.max(4, width - font.width("…"))) + "…" : label;
    }

    private boolean anyCut;

    private static String plainFit(Font font, String label, int available) {
        int width = Math.max(8, available);
        return font.width(label) > width ? font.plainSubstrByWidth(label, Math.max(4, width - font.width("…"))) + "…" : label;
    }

    static final class FlatBuilder {
        private final Component message;
        private final OnPress onPress;
        private int x, y, width = 150, height = 20;

        private FlatBuilder(Component message, OnPress onPress) {
            this.message = message;
            this.onPress = onPress;
        }

        FlatBuilder bounds(int x, int y, int width, int height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            return this;
        }

        FlatButton build() { return new FlatButton(x, y, width, height, message, onPress); }
    }
}
