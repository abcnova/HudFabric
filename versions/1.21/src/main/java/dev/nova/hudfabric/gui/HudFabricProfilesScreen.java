package dev.nova.hudfabric.gui;

import dev.nova.hudfabric.HudFabricClient;
import dev.nova.hudfabric.config.HudFabricConfig;
import dev.nova.hudfabric.config.HudFabricModuleProfiles;
import dev.nova.hudfabric.config.HudFabricProfiles;
import dev.nova.hudfabric.config.HudFabricProfiles.Template;
import dev.nova.hudfabric.render.HudPreview;
import dev.nova.hudfabric.render.Draw;
import dev.nova.hudfabric.render.HudUi;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.item.Item;
import net.minecraft.item.Items;

/** Profile manager: list on the left, live preview and actions on the right. */
public final class HudFabricProfilesScreen extends Screen {
    private enum Mode { LIST, CREATE, RENAME, DELETE }

    private static final int MUTED = 0xFF93A1B3, WHITE = 0xFFF2F8FA;

    private final Screen parent;
    private final Map<String, HudFabricConfig> previews = new HashMap<>();
    private Mode mode = Mode.LIST;
    private String selected = "", status = "", draft = "";
    private boolean statusError;
    private long statusUntil;
    private int scope, scroll;
    private boolean includeLayout = true;
    private Template template = Template.CURRENT;
    private TextFieldWidget nameField;
    private int left, top, panelW, panelH, x, w, listW, detailX, detailW, rowsY;

    public HudFabricProfilesScreen(Screen parent) {
        super(Text.translatable("hudfabric.profiles.title"));
        this.parent = parent;
        this.selected = HudFabricProfiles.activeName() == null ? "" : HudFabricProfiles.activeName();
    }

    private boolean compact() { return panelW < 600; }
    private String module() { return scope == 0 ? null : HudFabricModuleProfiles.modules().get(scope - 1); }
    private List<String> names() { return scope == 0 ? HudFabricProfiles.names() : HudFabricModuleProfiles.names(module()); }
    private int listTop() { return top + 80; }
    private int listBottom() { return top + panelH - 42; }
    private int cardStep() { return compact() ? 28 : 36; }
    private int visibleCards() { return Math.max(1, (listBottom() - listTop()) / cardStep()); }

    @Override
    protected void init() {
        panelW = Math.max(1, Math.min(900, width - 24));
        panelH = Math.max(1, Math.min(520, height - 24));
        left = (width - panelW) / 2;
        top = (height - panelH) / 2;
        x = left + 140;
        w = panelW - 152;
        listW = Math.max(90, w * 37 / 100);
        detailX = x + listW + 8;
        detailW = w - listW - 8;
        rowsY = top + panelH - 92;
        nameField = null;
        previews.clear();
        List<String> names = names();
        if (!names.contains(selected)) selected = names.isEmpty() ? "" : names.getFirst();
        scroll = Math.max(0, Math.min(scroll, names.size() - visibleCards()));
        sidebar();
        if (mode == Mode.CREATE) initCreate(); else initList(names);
    }

    private void sidebar() {
        Item[] icons = {Items.CRAFTING_TABLE, Items.TARGET, Items.BOOKSHELF, Items.REDSTONE};
        String[] keys = {"hudfabric.tab.hud", "hudfabric.tab.crosshair", "hudfabric.tab.profiles", "hudfabric.tab.extras"};
        int backY = top + panelH - 30, step = Math.min(38, Math.max(0, (backY - (top + 58) - 62) / 3)), h = Math.min(30, Math.max(16, step));
        for (int i = 0; i < keys.length; i++) {
            int page = i;
            FlatButton tab = FlatButton.flat(Text.translatable(keys[i]), b -> {
                if (page != 2 && parent instanceof HudFabricConfigScreen editor) {
                    editor.openTab(page == 0 ? "SCOREBOARD" : page == 1 ? "CROSSHAIR" : "EXTRAS");
                    close();
                }
            }).bounds(left + 10, top + 58 + i * step, 108, h).build().icon(icons[i]).selected(page == 2);
            tab.active = page == 2 || parent instanceof HudFabricConfigScreen;
            addDrawableChild(tab);
        }
        addDrawableChild(FlatButton.flat(text("share"), b -> MinecraftClient.getInstance().setScreen(new HudFabricShareScreen(this))).bounds(left + 10, backY - 24, 108, 20).build());
        addDrawableChild(FlatButton.flat(Text.translatable("hudfabric.button.back"), b -> close()).bounds(left + 10, backY, 108, 20).build());
    }

