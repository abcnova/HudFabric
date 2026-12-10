package dev.nova.hudfabric.render;

import dev.nova.hudfabric.config.HudFabricConfig;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureContents;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.client.renderer.texture.TextureProvider;
import net.minecraft.resources.Identifier;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Local-only image reference overlay; textures are decoded once and cached on the render thread. */
public final class ReferenceImageOverlay {
    private static final Identifier ID = Identifier.fromNamespaceAndPath("hudfabric", "reference_image");
    private static boolean textureRegistered;
    private static long loadedStamp = Long.MIN_VALUE;
    private static int imageWidth, imageHeight;
    private ReferenceImageOverlay() { }

    public static void render(net.minecraft.client.gui.GuiGraphicsExtractor context, HudFabricConfig config) {
        if (!config.referenceImageEnabled) return;
        Path file = FabricLoader.getInstance().getConfigDir().resolve("hudfabric/reference-image.png");
        if (!Files.isRegularFile(file)) { release(); return; }
        try {
            long stamp = Files.getLastModifiedTime(file).toMillis();
            if (!textureRegistered || stamp != loadedStamp) load(file, stamp);
            if (!textureRegistered || imageWidth < 1 || imageHeight < 1) return;
            int drawWidth = Math.max(1, config.referenceImageWidth);
            int drawHeight = Math.max(1, Math.round(drawWidth * imageHeight / (float) imageWidth));
            if (drawHeight > 480) { drawHeight = 480; drawWidth = Math.max(1, Math.round(drawHeight * imageWidth / (float) imageHeight)); }
            int x = Math.max(0, Math.min(config.referenceImageX, context.guiWidth() - drawWidth));
            int y = Math.max(0, Math.min(config.referenceImageY, context.guiHeight() - drawHeight));
            context.blit(net.minecraft.client.gui.GuiPipeline.TEXTURED, ID, x, y, 0, 0, drawWidth, drawHeight, imageWidth, imageHeight, imageWidth, imageHeight);
        } catch (Exception ignored) {
            // A missing or externally replaced file must not interrupt HUD rendering.
        }
    }

    private static void load(Path file, long stamp) throws IOException {
        release();
        net.minecraft.client.renderer.texture.TextureManager manager = Minecraft.getInstance().getTextureManager();
        com.mojang.blaze3d.platform.NativeImage pixels = com.mojang.blaze3d.platform.NativeImage.read(Files.readAllBytes(file));
        imageWidth = pixels.getWidth(); imageHeight = pixels.getHeight();
        manager.registerProvider(ID, new TextureProvider<TextureContents, TextureResources>() {
            @Override public TextureContents prepareState(net.minecraft.server.packs.resources.ResourceManager resources, Identifier id) { return new TextureContents(pixels, null); }
            @Override public TextureContents missingState() { return TextureContents.createMissing(); }
            @Override public TextureResources createTexture(TextureContents contents, Identifier id) { return TextureResources.from2dImage(() -> "HudFabric reference image", contents.image()); }
            @Override public void dumpContents(Identifier id, Path path, TextureResources handle) { }
            @Override public void releaseTexture(TextureResources handle) { handle.close(); }
        });
        textureRegistered = true;
        loadedStamp = stamp;
    }

    private static void release() {
        if (!textureRegistered) return;
        Minecraft.getInstance().getTextureManager().release(ID);
        textureRegistered = false; loadedStamp = Long.MIN_VALUE; imageWidth = imageHeight = 0;
    }
}
