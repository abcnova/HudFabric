package dev.nova.hudfabric.mixin;

import dev.nova.hudfabric.HudFabricClient;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Before 1.21.2 the outline color is passed as four separate numbers. */
@Mixin(WorldRenderer.class)
public abstract class WorldRendererMixin {
    @Unique
    private static final String HUDFABRIC_TARGET = "Lnet/minecraft/client/render/WorldRenderer;drawCuboidShapeOutline(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;Lnet/minecraft/util/shape/VoxelShape;DDDFFFF)V";

    @ModifyArg(method = "drawBlockOutline", at = @At(value = "INVOKE", target = HUDFABRIC_TARGET), index = 6)
    private float hudfabric$outlineRed(float value) {
        return HudFabricClient.config != null && HudFabricClient.config.customBlockOutline ? (HudFabricClient.config.blockOutlineColor >>> 16 & 255) / 255.0f : value;
    }

    @ModifyArg(method = "drawBlockOutline", at = @At(value = "INVOKE", target = HUDFABRIC_TARGET), index = 7)
    private float hudfabric$outlineGreen(float value) {
        return HudFabricClient.config != null && HudFabricClient.config.customBlockOutline ? (HudFabricClient.config.blockOutlineColor >>> 8 & 255) / 255.0f : value;
    }

    @ModifyArg(method = "drawBlockOutline", at = @At(value = "INVOKE", target = HUDFABRIC_TARGET), index = 8)
    private float hudfabric$outlineBlue(float value) {
        return HudFabricClient.config != null && HudFabricClient.config.customBlockOutline ? (HudFabricClient.config.blockOutlineColor >>> 0 & 255) / 255.0f : value;
    }

    @ModifyArg(method = "drawBlockOutline", at = @At(value = "INVOKE", target = HUDFABRIC_TARGET), index = 9)
    private float hudfabric$outlineAlpha(float value) {
        return HudFabricClient.config != null && HudFabricClient.config.customBlockOutline ? (HudFabricClient.config.blockOutlineColor >>> 24 & 255) / 255.0f : value;
    }
}
