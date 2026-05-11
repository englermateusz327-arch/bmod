package com.bmod.waypoints;

import com.bmod.BModClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.List;

public class WaypointScreen extends Screen {

    private List<Waypoint> waypoints;
    private int selectedIndex = -1;
    private TextFieldWidget nameField;
    private int scrollOffset = 0;
    private static final int ROW_H = 20;
    private static final int LIST_Y = 50;

    public WaypointScreen() {
        super(Text.literal("BMod – Waypointy"));
    }

    @Override
    protected void init() {
        waypoints = BModClient.waypointManager.getAll();

        // Name edit field
        nameField = new TextFieldWidget(textRenderer, width / 2 - 100, height - 60, 200, 20,
                Text.literal("Nazwa"));
        nameField.setMaxLength(32);
        addDrawableChild(nameField);

        // Add current pos button
        addDrawableChild(ButtonWidget.builder(Text.literal("+ Dodaj obecną pozycję"), btn -> {
            BModClient.waypointManager.addAtCurrentPos();
            waypoints = BModClient.waypointManager.getAll();
        }).dimensions(width / 2 - 155, height - 35, 150, 20).build());

        // Rename button
        addDrawableChild(ButtonWidget.builder(Text.literal("Zmień nazwę"), btn -> {
            if (selectedIndex >= 0 && selectedIndex < waypoints.size()) {
                String newName = nameField.getText().trim();
                if (!newName.isEmpty()) {
                    waypoints.get(selectedIndex).name = newName;
                    BModClient.waypointManager.save();
                }
            }
        }).dimensions(width / 2 - 75, height - 35, 100, 20).build());

        // Delete button
        addDrawableChild(ButtonWidget.builder(Text.literal("Usuń"), btn -> {
            if (selectedIndex >= 0) {
                BModClient.waypointManager.remove(selectedIndex);
                waypoints = BModClient.waypointManager.getAll();
                selectedIndex = Math.min(selectedIndex, waypoints.size() - 1);
            }
        }).dimensions(width / 2 + 30, height - 35, 80, 20).build());

        // Close
        addDrawableChild(ButtonWidget.builder(Text.literal("Zamknij"), btn -> close())
                .dimensions(width / 2 + 115, height - 35, 60, 20).build());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);
        super.render(ctx, mouseX, mouseY, delta);

        ctx.drawCenteredTextWithShadow(textRenderer, "§bBMod §7– Waypointy", width / 2, 15, 0xFFFFFF);
        ctx.drawTextWithShadow(textRenderer, "§7Kliknij, aby wybrać | Przewiń listę", 10, 36, 0x888888);

        int listH = height - LIST_Y - 70;
        int visibleRows = listH / ROW_H;
        int startX = width / 2 - 200;
        int endX   = width / 2 + 200;

        for (int i = 0; i < visibleRows && (i + scrollOffset) < waypoints.size(); i++) {
            int idx = i + scrollOffset;
            Waypoint wp = waypoints.get(idx);
            int rowY = LIST_Y + i * ROW_H;
            boolean sel = idx == selectedIndex;
            boolean hov = mouseX >= startX && mouseX <= endX && mouseY >= rowY && mouseY < rowY + ROW_H;

            int bgColor = sel ? 0x88007799 : hov ? 0x55FFFFFF : 0x44000000;
            ctx.fill(startX, rowY, endX, rowY + ROW_H, bgColor);

            // Color dot
            ctx.fill(startX + 4, rowY + 6, startX + 12, rowY + 14, wp.color | 0xFF000000);

            // Name
            ctx.drawTextWithShadow(textRenderer, wp.name, startX + 18, rowY + 6, 0xFFFFFF);

            // Coords + dim
            String info = String.format("§7%.0f / %.0f / %.0f  [%s]", wp.x, wp.y, wp.z, wp.dimension);
            ctx.drawTextWithShadow(textRenderer, info, startX + 18 + textRenderer.getWidth(wp.name) + 10, rowY + 6, 0xAAAAAA);
        }

        // Scrollbar
        if (waypoints.size() > visibleRows) {
            int sbH = listH;
            int thumbH = Math.max(20, sbH * visibleRows / waypoints.size());
            int thumbY = LIST_Y + (sbH - thumbH) * scrollOffset / Math.max(1, waypoints.size() - visibleRows);
            ctx.fill(endX + 3, LIST_Y, endX + 7, LIST_Y + sbH, 0x44FFFFFF);
            ctx.fill(endX + 3, thumbY, endX + 7, thumbY + thumbH, 0xAAFFFFFF);
        }

        if (waypoints.isEmpty()) {
            ctx.drawCenteredTextWithShadow(textRenderer, "§7Brak waypointów. Dodaj pierwszy!", width / 2, LIST_Y + 20, 0xFFFFFF);
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int startX = width / 2 - 200;
        int endX   = width / 2 + 200;
        int listH  = height - LIST_Y - 70;
        int visibleRows = listH / ROW_H;

        if (mx >= startX && mx <= endX && my >= LIST_Y && my < LIST_Y + listH) {
            int row = (int)((my - LIST_Y) / ROW_H) + scrollOffset;
            if (row >= 0 && row < waypoints.size()) {
                selectedIndex = row;
                nameField.setText(waypoints.get(row).name);
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double hx, double vy) {
        int listH = height - LIST_Y - 70;
        int visibleRows = listH / ROW_H;
        int maxScroll = Math.max(0, waypoints.size() - visibleRows);
        scrollOffset = (int) Math.max(0, Math.min(maxScroll, scrollOffset - vy));
        return true;
    }

    @Override
    public boolean shouldPause() { return false; }
}