    private void initList(List<String> names) {
        // Scope: the whole HUD or a single module
        int segment = compact() ? 62 : 84, y = top + 54;
        addDrawableChild(FlatButton.flat(text("scope.hud"), b -> changeScope(0)).bounds(x, y, segment, 20).build().selected(scope == 0));
        addDrawableChild(FlatButton.flat(scope == 0 ? text("scope.single") : moduleName(), b -> changeScope(scope == 0 ? 1 : scope % HudFabricModuleProfiles.modules().size() + 1))
                .bounds(x + segment + 4, y, compact() ? 80 : 132, 20).build().selected(scope != 0));
        if (scope != 0) {
            int arrows = x + segment + (compact() ? 86 : 138);
            addDrawableChild(FlatButton.flat(Text.literal("<"), b -> changeScope(scope == 1 ? HudFabricModuleProfiles.modules().size() : scope - 1)).bounds(arrows, y, 16, 20).build());
            addDrawableChild(FlatButton.flat(Text.literal(">"), b -> changeScope(scope % HudFabricModuleProfiles.modules().size() + 1)).bounds(arrows + 18, y, 16, 20).build());
        }
        int newW = compact() ? 54 : 110;
        addDrawableChild(FlatButton.flat(Text.literal("+ ").append(text("new")), b -> openCreate()).bounds(x + w - newW, y, newW, 20).build().primary());

        for (int i = 0; i < visibleCards() && i + scroll < names.size(); i++) {
            String name = names.get(i + scroll);
            addDrawableChild(FlatButton.flat(Text.literal(name), b -> { selected = name; mode = Mode.LIST; clearAndInit(); })
                    .bounds(x, listTop() + i * cardStep(), listW - (names.size() > visibleCards() ? 6 : 0), cardStep() - 4).build()
                    .card(badge(name), badgeColor(name)).selected(name.equals(selected)));
        }
        if (names.isEmpty()) {
            int bw = Math.min(170, w - 20);
            addDrawableChild(FlatButton.flat(Text.literal("+ ").append(text("create")), b -> openCreate()).bounds(x + (w - bw) / 2, top + panelH / 2 + 24, bw, 22).build().primary());
        } else if (!selected.isEmpty()) initDetail();

        int backY = top + panelH - 30;
        if (scope == 0 && !selected.isEmpty() && !HudFabricClient.activeServerKey().isBlank()) {
            boolean bound = HudFabricProfiles.isBoundHere(selected);
            addDrawableChild(FlatButton.flat(text(HudFabricClient.activeServerKey().equals("singleplayer") ? "auto.single" : "auto.server"), b ->
                    run(() -> HudFabricProfiles.bindHere(bound ? null : selected), bound ? "status.unbound" : "status.bound"))
                    .bounds(x, backY, Math.min(w - 118, 236), 20).build().toggle(bound));
        }
        FlatButton undo = FlatButton.flat(text("undo"), b -> run(HudFabricProfiles::undo, "status.undone")).bounds(x + w - 110, backY, 110, 20).build();
        undo.active = HudFabricProfiles.canUndo();
        addDrawableChild(undo);
    }

    private void initDetail() {
        int third = (detailW - 8) / 3, y2 = rowsY + 24;
        boolean active = scope == 0 && selected.equals(HudFabricProfiles.activeName()), modified = active && HudFabricProfiles.modified();
        if (mode == Mode.RENAME) {
            field(detailX, rowsY, detailW, 20);
            button("rename.ok", detailX, y2, (detailW - 4) / 2, this::confirm).primary();
            button("cancel", detailX + (detailW + 4) / 2, y2, (detailW - 4) / 2, this::cancel);
            return;
        }
        if (mode == Mode.DELETE) {
            button("delete.yes", detailX, y2, (detailW - 4) / 2, this::confirm).danger();
            button("cancel", detailX + (detailW + 4) / 2, y2, (detailW - 4) / 2, this::cancel);
            return;
        }
        FlatButton use = button(active && !modified ? "is_active" : modified ? "reload" : "use", detailX, rowsY, third, () -> run(() -> {
            if (scope == 0) HudFabricProfiles.load(selected); else { HudFabricProfiles.rememberUndo(); HudFabricModuleProfiles.load(module(), selected); HudFabricClient.saveActiveServerProfile(); }
        }, "status.used"));
        use.active = !active || modified;
        if (!active) use.primary();
        FlatButton edit = button("edit", detailX + third + 4, rowsY, third, () -> {
            try {
                HudFabricProfiles.beginEditing(selected);
                if (parent instanceof HudFabricConfigScreen editor) editor.openProfileSettings();
                close();
            } catch (IllegalArgumentException exception) { say("status.error", true); }
        });
        edit.active = scope == 0 && parent instanceof HudFabricConfigScreen;
        FlatButton save = button("overwrite", detailX + 2 * (third + 4), rowsY, third, () -> run(() -> {
            if (scope == 0) HudFabricProfiles.save(selected); else HudFabricModuleProfiles.save(module(), selected, HudFabricModuleProfiles.hasLayout(module(), selected));
        }, "status.saved"));
        if (modified) save.primary();
        button("rename", detailX, y2, third, () -> { mode = Mode.RENAME; draft = selected; clearAndInit(); });
        button("copy", detailX + third + 4, y2, third, () -> run(() -> {
            String copy = HudFabricProfiles.freeName(selected, names());
            if (scope == 0) HudFabricProfiles.duplicate(selected, copy); else HudFabricModuleProfiles.duplicate(module(), selected, copy);
            selected = copy;
        }, "status.copied"));
        button("delete", detailX + 2 * (third + 4), y2, third, () -> { mode = Mode.DELETE; clearAndInit(); }).danger();
    }

