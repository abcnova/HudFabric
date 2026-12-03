package dev.nova.hudfabric.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Treat intentionally unbound mappings as released when Minecraft re-syncs keys after mouse grab. */
@Mixin(KeyMapping.class)
public abstract class KeyMappingMixin {
    @Redirect(method = "setAll", at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/platform/InputConstants;isKeyDown(Lcom/mojang/blaze3d/platform/Window;I)Z"))
    private static boolean hudfabric$ignoreUnknownKey(com.mojang.blaze3d.platform.Window window, int key) {
        return key >= 0 && InputConstants.isKeyDown(window, key);
    }
}
