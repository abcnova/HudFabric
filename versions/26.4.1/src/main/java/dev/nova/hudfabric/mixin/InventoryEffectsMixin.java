package dev.nova.hudfabric.mixin;

import dev.nova.hudfabric.HudFabricClient;
import net.minecraft.world.effect.MobEffectInstance;
import java.util.Collection;
import java.util.List;
import net.minecraft.client.gui.screens.inventory.EffectsInInventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;


@Mixin(EffectsInInventory.class)
public abstract class InventoryEffectsMixin {
    @ModifyVariable(method = "extractRenderState", at = @At(value = "STORE"), ordinal = 0)
    private Collection<MobEffectInstance> hudfabric$hideInventoryEffects(Collection<MobEffectInstance> effects) {
        if (HudFabricClient.config != null && HudFabricClient.config.effectsEnabled && HudFabricClient.config.hideVanillaEffects) {
            return List.of();
        }
        return effects;
    }
}
