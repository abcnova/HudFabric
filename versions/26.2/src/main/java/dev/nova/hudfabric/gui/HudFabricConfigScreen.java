package dev.nova.hudfabric.gui;

import com.mojang.blaze3d.platform.InputConstants;
import dev.nova.hudfabric.HudFabricClient;
import dev.nova.hudfabric.NoteBoardLayout;
import dev.nova.hudfabric.gui.HudFabricShareScreen;
import dev.nova.hudfabric.config.HudFabricConfig;
import dev.nova.hudfabric.render.HudFabricRenderer;
import dev.nova.hudfabric.render.HudPreview;
import dev.nova.hudfabric.render.HudUi;
import net.fabricmc.loader.api.FabricLoader;
import java.util.Comparator;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.item.Items;

public final class HudFabricConfigScreen extends Screen {
    private static final org.slf4j.Logger LOGGER = org.slf4j.LoggerFactory.getLogger("HudFabric/Settings");
    private static final int PANEL = 0xF40D121C;
    private static final int CONTROL = 0xFF1B2432;
    private static final int CONTROL_HOVER = 0xFF273449;
    private static final int BLUE = HudUi.CYAN;
    private static final int BORDER = 0xFF2B3749;
    private static final int WHITE = 0xFFF2F8FA;

    private final Screen parent;
    private boolean settingsOpen;
    private boolean pixelEditorOpen, pixelPainting, pixelErase;
    private String crosshairNotice = "";
    private long crosshairNoticeUntil;
    private boolean imageImportPending;
    private SettingsPage page = SettingsPage.SCOREBOARD;
    private HudModule activeModule;
    private ColorTarget colorTarget = ColorTarget.BOARD_BG;
    private DragTarget dragTarget = DragTarget.NONE;
    private int dragOffsetX;
    private int dragOffsetY;
    private double resizePointerX, resizePointerY;
    private boolean resizeReady;
    private float resizeScale, resizeBaseHeight, resizeBaseWidth;
    private int resizeX, resizeY;
    private int draggedEquipmentSlot = -1;
    private int settingsScroll;
    private int settingsMaxScroll;
    private boolean scrollbarDragging;
    private int scrollbarDragOffset;

    public void openTab(String name) {
        settingsOpen = true;
        pixelEditorOpen = false;
        page = SettingsPage.valueOf(name);
        activeModule = null;
        if (page == SettingsPage.CROSSHAIR) colorTarget = ColorTarget.CROSSHAIR;
        settingsScroll = 0;
    }

    public void openProfileSettings() {
        settingsOpen = true;
        page = SettingsPage.SCOREBOARD;
        activeModule = null;
        settingsScroll = 0;
    }

    public HudFabricConfigScreen(Screen parent) {
        this(parent, false);
    }

    public HudFabricConfigScreen(Screen parent, boolean openSettings) {
        super(tr("title"));
        this.parent = parent;
        this.settingsOpen = openSettings;
    }

    @Override
    protected void init() {
        HudFabricConfig config = HudFabricClient.config.clamped();
        if (settingsOpen) {
            initSettings(config);
        } else {
            keepModulesOnCanvas(config);
            addRenderableWidget(new HudButton(width - 132, height - 28, 120, 20, tr("button.settings"), button -> {
                settingsOpen = true;
                rebuildWidgets();
            }));
            addRenderableWidget(new HudButton(width - 258, height - 28, 120, 20, tr("button.done"), button -> onClose()));
        }
    }

    private void keepModulesOnCanvas(HudFabricConfig config) {
        config.statsX = clamp(config.statsX, 0, Math.max(0, width - statsWidth(config)));
        config.statsY = clamp(config.statsY, 0, Math.max(0, height - statsHeight(config)));
        config.coordsX = clamp(config.coordsX, 0, Math.max(0, width - coordsWidth(config)));
        config.coordsY = clamp(config.coordsY, 0, Math.max(0, height - coordsHeight(config)));
        config.effectsX = clamp(config.effectsX, 0, Math.max(0, width - effectsWidth(config)));
        config.effectsY = clamp(config.effectsY, 0, Math.max(0, height - effectsHeight(config)));
        config.equipmentX = clamp(config.equipmentX, 0, Math.max(0, width - equipmentWidth(config)));
        config.equipmentY = clamp(config.equipmentY, 0, Math.max(0, height - equipmentHeight(config)));
        config.cpsX = clamp(config.cpsX, 0, Math.max(0, width - Math.round(config.cpsPanelWidth() * config.cpsScale)));
        config.cpsY = clamp(config.cpsY, 0, Math.max(0, height - Math.round(config.cpsPanelHeight() * config.cpsScale)));
        config.jumpResetX = clamp(config.jumpResetX, 0, Math.max(0, width - Math.round(config.jumpResetWidth * config.jumpResetScale)));
        config.jumpResetY = clamp(config.jumpResetY, 0, Math.max(0, height - Math.round(24 * config.jumpResetScale)));
        config.inventoryCountersX = clamp(config.inventoryCountersX, 0, Math.max(0, width - Math.round(counterWidth(config) * config.inventoryCountersScale)));
        config.inventoryCountersY = clamp(config.inventoryCountersY, 0, Math.max(0, height - Math.round(24 * config.inventoryCountersScale)));
        config.noteBoardX = clamp(config.noteBoardX, 0, Math.max(0, width - Math.round(noteBoardWidth(config) * config.noteBoardScale)));
        config.noteBoardY = clamp(config.noteBoardY, 0, Math.max(0, height - Math.round(noteBoardHeight(config) * config.noteBoardScale)));
        if (config.equipmentHotbarX >= 0) config.equipmentHotbarX = clamp(config.equipmentHotbarX, 0, Math.max(0, width - 82));
        if (config.equipmentHotbarY >= 0) config.equipmentHotbarY = clamp(config.equipmentHotbarY, 0, Math.max(0, height - 22));
        for (int i = 0; i < 4; i++) {
            if (config.equipmentSlotX[i] >= 0) config.equipmentSlotX[i] = clamp(config.equipmentSlotX[i], 0, Math.max(0, width - 22));
            if (config.equipmentSlotY[i] >= 0) config.equipmentSlotY[i] = clamp(config.equipmentSlotY[i], 0, Math.max(0, height - 22));
        }
        config.scoreboardX = clamp(config.scoreboardX, 0, Math.max(0, width - scoreboardWidth(config)));
        config.scoreboardY = clamp(config.scoreboardY, 0, Math.max(0, height - scoreboardHeight(config)));
    }

    private void initSettings(HudFabricConfig config) {
        int panelW = settingsPanelWidth();
        int panelH = settingsPanelHeight();
        int left = (width - panelW) / 2;
        int top = (height - panelH) / 2;
        int contentLeft = left + 132;
        int contentW = panelW - 142;
        int contentEnd = switch (page) {
            case SCOREBOARD -> activeModule == HudModule.EQUIPMENT ? 294 : activeModule == HudModule.COORDS ? 320 : activeModule == null ? moduleGridContentEnd() : 230;
            case CROSSHAIR -> pixelEditorOpen ? 0 : 300;
            case EXTRAS -> 270;
            case COLORS -> 0;
            case PROFILES -> 0;
        };
        int contentBottom = panelH - (compactLayout() && (page == SettingsPage.CROSSHAIR
                || page == SettingsPage.SCOREBOARD && activeModule != null) ? 64 : 36);
        settingsMaxScroll = Math.max(0, contentEnd - contentBottom);
        settingsScroll = clamp(settingsScroll, 0, settingsMaxScroll);
        int y = top + 78 - settingsScroll;
        int backY = top + panelH - 30;

        int navIndex = 0;
        int navCount = SettingsPage.values().length - 1;
        int navStep = navCount <= 1 ? 38 : Math.min(38, Math.max(0,
                (backY - (top + 58) - 8 - 30) / (navCount - 1)));
        int navHeight = Math.min(30, Math.max(16, navStep));
        for (SettingsPage value : SettingsPage.values()) {
            if (value == SettingsPage.COLORS) continue;
            int x = left + 10;
            int tabY = top + 58 + navIndex++ * navStep;
            HudButton tab = new HudButton(x, tabY, 108, navHeight, tabText(value), button -> {
                if (value == SettingsPage.PROFILES) { Minecraft.getInstance().gui.setScreen(new HudFabricProfilesScreen(this)); return; }
                pixelEditorOpen = false;
                page = value;
                if (value == SettingsPage.SCOREBOARD) activeModule = null;
                if (value == SettingsPage.CROSSHAIR) colorTarget = ColorTarget.CROSSHAIR;
                settingsScroll = 0;
                rebuildWidgets();
            });
            tab.setSelectedStyle(page == value);
            tab.icon = switch (value) {
                case CROSSHAIR -> Items.TARGET;
                case PROFILES -> Items.BOOKSHELF;
                case EXTRAS -> Items.REDSTONE;
                default -> Items.CRAFTING_TABLE;
            };
            addRenderableWidget(tab);
        }

        switch (page) {
            case SCOREBOARD -> {
                if (contentW > 0) {
                    initModulePage(config, contentLeft, contentW, y, backY);
                } else {
                int gap = 12;
                int columnW = (contentW - 22 - gap) / 2;
                int leftCol = contentLeft + 10;
                int rightCol = leftCol + columnW + gap;
                int leftY = y;
                int rightY = y;
                addRenderableWidget(new HudButton(leftCol, leftY, columnW, 20, scoreboardButtonText(config.scoreboardMode), button -> {
                    config.scoreboardMode = (config.scoreboardMode + 1) % 3;
                    button.setMessage(scoreboardButtonText(config.scoreboardMode));
                }));
                leftY += 24;
                addSlider(leftCol, leftY, columnW, "slider.width", config.scoreboardWidth, 90, 420, value -> config.scoreboardWidth = Math.round(value));
                leftY += 24;
                addSlider(leftCol, leftY, columnW, "slider.scoreboard_rows", config.scoreboardMaxRows, 5, 30, value -> config.scoreboardMaxRows = Math.round(value));
                leftY += 24;
                addSlider(leftCol, leftY, columnW, "slider.scale", config.scoreboardScale, 0.5f, 2.5f, value -> config.scoreboardScale = value);
                leftY += 24;
                addSlider(leftCol, leftY, columnW, "slider.board_radius", config.scoreboardRadius, 0, 12, value -> config.scoreboardRadius = Math.round(value));
                leftY += 24;
                addToggle(leftCol, leftY, columnW, "toggle.server_colors", config.scoreboardServerColors, value -> config.scoreboardServerColors = value);
                leftY += 24;
                addToggle(leftCol, leftY, columnW, "toggle.block_outline", config.customBlockOutline, value -> config.customBlockOutline = value);
                leftY += 24;
                addToggle(leftCol, leftY, columnW, "toggle.stats", config.statsEnabled, value -> config.statsEnabled = value);
                leftY += 24;
                addSlider(leftCol, leftY, columnW, "slider.stats_scale", config.statsScale, 0.5f, 2.5f, value -> config.statsScale = value);
                leftY += 24;
                addSlider(leftCol, leftY, columnW, "slider.stats_radius", config.statsRadius, 0, 12, value -> config.statsRadius = Math.round(value));
                leftY += 24;
                addToggle(leftCol, leftY, columnW, "toggle.coords", config.coordsEnabled, value -> config.coordsEnabled = value);
                leftY += 24;
                addSlider(leftCol, leftY, columnW, "slider.coords_scale", config.coordsScale, 0.5f, 2.5f, value -> config.coordsScale = value);
                leftY += 24;
                addSlider(leftCol, leftY, columnW, "slider.coords_width", config.coordsWidth, (config.coordsShowLight || config.coordsShowTime) ? 116 : 92, 280, value -> config.coordsWidth = Math.round(value));
                leftY += 24;
                addSlider(leftCol, leftY, columnW, "slider.coords_radius", config.coordsRadius, 0, 12, value -> config.coordsRadius = Math.round(value));

                addToggle(rightCol, rightY, columnW, "toggle.effects", config.effectsEnabled, value -> config.effectsEnabled = value);
                rightY += 24;
                addSlider(rightCol, rightY, columnW, "slider.effects_scale", config.effectsScale, 0.5f, 2.5f, value -> config.effectsScale = value);
                rightY += 24;
                addSlider(rightCol, rightY, columnW, "slider.effects_width", config.effectsWidth, 110, 320, value -> config.effectsWidth = Math.round(value));
                rightY += 24;
                addToggle(rightCol, rightY, columnW, "toggle.hide_vanilla_effects", config.hideVanillaEffects, value -> config.hideVanillaEffects = value);
                rightY += 24;
                addToggle(rightCol, rightY, columnW, "toggle.effects_duration_bars", config.effectsDurationBars, value -> config.effectsDurationBars = value);
                rightY += 24;
                addToggle(rightCol, rightY, columnW, "toggle.equipment", config.equipmentEnabled, value -> config.equipmentEnabled = value);
                rightY += 24;
                addSlider(rightCol, rightY, columnW, "slider.equipment_scale", config.equipmentScale, 0.5f, 2.5f, value -> config.equipmentScale = value);
                rightY += 24;
                addSlider(rightCol, rightY, columnW, "slider.equipment_width", config.equipmentWidth, 130, 320, value -> config.equipmentWidth = Math.round(value));
                rightY += 24;
                addSlider(rightCol, rightY, columnW, "slider.effects_radius", config.effectsRadius, 0, 12, value -> config.effectsRadius = Math.round(value));
                rightY += 24;
                addSlider(rightCol, rightY, columnW, "slider.equipment_radius", config.equipmentRadius, 0, 12, value -> config.equipmentRadius = Math.round(value));
                rightY += 24;
                addToggle(rightCol, rightY, columnW, "toggle.cps", config.cpsEnabled, value -> config.cpsEnabled = value);
                rightY += 24;
                addSlider(rightCol, rightY, columnW, "slider.cps_scale", config.cpsScale, 0.5f, 2.5f, value -> config.cpsScale = value);
                rightY += 24;
                addSlider(rightCol, rightY, columnW, "slider.cps_width", config.cpsWidth, 72, 240, value -> config.cpsWidth = Math.round(value));
                rightY += 24;
                addSlider(rightCol, rightY, columnW, "slider.cps_radius", config.cpsRadius, 0, 12, value -> config.cpsRadius = Math.round(value));
                }
            }
            case CROSSHAIR -> {
                int controlX = contentLeft + 16, controlW = pixelEditorOpen ? contentW / 2 - 30 : compactLayout() ? contentW - 32 : Math.max(150, contentW / 2 - 30);
                if (pixelEditorOpen) {
                    addRenderableWidget(new HudButton(controlX, y, controlW, 20, tr("crosshair.import"), b -> { importCrosshairImage(config); }));
                    y += 24; addRenderableWidget(new HudButton(controlX, y, controlW, 20, tr("crosshair.clear"), b -> { config.crosshairPixels = new int[289]; config.crosshairMode = HudFabricConfig.CROSSHAIR_PIXELS; config.customCrosshair = true; config.save(); }));
                    y += 24; addRenderableWidget(new HudButton(controlX, y, controlW, 20, tr("crosshair.brush_color"), b -> { colorTarget = ColorTarget.CROSSHAIR_BRUSH; page = SettingsPage.COLORS; rebuildWidgets(); }));
                    addResetButton(contentLeft, contentW, backY, "CROSSHAIR");
                } else {
                addRenderableWidget(new HudButton(controlX, y, controlW, 20, crosshairButtonText(config.crosshairMode), button -> {
                    config.crosshairMode = (config.crosshairMode + 1) % 5;
                    config.customCrosshair = config.crosshairMode != HudFabricConfig.CROSSHAIR_VANILLA;
                    button.setMessage(crosshairButtonText(config.crosshairMode));
                }));
                y += 24;
                addRenderableWidget(new HudButton(controlX, y, controlW, 20, tr("crosshair.edit"), b -> { pixelEditorOpen = true; rebuildWidgets(); }));
                y += 24;
                addToggle(controlX, y, controlW, "toggle.crosshair_indicator", config.crosshairIndicator, value -> config.crosshairIndicator = value);
                y += 24;
                addToggle(controlX, y, controlW, "toggle.center_dot", config.crosshairDot, value -> config.crosshairDot = value);
                y += 24;
                addSlider(controlX, y, controlW, "slider.size", config.crosshairSize, 1, 24, value -> config.crosshairSize = Math.round(value));
                y += 24;
                addSlider(controlX, y, controlW, "slider.gap", config.crosshairGap, 0, 12, value -> config.crosshairGap = Math.round(value));
                y += 24;
                addSlider(controlX, y, controlW, "slider.thickness", config.crosshairThickness, 1, 6, value -> config.crosshairThickness = Math.round(value));
                y += 24;
                addToggle(controlX, y, controlW, "toggle.crosshair_outline", config.crosshairOutline, value -> config.crosshairOutline = value);
                y += 24;
                addSlider(controlX, y, controlW, "slider.outline_thickness", config.crosshairOutlineThickness, 1, 4, value -> config.crosshairOutlineThickness = Math.round(value));
                if (compactLayout()) {
                    addCompactColorButton(contentLeft, backY, ColorTarget.CROSSHAIR);
                } else {
                    int colorX = colorPickerX(left, panelW);
                    addColorButton(colorX, top + 78, ColorTarget.CROSSHAIR);
                    addColorButton(colorX, top + 102, ColorTarget.CROSSHAIR_OUTLINE);
                }
                addResetButton(contentLeft, contentW, backY, "CROSSHAIR");
                }
            }
            case COLORS -> {
                {
                    addRenderableWidget(new HudButton(contentLeft + 10, top + 56, contentW - 20, 20, tr(colorTarget.labelKey), button -> {
                        ColorTarget[] targets = colorTarget == ColorTarget.CROSSHAIR || colorTarget == ColorTarget.CROSSHAIR_OUTLINE || colorTarget == ColorTarget.CROSSHAIR_BRUSH
                                ? new ColorTarget[]{ColorTarget.CROSSHAIR, ColorTarget.CROSSHAIR_OUTLINE, ColorTarget.CROSSHAIR_BRUSH}
                                : activeModule == null ? ColorTarget.values() : activeModule.colors;
                        int index = java.util.Arrays.asList(targets).indexOf(colorTarget);
                        colorTarget = targets[(index + 1) % targets.length];
                        button.setMessage(tr(colorTarget.labelKey));
                    }));

                }
                int presetW = Math.min(120, Math.max(90, (contentW - 30) / 2));
                HudButton preset = new HudButton(contentLeft + contentW - presetW - 10, backY, presetW, 20, tr("button.clean_preset"), button -> {
                    applyCleanPreset(config);
                    rebuildWidgets();
                });
                preset.setResetStyle(true);
                addRenderableWidget(preset);
            }
            case PROFILES -> { }
            case EXTRAS -> {
                addToggle(contentLeft + 10, y, contentW - 20, "toggle.auto_respawn", config.autoRespawn, value -> config.autoRespawn = value);
                y += 24;
                addToggle(contentLeft + 10, y, contentW - 20, "toggle.auto_reconnect", config.autoReconnect, value -> config.autoReconnect = value);
                y += 24;
                addToggle(contentLeft + 10, y, contentW - 20, "toggle.hide_hud_in_screens", config.hideHudInScreens, value -> config.hideHudInScreens = value);
                y += 24;
                addSlider(contentLeft + 10, y, contentW - 20, "slider.respawn_delay", config.autoRespawnDelayTicks / 20.0f, 1, 5, value -> config.autoRespawnDelayTicks = Math.round(value * 20));
                y += 24;
                addSlider(contentLeft + 10, y, contentW - 20, "slider.reconnect_delay", config.autoReconnectDelaySeconds, 1, 60, value -> config.autoReconnectDelaySeconds = Math.round(value));
                y += 24;
                addSlider(contentLeft + 10, y, contentW - 20, "slider.reconnect_attempts", config.autoReconnectMaxAttempts, 1, 10, value -> config.autoReconnectMaxAttempts = Math.round(value));
                y += 24;
                addToggle(contentLeft + 10, y, contentW - 20, "toggle.auto_reconnect_backoff", config.autoReconnectBackoff, value -> config.autoReconnectBackoff = value);
                addResetButton(contentLeft, contentW, backY, "EXTRAS");
            }
        }

        addRenderableWidget(new HudButton(left + 10, backY, 108, 20, (pixelEditorOpen || page == SettingsPage.COLORS ? tr("button.back") : tr("button.back_editor")), button -> {
            if (pixelEditorOpen) pixelEditorOpen = false;
            else if (page == SettingsPage.COLORS) page = (colorTarget == ColorTarget.CROSSHAIR || colorTarget == ColorTarget.CROSSHAIR_OUTLINE || colorTarget == ColorTarget.CROSSHAIR_BRUSH) ? SettingsPage.CROSSHAIR : SettingsPage.SCOREBOARD;
            else {
                dev.nova.hudfabric.config.HudFabricProfiles.finishEditing();
                settingsOpen = false;
            }
            rebuildWidgets();
        }));
        updateScrollableWidgetVisibility(top + (page == SettingsPage.SCOREBOARD || page == SettingsPage.CROSSHAIR ? 68 : 54), top + contentBottom, left + 122, backY);
    }

