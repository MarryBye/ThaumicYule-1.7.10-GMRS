package com.marrybye.thaumicyule.client.ui;

/** Shared small checkbox visual used by toggle rows in planning screens. */
public final class YuleUiCheckbox {

    private YuleUiCheckbox() {}

    public static void draw(int x, int y, int size, boolean checked, boolean enabled) {
        int border = enabled ? YuleUiTheme.ROW_SELECTED_BORDER : YuleUiTheme.ROW_BORDER;
        int inner = size - 2;
        YuleUiDraw.rect(x, y, x + size, y + size, border);
        YuleUiDraw.rect(x + 1, y + 1, x + size - 1, y + size - 1, YuleUiTheme.BAR_BG);
        if (checked && inner >= 3) {
            int mark = inner - 2;
            YuleUiDraw.rect(x + 2, y + 2, x + 2 + mark, y + 2 + mark, YuleUiTheme.SUCCESS);
        }
    }
}
