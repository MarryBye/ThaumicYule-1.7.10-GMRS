package com.marrybye.thaumicyule.client.ui;

import java.util.List;

import net.minecraft.client.gui.FontRenderer;

/** Shared hover-help badge, slot lock marker and tooltip line wrapping. */
public final class YuleUiTooltip {

    public static final int HELP_SIZE = 11;

    private YuleUiTooltip() {}

    public static boolean isOver(int mouseX, int mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }

    public static void drawHelp(FontRenderer font, int x, int y, boolean hovered) {
        int border = hovered ? YuleUiTheme.GOLD_LIGHT : YuleUiTheme.GOLD;
        int fill = hovered ? YuleUiTheme.SELECTED_FILL : YuleUiTheme.PANEL_INNER;
        YuleUiDraw.rect(x, y, x + HELP_SIZE, y + HELP_SIZE, border);
        YuleUiDraw.rect(x + 1, y + 1, x + HELP_SIZE - 1, y + HELP_SIZE - 1, fill);
        YuleUiDraw
            .centered(font, "?", x + HELP_SIZE / 2 + 1, y + 1, hovered ? YuleUiTheme.GOLD_LIGHT : YuleUiTheme.TEXT);
    }

    /** Darkens a locked ornament slot and draws a small padlock mark over it. */
    public static void drawLock(int x, int y) {
        YuleUiDraw.rect(x, y, x + 16, y + 16, 0x99000000);
        int gold = YuleUiTheme.GOLD;
        YuleUiDraw.rect(x + 4, y + 7, x + 12, y + 13, gold);
        YuleUiDraw.rect(x + 5, y + 8, x + 11, y + 12, YuleUiTheme.PANEL_INNER);
        YuleUiDraw.rect(x + 5, y + 4, x + 11, y + 5, gold);
        YuleUiDraw.rect(x + 5, y + 4, x + 6, y + 8, gold);
        YuleUiDraw.rect(x + 10, y + 4, x + 11, y + 8, gold);
    }

    public static void appendWrapped(List<String> out, FontRenderer font, String text, int width) {
        if (text == null || text.isEmpty()) {
            return;
        }
        out.addAll(font.listFormattedStringToWidth(text, width));
    }
}
