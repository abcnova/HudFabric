package dev.nova.hudfabric.gui;

import dev.nova.hudfabric.render.Draw;
import dev.nova.hudfabric.render.HudUi;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/** ButtonWidget in the HudFabric look for the smaller screens. */
final class FlatButton extends ButtonWidget {
    private enum Look { NORMAL, PRIMARY, DANGER }

    private Look look = Look.NORMAL;
    private boolean selected;
    private Boolean toggle;
    private Item icon;
    private String subtitle;
    private int subtitleColor;

    private FlatButton(int x, int y, int width, int height, net.minecraft.text.Text message, PressAction onPress) {
        super(x, y, width, height, message, onPress, DEFAULT_NARRATION_SUPPLIER);
    }

    static FlatBuilder flat(net.minecraft.text.Text message, PressAction onPress) { return new FlatBuilder(message, onPress); }

    FlatButton primary() { look = Look.PRIMARY; return this; }
    FlatButton danger() { look = Look.DANGER; return this; }
    FlatButton selected(boolean value) { selected = value; return this; }
    FlatButton toggle(boolean value) { toggle = value; return this; }
    FlatButton icon(Item value) { icon = value; return this; }
    FlatButton card(String text, int color) { subtitle = text; subtitleColor = color; return this; }

    @Override
    protected void renderWidget(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        boolean hot = active && (isHovered() || isFocused());
        int x = getX(), y = getY(), w = getWidth(), h = getHeight();
        boolean primary = look == Look.PRIMARY && active;
        int background = primary ? hot ? 0xFF8CECFF : HudUi.CYAN : look == Look.DANGER ? hot ? 0xFF5C3941 : 0xFF392733 : selected || hot ? 0xFF273449 : 0xFF1B2432;
        int edge = primary ? hot ? 0xFFFFFFFF : HudUi.CYAN : look == Look.DANGER ? 0xFFB77888 : selected || hot ? HudUi.CYAN : 0xFF2B3749;
        HudUi.round(context, x, y, w, h, 4, background);
        HudUi.outline(context, x, y, w, h, 4, edge);
        if (selected && (icon != null || subtitle != null)) context.fill(x + 1, y + 4, x + 3, y + h - 4, HudUi.CYAN);
        TextRenderer textRenderer = MinecraftClient.getInstance().textRenderer;
        anyCut = false;
        int color = !active ? 0xFF6C7A8C : primary ? 0xFF0B1420 : 0xFFF2F8FA, textY = y + (h - 8) / 2;
        if (toggle != null) {
            Draw.text(context, textRenderer, fit(textRenderer, getMessage().getString(), w - 42), x + 8, textY, color);
            HudUi.toggle(context, x + w - 29, y + (h - 12) / 2, toggle);
        } else if (subtitle != null) {
            Draw.text(context, textRenderer, fit(textRenderer, getMessage().getString(), w - 16), x + 8, y + h / 2 - 10, color);
            Draw.text(context, textRenderer, plainFit(textRenderer, subtitle, w - 16), x + 8, y + h / 2 + 2, subtitleColor);
        } else if (icon != null) {
            boolean draw = HudUi.itemsReady() && h >= 16;
            if (draw) context.drawItemWithoutEntity(new ItemStack(icon), x + 7, y + (h - 16) / 2);
            Draw.text(context, textRenderer, fit(textRenderer, getMessage().getString(), w - (draw ? 34 : 14)), x + (draw ? 28 : 8), textY, color);
        } else {
            String label = fit(textRenderer, getMessage().getString(), w - 8);
            Draw.text(context, textRenderer, label, x + (w - textRenderer.getWidth(label)) / 2, textY, color, !primary);
        }
    }

    private boolean autoTip;

    /** Shortens a label that does not fit and shows the full text as a tooltip instead. */
    private String fit(TextRenderer textRenderer, String label, int available) {
        int width = Math.max(8, available);
        boolean cut = textRenderer.getWidth(label) > width;
        if (cut && !autoTip) { setTooltip(net.minecraft.client.gui.tooltip.Tooltip.of(net.minecraft.text.Text.literal(label))); autoTip = true; }
        else if (!cut && autoTip && !anyCut) { setTooltip(null); autoTip = false; }
        anyCut |= cut;
        return cut ? textRenderer.trimToWidth(label, Math.max(4, width - textRenderer.getWidth("…"))) + "…" : label;
    }

    private boolean anyCut;

    private static String plainFit(TextRenderer textRenderer, String label, int available) {
        int width = Math.max(8, available);
        return textRenderer.getWidth(label) > width ? textRenderer.trimToWidth(label, Math.max(4, width - textRenderer.getWidth("…"))) + "…" : label;
    }

    static final class FlatBuilder {
        private final net.minecraft.text.Text message;
        private final PressAction onPress;
        private int x, y, width = 150, height = 20;

        private FlatBuilder(net.minecraft.text.Text message, PressAction onPress) {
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
