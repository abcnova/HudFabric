package dev.nova.hudfabric.mixin;

import dev.nova.hudfabric.HudFabricClient;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.network.ServerInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ConnectScreen.class)
public abstract class ConnectScreenMixin {
    @ModifyVariable(method = "connect", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private static ServerInfo hudfabric$captureTarget(ServerInfo server) {
        HudFabricClient.captureServer(server);
        return server;
    }
}
