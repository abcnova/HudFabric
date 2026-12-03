package dev.nova.hudfabric.mixin;

import dev.nova.hudfabric.HudFabricClient;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.multiplayer.ServerData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ConnectScreen.class)
public abstract class ConnectScreenMixin {
    @ModifyVariable(method = "startConnecting", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private static ServerData hudfabric$captureTarget(ServerData server) {
        HudFabricClient.captureServer(server);
        return server;
    }
}
