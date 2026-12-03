package dev.nova.hudfabric.gui;

import dev.nova.hudfabric.render.Draw;
import dev.nova.hudfabric.HudFabricClient;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Local-only editor for the movable in-game note board. */
public final class NoteBoardScreen extends Screen {
    private final Screen parent;
    private final List<TextFieldWidget> lines = new ArrayList<>();
    private String[] draft;
    private int firstRow;
    private int visibleRows;
    private int panelWidth;
    private int panelHeight;

    public NoteBoardScreen(Screen parent) {
        super(Text.translatable("hudfabric.note.editor_title"));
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
            TextFieldWidget field = new TextFieldWidget(textRenderer, panelX + 40, panelY + 68 + (i - firstRow) * 27, panelWidth - 80, 20, Text.empty());
            field.setMaxLength(64);
            field.setDrawsBackground(false);
            field.setEditableColor(0xFF3D3023);
            field.setText(draft[i]);
            final int row = i;
            field.setChangedListener(value -> draft[row] = value);
            field.visible = i >= firstRow && i < firstRow + visibleRows;
            lines.add(addDrawableChild(field));
        }
        setInitialFocus(lines.get(firstRow));
        if (visibleRows < 5) {
            addDrawableChild(FlatButton.flat(Text.literal("<"), button -> changePage(-1))
                    .bounds(panelX + 18, panelY + panelHeight - 30, 24, 20).build());
            addDrawableChild(FlatButton.flat(Text.literal(">"), button -> changePage(1))
                    .bounds(panelX + 48, panelY + panelHeight - 30, 24, 20).build());
        }
        addDrawableChild(FlatButton.flat(Text.translatable("hudfabric.button.done"), button -> close())
                .bounds(panelX + panelWidth - 114, panelY + panelHeight - 30, 96, 20).build());
    }

    private void changePage(int delta) {
        firstRow = Math.max(0, Math.min(5 - visibleRows, firstRow + delta));
        int top = (height - panelHeight) / 2 + 68;
        for (int i = 0; i < lines.size(); i++) {
            TextFieldWidget field = lines.get(i);
            field.setY(top + (i - firstRow) * 27);
            field.visible = i >= firstRow && i < firstRow + visibleRows;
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
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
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
        Draw.text(context, textRenderer, Text.translatable("hudfabric.note.editor_title").getString(), x + 34, y + 29, 0xFF56351F, false);
        String hint = Text.translatable("hudfabric.note.editor_hint").getString();
        int hintWidth = panelWidth - 68;
        if (textRenderer.getWidth(hint) <= hintWidth) {
            Draw.text(context, textRenderer, hint, x + 34, y + 45, 0xFF806C55, false);
        } else {
            int split = hint.lastIndexOf(' ', textRenderer.trimToWidth(hint, hintWidth).length());
            if (split <= 0) split = textRenderer.trimToWidth(hint, hintWidth).length();
            Draw.text(context, textRenderer, hint.substring(0, split), x + 34, y + 43, 0xFF806C55, false);
            String remaining = hint.substring(split).trim();
            String secondLine = textRenderer.getWidth(remaining) <= hintWidth ? remaining : textRenderer.trimToWidth(remaining, Math.max(0, hintWidth - textRenderer.getWidth("…"))) + "…";
            Draw.text(context, textRenderer, secondLine, x + 34, y + 53, 0xFF806C55, false);
        }
        for (int i = 0; i < visibleRows; i++) {
            int rowY = y + 66 + i * 27;
            context.fill(x + 32, rowY, x + panelWidth - 32, rowY + 23, 0xFFFFF8E1);
            context.fill(x + 32, rowY + 22, x + panelWidth - 32, rowY + 23, 0x558B7355);
        }
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        HudFabricClient.config.noteBoardText = String.join("\n", lines.stream().map(TextFieldWidget::getText).toList()).stripTrailing();
        HudFabricClient.config.noteBoardEnabled = true;
        HudFabricClient.config.save();
        net.minecraft.client.MinecraftClient.getInstance().setScreen(parent);
    }
}