    private void updateScrollableWidgetVisibility(int contentTop, int contentBottom, int sidebarRight, int backY) {
        for (var element : children()) {
            if (element instanceof net.minecraft.client.gui.components.AbstractWidget widget) {
                boolean setting = widget instanceof HudSlider || widget instanceof HudButton option && option.toggleLabel != null;
                boolean fixed = !setting && (widget.getX() < sidebarRight || widget.getY() == backY || widget.getY() == backY - 28
                        || widget instanceof HudButton button && button.resetStyle);
                widget.visible = fixed || widget.getY() >= contentTop && widget.getY() + widget.getHeight() <= contentBottom;
                widget.active = widget.visible;
            }
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (settingsOpen && settingsMaxScroll > 0) {
            int next = clamp(settingsScroll - (int) Math.round(verticalAmount * 24.0), 0, settingsMaxScroll);
            if (next != settingsScroll) {
                settingsScroll = next;
                rebuildWidgets();
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public void onClose() {
        dev.nova.hudfabric.config.HudFabricProfiles.finishEditing();
        HudFabricClient.saveActiveServerProfile();
        HudFabricClient.config.save();
        Minecraft.getInstance().gui.setScreen(parent);
    }

    @Override
    public void removed() {
        HudFabricClient.saveActiveServerProfile();
        HudFabricClient.config.save();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubleClick) {
        if (!settingsOpen && click.y() >= height - 36) return super.mouseClicked(click, doubleClick);
        resizePointerX = click.x(); resizePointerY = click.y(); resizeReady = false;
        if (settingsOpen) {
            if (page == SettingsPage.CROSSHAIR && pixelEditorOpen && click.button() == InputConstants.MOUSE_BUTTON_LEFT && selectPixelPalette(click.x(), click.y())) return true;
            if (page == SettingsPage.CROSSHAIR && pixelEditorOpen && (click.button() == InputConstants.MOUSE_BUTTON_LEFT || click.button() == InputConstants.MOUSE_BUTTON_RIGHT) && paintPixel(click.x(), click.y(), click.button() == InputConstants.MOUSE_BUTTON_RIGHT)) { pixelPainting=true; pixelErase=click.button() == InputConstants.MOUSE_BUTTON_RIGHT; return true; }
            if (click.button() == InputConstants.MOUSE_BUTTON_LEFT && handleScrollbarClick(click.x(), click.y())) {
                return true;
            }
            if (((page == SettingsPage.SCOREBOARD && activeModule != null) || page == SettingsPage.CROSSHAIR && !pixelEditorOpen || page == SettingsPage.COLORS) && click.button() == InputConstants.MOUSE_BUTTON_LEFT && handleColorPick(click.x(), click.y())) {
                return true;
            }
            return super.mouseClicked(click, doubleClick);
        }

        HudFabricConfig config = HudFabricClient.config;
        if (click.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            if (config.scoreboardMode == HudFabricConfig.SCOREBOARD_CUSTOM && hasServerScoreboard() && inside(click.x(), click.y(), config.scoreboardX, config.scoreboardY, scoreboardWidth(config), scoreboardHeight(config))) {
                if (inside(click.x(), click.y(), config.scoreboardX + scoreboardWidth(config) - 10, config.scoreboardY + scoreboardHeight(config) - 10, 10, 10)) {
                    dragTarget = DragTarget.SCOREBOARD_RESIZE;
                } else {
                    dragTarget = DragTarget.SCOREBOARD_MOVE;
                    dragOffsetX = (int) click.x() - config.scoreboardX;
                    dragOffsetY = (int) click.y() - config.scoreboardY;
                }
                return true;
            }
            if (config.statsEnabled && inside(click.x(), click.y(), config.statsX, config.statsY, statsWidth(config), statsHeight(config))) {
                if (inside(click.x(), click.y(), config.statsX + statsWidth(config) - 10, config.statsY + statsHeight(config) - 10, 10, 10)) {
                    dragTarget = DragTarget.STATS_RESIZE;
                } else {
                    dragTarget = DragTarget.STATS_MOVE;
                    dragOffsetX = (int) click.x() - config.statsX;
                    dragOffsetY = (int) click.y() - config.statsY;
                }
                return true;
            }
            if (config.coordsEnabled && inside(click.x(), click.y(), config.coordsX, config.coordsY, coordsWidth(config), coordsHeight(config))) {
                dragTarget = inside(click.x(), click.y(), config.coordsX + coordsWidth(config) - 10, config.coordsY + coordsHeight(config) - 10, 10, 10) ? DragTarget.COORDS_RESIZE : DragTarget.COORDS_MOVE;
                dragOffsetX = (int) click.x() - config.coordsX;
                dragOffsetY = (int) click.y() - config.coordsY;
                return true;
            }
            if (config.effectsEnabled && inside(click.x(), click.y(), config.effectsX, config.effectsY, effectsWidth(config), effectsHeight(config))) {
                dragTarget = inside(click.x(), click.y(), config.effectsX + effectsWidth(config) - 10, config.effectsY + effectsHeight(config) - 10, 10, 10) ? DragTarget.EFFECTS_RESIZE : DragTarget.EFFECTS_MOVE;
                dragOffsetX = (int) click.x() - config.effectsX;
                dragOffsetY = (int) click.y() - config.effectsY;
                return true;
            }
            if (config.equipmentEnabled && config.equipmentMode == 1 && config.equipmentHotbarSeparate) {
                for (int i = 0; i < 4; i++) {
                    int sx = equipmentSlotX(config, i), sy = equipmentSlotY(config, i);
                    if (inside(click.x(), click.y(), sx, sy, 22, 22)) {
                        config.equipmentSlotX[i] = sx; config.equipmentSlotY[i] = sy; draggedEquipmentSlot = i;
                        dragTarget = DragTarget.EQUIPMENT_HOTBAR_SLOT_MOVE; dragOffsetX = (int) click.x() - sx; dragOffsetY = (int) click.y() - sy; return true;
                    }
                }
            }
            if (config.equipmentEnabled && config.equipmentMode == 1 && !config.equipmentHotbarSeparate && inside(click.x(), click.y(), hotbarX(config), hotbarY(config), 82, 22)) {
                if (config.equipmentHotbarX < 0) config.equipmentHotbarX = hotbarX(config);
                if (config.equipmentHotbarY < 0) config.equipmentHotbarY = hotbarY(config);
                dragTarget = DragTarget.EQUIPMENT_HOTBAR_MOVE;
                dragOffsetX = (int) click.x() - config.equipmentHotbarX;
                dragOffsetY = (int) click.y() - config.equipmentHotbarY;
                return true;
            }
            if (config.equipmentEnabled && config.equipmentMode == 0 && inside(click.x(), click.y(), config.equipmentX, config.equipmentY, equipmentWidth(config), equipmentHeight(config))) {
                dragTarget = inside(click.x(), click.y(), config.equipmentX + equipmentWidth(config) - 10, config.equipmentY + equipmentHeight(config) - 10, 10, 10) ? DragTarget.EQUIPMENT_RESIZE : DragTarget.EQUIPMENT_MOVE;
                dragOffsetX = (int) click.x() - config.equipmentX;
                dragOffsetY = (int) click.y() - config.equipmentY;
                return true;
            }
            if (config.cpsEnabled && inside(click.x(), click.y(), config.cpsX, config.cpsY, Math.round(config.cpsPanelWidth() * config.cpsScale), Math.round(config.cpsPanelHeight() * config.cpsScale))) {
                dragTarget = inside(click.x(), click.y(), config.cpsX + Math.round(config.cpsPanelWidth() * config.cpsScale) - 10, config.cpsY + Math.round(config.cpsPanelHeight() * config.cpsScale) - 10, 10, 10) ? DragTarget.CPS_RESIZE : DragTarget.CPS_MOVE; dragOffsetX = (int) click.x() - config.cpsX; dragOffsetY = (int) click.y() - config.cpsY; return true;
            }
            if (config.inventoryCountersEnabled && inside(click.x(), click.y(), config.inventoryCountersX, config.inventoryCountersY, Math.round(counterWidth(config) * config.inventoryCountersScale), Math.round(24 * config.inventoryCountersScale))) {
                dragTarget = inside(click.x(), click.y(), config.inventoryCountersX + Math.round((counterWidth(config) - 10) * config.inventoryCountersScale), config.inventoryCountersY + Math.round(14 * config.inventoryCountersScale), 10, 10) ? DragTarget.COUNTERS_RESIZE : DragTarget.COUNTERS_MOVE;
                dragOffsetX = (int) click.x() - config.inventoryCountersX; dragOffsetY = (int) click.y() - config.inventoryCountersY; return true;
            }
            if (config.noteBoardEnabled && inside(click.x(), click.y(), config.noteBoardX, config.noteBoardY, Math.round(noteBoardWidth(config) * config.noteBoardScale), Math.round(noteBoardHeight(config) * config.noteBoardScale))) {
                dragTarget = inside(click.x(), click.y(), config.noteBoardX + Math.round((noteBoardWidth(config) - 10) * config.noteBoardScale), config.noteBoardY + Math.round((noteBoardHeight(config) - 10) * config.noteBoardScale), 10, 10) ? DragTarget.NOTE_RESIZE : DragTarget.NOTE_MOVE;
                dragOffsetX = (int) click.x() - config.noteBoardX; dragOffsetY = (int) click.y() - config.noteBoardY; return true;
            }
            if (config.jumpResetEnabled && config.jumpResetMode == 1 && inside(click.x(), click.y(), config.jumpResetX, config.jumpResetY, Math.round(config.jumpResetWidth * config.jumpResetScale), Math.round(24 * config.jumpResetScale))) { dragTarget = inside(click.x(), click.y(), config.jumpResetX + Math.round(config.jumpResetWidth * config.jumpResetScale) - 10, config.jumpResetY + Math.round(24 * config.jumpResetScale) - 10, 10, 10) ? DragTarget.JUMP_RESET_RESIZE : DragTarget.JUMP_RESET_MOVE; dragOffsetX = (int) click.x() - config.jumpResetX; dragOffsetY = (int) click.y() - config.jumpResetY; return true; }
        }
        return super.mouseClicked(click, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent click, double deltaX, double deltaY) {
        if (settingsOpen) {
            if (pixelPainting && page == SettingsPage.CROSSHAIR && pixelEditorOpen) { paintPixel(click.x(), click.y(), pixelErase); return true; }
            if (scrollbarDragging) {
                updateScrollFromMouse(click.y());
                return true;
            }
            if (((page == SettingsPage.SCOREBOARD && activeModule != null) || page == SettingsPage.CROSSHAIR && !pixelEditorOpen || page == SettingsPage.COLORS) && handleColorPick(click.x(), click.y())) {
                return true;
            }
            return super.mouseDragged(click, deltaX, deltaY);
        }

        HudFabricConfig config = HudFabricClient.config;
        switch (dragTarget) {
            case SCOREBOARD_MOVE -> {
                config.scoreboardX = clamp((int) click.x() - dragOffsetX, 0, Math.max(0, width - scoreboardWidth(config)));
                config.scoreboardY = clamp((int) click.y() - dragOffsetY, 0, Math.max(0, height - scoreboardHeight(config)));
                return true;
            }
            case STATS_MOVE -> {
                config.statsX = clamp((int) click.x() - dragOffsetX, 0, Math.max(0, width - statsWidth(config)));
                config.statsY = clamp((int) click.y() - dragOffsetY, 0, Math.max(0, height - statsHeight(config)));
                return true;
            }
            case COORDS_MOVE -> {
                config.coordsX = clamp((int) click.x() - dragOffsetX, 0, Math.max(0, width - coordsWidth(config)));
                config.coordsY = clamp((int) click.y() - dragOffsetY, 0, Math.max(0, height - coordsHeight(config)));
                return true;
            }
            case EFFECTS_MOVE -> {
                config.effectsX = clamp((int) click.x() - dragOffsetX, 0, Math.max(0, width - effectsWidth(config)));
                config.effectsY = clamp((int) click.y() - dragOffsetY, 0, Math.max(0, height - effectsHeight(config)));
                return true;
            }
            case EQUIPMENT_MOVE -> {
                config.equipmentX = clamp((int) click.x() - dragOffsetX, 0, Math.max(0, width - equipmentWidth(config)));
                config.equipmentY = clamp((int) click.y() - dragOffsetY, 0, Math.max(0, height - equipmentHeight(config)));
                return true;
            }
            case EQUIPMENT_HOTBAR_MOVE -> {
                config.equipmentHotbarX = clamp((int) click.x() - dragOffsetX, 0, Math.max(0, width - 82));
                config.equipmentHotbarY = clamp((int) click.y() - dragOffsetY, 0, Math.max(0, height - 22));
                return true;
            }
            case EQUIPMENT_HOTBAR_SLOT_MOVE -> {
                if (draggedEquipmentSlot >= 0 && draggedEquipmentSlot < 4) {
                    config.equipmentSlotX[draggedEquipmentSlot] = clamp((int) click.x() - dragOffsetX, 0, Math.max(0, width - 22));
                    config.equipmentSlotY[draggedEquipmentSlot] = clamp((int) click.y() - dragOffsetY, 0, Math.max(0, height - 22));
                }
                return true;
            }
            case CPS_MOVE -> {
                config.cpsX = clamp((int) click.x() - dragOffsetX, 0, Math.max(0, width - Math.round(config.cpsPanelWidth() * config.cpsScale)));
                config.cpsY = clamp((int) click.y() - dragOffsetY, 0, Math.max(0, height - Math.round(config.cpsPanelHeight() * config.cpsScale))); return true;
            }
            case COUNTERS_MOVE -> {
                config.inventoryCountersX = clamp((int) click.x() - dragOffsetX, 0, Math.max(0, width - Math.round(counterWidth(config) * config.inventoryCountersScale)));
                config.inventoryCountersY = clamp((int) click.y() - dragOffsetY, 0, Math.max(0, height - Math.round(24 * config.inventoryCountersScale))); return true;
            }
            case COUNTERS_RESIZE -> { return resizeModule(config, click.x(), click.y()); }
            case NOTE_MOVE -> {
                config.noteBoardX = clamp((int) click.x() - dragOffsetX, 0, Math.max(0, width - Math.round(noteBoardWidth(config) * config.noteBoardScale)));
                config.noteBoardY = clamp((int) click.y() - dragOffsetY, 0, Math.max(0, height - Math.round(noteBoardHeight(config) * config.noteBoardScale))); return true;
            }
            case NOTE_RESIZE -> { return resizeModule(config, click.x(), click.y()); }
            case CPS_RESIZE -> { return resizeModule(config, click.x(), click.y()); }
            case JUMP_RESET_MOVE -> { config.jumpResetX = clamp((int) click.x() - dragOffsetX, 0, Math.max(0, width - Math.round(config.jumpResetWidth * config.jumpResetScale))); config.jumpResetY = clamp((int) click.y() - dragOffsetY, 0, Math.max(0, height - Math.round(24 * config.jumpResetScale))); return true; }
            case JUMP_RESET_RESIZE -> { return resizeModule(config, click.x(), click.y()); }
            case SCOREBOARD_RESIZE -> { return resizeModule(config, click.x(), click.y()); }
            case STATS_RESIZE -> { return resizeModule(config, click.x(), click.y()); }
            case COORDS_RESIZE -> { return resizeModule(config, click.x(), click.y()); }
            case EFFECTS_RESIZE -> { return resizeModule(config, click.x(), click.y()); }
            case EQUIPMENT_RESIZE -> { return resizeModule(config, click.x(), click.y()); }
            default -> {
            }
        }
        return super.mouseDragged(click, deltaX, deltaY);
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        if (!settingsOpen && dragTarget != DragTarget.NONE) {
            mouseDragged(new MouseButtonEvent(mouseX, mouseY, new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0)), 0, 0);
        }
        super.mouseMoved(mouseX, mouseY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent click) {
        if (pixelPainting) { HudFabricClient.saveActiveServerProfile(); HudFabricClient.config.save(); }
        pixelPainting = false;
        scrollbarDragging = false;
        dragTarget = DragTarget.NONE;
        draggedEquipmentSlot = -1;
        HudFabricClient.saveActiveServerProfile();
        return super.mouseReleased(click);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, settingsOpen ? 0xA0000000 : 0x70000000);
        if (!settingsOpen) {
            renderHudCanvas(context);
            // Keep the editor toolbar above every draggable HUD preview.
            context.fill(0, height - 36, width, height, 0xFF101A26);
        }
        if (settingsOpen) {
            renderSettingsPanel(context, mouseX, mouseY);
        } else {
            int available = width - 278;
            if (available >= 80) context.text(font, trimToWidth(tr("editor.help").getString(), available), 10, height - 22, 0xFFB8C0D4);
        }
        super.extractRenderState(context, mouseX, mouseY, delta);
    }

    private void renderHudCanvas(GuiGraphicsExtractor context) {
        HudFabricConfig config = HudFabricClient.config;
        if (config.scoreboardMode == HudFabricConfig.SCOREBOARD_CUSTOM && hasServerScoreboard()) {
            renderScoreboardPreview(context, config);
        }
        if (config.statsEnabled) {
            renderStatsPreview(context, config);
        }
        if (config.coordsEnabled) {
            List<String> coordsPreview = coordsPreviewLines(config);
            if (!coordsPreview.isEmpty()) HudFabricRenderer.renderTextPanel(context, font, config.coordsX, config.coordsY, config.coordsScale, Math.max(config.coordsWidth, (config.coordsShowLight || config.coordsShowTime) ? 116 : 92), config.coordsRadius, config.coordsBackground, config.coordsText, coordsPreview);
            renderHandle(context, config.coordsX + coordsWidth(config), config.coordsY + coordsHeight(config));
        }
        if (config.effectsEnabled) {
            HudFabricRenderer.previewEffects(context, font, config);
            renderHandle(context, config.effectsX + effectsWidth(config), config.effectsY + effectsHeight(config));
        }
        if (config.equipmentEnabled) {
            if (config.equipmentMode == 1) renderEquipmentHotbarPreview(context, config);
            else {
                HudFabricRenderer.previewEquipment(context, font, config);
                renderHandle(context, config.equipmentX + equipmentWidth(config), config.equipmentY + equipmentHeight(config));
            }
        }
        if (config.cpsEnabled) { renderCpsPreview(context, config); renderHandle(context, config.cpsX + Math.round(config.cpsPanelWidth() * config.cpsScale), config.cpsY + Math.round(config.cpsPanelHeight() * config.cpsScale)); }
        if (config.inventoryCountersEnabled) renderInventoryCountersPreview(context, config);
        if (config.noteBoardEnabled) renderNoteBoardPreview(context, config);
        if (config.jumpResetEnabled && config.jumpResetMode == 1) { renderSimplePreview(context, config.jumpResetX, config.jumpResetY, config.jumpResetScale, config.jumpResetWidth, 24, config.jumpResetRadius, config.jumpResetBackground, config.jumpResetText, List.of(tr("jump_reset.perfect").getString())); renderHandle(context, config.jumpResetX + Math.round(config.jumpResetWidth * config.jumpResetScale), config.jumpResetY + Math.round(24 * config.jumpResetScale)); }
    }

    private void renderInventoryCountersPreview(GuiGraphicsExtractor context, HudFabricConfig config) {
        int counterWidth = counterWidth(config);
        context.pose().pushMatrix(); context.pose().translate(config.inventoryCountersX, config.inventoryCountersY); context.pose().scale(config.inventoryCountersScale, config.inventoryCountersScale);
        if (!HudUi.itemsReady()) HudUi.panel(context, counterWidth, 24, 4, 0xC80A1020, 0);
        else HudFabricRenderer.drawCounters(context, font, counterWidth, 3, new net.minecraft.world.item.ItemStack(Items.ARROW), 16);
        context.pose().popMatrix();
        renderHandle(context, config.inventoryCountersX + Math.round(counterWidth * config.inventoryCountersScale), config.inventoryCountersY + Math.round(24 * config.inventoryCountersScale));
    }

    private int counterWidth(HudFabricConfig config) {
        if (!config.inventoryCountersHideArrowWithoutBow || Minecraft.getInstance().player == null) return 106;
        var player = Minecraft.getInstance().player;
        var main = player.getMainHandItem().getItem();
        var offhand = player.getOffhandItem().getItem();
        return main == Items.BOW || main == Items.CROSSBOW || offhand == Items.BOW || offhand == Items.CROSSBOW ? 106 : 52;
    }

    private void renderNoteBoardPreview(GuiGraphicsExtractor context, HudFabricConfig config) {
        int w = noteBoardWidth(config), h = noteBoardHeight(config);
        context.pose().pushMatrix(); context.pose().translate(config.noteBoardX, config.noteBoardY); context.pose().scale(config.noteBoardScale, config.noteBoardScale);
        context.fill(3, 4, w, h, 0x88000000); context.fill(0, 0, w - 2, h - 2, 0xFF382317);
        context.fill(2, 2, w - 4, h - 4, 0xFF9A6036); context.fill(4, 4, w - 6, h - 6, 0xFF52321E);
        for (int y = 6; y < h - 7; y += 9) context.fill(4, y, w - 6, y + 1, y / 9 % 2 == 0 ? 0x557F4D2D : 0x55613720);
        context.fill(7, 7, w - 9, h - 9, 0xFF986A43);
        for (int y = 10; y < h - 11; y += 8) { int offset = (y / 8 % 2) * 5; for (int x = 11 + offset; x < w - 12; x += 13) context.fill(x, y, x + 1, y + 1, 0x55754B30); }
        context.fill(10, 10, w - 12, h - 12, 0xFFFFE9B7); context.fill(11, 11, w - 13, h - 13, 0xFFFFF3D4);
        context.fill(w / 2 - 2, 7, w / 2 + 2, 11, 0xFF7D211B); context.fill(w / 2 - 1, 7, w / 2 + 1, 9, 0xFFE35D44);
        context.text(font, tr("module.note_board").getString(), 15, 14, 0xFF56351F, false);
        List<String> lines = config.noteBoardText == null || config.noteBoardText.isBlank()
                ? List.of(tr("note.empty").getString())
                : NoteBoardLayout.lines(config.noteBoardText, w - 30, font::width, font);
        for (int i = 0; i < lines.size(); i++) { int lineY = 31 + i * 12; context.fill(14, lineY + 10, w - 14, lineY + 11, 0x557B6547); context.text(font, lines.get(i), 15, lineY, 0xFF3D3023, false); }
        context.pose().popMatrix();
        renderHandle(context, config.noteBoardX + Math.round(w * config.noteBoardScale), config.noteBoardY + Math.round(h * config.noteBoardScale));
    }

    private int noteBoardWidth(HudFabricConfig config) {
        int width = 180;
        if (config.noteBoardText != null) for (String line : config.noteBoardText.split("\\n")) width = Math.max(width, Math.min(320, font.width(line) + 30));
        return width;
    }

    private int noteBoardHeight(HudFabricConfig config) {
        return NoteBoardLayout.height(NoteBoardLayout.lines(config.noteBoardText, noteBoardWidth(config) - 30, font::width, font));
    }

    private void renderScoreboardPreview(GuiGraphicsExtractor context, HudFabricConfig config) {
        // The editor shows the real board of the server, drawn like in game.
        HudFabricRenderer.renderBoardAt(context, Minecraft.getInstance(), config);
        renderHandle(context, config.scoreboardX + scoreboardWidth(config), config.scoreboardY + scoreboardHeight(config));
    }

    private void renderStatsPreview(GuiGraphicsExtractor context, HudFabricConfig config) {
        context.pose().pushMatrix();
        context.pose().translate(config.statsX, config.statsY);
        context.pose().scale(config.statsScale, config.statsScale);
        HudFabricRenderer.drawStats(context, font, config, Minecraft.getInstance().getFps(), currentPing());
        context.pose().popMatrix();
        renderHandle(context, config.statsX + statsWidth(config), config.statsY + statsHeight(config));
    }

    private void renderCpsPreview(GuiGraphicsExtractor context, HudFabricConfig config) {
        context.pose().pushMatrix(); context.pose().translate(config.cpsX, config.cpsY); context.pose().scale(config.cpsScale, config.cpsScale);
        if (config.cpsShowKeystrokes) HudUi.panel(context, config.cpsPanelWidth(), 90, config.cpsRadius, config.cpsBackground, 0);
        if (config.cpsShowKeystrokes) {
            int cell = (config.cpsPanelWidth() - 20) / 3;
            previewKey(context, config, "W", 10 + cell + 2, 6, cell);
            previewKey(context, config, "A", 8, 26, cell);
            previewKey(context, config, "S", 10 + cell, 26, cell);
            previewKey(context, config, "D", 12 + cell * 2, 26, cell);
            previewKey(context, config, "SPACE", 8, 46, config.cpsPanelWidth() - 16);
            if (config.cpsDisplayMode == 0) {
                int half = (config.cpsPanelWidth() - 18) / 2;
                previewKey(context, config, "L 8", 8, 66, half);
                previewKey(context, config, "R 4", 10 + half, 66, half);
            } else {
                previewKey(context, config, config.cpsDisplayMode == 1 ? "L 8" : "R 4", 8, 66, config.cpsPanelWidth() - 16);
            }
            context.pose().popMatrix();
            return;
        }
        HudFabricRenderer.drawCps(context, font, config, config.cpsWidth, 8, 4);
        context.pose().popMatrix();
    }

    private void previewKey(GuiGraphicsExtractor context, HudFabricConfig config, String label, int x, int y, int width) {
        HudFabricRenderer.drawKey(context, font, config, label, x, y, width, 18, config.cpsKeyIdleColor);
    }

    private void renderEquipmentHotbarPreview(GuiGraphicsExtractor context, HudFabricConfig config) {
        int x = hotbarX(config), y = hotbarY(config);
        if (config.equipmentHotbarBackground && !config.equipmentHotbarSeparate) fillSoftRect(context, x, y, 82, 22, 4, 0xB0101218);
        for (int i = 0; i < 4; i++) {
            int baseX = config.equipmentHotbarSeparate ? equipmentSlotX(config, i) : x + i * 20;
            int baseY = config.equipmentHotbarSeparate ? equipmentSlotY(config, i) : y;
            if (config.equipmentHotbarBackground && config.equipmentHotbarSeparate) drawIndependentSlot(context, baseX, baseY);
            int slotX = baseX + 4;
            context.fill(slotX, baseY + 3, slotX + 16, baseY + 17, 0x332A3142);
            int bar = 13 - i * 2;
            if (i > 0) { context.fill(slotX + 1, baseY + 18, slotX + 14, baseY + 20, 0xFF000000); context.fill(slotX + 1, baseY + 18, slotX + 1 + bar, baseY + 19, i < 3 ? 0xFF65D94F : 0xFFFFAA33); }
        }
    }

    private static void drawIndependentSlot(GuiGraphicsExtractor context, int x, int y) {
        Identifier hotbar = Identifier.withDefaultNamespace("hud/hotbar");
        context.blitSprite(RenderPipelines.GUI_TEXTURED, hotbar, 182, 22, 20, 0, x, y, 20, 22, 0xFFFFFFFF);
    }

    private int hotbarX(HudFabricConfig config) {
        if (config.equipmentHotbarX >= 0) return clamp(config.equipmentHotbarX, 0, Math.max(0, width - 82));
        boolean offhandOnLeft = Minecraft.getInstance().player == null || Minecraft.getInstance().player.getMainArm() == net.minecraft.world.entity.HumanoidArm.RIGHT;
        return Math.max(0, width / 2 - 91 - 88 - (offhandOnLeft ? 29 : 0));
    }

    private int hotbarY(HudFabricConfig config) {
        return config.equipmentHotbarY < 0 ? Math.max(0, height - 22) : clamp(config.equipmentHotbarY, 0, Math.max(0, height - 22));
    }
    private int equipmentSlotX(HudFabricConfig c, int i) { return c.equipmentSlotX[i] < 0 ? hotbarX(c) + i * 20 : clamp(c.equipmentSlotX[i], 0, Math.max(0, width - 22)); }
    private int equipmentSlotY(HudFabricConfig c, int i) { return c.equipmentSlotY[i] < 0 ? hotbarY(c) : clamp(c.equipmentSlotY[i], 0, Math.max(0, height - 22)); }

    private void renderSimplePreview(GuiGraphicsExtractor context, int x, int y, float scale, int panelW, int panelH, int radius, int background, int textColor, List<String> lines) {
        context.pose().pushMatrix();
        context.pose().translate(x, y);
        context.pose().scale(scale, scale);
        HudUi.panel(context, panelW, panelH, radius, background, HudUi.GREEN);
        int lineY = (panelH - lines.size() * 11) / 2 + 2;
        for (String line : lines) {
            context.text(font, line, Math.max(8, (panelW - font.width(line)) / 2), lineY, textColor);
            lineY += 11;
        }
        context.pose().popMatrix();
    }

    private void renderSettingsPanel(GuiGraphicsExtractor context, int mouseX, int mouseY) {
        int panelW = settingsPanelWidth();
        int panelH = settingsPanelHeight();
        int left = (width - panelW) / 2;
        int top = (height - panelH) / 2;
        int contentLeft = left + 132;
        int contentW = panelW - 142;
        String editing = dev.nova.hudfabric.config.HudFabricProfiles.isEditing() ? tr("profiles.editing", dev.nova.hudfabric.config.HudFabricProfiles.activeName()).getString() : "HUD Fabric  •  " + displayVersion();
        HudUi.frame(context, font, left, top, panelW, panelH, activeModule != null && page == SettingsPage.SCOREBOARD ? tr(activeModule.labelKey).getString() : tr(page.titleKey).getString(), editing, 0xFF93A1B3);
        if (page == SettingsPage.SCOREBOARD) {
            if (activeModule == null) {
                int on = 0;
                for (HudModule module : HudModule.values()) if (module.enabled(HudFabricClient.config)) on++;
                String count = tr("modules.count", on, HudModule.values().length).getString();
                context.text(font, trimToWidth(tr("modules.hint").getString(), contentW - 34 - font.width(count)), contentLeft + 12, top + 57, 0xFF93A1B3);
                context.text(font, count, contentLeft + contentW - 12 - font.width(count), top + 57, HudUi.GREEN);
            } else {
                int half = contentW / 2;
                fillSoftRect(context, contentLeft + 6, top + 52, compactLayout() ? contentW - 12 : half - 12, panelH - 96, 7, 0x8019212F);
                if (!compactLayout()) fillSoftRect(context, contentLeft + half, top + 52, half - 6, panelH - 96, 7, 0x8019212F);
                context.text(font, tr("modules.options"), contentLeft + 16, top + 57, BLUE);
                renderModulePreview(context, contentLeft + 16, half - 32, top, panelH);
                if (!compactLayout()) {
                    context.text(font, activeModule == HudModule.JUMP_RESET ? tr(activeModule.labelKey) : tr("modules.appearance"), contentLeft + half + 10, top + 57, BLUE);
                    if (activeModule.colors.length > 0) {
                        int pickerX = colorPickerX(left, panelW);
                    renderColorPicker(context, pickerX, colorPickerY(top), contentW / 2 - 34, colorTarget.get(HudFabricClient.config));
                    }
                }
            }
        }
        if (page == SettingsPage.COLORS) {
            fillSoftRect(context, contentLeft + 6, top + 80, contentW - 12, panelH - 118, 7, 0x8019212F);
            renderColorPicker(context, colorPickerX(left, panelW), colorPickerY(top), contentW - 24, colorTarget.get(HudFabricClient.config));
        }
        if (page == SettingsPage.CROSSHAIR) {
            int half = contentW / 2;
            fillSoftRect(context, contentLeft + 6, top + 52, compactLayout() ? contentW - 12 : half - 12, panelH - 96, 7, 0x8019212F);
            if (!compactLayout()) fillSoftRect(context, contentLeft + half, top + 52, half - 6, panelH - 96, 7, 0x8019212F);
            context.text(font, tr("title.crosshair"), contentLeft + 16, top + 57, BLUE);
            if (pixelEditorOpen) { int helpX=contentLeft+half+10, helpWidth=Math.max(40,contentW-half-28); drawWrappedLabel(context,tr("crosshair.editor.title").getString(),helpX,top+57,helpWidth,BLUE); var help = font.split(tr("crosshair.editor.help"), helpWidth); for (int i = 0; i < help.size(); i++) context.text(font, help.get(i), helpX, top + 68 + i * 10, 0xFF9DB6BD); }
            if (pixelEditorOpen) { int cell=pixelCell(), gx=pixelX(), gy=pixelY(); for(int yy=0;yy<17;yy++) for(int xx=0;xx<17;xx++){int x0=gx+xx*cell,y0=gy+yy*cell;context.fill(x0,y0,x0+cell-1,y0+cell-1,0xFF263844);int col=HudFabricClient.config.crosshairPixel(xx,yy);if((col>>>24)!=0)context.fill(x0+1,y0+1,x0+cell-1,y0+cell-1,col);} int[] palette={BLUE,0xFF63A8FF,0xFFB58AFF,0xFF77E39B,0xFFFF6B7A,0xFFFFC857,0xFFF2F8FA,0xFF202A36};int px=gx+(17*cell-8*17)/2,py=gy+17*cell+12;for(int i=0;i<8;i++){int x0=px+(i%8)*17,y0=py+(i/8)*17;if(HudFabricClient.config.crosshairBrushColor==palette[i])context.fill(x0-1,y0-1,x0+15,y0+15,BLUE);context.fill(x0,y0,x0+14,y0+14,palette[i]);} } else if (!compactLayout()) {
                context.text(font, tr("modules.appearance"), contentLeft + half + 10, top + 57, BLUE);
                int pickerX = colorPickerX(left, panelW);
                renderColorPicker(context, pickerX, colorPickerY(top), contentW / 2 - 34, colorTarget.get(HudFabricClient.config));
            }
        }
        if (!crosshairNotice.isEmpty() && System.currentTimeMillis() > crosshairNoticeUntil) crosshairNotice = "";
        if ((page == SettingsPage.CROSSHAIR || page == SettingsPage.EXTRAS || page == SettingsPage.SCOREBOARD && activeModule == HudModule.REFERENCE_IMAGE) && !crosshairNotice.isEmpty()) {
            int noticeColor = crosshairNotice.endsWith(".error") ? 0xFFFF7B86 : 0xFF9DB6BD;
            context.text(font, Component.literal(trimToWidth(tr(crosshairNotice).getString(), contentW - 20)), contentLeft + 10, top + panelH - 54, noticeColor);
        }
        if (settingsMaxScroll > 0) {
            int trackTop = scrollbarTrackTop();
            int trackBottom = scrollbarTrackBottom();
            int thumbH = scrollbarThumbHeight();
            int thumbY = scrollbarThumbY();
            fillSoftRect(context, left + panelW - 6, trackTop, 3, trackBottom - trackTop, 1, 0x55384964);
            fillSoftRect(context, left + panelW - 7, thumbY, 5, thumbH, 2, BLUE);
        }
    }

    private boolean handleScrollbarClick(double mouseX, double mouseY) {
        if (settingsMaxScroll <= 0) return false;
        int x = (width + settingsPanelWidth()) / 2 - 12;
        int trackTop = scrollbarTrackTop();
        int trackBottom = scrollbarTrackBottom();
        if (!inside(mouseX, mouseY, x, trackTop, 12, trackBottom - trackTop)) return false;
        int thumbY = scrollbarThumbY();
        int thumbH = scrollbarThumbHeight();
        scrollbarDragOffset = mouseY >= thumbY && mouseY < thumbY + thumbH ? (int) mouseY - thumbY : thumbH / 2;
        scrollbarDragging = true;
        updateScrollFromMouse(mouseY);
        return true;
    }

    private void updateScrollFromMouse(double mouseY) {
        int travel = scrollbarTrackBottom() - scrollbarTrackTop() - scrollbarThumbHeight();
        int next = travel <= 0 ? 0 : Math.round(((float) mouseY - scrollbarDragOffset - scrollbarTrackTop()) * settingsMaxScroll / travel);
        next = clamp(next, 0, settingsMaxScroll);
        if (next != settingsScroll) {
            settingsScroll = next;
            rebuildWidgets();
        }
    }

    private int scrollbarTrackTop() { return (height - settingsPanelHeight()) / 2 + 56; }
    private int scrollbarTrackBottom() { return (height + settingsPanelHeight()) / 2 - 38; }
    private int scrollbarThumbHeight() {
        int track = scrollbarTrackBottom() - scrollbarTrackTop();
        return Math.max(24, Math.round(track * track / (float) (track + settingsMaxScroll)));
    }
    private int scrollbarThumbY() {
        int travel = scrollbarTrackBottom() - scrollbarTrackTop() - scrollbarThumbHeight();
        return scrollbarTrackTop() + Math.round(travel * (settingsScroll / (float) settingsMaxScroll));
    }

    /** Shows the open module with its current settings when there is room below the options. */
    private void renderModulePreview(GuiGraphicsExtractor context, int x, int w, int top, int panelH) {
        String id = activeModule.name().toLowerCase(java.util.Locale.ROOT);
        if (compactLayout() || settingsMaxScroll > 0 || !HudPreview.MODULES.contains(id)) return;
        int y = top + 80;
        for (var element : children()) if (element instanceof net.minecraft.client.gui.components.AbstractWidget widget && widget.visible && widget.getX() == x) y = Math.max(y, widget.getY() + widget.getHeight());
        y += 8;
        int h = top + panelH - 50 - y;
        if (h < 36) return;
        HudUi.round(context, x, y, w, h, 4, 0x80263B52);
        HudUi.outline(context, x, y, w, h, 4, BORDER);
        HudPreview.single(context, font, HudFabricClient.config, id, x + 8, y + 5, w - 16, h - 10);
    }

    private void renderColorPicker(GuiGraphicsExtractor context, int x, int y, int width, int color) {
        int square = colorPickerSquare(settingsPanelWidth());
        float hue = rgbToHue(color);
        for (int xx = 0; xx < square; xx += 2) {
            for (int yy = 0; yy < square; yy += 2) {
                float sat = xx / (float) (square - 1);
                float val = 1.0f - yy / (float) (square - 1);
                context.fill(x + xx, y + yy, x + xx + 2, y + yy + 2, hsvToRgb(hue, sat, val, alpha(color)));
            }
        }
        int hueX = x + square + 10;
        for (int yy = 0; yy < square; yy += 2) {
            context.fill(hueX, y + yy, hueX + 12, y + yy + 2, hsvToRgb(yy / (float) square, 1.0f, 1.0f, 255));
        }
        int alphaY = y + square + 8;
        for (int xx = 0; xx < square; xx += 2) {
            context.fill(x + xx, alphaY, x + xx + 2, alphaY + 10, withAlpha(color, Math.round(xx / (float) square * 255)));
        }
        int previewX = x + square + 28;
        fillSoftRect(context, previewX, y, 26, 26, 4, color);
        int labelWidth = Math.max(16, (this.width + settingsPanelWidth()) / 2 - previewX - 16);
        int inputY = alphaY + 18;
        int boxW = compactLayout() ? 32 : 48;
        int step = boxW + 4;
        drawNumberBox(context, x, inputY, "R", (color >> 16) & 255, boxW);
        drawNumberBox(context, x + step, inputY, "G", (color >> 8) & 255, boxW);
        drawNumberBox(context, x + step * 2, inputY, "B", color & 255, boxW);
        drawNumberBox(context, x + step * 3, inputY, "A", alpha(color), boxW);
    }

    private int colorTargetColumns(int panelW) {
        return 1;
    }

    private int colorTargetWidth(int panelW) {
        return 194;
    }

    private int colorPickerX(int left, int panelW) {
        if (compactLayout() || page == SettingsPage.COLORS) return left + 142;
        return left + 132 + (panelW - 142) / 2 + 10;
    }

    private boolean compactLayout() { return settingsPanelWidth() < 600; }

    private int colorPickerY(int top) {
        return switch (page) {
            case SCOREBOARD -> top + 108 + (activeModule == null ? 0 : activeModule.colors.length * 24);
            case CROSSHAIR -> top + 144;
            case COLORS -> top + 88;
            case EXTRAS, PROFILES -> top + 132;
        };
    }
    private int colorPickerSquare(int panelW) {
        int contentW = panelW - 142;
        int top = (height - settingsPanelHeight()) / 2;
        int availableHeight = settingsPanelHeight() - (page == SettingsPage.COLORS ? 76 : 92) - (colorPickerY(top) - top);
        // room for the hue bar and the preview swatch next to the square
        int availableWidth = page == SettingsPage.COLORS ? contentW - 100 : contentW / 2 - 96;
        return Math.max(0, Math.min(page == SettingsPage.COLORS ? 140 : 112, Math.min(availableWidth, availableHeight)));
    }

    private boolean handleColorPick(double mouseX, double mouseY) {
        int panelW = settingsPanelWidth();
        int left = (width - panelW) / 2;
        int top = (height - settingsPanelHeight()) / 2;
        int x = colorPickerX(left, panelW);
        int y = colorPickerY(top);
        int square = colorPickerSquare(panelW);
        HudFabricConfig config = HudFabricClient.config;
        int current = colorTarget.get(config);
        float hue = rgbToHue(current);

        if (inside(mouseX, mouseY, x, y, square, square)) {
            float sat = clamp((float) ((mouseX - x) / square), 0.0f, 1.0f);
            float val = 1.0f - clamp((float) ((mouseY - y) / square), 0.0f, 1.0f);
            colorTarget.set(config, hsvToRgb(hue, sat, val, alpha(current)));
            return true;
        }
        if (inside(mouseX, mouseY, x + square + 10, y, 12, square)) {
            hue = clamp((float) ((mouseY - y) / square), 0.0f, 1.0f);
            float[] sv = rgbToSatVal(current);
            colorTarget.set(config, hsvToRgb(hue, sv[0], sv[1], alpha(current)));
            return true;
        }
        if (inside(mouseX, mouseY, x, y + square + 8, square, 10)) {
            int alpha = Math.round(clamp((float) ((mouseX - x) / square), 0.0f, 1.0f) * 255);
            colorTarget.set(config, withAlpha(current, alpha));
            return true;
        }
        return false;
    }

    private boolean handleColorTargetClick(double mouseX, double mouseY) {
        int panelW = settingsPanelWidth();
        int left = (width - panelW) / 2;
        int top = (height - settingsPanelHeight()) / 2;
        int x = left + 142;
        int y = top + 58;
        int columns = colorTargetColumns(panelW);
        int targetW = colorTargetWidth(panelW);
        int i = 0;
        for (ColorTarget target : ColorTarget.values()) {
            int tx = x + (i % columns) * (targetW + 8);
            int ty = y + (i / columns) * 40;
            if (inside(mouseX, mouseY, tx, ty, targetW, 36)) {
                colorTarget = target;
                return true;
            }
            i++;
        }
        return false;
    }

    private int settingsPanelWidth() {
        return Math.max(1, Math.min(900, width - 24));
    }

    private static String displayVersion() {
        return FabricLoader.getInstance().getModContainer("hudfabric")
                .map(mod -> mod.getMetadata().getVersion().getFriendlyString().replaceFirst("-\\d+$", ""))
                .orElse("1.0.7");
    }

    private int settingsPanelHeight() {
        return Math.max(1, Math.min(520, height - 24));
    }
    private int moduleGridContentEnd() {
        int columns = compactLayout() ? 2 : 3;
        int rows = (HudModule.values().length + columns - 1) / columns;
        int cardHeight = compactLayout() ? 24 : 38;
        int rowStep = compactLayout() ? 28 : 48;
        return 78 + (compactLayout() ? -8 : 8) + (rows - 1) * rowStep + cardHeight;
    }

    private boolean hasServerScoreboard() {
        Minecraft client = Minecraft.getInstance();
        return client.level != null && client.level.getScoreboard().getDisplayObjective(DisplaySlot.SIDEBAR) != null;
    }

    private void renderColorTargets(GuiGraphicsExtractor context, int x, int y) {
        int panelW = settingsPanelWidth();
        int columns = colorTargetColumns(panelW);
        int targetW = colorTargetWidth(panelW);
        int i = 0;
        for (ColorTarget target : ColorTarget.values()) {
            int tx = x + (i % columns) * (targetW + 8);
            int ty = y + (i / columns) * 40;
            int color = target.get(HudFabricClient.config);
            if (target == colorTarget) {
                fillSoftRect(context, tx - 2, ty - 2, targetW + 4, 38, 4, 0xFF6D7CFF);
            }
            fillSoftRect(context, tx, ty, targetW, 36, 3, target == colorTarget ? CONTROL_HOVER : CONTROL);
            fillSoftRect(context, tx + 4, ty + 10, 14, 14, 2, color);
            drawWrappedLabel(context, tr(target.labelKey).getString(), tx + 24, ty + 7, targetW - 30, 0xFFCDD3E2);
            i++;
        }
    }

    private String fitLabel(String label, int maxWidth) {
        if (font.width(label) <= maxWidth) {
            return label;
        }
        return font.plainSubstrByWidth(label, Math.max(8, maxWidth - font.width("..."))) + "...";
    }

    private void drawWrappedLabel(GuiGraphicsExtractor context, String text, int x, int y, int maxWidth, int color) {
        StringBuilder line = new StringBuilder();
        int lineY = y;
        for (String word : text.split("\\s+")) {
            String candidate = line.isEmpty() ? word : line + " " + word;
            if (!line.isEmpty() && font.width(candidate) > maxWidth) {
                context.text(font, Component.literal(line.toString()), x, lineY, color);
                lineY += 10;
                line.setLength(0);
            }
            if (!line.isEmpty()) line.append(' ');
            line.append(font.width(word) > maxWidth ? font.plainSubstrByWidth(word, maxWidth) : word);
        }
        if (!line.isEmpty()) context.text(font, Component.literal(line.toString()), x, lineY, color);
    }
    private void drawNumberBox(GuiGraphicsExtractor context, int x, int y, String label, int value, int boxW) {
        HudUi.round(context, x, y, boxW, 18, 4, CONTROL);
        HudUi.outline(context, x, y, boxW, 18, 4, BORDER);
        String text = label + " " + value;
        context.text(font, text, x + boxW / 2 - font.width(text) / 2, y + 5, WHITE, false);

    }

    private List<PlayerScoreEntry> scoreboardEntries(Objective objective) {
        if (objective == null || Minecraft.getInstance().level == null) {
            return List.of();
        }
        Scoreboard scoreboard = Minecraft.getInstance().level.getScoreboard();
        return scoreboard.listPlayerScores(objective).stream()
                .filter(entry -> entry.value() != 0 || entry.display() != null)
                .sorted(Comparator.comparingInt(PlayerScoreEntry::value).reversed())
                .limit(15)
                .toList();
    }

    // Resize from the original click and dimensions to prevent cumulative drift.
    private boolean resizeModule(HudFabricConfig c, double mouseX, double mouseY) {
        if (!resizeReady) {
            float[] bounds = switch (dragTarget) {
                case SCOREBOARD_RESIZE -> new float[] {c.scoreboardX, c.scoreboardY, c.scoreboardScale, scoreboardWidth(c) / c.scoreboardScale, Math.max(42, scoreboardBaseHeight())};
                case STATS_RESIZE -> new float[] {c.statsX, c.statsY, c.statsScale, 82, 32};
                case COORDS_RESIZE -> new float[] {c.coordsX, c.coordsY, c.coordsScale, c.coordsWidth, Math.max(1, coordsHeight(c) / c.coordsScale)};
                case EFFECTS_RESIZE -> new float[] {c.effectsX, c.effectsY, c.effectsScale, c.effectsWidth, c.effectsDurationBars ? 86 : 74};
                case EQUIPMENT_RESIZE -> new float[] {c.equipmentX, c.equipmentY, c.equipmentScale, c.equipmentWidth, 96};
                case CPS_RESIZE -> new float[] {c.cpsX, c.cpsY, c.cpsScale, c.cpsWidth, c.cpsPanelHeight()};
                case COUNTERS_RESIZE -> new float[] {c.inventoryCountersX, c.inventoryCountersY, c.inventoryCountersScale, counterWidth(c), 24};
                case NOTE_RESIZE -> new float[] {c.noteBoardX, c.noteBoardY, c.noteBoardScale, noteBoardWidth(c), noteBoardHeight(c)};
                case JUMP_RESET_RESIZE -> new float[] {c.jumpResetX, c.jumpResetY, c.jumpResetScale, c.jumpResetWidth, 24};
                default -> null;
            };
            if (bounds == null) return false;
            resizeX = (int) bounds[0]; resizeY = (int) bounds[1];
            resizeScale = bounds[2]; resizeBaseWidth = bounds[3]; resizeBaseHeight = bounds[4];
            resizeReady = true;
        }
        float dx = (float) (mouseX - resizePointerX), dy = (float) (mouseY - resizePointerY);
        boolean scaleOnly = dragTarget == DragTarget.STATS_RESIZE || dragTarget == DragTarget.COUNTERS_RESIZE || dragTarget == DragTarget.NOTE_RESIZE;
        float change = dy / resizeBaseHeight;
        if (scaleOnly && Math.abs(dx / Math.max(1, resizeBaseWidth)) > Math.abs(change)) change = dx / Math.max(1, resizeBaseWidth);
        float scale = clamp(resizeScale + change, 0.5f, 2.5f);
        scale = Math.min(scale, Math.max(0.5f, (height - resizeY) / resizeBaseHeight));
        if (scaleOnly) scale = Math.min(scale, Math.max(0.5f, (width - resizeX) / Math.max(1f, resizeBaseWidth)));
        int newWidth = Math.round((resizeBaseWidth * resizeScale + dx) / scale);
        int x = resizeX, y = resizeY;
        switch (dragTarget) {
            case SCOREBOARD_RESIZE -> { if (Math.abs(dx) >= 1) { c.scoreboardAutoWidth = false; c.scoreboardWidth = clamp(newWidth, 90, 420); } c.scoreboardScale = scale; c.scoreboardX = clamp(x, 0, Math.max(0, width - scoreboardWidth(c))); c.scoreboardY = clamp(y, 0, Math.max(0, height - scoreboardHeight(c))); }
            case STATS_RESIZE -> { c.statsScale = scale; c.statsX = clamp(x, 0, Math.max(0, width - statsWidth(c))); c.statsY = clamp(y, 0, Math.max(0, height - statsHeight(c))); }
            case COORDS_RESIZE -> { c.coordsWidth = clamp(newWidth, (c.coordsShowLight || c.coordsShowTime) ? 116 : 92, 280); c.coordsScale = scale; c.coordsX = clamp(x, 0, Math.max(0, width - coordsWidth(c))); c.coordsY = clamp(y, 0, Math.max(0, height - coordsHeight(c))); }
            case EFFECTS_RESIZE -> { c.effectsWidth = clamp(newWidth, 110, 320); c.effectsScale = scale; c.effectsX = clamp(x, 0, Math.max(0, width - effectsWidth(c))); c.effectsY = clamp(y, 0, Math.max(0, height - effectsHeight(c))); }
            case EQUIPMENT_RESIZE -> { c.equipmentWidth = clamp(newWidth, 130, 320); c.equipmentScale = scale; c.equipmentX = clamp(x, 0, Math.max(0, width - equipmentWidth(c))); c.equipmentY = clamp(y, 0, Math.max(0, height - equipmentHeight(c))); }
            case CPS_RESIZE -> { c.cpsWidth = clamp(newWidth, 72, 240); c.cpsScale = scale; c.cpsX = clamp(x, 0, Math.max(0, width - Math.round(c.cpsPanelWidth() * scale))); c.cpsY = clamp(y, 0, Math.max(0, height - Math.round(c.cpsPanelHeight() * scale))); }
            case COUNTERS_RESIZE -> { c.inventoryCountersScale = scale; c.inventoryCountersX = clamp(x, 0, Math.max(0, width - Math.round(counterWidth(c) * scale))); c.inventoryCountersY = clamp(y, 0, Math.max(0, height - Math.round(24 * scale))); }
            case NOTE_RESIZE -> { c.noteBoardScale = scale; c.noteBoardX = clamp(x, 0, Math.max(0, width - Math.round(noteBoardWidth(c) * scale))); c.noteBoardY = clamp(y, 0, Math.max(0, height - Math.round(noteBoardHeight(c) * scale))); }
            case JUMP_RESET_RESIZE -> { c.jumpResetWidth = clamp(newWidth, 92, 260); c.jumpResetScale = scale; c.jumpResetX = clamp(x, 0, Math.max(0, width - Math.round(c.jumpResetWidth * scale))); c.jumpResetY = clamp(y, 0, Math.max(0, height - Math.round(24 * scale))); }
            default -> { return false; }
        }
        return true;
    }

    private int scoreboardBaseHeight() {
        return HudFabricRenderer.scoreboardSize(Minecraft.getInstance(), HudFabricClient.config, width)[1];
    }

    private int scoreboardWidth(HudFabricConfig config) {
        return Math.round(HudFabricRenderer.scoreboardSize(Minecraft.getInstance(), config, width)[0] * config.scoreboardScale);
    }

    private int scoreboardHeight(HudFabricConfig config) {
        return Math.round(scoreboardBaseHeight() * config.scoreboardScale);
    }

    private int statsWidth(HudFabricConfig config) {
        return Math.round(82 * config.statsScale);
    }

    private int statsHeight(HudFabricConfig config) {
        return Math.round(32 * config.statsScale);
    }

    private int coordsWidth(HudFabricConfig config) {
        return Math.round(Math.max(config.coordsWidth, (config.coordsShowLight || config.coordsShowTime) ? 116 : 92) * config.coordsScale);
    }

    private int coordsHeight(HudFabricConfig config) {
        int lines = (config.coordsShowX ? 1 : 0) + (config.coordsShowY ? 1 : 0) + (config.coordsShowZ ? 1 : 0) + (config.coordsShowBiome ? 1 : 0) + (config.coordsShowDirection ? 1 : 0) + (config.coordsShowLight ? 1 : 0) + (config.coordsShowTime ? 1 : 0);
        if (lines == 0) return 0;
        return Math.round((8 + lines * 11) * config.coordsScale);
    }

    private List<String> coordsPreviewLines(HudFabricConfig config) {
        List<String> lines = new ArrayList<>(5);
        if (config.coordsShowX) lines.add("X: -129");
        if (config.coordsShowY) lines.add("Y: 68");
        if (config.coordsShowZ) lines.add("Z: -76");
        if (config.coordsShowBiome) lines.add("Biome: Plains");
        if (config.coordsShowLight) lines.add(tr("coords.light", "12", "15").getString());
        if (config.coordsShowTime) lines.add(tr("coords.time", "06:00").getString());
        if (config.coordsShowDirection) lines.add(tr("coords.direction", tr("direction.north")).getString());
        return lines;
    }

    private int effectsWidth(HudFabricConfig config) {
        return Math.round(config.effectsWidth * config.effectsScale);
    }

    private int effectsHeight(HudFabricConfig config) {
        return Math.round((config.effectsDurationBars ? 86 : 74) * config.effectsScale);
    }

    private int equipmentWidth(HudFabricConfig config) {
        return Math.round(Math.max(config.equipmentWidth, 130) * config.equipmentScale);
    }

    private int equipmentHeight(HudFabricConfig config) {
        return Math.round(96 * config.equipmentScale);
    }

    private int currentPing() {
        Minecraft client = Minecraft.getInstance();
        if (client.player != null && client.getConnection() != null && client.getConnection().getPlayerInfo(client.player.getUUID()) != null) {
            return client.getConnection().getPlayerInfo(client.player.getUUID()).getLatency();
        }
        return 0;
    }

    private void initModulePage(HudFabricConfig c, int left, int width, int y, int backY) {
        if (activeModule == null) {
            int gap = 10, columns = compactLayout() ? 2 : 3;
            int cardHeight = compactLayout() ? 24 : 38;
            int rowStep = compactLayout() ? 28 : 48;
            int cardW = (width - 20 - (columns - 1) * gap) / columns, i = 0;
            for (HudModule module : HudModule.values()) {
                int x = left + 10 + (i % columns) * (cardW + gap);
                int cardY = y + (compactLayout() ? -8 : 8) + (i / columns) * rowStep;
                HudButton card = new HudButton(x, cardY, cardW, cardHeight, tr(module.labelKey), b -> { activeModule = module; if (module.colors.length > 0) colorTarget = module.colors[0]; settingsScroll = 0; rebuildWidgets(); });
                card.icon = module.icon();
                card.shortLabel = tr(module.labelKey + ".short").getString();
                card.state = module.enabled(c);
                card.cardSwitch = on -> module.setEnabled(c, on);
                addRenderableWidget(card);
                i++;
            }
            addResetButton(left, width, backY, "ALL");
            return;
        }
        int x = left + 16, w = compactLayout() ? width - 32 : Math.max(150, width / 2 - 30), cy = y + 12;
        switch (activeModule) {
            case SCOREBOARD -> {
                addRenderableWidget(new HudButton(x, cy, w, 20, scoreboardButtonText(c.scoreboardMode), b -> { c.scoreboardMode = (c.scoreboardMode + 1) % 3; b.setMessage(scoreboardButtonText(c.scoreboardMode)); }));
                addSlider(x, cy += 24, w, "slider.width", c.scoreboardWidth, 90, 420, v -> c.scoreboardWidth = Math.round(v));
                addSlider(x, cy += 24, w, "slider.scoreboard_rows", c.scoreboardMaxRows, 5, 30, v -> c.scoreboardMaxRows = Math.round(v));
                addSlider(x, cy += 24, w, "slider.scale", c.scoreboardScale, .5f, 2.5f, v -> c.scoreboardScale = v);
                addSlider(x, cy += 24, w, "slider.board_radius", c.scoreboardRadius, 0, 12, v -> c.scoreboardRadius = Math.round(v));
                addToggle(x, cy += 24, w, "toggle.server_colors", c.scoreboardServerColors, v -> c.scoreboardServerColors = v);
                addToggle(x, cy += 24, w, "toggle.scoreboard_auto_width", c.scoreboardAutoWidth, v -> c.scoreboardAutoWidth = v);
            }
            case STATS -> {
                addToggle(x, cy, w, "toggle.stats", c.statsEnabled, v -> c.statsEnabled = v);
                addRenderableWidget(new HudButton(x, cy += 24, w, 20, statsDisplayText(c.statsDisplayMode), button -> {c.statsDisplayMode = (c.statsDisplayMode + 1) % 3; button.setMessage(statsDisplayText(c.statsDisplayMode)); }));
                addSlider(x, cy += 24, w, "slider.stats_scale", c.statsScale, .5f, 2.5f, v -> c.statsScale = v);
                addSlider(x, cy += 24, w, "slider.stats_radius", c.statsRadius, 0, 12, v -> c.statsRadius = Math.round(v));
            }
            case COORDS -> {
                addToggle(x, cy, w, "toggle.coords", c.coordsEnabled, v -> c.coordsEnabled = v);
                addToggle(x, cy += 24, w, "toggle.coords_direction", c.coordsShowDirection, v -> c.coordsShowDirection = v);
                addToggle(x, cy += 24, w, "toggle.coords_x", c.coordsShowX, v -> c.coordsShowX = v);
                addToggle(x, cy += 24, w, "toggle.coords_y", c.coordsShowY, v -> c.coordsShowY = v);
                addToggle(x, cy += 24, w, "toggle.coords_z", c.coordsShowZ, v -> c.coordsShowZ = v);
                addToggle(x, cy += 24, w, "toggle.coords_biome", c.coordsShowBiome, v -> c.coordsShowBiome = v);
                addToggle(x, cy += 24, w, "toggle.coords_light", c.coordsShowLight, v -> c.coordsShowLight = v);
                addToggle(x, cy += 24, w, "toggle.coords_time", c.coordsShowTime, v -> c.coordsShowTime = v);
                addSlider(x, cy += 24, w, "slider.coords_scale", c.coordsScale, .5f, 2.5f, v -> c.coordsScale = v);
                addSlider(x, cy += 24, w, "slider.coords_width", c.coordsWidth, (c.coordsShowLight || c.coordsShowTime) ? 116 : 92, 280, v -> c.coordsWidth = Math.round(v));
                addSlider(x, cy += 24, w, "slider.coords_radius", c.coordsRadius, 0, 12, v -> c.coordsRadius = Math.round(v));
            }
            case EFFECTS -> {
                addToggle(x, cy, w, "toggle.effects", c.effectsEnabled, v -> c.effectsEnabled = v);
                addSlider(x, cy += 24, w, "slider.effects_scale", c.effectsScale, .5f, 2.5f, v -> c.effectsScale = v);
                addSlider(x, cy += 24, w, "slider.effects_width", c.effectsWidth, 110, 320, v -> c.effectsWidth = Math.round(v));
                addSlider(x, cy += 24, w, "slider.effects_radius", c.effectsRadius, 0, 12, v -> c.effectsRadius = Math.round(v));
                addToggle(x, cy += 24, w, "toggle.hide_vanilla_effects", c.hideVanillaEffects, v -> c.hideVanillaEffects = v);
            }
            case EQUIPMENT -> {
                addToggle(x, cy, w, "toggle.equipment", c.equipmentEnabled, v -> c.equipmentEnabled = v);
                addToggle(x, cy += 24, w, "toggle.equipment_smart_hide", c.equipmentHideUndamaged, v -> c.equipmentHideUndamaged = v);
                addRenderableWidget(new HudButton(x, cy += 24, w, 20, equipmentModeText(c.equipmentMode), b -> { c.equipmentMode = (c.equipmentMode + 1) % 2; rebuildWidgets(); }));
                if (c.equipmentMode == 1) {
                    addToggle(x, cy += 24, w, "toggle.equipment_hotbar_background", c.equipmentHotbarBackground, v -> c.equipmentHotbarBackground = v);
                    addToggle(x, cy += 24, w, "toggle.equipment_hotbar_separate", c.equipmentHotbarSeparate, v -> { c.equipmentHotbarSeparate = v; if (!v) { c.equipmentSlotX = new int[]{-1,-1,-1,-1}; c.equipmentSlotY = new int[]{-1,-1,-1,-1}; } });
                    addRenderableWidget(new HudButton(x, cy += 24, w, 20, equipmentDisplayText(c.equipmentDurabilityDisplay), b -> { c.equipmentDurabilityDisplay = (c.equipmentDurabilityDisplay + 1) % 3; b.setMessage(equipmentDisplayText(c.equipmentDurabilityDisplay)); }));
                } else {
                    addSlider(x, cy += 24, w, "slider.equipment_scale", c.equipmentScale, .5f, 2.5f, v -> c.equipmentScale = v);
                    addSlider(x, cy += 24, w, "slider.equipment_width", c.equipmentWidth, 130, 320, v -> c.equipmentWidth = Math.round(v));
                    addSlider(x, cy += 24, w, "slider.equipment_radius", c.equipmentRadius, 0, 12, v -> c.equipmentRadius = Math.round(v));
                }
                addToggle(x, cy += 24, w, "equipment.break_visual", c.equipmentBreakWarningEnabled, v -> c.equipmentBreakWarningEnabled = v);
                addSlider(x, cy += 24, w, "slider.equipment_warning", c.equipmentWarningPercent, 1, 50, v -> c.equipmentWarningPercent = Math.round(v));
                addToggle(x, cy += 24, w, "equipment.break_sound", c.equipmentBreakWarningSound, v -> c.equipmentBreakWarningSound = v);
            }
            case CPS -> {
                addToggle(x, cy, w, "toggle.cps", c.cpsEnabled, v -> c.cpsEnabled = v);
                addToggle(x, cy += 24, w, "toggle.cps_keystrokes", c.cpsShowKeystrokes, v -> { c.cpsShowKeystrokes = v; rebuildWidgets(); });
                addRenderableWidget(new HudButton(x, cy += 24, w, 20, cpsDisplayText(c.cpsDisplayMode), button -> {c.cpsDisplayMode = (c.cpsDisplayMode + 1) % 3; button.setMessage(cpsDisplayText(c.cpsDisplayMode)); }));
                addSlider(x, cy += 24, w, "slider.cps_scale", c.cpsScale, .5f, 2.5f, v -> c.cpsScale = v);
                addSlider(x, cy += 24, w, "slider.cps_width", c.cpsWidth, 72, 240, v -> c.cpsWidth = Math.round(v));
                addSlider(x, cy += 24, w, "slider.cps_radius", c.cpsRadius, 0, 12, v -> c.cpsRadius = Math.round(v));
            }
            case INVENTORY_COUNTERS -> {
                addToggle(x, cy, w, "toggle.inventory_counters", c.inventoryCountersEnabled, v -> c.inventoryCountersEnabled = v);
                addToggle(x, cy += 24, w, "toggle.hide_arrow_without_bow", c.inventoryCountersHideArrowWithoutBow, v -> c.inventoryCountersHideArrowWithoutBow = v);
                addSlider(x, cy += 24, w, "slider.scale", c.inventoryCountersScale, .5f, 2.5f, v -> c.inventoryCountersScale = v);
            }
            case NOTE_BOARD -> {
                addToggle(x, cy, w, "toggle.note_board", c.noteBoardEnabled, v -> c.noteBoardEnabled = v);
                addRenderableWidget(new HudButton(x, cy += 24, w, 20, tr("note.edit"), b -> HudFabricClient.openNoteBoardScreen(this)));
                addSlider(x, cy += 24, w, "slider.scale", c.noteBoardScale, .5f, 2.5f, v -> c.noteBoardScale = v);
            }
            case JUMP_RESET -> {
                addToggle(x, cy, w, "toggle.jump_reset", c.jumpResetEnabled, v -> c.jumpResetEnabled = v);
                addRenderableWidget(new HudButton(x, cy += 24, w, 20, tr(c.jumpResetMode == 0 ? "jump_reset.mode.target" : "jump_reset.mode.panel"), b -> { c.jumpResetMode = (c.jumpResetMode + 1) % 2; rebuildWidgets(); }));
                addSlider(x, cy += 24, w, "slider.scale", c.jumpResetScale, 0.5f, 2.5f, v -> c.jumpResetScale = v);
                if (c.jumpResetMode == 1) { addSlider(x, cy += 24, w, "slider.width", c.jumpResetWidth, 92, 260, v -> c.jumpResetWidth = Math.round(v)); addSlider(x, cy += 24, w, "slider.board_radius", c.jumpResetRadius, 0, 12, v -> c.jumpResetRadius = Math.round(v)); }
            }
            case REFERENCE_IMAGE -> {
                addToggle(x, cy, w, "toggle.reference_image", c.referenceImageEnabled, value -> c.referenceImageEnabled = value);
                addRenderableWidget(new HudButton(x, cy += 24, w, 20, tr("reference.choose"), button -> importReferenceImage(c)));
                addRenderableWidget(new HudButton(x, cy += 24, w, 20, tr("reference.clear"), button -> {
                    try {
                        java.nio.file.Files.deleteIfExists(net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().resolve("hudfabric/reference-image.png"));
                        c.referenceImageEnabled = false;
                        c.save();
                        setNotice("reference.cleared");
                        rebuildWidgets();
                    } catch (Exception exception) { LOGGER.warn("HudFabric image action failed", exception); setNotice("reference.import.error"); }
                }));
                addSlider(x, cy += 24, w, "slider.reference_x", c.referenceImageX, 0, 1920, value -> c.referenceImageX = Math.round(value));
                addSlider(x, cy += 24, w, "slider.reference_y", c.referenceImageY, 0, 1080, value -> c.referenceImageY = Math.round(value));
                addSlider(x, cy += 24, w, "slider.reference_width", c.referenceImageWidth, 32, 600, value -> c.referenceImageWidth = Math.round(value));
            }
            case BLOCK_OUTLINE -> addToggle(x, cy, w, "toggle.block_outline", c.customBlockOutline, v -> c.customBlockOutline = v);
        }
        if (compactLayout()) {
            if (activeModule.colors.length > 0) addCompactColorButton(left, backY, activeModule.colors[0]);
        } else {
            int colorX = colorPickerX((this.width - settingsPanelWidth()) / 2, settingsPanelWidth()), colorY = (height - settingsPanelHeight()) / 2 + 90;
            for (ColorTarget target : activeModule.colors) {
                addColorButton(colorX, colorY, target);
                colorY += 24;
            }
        }
        addRenderableWidget(new HudButton(left + 10, backY, 120, 20, tr("button.modules_back"), b -> { activeModule = null; rebuildWidgets(); }));
        addResetButton(left, width, backY, activeModule.name());
    }

    private void addColorButton(int x, int y, ColorTarget target) {
        HudButton button = new HudButton(x, y, Math.min(210, (settingsPanelWidth() - 142) / 2 - 26), 20, tr(target.labelKey), b -> { colorTarget = target; rebuildWidgets(); });
        button.swatch = target;
        button.setSelectedStyle(colorTarget == target);
        addRenderableWidget(button);
    }

    private void addResetButton(int left, int contentW, int backY, String scope) {
        int buttonW = Math.min(148, Math.max(90, (contentW - 30) / 2));
        int buttonY = backY;
        HudButton button = new HudButton(left + contentW - buttonW - 10, buttonY, buttonW, 20,
                tr(scope.equals("ALL") ? "button.reset_all" : "button.reset_module"), b -> {
                    HudFabricClient.config.reset(scope);
                    HudFabricClient.saveActiveServerProfile();
                    HudFabricClient.config.save();
                    settingsScroll = 0;
                    rebuildWidgets();
                });
        button.setResetStyle(true);
        addRenderableWidget(button);
    }

    private void addCompactColorButton(int left, int backY, ColorTarget target) {
        addRenderableWidget(new HudButton(left + 10, backY - 28, 120, 20, tr("tab.colors"), button -> {
            colorTarget = target;
            page = SettingsPage.COLORS;
            settingsScroll = 0;
            rebuildWidgets();
        }));
    }

    private void importCrosshairImage(HudFabricConfig config) {
        if (imageImportPending) return;
        imageImportPending = true;
        crosshairNotice = "";
        String title = tr("crosshair.import").getString();
        Minecraft client = Minecraft .getInstance();
        java.util.concurrent.CompletableFuture.supplyAsync(() -> {
            try { return CrosshairImageImporter.choosePixels(title); }
            catch (Exception exception) { throw new java.util.concurrent.CompletionException(exception); }
        }).whenComplete((pixels, failure) -> client.execute(() -> {
            imageImportPending = false;
            if (failure != null) {
                LOGGER.warn("Could not import crosshair image", failure.getCause() == null ? failure : failure.getCause());
                setNotice("crosshair.import.error");
            } else if (pixels != null) {
                config.crosshairPixels = pixels;
                config.crosshairMode = HudFabricConfig.CROSSHAIR_PIXELS;
                config.customCrosshair = true;
                config.save();
                setNotice("crosshair.import.success");
            }
            rebuildWidgets();
        }));
    }

    private void importReferenceImage(HudFabricConfig config) {
        if (imageImportPending) return;
        imageImportPending = true;
        crosshairNotice = "";
        String title = tr("reference.dialog_title").getString();
        Minecraft client = Minecraft .getInstance();
        java.util.concurrent.CompletableFuture.supplyAsync(() -> {
            try { return dev.nova.hudfabric.gui.ReferenceImageFilePicker.chooseAndSave(title); }
            catch (Exception exception) { throw new java.util.concurrent.CompletionException(exception); }
        }).whenComplete((selected, failure) -> client.execute(() -> {
            imageImportPending = false;
            if (failure != null) {
                LOGGER.warn("Could not import building reference image", failure.getCause() == null ? failure : failure.getCause());
                setNotice("reference.import.error");
            } else if (Boolean.TRUE.equals(selected)) {
                config.referenceImageEnabled = true;
                config.save();
                setNotice("reference.import.success");
            }
            rebuildWidgets();
        }));
    }
    private void addToggle(int x, int y, int width, String key, boolean value, Consumer<Boolean> setter) {
        final boolean[] current = {value};
        HudButton toggle = new HudButton(x, y, width, 20, toggleText(key, value), button -> {
            current[0] = !current[0];
            setter.accept(current[0]);
            button.setMessage(toggleText(key, current[0]));
            button.state = current[0];
        });
        toggle.toggleLabel = tr(key).getString();
        toggle.state = value;
        addRenderableWidget(toggle);
    }

    private void addSlider(int x, int y, int width, String key, float value, float min, float max, Consumer<Float> setter) {
        addRenderableWidget(new HudSlider(x, y, width, 20, key, value, min, max, setter));
    }

    private static void playButtonSound() {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0f));
    }

    private static void renderHandle(GuiGraphicsExtractor context, int x, int y) {
        for (int i = 0; i < 7; i++) context.fill(x - 1 - i, y - 7 + i, x, y - 6 + i, 0xE0000000 | BLUE & 0xFFFFFF);
    }

    private static void fillSoftRect(GuiGraphicsExtractor context, int x, int y, int width, int height, int radius, int color) {
        HudUi.round(context, x, y, width, height, radius, color);
    }

    private static void applyCleanPreset(HudFabricConfig config) {
        config.scoreboardBackground = 0xB0101218;
        config.scoreboardAccent = 0xFF66E3FF;
        config.scoreboardText = 0xFFF2F8FA;
        config.scoreboardTitle = 0xFFFFFFFF;
        config.statsBackground = 0x98101218;
        config.statsAccent = 0xFF7C5CFF;
        config.statsText = 0xFFF2F8FA;
        config.cpsBackground = 0x98101218;
        config.cpsText = 0xFFF2F8FA;
        config.crosshairColor = 0xFFF2F8FA;
        config.crosshairOutlineColor = 0xD0000000;
    }

    private String trimToWidth(String value, int maxWidth) {
        if (font.width(value) <= maxWidth) {
            return value;
        }
        return font.plainSubstrByWidth(value, Math.max(8, maxWidth - font.width("..."))) + "...";
    }

    private static String scoreboardModeLabel(int mode) {
        return switch (mode) {
            case HudFabricConfig.SCOREBOARD_VANILLA -> "mode.vanilla";
            case HudFabricConfig.SCOREBOARD_HIDDEN -> "mode.off";
            default -> "mode.custom";
        };
    }

    private static String crosshairModeLabel(int mode) {
        return switch (mode) {
            case HudFabricConfig.CROSSHAIR_VANILLA -> "mode.vanilla";
            case HudFabricConfig.CROSSHAIR_CIRCLE -> "mode.circle";
            case HudFabricConfig.CROSSHAIR_DOT -> "mode.dot";
            case HudFabricConfig.CROSSHAIR_PIXELS -> "mode.pixels";
            default -> "mode.clean_cross";
        };
    }
    private void setNotice(String key) {
        crosshairNotice = key;
        crosshairNoticeUntil = System.currentTimeMillis() + 6000;
    }


    private static Component tr(String key, Object... args) {
        return Component.translatable("hudfabric." + key, args);
    }

    private static Component scoreboardButtonText(int mode) {
        return tr("button.scoreboard", tr(scoreboardModeLabel(mode)));
    }

    private static String statsDisplayLabel(int mode) {
        return switch (mode) { case 1 -> "value.fps"; case 2 -> "value.ping"; default -> "value.both"; };
    }

    private static String cpsDisplayLabel(int mode) {
        return switch (mode) { case 1 -> "value.left"; case 2 -> "value.right"; default -> "value.both"; };
    }

    private static Component statsDisplayText(int mode) { return tr("button.stats_display", tr(statsDisplayLabel(mode))); }
    private static Component cpsDisplayText(int mode) { return tr("button.cps_display", tr(cpsDisplayLabel(mode))); }

    private static Component crosshairButtonText(int mode) {
        return tr("button.mode", tr(crosshairModeLabel(mode)));
    }

    private static Component equipmentModeText(int mode) { return tr("button.mode", tr(mode == 1 ? "equipment.mode_hotbar" : "equipment.mode_panel")); }
    private static Component equipmentSideText(int side) { return tr("equipment.side", tr(side == 1 ? "value.right" : "value.left")); }
    private static Component equipmentDisplayText(int display) {
        String key = display == 1 ? "equipment.numeric" : display == 2 ? "equipment.percent" : "equipment.bar";
        return tr("equipment.display", tr(key));
    }

    private static Component toggleText(String key, boolean value) {
        return tr("button.toggle", tr(key), tr(value ? "value.on" : "value.off"));
    }

    private Component tabText(SettingsPage value) {
        return tr(value.labelKey);
    }

    private int pixelCell() { return Math.max(4, Math.min(10, (settingsPanelHeight() - 160 - pixelHelpHeight()) / 17)); }
    private int pixelHelpHeight() { int panelW = settingsPanelWidth(), cw = panelW - 142, half = cw / 2; return font.split(tr("crosshair.editor.help"), Math.max(40, cw - half - 28)).size() * 10; }
    private int pixelX() { int panelW=settingsPanelWidth(), left=(width-panelW)/2+132, cw=panelW-142, cell=pixelCell(); return left+cw/2+(cw-cw/2-17*cell)/2; }
    private int pixelY() { return (height-settingsPanelHeight())/2+72+pixelHelpHeight(); }
    private boolean paintPixel(double mx,double my,boolean erase) { int cell=pixelCell(), gx=pixelX(), gy=pixelY(); if(!inside(mx,my,gx,gy,cell*17,cell*17)) return false; int x=(int)(mx-gx)/cell,y=(int)(my-gy)/cell; HudFabricConfig c=HudFabricClient.config; c.crosshairPixels[y*17+x]=erase?0:c.crosshairBrushColor; c.crosshairMode=HudFabricConfig.CROSSHAIR_PIXELS; c.customCrosshair=true; return true; }
    private boolean selectPixelPalette(double mx,double my) { int cell=pixelCell(),gx=pixelX(),gy=pixelY(),px=gx+(17*cell-8*17)/2,py=gy+17*cell+12;int[] colors={BLUE,0xFF63A8FF,0xFFB58AFF,0xFF77E39B,0xFFFF6B7A,0xFFFFC857,0xFFF2F8FA,0xFF202A36};for(int i=0;i<8;i++)if(inside(mx,my,px+(i%8)*17,py+(i/8)*17,14,14)){HudFabricClient.config.crosshairBrushColor=colors[i];HudFabricClient.config.save();return true;}return false;}
    private static boolean inside(double mouseX, double mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }

    private static int alpha(int color) {
        return color >>> 24;
    }

    private static int withAlpha(int color, int alpha) {
        return (clamp(alpha, 0, 255) << 24) | (color & 0x00FFFFFF);
    }

    private static int hsvToRgb(float hue, float sat, float val, int alpha) {
        int rgb = java.awt.Color.HSBtoRGB(hue, sat, val) & 0x00FFFFFF;
        return (clamp(alpha, 0, 255) << 24) | rgb;
    }

    private static float rgbToHue(int color) {
        float[] hsb = java.awt.Color.RGBtoHSB((color >> 16) & 255, (color >> 8) & 255, color & 255, null);
        return hsb[0];
    }

    private static float[] rgbToSatVal(int color) {
        float[] hsb = java.awt.Color.RGBtoHSB((color >> 16) & 255, (color >> 8) & 255, color & 255, null);
        return new float[]{hsb[1], hsb[2]};
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    private enum SettingsPage {
        SCOREBOARD("tab.hud", "title.hud"),
        COLORS("tab.colors", "title.colors"),
        CROSSHAIR("tab.crosshair", "title.crosshair"),
        PROFILES("tab.profiles", "profiles.title"),
        EXTRAS("tab.extras", "title.extras");

        private final String labelKey;
        private final String titleKey;

        SettingsPage(String labelKey, String titleKey) {
            this.labelKey = labelKey;
            this.titleKey = titleKey;
        }
    }

    private enum HudModule {
        SCOREBOARD("module.scoreboard", ColorTarget.BOARD_BG, ColorTarget.BOARD_TITLE, ColorTarget.BOARD_TEXT),
        STATS("module.stats", ColorTarget.STATS_BG, ColorTarget.STATS_TEXT),
        COORDS("module.coords", ColorTarget.COORDS_BG, ColorTarget.COORDS_TEXT),
        EFFECTS("module.effects", ColorTarget.EFFECTS_BG, ColorTarget.EFFECTS_TEXT),
        EQUIPMENT("module.equipment", ColorTarget.EQUIPMENT_BG, ColorTarget.EQUIPMENT_TEXT),
        CPS("module.cps", ColorTarget.CPS_BG, ColorTarget.CPS_TEXT, ColorTarget.CPS_KEY_IDLE, ColorTarget.CPS_KEY_PRESSED),
        INVENTORY_COUNTERS("module.inventory_counters"),
        NOTE_BOARD("module.note_board"),
        JUMP_RESET("module.jump_reset", ColorTarget.JUMP_RESET_BG, ColorTarget.JUMP_RESET_TEXT),
        REFERENCE_IMAGE("module.reference_image"),
        BLOCK_OUTLINE("module.block_outline", ColorTarget.BLOCK_OUTLINE);
        private final String labelKey;
        private final ColorTarget[] colors;
        HudModule(String labelKey, ColorTarget... colors) { this.labelKey = labelKey; this.colors = colors; }

        private net.minecraft.world.item.Item icon() {
            return switch (this) {
                case SCOREBOARD -> Items.OAK_SIGN;
                case STATS -> Items.CLOCK;
                case COORDS -> Items.COMPASS;
                case EFFECTS -> Items.BREWING_STAND;
                case EQUIPMENT -> Items.DIAMOND_CHESTPLATE;
                case CPS -> Items.LEVER;
                case INVENTORY_COUNTERS -> Items.TOTEM_OF_UNDYING;
                case NOTE_BOARD -> Items.WRITABLE_BOOK;
                case JUMP_RESET -> Items.RABBIT_FOOT;
                case REFERENCE_IMAGE -> Items.PAINTING;
                case BLOCK_OUTLINE -> Items.GRASS_BLOCK;
            };
        }

        private void setEnabled(HudFabricConfig c, boolean on) {
            switch (this) {
                case SCOREBOARD -> c.scoreboardMode = on ? HudFabricConfig.SCOREBOARD_CUSTOM : HudFabricConfig.SCOREBOARD_VANILLA;
                case STATS -> c.statsEnabled = on;
                case COORDS -> c.coordsEnabled = on;
                case EFFECTS -> c.effectsEnabled = on;
                case EQUIPMENT -> c.equipmentEnabled = on;
                case CPS -> c.cpsEnabled = on;
                case INVENTORY_COUNTERS -> c.inventoryCountersEnabled = on;
                case NOTE_BOARD -> c.noteBoardEnabled = on;
                case JUMP_RESET -> c.jumpResetEnabled = on;
                case REFERENCE_IMAGE -> c.referenceImageEnabled = on;
                case BLOCK_OUTLINE -> c.customBlockOutline = on;
            }
        }

        private boolean enabled(HudFabricConfig c) {
            return switch (this) {
                case SCOREBOARD -> c.scoreboardMode == HudFabricConfig.SCOREBOARD_CUSTOM;
                case STATS -> c.statsEnabled;
                case COORDS -> c.coordsEnabled;
                case EFFECTS -> c.effectsEnabled;
                case EQUIPMENT -> c.equipmentEnabled;
                case CPS -> c.cpsEnabled;
                case INVENTORY_COUNTERS -> c.inventoryCountersEnabled;
                case NOTE_BOARD -> c.noteBoardEnabled;
                case JUMP_RESET -> c.jumpResetEnabled;
                case REFERENCE_IMAGE -> c.referenceImageEnabled;
                case BLOCK_OUTLINE -> c.customBlockOutline;
            };
        }
    }

    private enum DragTarget {
        NONE,
        SCOREBOARD_MOVE,
        SCOREBOARD_RESIZE,
        STATS_MOVE,
        STATS_RESIZE,
        COORDS_MOVE,
        COORDS_RESIZE,
        EFFECTS_MOVE,
        EFFECTS_RESIZE,
        EQUIPMENT_MOVE,
        EQUIPMENT_RESIZE,
        EQUIPMENT_HOTBAR_MOVE,
        EQUIPMENT_HOTBAR_SLOT_MOVE,
        CPS_MOVE,
        CPS_RESIZE,
        COUNTERS_MOVE,
        COUNTERS_RESIZE,
        NOTE_MOVE,
        NOTE_RESIZE,
        JUMP_RESET_MOVE,
        JUMP_RESET_RESIZE
    }

    private enum ColorTarget {
        BOARD_BG("color.scoreboard_background", "BB") {
            int get(HudFabricConfig c) { return c.scoreboardBackground; }
            void set(HudFabricConfig c, int v) { c.scoreboardBackground = v; }
        },
        BOARD_TITLE("color.scoreboard_title", "TT") {
            int get(HudFabricConfig c) { return c.scoreboardTitle; }
            void set(HudFabricConfig c, int v) { c.scoreboardTitle = v; }
        },
        BOARD_TEXT("color.scoreboard_text", "BT") {
            int get(HudFabricConfig c) { return c.scoreboardText; }
            void set(HudFabricConfig c, int v) { c.scoreboardText = v; }
        },
        STATS_BG("color.stats_background", "SB") {
            int get(HudFabricConfig c) { return c.statsBackground; }
            void set(HudFabricConfig c, int v) { c.statsBackground = v; }
        },
        STATS_TEXT("color.stats_text", "ST") {
            int get(HudFabricConfig c) { return c.statsText; }
            void set(HudFabricConfig c, int v) { c.statsText = v; }
        },
        COORDS_BG("color.coords_background", "CB") {
            int get(HudFabricConfig c) { return c.coordsBackground; }
            void set(HudFabricConfig c, int v) { c.coordsBackground = v; }
        },
        COORDS_TEXT("color.coords_text", "CT") {
            int get(HudFabricConfig c) { return c.coordsText; }
            void set(HudFabricConfig c, int v) { c.coordsText = v; }
        },
        EFFECTS_BG("color.effects_background", "EB") {
            int get(HudFabricConfig c) { return c.effectsBackground; }
            void set(HudFabricConfig c, int v) { c.effectsBackground = v; }
        },
        EFFECTS_TEXT("color.effects_text", "ET") {
            int get(HudFabricConfig c) { return c.effectsText; }
            void set(HudFabricConfig c, int v) { c.effectsText = v; }
        },
        EQUIPMENT_BG("color.equipment_background", "QB") {
            int get(HudFabricConfig c) { return c.equipmentBackground; }
            void set(HudFabricConfig c, int v) { c.equipmentBackground = v; }
        },
        EQUIPMENT_TEXT("color.equipment_text", "QT") {
            int get(HudFabricConfig c) { return c.equipmentText; }
            void set(HudFabricConfig c, int v) { c.equipmentText = v; }
        },
        CPS_BG("color.cps_background", "CPB") { int get(HudFabricConfig c) { return c.cpsBackground; } void set(HudFabricConfig c, int v) { c.cpsBackground = v; } },
        CPS_TEXT("color.cps_text", "CPT") { int get(HudFabricConfig c) { return c.cpsText; } void set(HudFabricConfig c, int v) { c.cpsText = v; } },
        CPS_KEY_IDLE("color.cps_key_idle", "CKI") { int get(HudFabricConfig c) { return c.cpsKeyIdleColor; } void set(HudFabricConfig c, int v) { c.cpsKeyIdleColor = v; } },
        CPS_KEY_PRESSED("color.cps_key_pressed", "CKP") { int get(HudFabricConfig c) { return c.cpsKeyPressedColor; } void set(HudFabricConfig c, int v) { c.cpsKeyPressedColor = v; } },
        JUMP_RESET_BG("color.jump_reset_background", "JRB") { int get(HudFabricConfig c) { return c.jumpResetBackground; } void set(HudFabricConfig c, int v) { c.jumpResetBackground = v; } },
        JUMP_RESET_TEXT("color.jump_reset_text", "JRT") { int get(HudFabricConfig c) { return c.jumpResetText; } void set(HudFabricConfig c, int v) { c.jumpResetText = v; } },
        CROSSHAIR("color.crosshair", "CH") {
            int get(HudFabricConfig c) { return c.crosshairColor; }
            void set(HudFabricConfig c, int v) { c.crosshairColor = v; }
        },
        CROSSHAIR_OUTLINE("color.crosshair_outline", "CO") {
            int get(HudFabricConfig c) { return c.crosshairOutlineColor; }
            void set(HudFabricConfig c, int v) { c.crosshairOutlineColor = v; }
        },
        CROSSHAIR_BRUSH("crosshair.brush_color", "CBR") { int get(HudFabricConfig c) { return c.crosshairBrushColor; } void set(HudFabricConfig c, int v) { c.crosshairBrushColor = v; } },
        BLOCK_OUTLINE("color.block_outline", "BO") {
            int get(HudFabricConfig c) { return c.blockOutlineColor; }
            void set(HudFabricConfig c, int v) { c.blockOutlineColor = v; }
        };

        private final String labelKey;
        private final String shortLabel;

        ColorTarget(String labelKey, String shortLabel) {
            this.labelKey = labelKey;
            this.shortLabel = shortLabel;
        }

        abstract int get(HudFabricConfig config);

        abstract void set(HudFabricConfig config, int value);
    }

    private static final class HudSlider extends AbstractSliderButton {
        private final String key;
        private final float min;
        private final float max;
        private final Consumer<Float> setter;
        private boolean tipShown;

        private HudSlider(int x, int y, int width, int height, String key, float value, float min, float max, Consumer<Float> setter) {
            super(x, y, width, height, Component.empty(), Math.max(0.0, Math.min(1.0, (value - min) / (max - min))));
            this.key = key;
            this.min = min;
            this.max = max;
            this.setter = setter;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            float current = min + (float) value * (max - min);
            String rendered = Math.abs(current - Math.round(current)) < 0.01f ? String.valueOf(Math.round(current)) : String.format(java.util.Locale.ROOT, "%.2f", current);
            setMessage(tr("button.slider", tr(key), rendered));
        }

        @Override
        protected void applyValue() {
            setter.accept(min + (float) value * (max - min));
        }

        @Override
        public void extractWidgetRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            boolean hot = isHoveredOrFocused();
            HudUi.round(context, x, y, w, h, 4, hot ? CONTROL_HOVER : CONTROL);
            HudUi.outline(context, x, y, w, h, 4, hot ? BLUE : BORDER);
            Font font = Minecraft.getInstance().font;
            float current = min + (float) value * (max - min);
            String number = Math.abs(current - Math.round(current)) < 0.01f ? String.valueOf(Math.round(current)) : String.format(java.util.Locale.ROOT, "%.2f", current);
            int numberX = x + w - 8 - font.width(number);
            String label = tr(key).getString();
            boolean cut = font.width(label) > numberX - x - 14;
            if (cut != tipShown) { setTooltip(cut ? net.minecraft.client.gui.components.Tooltip.create(tr(key)) : null); tipShown = cut; }
            if (cut) label = font.plainSubstrByWidth(label, Math.max(8, numberX - x - 14 - font.width("…"))) + "…";
            context.text(font, label, x + 8, y + 4, WHITE);
            context.text(font, number, numberX, y + 4, BLUE);
            int track = w - 16, knob = x + 8 + Math.round(track * (float) value);
            context.fill(x + 8, y + h - 5, x + 8 + track, y + h - 3, 0xFF384558);
            context.fillGradient(x + 8, y + h - 5, knob, y + h - 3, HudUi.CYAN, HudUi.VIOLET);
            HudUi.round(context, knob - 2, y + h - 7, 5, 6, 2, WHITE);
            handleCursor(context);
        }

    }

    private static final class HudButton extends AbstractButton {
        private final Consumer<HudButton> onPress;
        private boolean selectedStyle;
        private boolean resetStyle;
        private String toggleLabel;
        private boolean state;
        private net.minecraft.world.item.Item icon;
        private Consumer<Boolean> cardSwitch;
        private ColorTarget swatch;
        private String shortLabel;
        private boolean fullTip;

        private HudButton(int x, int y, int width, int height, Component message, Consumer<HudButton> onPress) {
            super(x, y, width, height, message);
            this.onPress = onPress;
        }

        private void setSelectedStyle(boolean selectedStyle) {
            this.selectedStyle = selectedStyle;
        }

        private void setResetStyle(boolean resetStyle) {
            this.resetStyle = resetStyle;
        }

        @Override
        public void onPress(InputWithModifiers input) {
            // The switch on a module card works without opening the module.
            if (cardSwitch != null && input instanceof MouseButtonEvent event && event.x() >= getX() + getWidth() - 34) {
                state = !state;
                cardSwitch.accept(state);
                return;
            }
            onPress.accept(this);
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor context, int mouseX, int mouseY, float deltaTicks) {
            int bg = resetStyle ? (isHovered() ? 0xD05C3941 : 0xC0392733)
                    : selectedStyle || isHovered() || isHoveredOrFocused() ? CONTROL_HOVER : CONTROL;
            int outline = resetStyle ? 0xFFB77888
                    : selectedStyle || isHovered() || isHoveredOrFocused() ? BLUE : BORDER;
            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            HudUi.round(context, x, y, w, h, 4, bg);
            HudUi.outline(context, x, y, w, h, 4, outline);
            if (selectedStyle) context.fill(x + 1, y + 5, x + 3, y + h - 5, BLUE);
            Font tr = Minecraft.getInstance().font;
            int textY = y + (h - 8) / 2;
            anyCut = false;
            if (toggleLabel != null) {
                context.text(tr, fit(tr, toggleLabel, w - 42), x + 8, textY, WHITE);
                HudUi.toggle(context, x + w - 29, y + (h - 12) / 2, state);
                return;
            }
            if (icon != null) {
                boolean draw = HudUi.itemsReady() && h >= 16;
                if (draw) context.fakeItem(new net.minecraft.world.item.ItemStack(icon), x + 7, y + (h - 16) / 2);
                int labelX = draw ? 28 : 8, room = w - labelX - (cardSwitch == null ? 6 : 36);
                String full = getMessage().getString(), shown;
                if (shortLabel != null && tr.width(full) > room) {
                    if (!fullTip) { setTooltip(net.minecraft.client.gui.components.Tooltip.create(getMessage())); fullTip = true; autoTip = true; }
                    anyCut = true;
                    shown = tr.width(shortLabel) > room ? tr.plainSubstrByWidth(shortLabel, Math.max(4, room - tr.width("…"))) + "…" : shortLabel;
                } else {
                    fullTip = false;
                    shown = fit(tr, full, room);
                }
                context.text(tr, shown, x + labelX, textY, cardSwitch == null || state ? WHITE : 0xFF93A1B3);
                if (cardSwitch != null) HudUi.toggle(context, x + w - 29, y + (h - 12) / 2, state);
                return;
            }
            if (swatch != null) {
                context.text(tr, fit(tr, getMessage().getString(), w - 38), x + 8, textY, WHITE);
                int color = swatch.get(HudFabricClient.config);
                HudUi.round(context, x + w - 25, y + 4, 18, h - 8, 3, 0xFF6C7A8C);
                HudUi.round(context, x + w - 24, y + 5, 16, h - 10, 2, 0xFF000000 | color);
                return;
            }
            String label = fit(tr, getMessage().getString(), w - 12);
            context.text(tr, label, x + (w - tr.width(label)) / 2, textY, WHITE);
        }

        private boolean autoTip;

        /** Shortens a label that does not fit and shows the full text as a tooltip instead. */
        private String fit(Font font, String label, int available) {
            int width = Math.max(8, available);
            boolean cut = font.width(label) > width;
            if (cut && !autoTip) { setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal(label))); autoTip = true; }
            else if (!cut && autoTip && !anyCut) { setTooltip(null); autoTip = false; }
            anyCut |= cut;
            return cut ? font.plainSubstrByWidth(label, Math.max(4, width - font.width("…"))) + "…" : label;
        }

        private boolean anyCut;

        @Override
        protected void updateWidgetNarration(NarrationElementOutput builder) {
            defaultButtonNarrationText(builder);
        }
    }

    private static void drawBorder(GuiGraphicsExtractor context, int x, int y, int width, int height, int color) {
        context.fill(x, y, x + width, y + 1, color);
        context.fill(x, y + height - 1, x + width, y + height, color);
        context.fill(x, y, x + 1, y + height, color);
        context.fill(x + width - 1, y, x + width, y + height, color);
    }
}
