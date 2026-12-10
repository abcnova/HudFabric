package dev.nova.hudfabric.render;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Drawing calls that differ between Minecraft versions. */
public final class Draw {
    private Draw() {
    }

    public static void pushMatrix(DrawContext context) { context.getMatrices().push(); }
    public static void popMatrix(DrawContext context) { context.getMatrices().pop(); }
    public static void translate(DrawContext context, float x, float y) { context.getMatrices().translate(x, y, 0); }
    public static void scale(DrawContext context, float x, float y) { context.getMatrices().scale(x, y, 1); }

    public static void text(DrawContext context, TextRenderer font, String text, int x, int y, int color) { context.drawText(font, text, x, y, color, true); }
    public static void text(DrawContext context, TextRenderer font, Text text, int x, int y, int color) { context.drawText(font, text, x, y, color, true); }
    public static void text(DrawContext context, TextRenderer font, String text, int x, int y, int color, boolean shadow) { context.drawText(font, text, x, y, color, shadow); }
    public static void text(DrawContext context, TextRenderer font, Text text, int x, int y, int color, boolean shadow) { context.drawText(font, text, x, y, color, shadow); }
    public static void text(DrawContext context, TextRenderer font, net.minecraft.text.OrderedText text, int x, int y, int color) { context.drawText(font, text, x, y, color, true); }

    public static void sprite(DrawContext context, Identifier sprite, int x, int y, int width, int height) { context.drawGuiTexture(net.minecraft.client.render.RenderLayer::getGuiTextured, sprite, x, y, width, height); }
    public static void region(DrawContext context, Identifier sprite, int u, int v, int x, int y, int width, int height) { context.drawGuiTexture(net.minecraft.client.render.RenderLayer::getGuiTextured, sprite, 182, 22, u, v, x, y, width, height); }

    /** Whole square texture, scaled to the given size. */
    public static void texture(DrawContext context, Identifier texture, int x, int y, int width, int height, int size) {
        context.drawTexture(net.minecraft.client.render.RenderLayer::getGuiTextured, texture, x, y, 0.0f, 0.0f, width, height, size, size, size, size);
    }

    public static void effect(DrawContext context, net.minecraft.registry.entry.RegistryEntry<net.minecraft.entity.effect.StatusEffect> effect, int x, int y, int size) {
        context.drawSpriteStretched(net.minecraft.client.render.RenderLayer::getGuiTextured, MinecraftClient.getInstance().getStatusEffectSpriteManager().getSprite(effect), x, y, size, size);
    }
}
