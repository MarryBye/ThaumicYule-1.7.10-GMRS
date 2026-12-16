package com.marrybye.thaumicyule.client.ui;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.util.StatCollector;

/**
 * Dumb horizontal tab strip. It stores only the visual selection and returns the clicked tab index to the screen,
 * which owns the tab content and any action; styling comes from the shared {@link YuleUiTheme} tab tokens.
 */
public final class YuleUiTabs {

    private final String[] labelKeys;
    private final int x;
    private final int y;
    private final int width;
    private final int height;
    private final int gap;
    private int selected;

    public YuleUiTabs(String[] labelKeys, int x, int y, int width, int height, int gap) {
        this.labelKeys = labelKeys;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.gap = gap;
    }

    public int getSelected() {
        return selected;
    }

    public void setSelected(int selected) {
        if (selected >= 0 && selected < labelKeys.length) {
            this.selected = selected;
        }
    }

    public int getTabWidth() {
        if (labelKeys.length == 0) {
            return 0;
        }
        return (width - gap * (labelKeys.length - 1)) / labelKeys.length;
    }

    public void draw(FontRenderer font, int mouseX, int mouseY) {
        int tabWidth = getTabWidth();
        for (int i = 0; i < labelKeys.length; i++) {
            int tabX = x + i * (tabWidth + gap);
            boolean active = i == selected;
            boolean hovered = mouseX >= tabX && mouseX < tabX + tabWidth && mouseY >= y && mouseY < y + height;
            int border = active ? YuleUiTheme.TAB_SELECTED_BORDER
                : hovered ? YuleUiTheme.TAB_HOVER_BORDER : YuleUiTheme.TAB_BORDER;
            int fill = active ? YuleUiTheme.TAB_SELECTED_FILL
                : hovered ? YuleUiTheme.TAB_HOVER_FILL : YuleUiTheme.TAB_FILL;
            YuleUiDraw.rect(tabX, y, tabX + tabWidth, y + height, border);
            YuleUiDraw.rect(tabX + 1, y + 1, tabX + tabWidth - 1, y + height - 1, fill);
            if (active) {
                YuleUiDraw
                    .rect(tabX + 1, y + height - 3, tabX + tabWidth - 1, y + height - 1, YuleUiTheme.TAB_UNDERLINE);
            }
            int textColor = active ? YuleUiTheme.TAB_SELECTED_TEXT
                : hovered ? YuleUiTheme.TAB_HOVER_TEXT : YuleUiTheme.TAB_TEXT;
            YuleUiDraw.centered(
                font,
                StatCollector.translateToLocal(labelKeys[i]),
                tabX + tabWidth / 2,
                y + (height - 8) / 2,
                textColor);
        }
    }

    /**
     * Returns the clicked tab index, or -1 when the click missed the strip. It does not change the selection itself.
     */
    public int mouseClicked(int mouseX, int mouseY) {
        int tabWidth = getTabWidth();
        if (mouseY < y || mouseY >= y + height) {
            return -1;
        }
        for (int i = 0; i < labelKeys.length; i++) {
            int tabX = x + i * (tabWidth + gap);
            if (mouseX >= tabX && mouseX < tabX + tabWidth) {
                return i;
            }
        }
        return -1;
    }
}
