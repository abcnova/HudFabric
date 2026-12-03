package dev.nova.hudfabric.test;

import dev.nova.hudfabric.HudFabricClient;
import dev.nova.hudfabric.gui.HudFabricConfigScreen;
import dev.nova.hudfabric.gui.HudFabricProfilesScreen;
import dev.nova.hudfabric.config.HudFabricModuleProfiles;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.KeyMapping;

@SuppressWarnings("UnstableApiUsage")
public final class HudEditorClientTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        context.runOnClient(client -> {
            HudFabricClient.config.statsEnabled = true;
            HudFabricClient.config.statsX = 20;
            HudFabricClient.config.statsY = 60;
        });
        context.setScreen(() -> new HudFabricConfigScreen(null));
        context.waitForScreen(HudFabricConfigScreen.class);

        double scale = context.computeOnClient(client -> client.getWindow().getGuiScale());
        context.getInput().setCursorPos(30 * scale, 70 * scale);
        context.getInput().holdMouse(InputConstants.MOUSE_BUTTON_LEFT);
        context.getInput().moveCursor(45 * scale, 30 * scale);
        context.waitTick();
        context.getInput().releaseMouse(InputConstants.MOUSE_BUTTON_LEFT);

        int[] position = context.computeOnClient(client -> new int[]{HudFabricClient.config.statsX, HudFabricClient.config.statsY});
        if (position[0] == 20 && position[1] == 60) {
            throw new AssertionError("The stats HUD did not move after a mouse drag");
        }
        context.setScreen(() -> new HudFabricConfigScreen(null, true));
        context.waitForScreen(HudFabricConfigScreen.class);
        context.takeScreenshot("hudfabric-settings-overview");
        context.setScreen(() -> new HudFabricProfilesScreen(new HudFabricConfigScreen(null, true)));
        context.waitForScreen(HudFabricProfilesScreen.class);
        context.takeScreenshot("hudfabric-profiles-overview");
        context.runOnClient(client -> {
            int registeredKeys = 0;
            for (java.lang.reflect.Field field : HudFabricClient.class.getDeclaredFields()) {
                if (field.getType() != KeyMapping.class) continue;
                field.setAccessible(true);
                try {
                    if (field.get(null) == null) throw new AssertionError("HudFabric keybinding was not registered: " + field.getName());
                } catch (IllegalAccessException exception) {
                    throw new AssertionError("Could not inspect HudFabric keybindings", exception);
                }
                registeredKeys++;
            }
            if (registeredKeys != 12) throw new AssertionError("Expected 12 HudFabric keybindings, found " + registeredKeys);
            for (String module : HudFabricModuleProfiles.modules()) {
                HudFabricModuleProfiles.save(module, "Snapshot Smoke", true);
                String saved = HudFabricClient.config.namedModuleProfiles.get(module + "::Snapshot Smoke");
                if (saved == null || saved.contains("\"settings\":{}")) {
                    throw new AssertionError("Module profile did not capture settings: " + module);
                }
                if (module.equals("note_board") && saved.contains("noteBoardText")) {
                    throw new AssertionError("Module profile included private Note Board text");
                }
                HudFabricModuleProfiles.load(module, "Snapshot Smoke");
                HudFabricModuleProfiles.delete(module, "Snapshot Smoke");
            }
        });
        context.setScreen(TitleScreen::new);
    }
}
