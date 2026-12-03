package dev.nova.hudfabric.render;

import dev.nova.hudfabric.config.HudFabricConfig;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Local-only image reference overlay; textures are decoded once and cached on the render thread. */
public final class ReferenceImageOverlay {
    private static final Identifier ID = Identifier.of("hudfabric", "reference_image");
    private static NativeImageBackedTexture texture;
    private static long loadedStamp = Long.MIN_VALUE;
    private static int imageWidth, imageHeight;
    private ReferenceImageOverlay() { }

    public static void render(net.minecraft.client.gui.DrawContext context, HudFabricConfig config) {
        if (!config.referenceImageEnabled) return;
        Path file = FabricLoader.getInstance().getConfigDir().resolve("hudfabric/reference-image.png");
        if (!Files.isRegularFile(file)) { release(); return; }
        try {
            long stamp = Files.getLastModifiedTime(file).toMillis();
            if (texture == null || stamp != loadedStamp) load(file, stamp);
            if (texture == null || imageWidth < 1 || imageHeight < 1) return;
            int drawWidth = Math.max(1, config.referenceImageWidth);
            int drawHeight = Math.max(1, Math.round(drawWidth * imageHeight / (float) imageWidth));
            if (drawHeight > 480) { drawHeight = 480; drawWidth = Math.max(1, Math.round(drawHeight * imageWidth / (float) imageHeight)); }
            int x = Math.max(0, Math.min(config.referenceImageX, context.getScaledWindowWidth() - drawWidth));
            int y = Math.max(0, Math.min(config.referenceImageY, context.getScaledWindowHeight() - drawHeight));
            context.drawTexture(net.minecraft.client.render.RenderLayer::getGuiTextured, ID, x, y, 0.0f, 0.0f, drawWidth, drawHeight, imageWidth, imageHeight);
        } catch (Exception ignored) {
            // A missing or externally replaced file must not interrupt HUD rendering.
        }
    }

    private static void load(Path file, long stamp) throws IOException {
        release();
        net.minecraft.client.texture.TextureManager manager = MinecraftClient.getInstance().getTextureManager();
        net.minecraft.client.texture.NativeImage pixels = net.minecraft.client.texture.NativeImage.read(Files.readAllBytes(file));
        imageWidth = pixels.getWidth(); imageHeight = pixels.getHeight();
        texture = createTexture(pixels);
        manager.registerTexture(ID, texture);
        loadedStamp = stamp;
    }

    private static NativeImageBackedTexture createTexture(net.minecraft.client.texture.NativeImage pixels) throws IOException {
        try {
            return NativeImageBackedTexture.class.getConstructor(net.minecraft.client.texture.NativeImage.class).newInstance(pixels);
        } catch (NoSuchMethodException missingLegacyConstructor) {
            try {
                return NativeImageBackedTexture.class.getConstructor(java.util.function.Supplier.class, net.minecraft.client.texture.NativeImage.class)
                        .newInstance((java.util.function.Supplier<String>) () -> "HudFabric reference image", pixels);
            } catch (ReflectiveOperationException exception) {
                throw new IOException("Could not create the reference image texture.", exception);
            }
        } catch (ReflectiveOperationException exception) {
            throw new IOException("Could not create the reference image texture.", exception);
        }
    }
    private static void release() {
        if (texture == null) return;
        MinecraftClient.getInstance().getTextureManager().destroyTexture(ID);
        texture = null; loadedStamp = Long.MIN_VALUE; imageWidth = imageHeight = 0;
    }
}