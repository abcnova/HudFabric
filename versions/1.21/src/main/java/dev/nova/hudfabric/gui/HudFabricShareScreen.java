package dev.nova.hudfabric.gui;

import dev.nova.hudfabric.HudFabricClient;
import dev.nova.hudfabric.config.HudFabricSettingsFile;
import dev.nova.hudfabric.render.Draw;
import dev.nova.hudfabric.render.HudUi;
import java.io.IOException;
import java.nio.file.AccessDeniedException;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Export and import of all local HudFabric settings and profiles through the system file dialog. */
public final class HudFabricShareScreen extends Screen {
    private static final org.slf4j.Logger LOGGER = org.slf4j.LoggerFactory.getLogger("HudFabric/Share");
    private final Screen parent;
    private Text status = Text.empty();
    private boolean statusError, busy;
    private HudFabricSettingsFile.Backup pending;
    private String pendingName = "";

    public HudFabricShareScreen(Screen parent) {
        super(Text.translatable("hudfabric.share.title"));
        this.parent = parent;
    }

    private int panelW() { return Math.min(300, width - 8); }
    private int rows() { return pending == null ? 4 : 5; }
    private int step() { return height < 200 ? 22 : 26; }
    private int panelH() { return 34 + rows() * step() + 28; }
    private int top() { return Math.max(2, (height - panelH()) / 2); }

    @Override
    protected void init() {
        int w = panelW() - 24, x = (width - w) / 2, y = top() + 32, h = Math.min(20, step() - 4);
        FlatButton export = FlatButton.flat(Text.translatable("hudfabric.share.export_file"), b -> exportFile()).bounds(x, y, w, h).build().primary();
        export.active = !busy;
        addDrawableChild(export);
        y += step();
        FlatButton choose = FlatButton.flat(Text.translatable("hudfabric.share.import_file"), b -> chooseImport()).bounds(x, y, w, h).build();
        choose.active = !busy;
        addDrawableChild(choose);
        if (pending != null) {
            y += step();
            int half = (w - 4) / 2;
            addDrawableChild(FlatButton.flat(Text.translatable("hudfabric.share.apply"), b -> applyImport()).bounds(x, y, half, h).build().primary());
            addDrawableChild(FlatButton.flat(Text.translatable("hudfabric.profiles.cancel"), b -> { pending = null; say(Text.translatable("hudfabric.share.cancelled"), false); clearAndInit(); }).bounds(x + half + 4, y, w - half - 4, h).build());
        }
        y += step();
        addDrawableChild(FlatButton.flat(Text.translatable("hudfabric.share.open_folder"), b -> {
            try {
                HudFabricSettingsFile.openExportDirectory();
            } catch (IOException | UnsupportedOperationException | SecurityException exception) {
                say(Text.translatable("hudfabric.share.folder_error"), true);
            }
        }).bounds(x, y, w, h).build());
        y += step();
        int half = (w - 4) / 2;
        addDrawableChild(FlatButton.flat(Text.translatable("hudfabric.profiles.open"), b ->
                MinecraftClient.getInstance().setScreen(parent instanceof HudFabricProfilesScreen ? parent : new HudFabricProfilesScreen(this))).bounds(x, y, half, h).build());
        addDrawableChild(FlatButton.flat(Text.translatable("hudfabric.button.back"), b -> close()).bounds(x + half + 4, y, w - half - 4, h).build());
    }

    private void exportFile() {
        String json = HudFabricClient.exportSettingsBackupJson();
        String title = Text.translatable("hudfabric.share.export_title").getString();
        run(NativeFileDialog.choose(title, true, HudFabricSettingsFile.suggestedName(), HudFabricSettingsFile.exportDirectory(), "HudFabric (*.json)", NativeFileDialog.SETTINGS), target -> {
            HudFabricSettingsFile.writeTo(target, json);
            return target;
        }, target -> say(Text.translatable("hudfabric.share.file_exported", target.getFileName().toString()), false));
    }