    private void initCreate() {
        field(x, listTop(), listW, 20);
        int y = listTop() + 26;
        if (scope == 0) {
            Template[] all = Template.values();
            int step = Math.max(15, Math.min(27, (rowsY + 20 - y) / all.length));
            Item[] icons = {Items.WRITABLE_BOOK, Items.GRASS_BLOCK, Items.DIAMOND_SWORD, Items.BRICKS, Items.FEATHER};
            for (int i = 0; i < all.length; i++) {
                Template value = all[i];
                addDrawableChild(FlatButton.flat(text("template." + value.name().toLowerCase(java.util.Locale.ROOT)), b -> { template = value; clearAndInit(); })
                        .bounds(x, y + i * step, listW, step - 3).build().icon(step >= 20 ? icons[i] : null).selected(template == value));
            }
        } else addDrawableChild(FlatButton.flat(text("layout"), b -> { includeLayout = !includeLayout; clearAndInit(); }).bounds(x, y, listW, 20).build().toggle(includeLayout));
        int y2 = rowsY + 24;
        button("create", detailX, y2, (detailW - 4) / 2, this::confirm).primary();
        button("cancel", detailX + (detailW + 4) / 2, y2, (detailW - 4) / 2, this::cancel);
    }

    private void field(int fx, int fy, int fw, int fh) {
        nameField = new TextFieldWidget(textRenderer, fx, fy, fw, fh, text("name"));
        nameField.setMaxLength(32);
        nameField.setText(draft);
        nameField.setChangedListener(value -> draft = value);
        addDrawableChild(nameField);
        setFocused(nameField);
        nameField.setFocused(true);
    }

    private FlatButton button(String key, int bx, int by, int bw, Runnable action) {
        return addDrawableChild(FlatButton.flat(text(key), b -> action.run()).bounds(bx, by, bw, 20).build());
    }

    private void openCreate() {
        mode = Mode.CREATE;
        template = Template.CURRENT;
        draft = HudFabricProfiles.freeName(text("default_name").getString(), names());
        clearAndInit();
    }

    private void confirm() {
        String name = draft.trim();
        Mode current = mode;
        run(() -> {
            switch (current) {
                case CREATE -> {
                    if (names().stream().anyMatch(existing -> existing.equalsIgnoreCase(name))) throw new IllegalArgumentException("exists");
                    if (scope == 0) HudFabricProfiles.create(name, template, width, height); else HudFabricModuleProfiles.save(module(), name, includeLayout);
                    selected = name;
                }
                case RENAME -> {
                    if (scope == 0) HudFabricProfiles.rename(selected, name); else HudFabricModuleProfiles.rename(module(), selected, name);
                    selected = name;
                }
                case DELETE -> { if (scope == 0) HudFabricProfiles.delete(selected); else HudFabricModuleProfiles.delete(module(), selected); }
                default -> { }
            }
            mode = Mode.LIST;
        }, current == Mode.CREATE ? "status.created" : current == Mode.RENAME ? "status.renamed" : "status.deleted");
    }

    private void cancel() { mode = Mode.LIST; clearAndInit(); }

    private void changeScope(int next) { scope = next; scroll = 0; mode = Mode.LIST; selected = next == 0 ? HudFabricProfiles.activeName() : ""; clearAndInit(); }

    private void run(Runnable action, String success) {
        try {
            action.run();
            say(success, false);
            clearAndInit();
        } catch (IllegalArgumentException exception) {
            say("exists".equals(exception.getMessage()) ? "status.exists" : "status.error", true);
        }
    }

    private void say(String key, boolean error) { status = key; statusError = error; statusUntil = System.currentTimeMillis() + 4000; }

