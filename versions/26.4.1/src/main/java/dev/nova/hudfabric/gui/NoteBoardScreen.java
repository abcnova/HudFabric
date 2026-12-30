package dev.nova.hudfabric.gui;

import dev.nova.hudfabric.HudFabricClient;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Local-only editor for the movable in-game note board. */
public final class NoteBoardScreen extends Screen {
    private final Screen parent;
    private final List<EditBox> lines = new ArrayList<>();
    private String[] draft;
    private int firstRow;
    private int visibleRows;
    private int panelWidth;
    private int panelHeight;

    public NoteBoardScreen(Screen parent) {
        super(Component.translatable("hudfabric.note.editor_title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        lines.clear();
        panelWidth = Math.min(360, width - 16);
        panelHeight = Math.min(252, height - 16);
        visibleRows = Math.max(1, Math.min(5, (panelHeight - 94) / 27));
        firstRow = Math.min(firstRow, 5 - visibleRows);
        int panelX = (width - panelWidth) / 2;
        int panelY = (height - panelHeight) / 2;
        if (draft == null) {
            String[] saved = HudFabricClient.config.noteBoardText.split("\\n", -1);
            draft = new String[5];
            for (int i = 0; i < 5; i++) draft[i] = i < saved.length ? saved[i] : "";
        }
        for (int i = 0; i < 5; i++) {
            EditBox field = new EditBox(font, panelX + 40, panelY + 68 + (i - firstRow) * 27, panelWidth - 80, 20, Component.empty());
            field.setMaxLength(64);
            field.setBordered(false);
            field.setTextColor(0xFF3D3023);
            field.setValue(draft[i]);
            final int row = i;
            field.setResponder(value -> draft[row] = value);
            field.setVisible(i >= firstRow && i < firstRow + visibleRows);
            lines.add(addRenderableWidget(field));
        }
        setInitialFocus(lines.get(firstRow));
        if (visibleRows < 5) {
            addRenderableWidget(FlatButton.flat(Component.literal("<"), button -> changePage(-1))
                    .bounds(panelX + 18, panelY + panelHeight - 30, 24, 20).build());
            addRenderableWidget(FlatButton.flat(Component.literal(">"), button -> changePage(1))
                    .bounds(panelX + 48, panelY + panelHeight - 30, 24, 20).build());
        }
        addRenderableWidget(FlatButton.flat(Component.translatable("hudfabric.button.done"), button -> onClose())
                .bounds(panelX + panelWidth - 114, panelY + panelHeight - 30, 96, 20).build());
    }

    private void changePage(int delta) {
        firstRow = Math.max(0, Math.min(5 - visibleRows, firstRow + delta));
        int top = (height - panelHeight) / 2 + 68;
        for (int i = 0; i < lines.size(); i++) {
            EditBox field = lines.get(i);
            field.setY(top + (i - firstRow) * 27);
            field.setVisible(i >= firstRow && i < firstRow + visibleRows);
        }
        setFocused(lines.get(firstRow));
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int x = (width - panelWidth) / 2;
        int y = (height - panelHeight) / 2;
        if (visibleRows < 5 && verticalAmount != 0 && mouseX >= x && mouseX < x + panelWidth
                && mouseY >= y && mouseY < y + panelHeight) {
            changePage(verticalAmount > 0 ? -1 : 1);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context) {
        int mouseX = context.mouseX(), mouseY = context.mouseY();
        context.fill(0, 0, width, height, 0xA0000000);
        int x = (width - panelWidth) / 2;
        int y = (height - panelHeight) / 2;
        context.fill(x + 4, y + 5, x + panelWidth + 4, y + panelHeight + 5, 0x88000000);
        context.fill(x, y, x + panelWidth, y + panelHeight, 0xFF382317);
        context.fill(x + 3, y + 3, x + panelWidth - 3, y + panelHeight - 3, 0xFF9A6036);
        context.fill(x + 7, y + 7, x + panelWidth - 7, y + panelHeight - 7, 0xFF52321E);
        for (int row = 13; row < panelHeight - 10; row += 12) context.fill(x + 8, y + row, x + panelWidth - 8, y + row + 1, row % 24 == 1 ? 0x557F4D2D : 0x55613720);
        context.fill(x + 14, y + 14, x + panelWidth - 14, y + panelHeight - 14, 0xFF986A43);
        for (int row = 18; row < panelHeight - 18; row += 9) { int offset = (row / 9 % 2) * 5; for (int col = 19 + offset; col < panelWidth - 19; col += 13) context.fill(x + col, y + row, x + col + 1, y + row + 1, 0x55754B30); }
        context.fill(x + 22, y + 21, x + panelWidth - 22, y + panelHeight - 17, 0xFFFFE9B7);
        context.fill(x + 24, y + 23, x + panelWidth - 24, y + panelHeight - 19, 0xFFFFF3D4);
        context.fill(x + panelWidth / 2 - 2, y + 17, x + panelWidth / 2 + 2, y + 23, 0xFF7D211B);
        context.fill(x + panelWidth / 2 - 1, y + 17, x + panelWidth / 2 + 1, y + 20, 0xFFE35D44);
        context.text(font, Component.translatable("hudfabric.note.editor_title").getString(), x + 34, y + 29, 0xFF56351F, false);
        String hint = Component.translatable("hudfabric.note.editor_hint").getString();
        int hintWidth = panelWidth - 68;
        if (font.width(hint) <= hintWidth) {
            context.text(font, hint, x + 34, y + 45, 0xFF806C55, false);
        } else {
            int split = hint.lastIndexOf(' ', font.plainSubstrByWidth(hint, hintWidth).length());
            if (split <= 0) split = font.plainSubstrByWidth(hint, hintWidth).length();
            context.text(font, hint.substring(0, split), x + 34, y + 43, 0xFF806C55, false);
            String remaining = hint.substring(split).trim();
            String secondLine = font.width(remaining) <= hintWidth ? remaining : font.plainSubstrByWidth(remaining, Math.max(0, hintWidth - font.width("…"))) + "…";
            context.text(font, secondLine, x + 34, y + 53, 0xFF806C55, false);
        }
        for (int i = 0; i < visibleRows; i++) {
            int rowY = y + 66 + i * 27;
            context.fill(x + 32, rowY, x + panelWidth - 32, rowY + 23, 0xFFFFF8E1);
            context.fill(x + 32, rowY + 22, x + panelWidth - 32, rowY + 23, 0x558B7355);
        }
        super.extractRenderState(context);
    }

    @Override
    public void onClose() {
        HudFabricClient.config.noteBoardText = String.join("\n", lines.stream().map(EditBox::getValue).toList()).stripTrailing();
        HudFabricClient.config.noteBoardEnabled = true;
        HudFabricClient.config.save();
        net.minecraft.client.Minecraft.getInstance().gui.setScreen(parent);
    }
}
