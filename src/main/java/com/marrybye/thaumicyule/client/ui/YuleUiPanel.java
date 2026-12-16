package com.marrybye.thaumicyule.client.ui;

/** Reusable panel chrome, section insets and list rows in the shared festive style. */
public final class YuleUiPanel {

    private YuleUiPanel() {}

    /** Draws the panel shadow, gold trim, evergreen body, crimson header, gold divider and corner studs. */
    public static void drawChrome(int guiLeft, int guiTop, int xSize, int ySize) {
        YuleUiDraw.rect(guiLeft + 4, guiTop + 5, guiLeft + xSize + 4, guiTop + ySize + 5, YuleUiTheme.SHADOW);
        YuleUiDraw.rect(guiLeft - 2, guiTop - 2, guiLeft + xSize + 2, guiTop + ySize + 2, YuleUiTheme.GOLD);
        YuleUiDraw.rect(guiLeft, guiTop, guiLeft + xSize, guiTop + ySize, YuleUiTheme.PANEL);
        YuleUiDraw
            .rect(guiLeft + 2, guiTop + 2, guiLeft + xSize - 2, guiTop + YuleUiTheme.HEADER_HEIGHT, YuleUiTheme.RED);
        YuleUiDraw.rect(
            guiLeft + 2,
            guiTop + YuleUiTheme.HEADER_HEIGHT,
            guiLeft + xSize - 2,
            guiTop + YuleUiTheme.HEADER_HEIGHT + 2,
            YuleUiTheme.GOLD);
        YuleUiDraw.rect(
            guiLeft + 2,
            guiTop + YuleUiTheme.HEADER_HEIGHT + 2,
            guiLeft + xSize - 2,
            guiTop + ySize - 2,
            YuleUiTheme.PANEL);
        YuleUiDraw.rect(
            guiLeft + 4,
            guiTop + YuleUiTheme.HEADER_HEIGHT + 4,
            guiLeft + xSize - 4,
            guiTop + YuleUiTheme.HEADER_HEIGHT + 5,
            YuleUiTheme.HEADER_SHADE);
        int stud = YuleUiTheme.GOLD_STUD;
        YuleUiDraw.rect(guiLeft + 4, guiTop + 4, guiLeft + 8, guiTop + 8, stud);
        YuleUiDraw.rect(guiLeft + xSize - 8, guiTop + 4, guiLeft + xSize - 4, guiTop + 8, stud);
        YuleUiDraw.rect(guiLeft + 4, guiTop + ySize - 8, guiLeft + 8, guiTop + ySize - 4, stud);
        YuleUiDraw.rect(guiLeft + xSize - 8, guiTop + ySize - 8, guiLeft + xSize - 4, guiTop + ySize - 4, stud);
    }

    /** Small snow drift animation inside the panel content area. */
    public static void drawSnow(int guiLeft, int guiTop, int xSize, int ySize) {
        long now = System.currentTimeMillis();
        int left = guiLeft + 5;
        int right = guiLeft + xSize - 5;
        int top = guiTop + YuleUiTheme.HEADER_HEIGHT + 5;
        int bottom = guiTop + ySize - 20;
        int height = bottom - top;
        if (height <= 0) {
            return;
        }
        for (int i = 0; i < 26; i++) {
            int seed = i * 7919 + 31;
            int baseX = left + Math.abs(seed * 37) % (right - left);
            int speed = 9 + Math.abs(seed) % 11;
            int drift = (int) ((now / 120L + i * 17L) % 13L) - 6;
            int y = top + (int) ((now / 60L * speed + i * 43L) % height);
            int color = (i % 3 == 0) ? YuleUiTheme.SNOW_COLOR_A : YuleUiTheme.SNOW_COLOR_B;
            YuleUiDraw.rect(baseX + drift, y, baseX + drift + ((i & 1) == 0 ? 2 : 1), y + 2, color);
        }
    }

    public static void drawInset(int x, int y, int width, int height) {
        YuleUiDraw.rect(x - 1, y - 1, x + width + 1, y + height + 1, YuleUiTheme.BORDER);
        YuleUiDraw.rect(x, y, x + width, y + height, YuleUiTheme.PANEL_INNER);
    }

    /** Shared selectable/card row used by effects, passives, dishes and mailbox rarity tiers. */
    public static void drawRow(int x, int y, int width, int height, boolean selected, boolean hovered) {
        int border = selected ? YuleUiTheme.ROW_SELECTED_BORDER
            : (hovered ? YuleUiTheme.ROW_HOVER_BORDER : YuleUiTheme.ROW_BORDER);
        int fill = selected ? YuleUiTheme.ROW_SELECTED_FILL
            : (hovered ? YuleUiTheme.ROW_HOVER_FILL : YuleUiTheme.ROW_FILL);
        YuleUiDraw.rect(x, y, x + width, y + height, border);
        YuleUiDraw.rect(x + 1, y + 1, x + width - 1, y + height - 1, fill);
        if (selected) {
            YuleUiDraw.rect(x + 1, y + 1, x + 4, y + height - 1, YuleUiTheme.ROW_SELECTED_ACCENT);
        }
    }
}