    private static Text text(String key) { return Text.translatable("hudfabric.profiles." + key); }
    private Text moduleName() { return Text.translatable(module().equals("crosshair") ? "hudfabric.title.crosshair" : "hudfabric.module." + module()); }

    private String badge(String name) {
        if (scope != 0) return text(HudFabricModuleProfiles.hasLayout(module(), name) ? "with_layout" : "without_layout").getString();
        if (name.equals(HudFabricProfiles.activeName())) return text(HudFabricProfiles.modified() ? "badge.modified" : "badge.active").getString();
        HudFabricConfig c = preview(name);
        return c == null ? "" : Text.translatable("hudfabric.profiles.count", HudPreview.count(c)).getString();
    }

    private int badgeColor(String name) {
        return scope != 0 || !name.equals(HudFabricProfiles.activeName()) ? MUTED : HudFabricProfiles.modified() ? HudUi.AMBER : HudUi.GREEN;
    }

    private HudFabricConfig preview(String name) {
        return previews.computeIfAbsent(name, key -> {
            try { return scope == 0 ? HudFabricProfiles.preview(key) : HudFabricModuleProfiles.preview(module(), key); }
            catch (IllegalArgumentException exception) { return null; }
        });
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        int next = Math.max(0, Math.min(Math.max(0, names().size() - visibleCards()), scroll - (int) Math.signum(vertical)));
        if (mode == Mode.CREATE || next == scroll) return super.mouseScrolled(mouseX, mouseY, horizontal, vertical);
        scroll = next;
        clearAndInit();
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (mode != Mode.LIST && keyCode == 256) { cancel(); return true; }
        if ((mode == Mode.CREATE || mode == Mode.RENAME) && (keyCode == 257 || keyCode == 335)) { confirm(); return true; }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xA0000000);
        boolean showStatus = !status.isEmpty() && System.currentTimeMillis() < statusUntil;
        HudUi.frame(context, textRenderer, left, top, panelW, panelH, text(mode == Mode.CREATE ? "create" : "title").getString(),
                showStatus ? text(status).getString() : mode == Mode.CREATE || names().isEmpty() ? "" : text("hint").getString(), showStatus ? statusError ? HudUi.RED : HudUi.GREEN : MUTED);
        List<String> names = names();
        int previewTop = listTop() + 16, previewH = rowsY - 6 - previewTop;
        if (mode == Mode.CREATE) {
            Draw.text(context, textRenderer, text(scope == 0 ? "start_with" : "create_module"), x, top + 60, HudUi.CYAN);
            Draw.text(context, textRenderer, text("preview"), detailX, listTop() + 2, MUTED);
            if (previewH >= 24) HudPreview.screen(context, textRenderer, scope == 0 ? template.config(width, height) : HudFabricClient.config, detailX, previewTop, detailW, previewH, width, height);
        } else if (names.isEmpty()) {
            center(context, text("empty"), top + panelH / 2 - 14, WHITE);
            center(context, text(scope == 0 ? "empty_hint" : "empty_module"), top + panelH / 2 + 2, MUTED);
        } else if (!selected.isEmpty()) {
            Draw.text(context, textRenderer, selected, detailX, listTop() + 2, WHITE);
            String badge = badge(selected);
            if (textRenderer.getWidth(selected) + textRenderer.getWidth(badge) + 8 < detailW) Draw.text(context, textRenderer, badge, detailX + detailW - textRenderer.getWidth(badge), listTop() + 2, badgeColor(selected));
            HudFabricConfig c = preview(selected);
            if (c != null && previewH >= 24) HudPreview.screen(context, textRenderer, c, detailX, previewTop, detailW, previewH, width, height);
            if (mode == Mode.DELETE) Draw.text(context, textRenderer, Text.translatable("hudfabric.profiles.delete.ask", selected), detailX, rowsY + 6, HudUi.RED);
        }
        if (mode != Mode.CREATE && names.size() > visibleCards()) {
            int track = visibleCards() * cardStep() - 4, thumb = Math.max(12, track * visibleCards() / names.size());
            int thumbY = listTop() + (track - thumb) * scroll / Math.max(1, names.size() - visibleCards());
            HudUi.round(context, x + listW - 3, listTop(), 3, track, 1, 0x55384964);
            HudUi.round(context, x + listW - 3, thumbY, 3, thumb, 1, HudUi.CYAN);
        }
        super.render(context, mouseX, mouseY, delta);
    }

    private void center(DrawContext context, Text text, int y, int color) { Draw.text(context, textRenderer, text, x + (w - textRenderer.getWidth(text)) / 2, y, color); }

    @Override
    public void close() { MinecraftClient.getInstance().setScreen(parent); }
}
