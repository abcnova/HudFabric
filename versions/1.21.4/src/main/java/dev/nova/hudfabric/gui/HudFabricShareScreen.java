package dev.nova.hudfabric.gui;

import dev.nova.hudfabric.HudFabricClient;
import dev.nova.hudfabric.config.HudFabricSettingsFile;
import dev.nova.hudfabric.config.HudFabricShareCode;
import dev.nova.hudfabric.render.Draw;
import dev.nova.hudfabric.render.HudUi;
import java.io.IOException;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Manages local settings presets without including server profiles or personal notes. */
public final class HudFabricShareScreen extends Screen {
    private final Screen parent;
    private String status = "";
    private String pendingCode;
    private boolean pendingFile;

    public HudFabricShareScreen(Screen parent) {
        super(Text.translatable("hudfabric.share.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        boolean tiny = height < 160;
        int buttonWidth = tiny ? Math.max(32, (width - 30) / 2) : Math.min(240, width - 24);
        int left = tiny ? (width - 2 * buttonWidth - 6) / 2 : (width - buttonWidth) / 2;
        int top = shareTop();
        int buttonHeight = tiny ? 16 : height < 200 ? 18 : 20;
        int step = tiny ? 22 : height < 200 ? 21 : 26;
        int[] xs = tiny ? new int[]{left, left + buttonWidth + 6, left, left + buttonWidth + 6, left + (buttonWidth + 6) / 2}
                : new int[]{left, left, left, left, left};
        int[] ys = tiny ? new int[]{top, top, top + step, top + step, top + 2 * step}
                : new int[]{top, top + step, top + 2 * step, top + 3 * step, top + 4 * step};
        addDrawableChild(FlatButton.flat(Text.translatable(tiny ? "hudfabric.share.export_file_short" : "hudfabric.share.export_file"), button -> {
            try {
                HudFabricSettingsFile.export(HudFabricClient.exportSettingsLocalJson());
                status = "hudfabric.share.file_exported";
            } catch (IOException | IllegalArgumentException exception) {
                status = "hudfabric.share.file_error";
            }
        }).bounds(xs[0], ys[0], buttonWidth, buttonHeight).build());
        addDrawableChild(FlatButton.flat(Text.translatable(tiny ? "hudfabric.share.import_file_short" : "hudfabric.share.import_file"), button -> {
            try {
                importLocalFile(HudFabricSettingsFile.read());
            } catch (IOException | IllegalArgumentException exception) {
                pendingCode = null;
                status = "hudfabric.share.file_error";
            }
            button.setMessage(Text.translatable("hudfabric.share.preview".equals(status)
                    ? (tiny ? "hudfabric.share.apply_short" : "hudfabric.share.apply")
                    : (tiny ? "hudfabric.share.import_file_short" : "hudfabric.share.import_file")));
        }).bounds(xs[1], ys[1], buttonWidth, buttonHeight).build());
        addDrawableChild(FlatButton.flat(Text.translatable("hudfabric.share.open_folder"), button -> {
            try {
                HudFabricSettingsFile.openExportDirectory();
                status = "hudfabric.share.folder_opened";
            } catch (IOException | UnsupportedOperationException | SecurityException exception) {
                status = "hudfabric.share.folder_error";
            }
        }).bounds(xs[2], ys[2], buttonWidth, buttonHeight).build());
        addDrawableChild(FlatButton.flat(Text.translatable("hudfabric.profiles.open"), button ->
                MinecraftClient.getInstance().setScreen(parent instanceof HudFabricProfilesScreen ? parent : new HudFabricProfilesScreen(this)))
                .bounds(xs[3], ys[3], buttonWidth, buttonHeight).build());
        addDrawableChild(FlatButton.flat(Text.translatable("hudfabric.button.back"), button -> close())
                .bounds(xs[4], ys[4], buttonWidth, buttonHeight).build());
    }

    private void importLocalFile(String json) {
        String code = HudFabricShareCode.codeFromJson(json);
        HudFabricShareCode.validate(code, HudFabricClient.config);
        if (code.equals(pendingCode) && pendingFile) {
            HudFabricClient.importSettingsLocalJson(json);
            pendingCode = null;
            status = "hudfabric.share.file_imported";
        } else {
            pendingCode = code;
            pendingFile = true;
            status = "hudfabric.share.preview";
        }
    }

    private int shareTop() {
        return height < 160 ? 26 : height < 200 ? Math.max(20, (height - 168) / 2)
                : Math.max(24, (height - 192) / 2);
    }

    private int statusY() {
        int top = shareTop();
        return height < 160 ? top + 68 : top + 4 * (height < 200 ? 21 : 26) + (height < 200 ? 18 : 20) + 8;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xA0000000);
        if (height >= 160) {
            int w = Math.min(280, width - 8), x = (width - w) / 2, y = shareTop() - 22;
            for (int i = 4; i > 0; i--) HudUi.round(context, x - i, y - i, w + i * 2, statusY() + 20 - y + i * 2, 10 + i, 0x26000000);
            HudUi.round(context, x, y, w, statusY() + 20 - y, 10, 0xF40D121C);
            HudUi.outline(context, x, y, w, statusY() + 20 - y, 10, 0xFF2B3749);
            Draw.text(context, textRenderer, title, (width - textRenderer.getWidth(title)) / 2, y + 8, HudUi.CYAN);
        }
        if (!status.isEmpty()) {
            String message = fitLine(Text.translatable(status).getString());
            Draw.text(context, textRenderer, message, (width - textRenderer.getWidth(message)) / 2, statusY(), status.endsWith("error") ? HudUi.RED : HudUi.GREEN);
        }
        super.render(context, mouseX, mouseY, delta);
    }

    private String fitLine(String value) {
        int available = Math.max(8, Math.min(264, width - 24));
        return textRenderer.getWidth(value) <= available ? value :
                textRenderer.trimToWidth(value, Math.max(0, available - textRenderer.getWidth("…"))) + "…";
    }

    @Override
    public void close() {
        MinecraftClient.getInstance().setScreen(parent);
    }
}
