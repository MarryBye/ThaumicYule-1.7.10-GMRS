package com.marrybye.thaumicyule.client.ui;

import net.minecraft.client.gui.FontRenderer;

/**
 * Dumb small square button used for help badges and stepper/pagination arrows. It draws only its visual state from
 * shared icon-button tokens and reports hover/click signals; the screen handles tooltips and actions.
 */
public final class YuleUiIconButton {

    public static final int SIZE = YuleUiTheme.SECTION_HELP_SIZE;

    private final int x;
    private final int y;
    private final int width;
    private final int height;
    private final String symbol;
    private final boolean help;
    private boolean enabled = true;

    public YuleUiIconButton(int x, int y, int width, int height, String symbol) {
        this(x, y, width, height, symbol, false);
    }

    private YuleUiIconButton(int x, int y, int width, int height, String symbol, boolean help) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.symbol = symbol;
        this.help = help;
    }

    public static YuleUiIconButton help(int x, int y) {
        return new YuleUiIconButton(x, y, SIZE, SIZE, "?", true);
    }

    public static YuleUiIconButton arrow(int x, int y, String symbol, boolean enabled) {
        YuleUiIconButton button = new YuleUiIconButton(x, y, SIZE, SIZE, symbol);
        button.setEnabled(enabled);
        return button;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public boolean contains(int mouseX, int mouseY) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }

    public boolean isHovered(int mouseX, int mouseY) {
        return enabled && contains(mouseX, mouseY);
    }

    /** Signal used by screens: true when a primary click landed on an enabled button. */
    public boolean mouseClicked(int mouseX, int mouseY) {
        return enabled && contains(mouseX, mouseY);
    }

    public void draw(FontRenderer font, int mouseX, int mouseY) {
        boolean hovered = contains(mouseX, mouseY);
        int border;
        int fill;
        int text;
        if (!enabled) {
            border = YuleUiTheme.ACTION_DISABLED_BORDER;
            fill = YuleUiTheme.ACTION_DISABLED_FILL;
            text = YuleUiTheme.ACTION_DISABLED_TEXT;
        } else if (hovered) {
            border = YuleUiTheme.ACTION_HOVER_BORDER;
            fill = YuleUiTheme.ACTION_HOVER_FILL;
            text = YuleUiTheme.ACTION_HOVER_TEXT;
        } else if (help) {
            border = YuleUiTheme.HELP_BORDER;
            fill = YuleUiTheme.HELP_FILL;
            text = YuleUiTheme.HELP_TEXT;
        } else {
            border = YuleUiTheme.ICON_BORDER;
            fill = YuleUiTheme.ICON_FILL;
            text = YuleUiTheme.ICON_TEXT;
        }
        YuleUiDraw.rect(x, y, x + width, y + height, border);
        YuleUiDraw.rect(x + 1, y + 1, x + width - 1, y + height - 1, fill);
        YuleUiDraw.centered(font, symbol, x + width / 2 + (help ? 1 : 0), y + (height - 8) / 2, text);
    }
}