    private void chooseImport() {
        String title = Text.translatable("hudfabric.share.import_title").getString();
        run(NativeFileDialog.choose(title, false, "", HudFabricSettingsFile.exportDirectory(), "HudFabric (*.json)", NativeFileDialog.SETTINGS), source -> {
            // Everything is checked before anything is changed.
            HudFabricSettingsFile.Backup backup = HudFabricSettingsFile.parse(HudFabricSettingsFile.readFrom(source), HudFabricClient.config);
            return new Object[] {backup, source.getFileName().toString()};
        }, result -> {
            pending = (HudFabricSettingsFile.Backup) result[0];
            pendingName = (String) result[1];
            say(Text.translatable("hudfabric.share.preview", pendingName, pending.profileCount()), false);
        });
    }

    private void applyImport() {
        try {
            HudFabricClient.importSettingsBackup(pending);
            say(Text.translatable("hudfabric.share.file_imported", pendingName), false);
        } catch (IOException | IllegalArgumentException exception) {
            LOGGER.warn("HudFabric import failed", exception);
            say(Text.translatable("hudfabric.share.import_error"), true);
        }
        pending = null;
        clearAndInit();
    }

    private interface Job<T> { T run(Path file) throws IOException; }

    /** The dialog runs beside the game; reading or writing the chosen file too. The result comes back on the game thread. */
    private <T> void run(CompletableFuture<Path> dialog, Job<T> job, java.util.function.Consumer<T> done) {
        busy = true;
        status = Text.translatable("hudfabric.share.waiting");
        statusError = false;
        clearAndInit();
        MinecraftClient client = MinecraftClient.getInstance();
        dialog.thenApplyAsync(file -> {
            if (file == null) return null;
            try { return job.run(file); }
            catch (IOException exception) { throw new CompletionException(exception); }
        }).whenComplete((result, failure) -> client.execute(() -> {
            busy = false;
            if (failure != null) {
                Throwable cause = failure.getCause() == null ? failure : failure.getCause();
                LOGGER.warn("HudFabric settings file action failed", cause);
                say(Text.translatable(cause instanceof AccessDeniedException ? "hudfabric.share.folder_locked"
                        : cause instanceof IllegalArgumentException || cause instanceof com.google.gson.JsonParseException ? "hudfabric.share.invalid"
                        : "hudfabric.share.file_error"), true);
            } else if (result == null) {
                say(Text.translatable("hudfabric.share.cancelled"), false);
            } else {
                done.accept(result);
            }
            clearAndInit();
        }));
    }

    private void say(Text message, boolean error) { status = message; statusError = error; }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xA0000000);
        int w = panelW(), x = (width - w) / 2, y = top(), h = panelH();
        for (int i = 4; i > 0; i--) HudUi.round(context, x - i, y - i, w + i * 2, h + i * 2, 10 + i, 0x26000000);
        HudUi.round(context, x, y, w, h, 10, 0xF40D121C);
        HudUi.outline(context, x, y, w, h, 10, 0xFF2B3749);
        context.fill(x + 10, y, x + w - 10, y + 1, HudUi.CYAN);
        Draw.text(context, textRenderer, title, x + 12, y + 10, 0xFFF2F8FA);
        String hint = fit(Text.translatable("hudfabric.share.hint").getString(), w - 24);
        Draw.text(context, textRenderer, hint, x + 12, y + 21, 0xFF93A1B3);
        // Long messages wrap onto a second line instead of being cut off.
        var lines = textRenderer.wrapLines(status, w - 24);
        int color = statusError ? HudUi.RED : busy ? 0xFF93A1B3 : HudUi.GREEN, lineY = y + h - (lines.size() > 1 ? 25 : 17);
        for (int i = 0; i < Math.min(2, lines.size()); i++) Draw.text(context, textRenderer, lines.get(i), x + (w - textRenderer.getWidth(lines.get(i))) / 2, lineY + i * 10, color);
        super.render(context, mouseX, mouseY, delta);
    }

    private String fit(String value, int available) {
        return textRenderer.getWidth(value) <= available ? value : textRenderer.trimToWidth(value, Math.max(0, available - textRenderer.getWidth("…"))) + "…";
    }

    @Override
    public void close() {
        MinecraftClient.getInstance().setScreen(parent);
    }
}
