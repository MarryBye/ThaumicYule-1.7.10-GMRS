package com.marrybye.thaumicyule.client.ui;

import java.util.List;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.util.StatCollector;

/**
 * Dumb primary action button: it keeps only its bounds, label and enabled visual state, draws the shared
 * green-to-red action style and reports clicks to the screen. Screens own all business logic and actions.
 */
public final class YuleUiButton {

    private final int id;
    private final int x;
    private final int y;
    private final int width;
    private final int height;
    private final String labelKey;
    private String literalText;
    private boolean enabled = true;
    private List<String> tooltipLines;

    public YuleUiButton(int id, int x, int y, int width, int height, String labelKey) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.labelKey = labelKey;
    }

    public int getId() {
        return id;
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

    public boolean isEnabled() {
        return enabled;
    }

    public void setLiteralText(String literalText) {
        this.literalText = literalText;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    /** Dumb display state: the screen builds the hover tooltip lines, including for disabled buttons. */
    public void setTooltipLines(List<String> tooltipLines) {
        this.tooltipLines = tooltipLines;
    }

    public List<String> getTooltipLines() {
        return tooltipLines;
    }

    public boolean contains(int mouseX, int mouseY) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }

    public boolean isHovered(int mouseX, int mouseY) {
        return enabled && contains(mouseX, mouseY);
    }

    /** Signal used by screens: returns true on a primary click when the button is enabled. */
    public boolean mouseClicked(int mouseX, int mouseY) {
        return isHovered(mouseX, mouseY);
    }

    public void draw(FontRenderer font, int mouseX, int mouseY) {
        boolean hovered = isHovered(mouseX, mouseY);
        int fill = !enabled ? YuleUiTheme.ACTION_DISABLED_FILL
            : hovered ? YuleUiTheme.ACTION_HOVER_FILL : YuleUiTheme.ACTION_FILL;
        int border = !enabled ? YuleUiTheme.ACTION_DISABLED_BORDER
            : hovered ? YuleUiTheme.ACTION_HOVER_BORDER : YuleUiTheme.ACTION_BORDER;
        YuleUiDraw.rect(x, y, x + width, y + height, border);
        YuleUiDraw.rect(x + 1, y + 1, x + width - 1, y + height - 1, fill);
        YuleUiDraw.rect(
            x + 2,
            y + 2,
            x + width - 2,
            y + 3,
            enabled ? YuleUiTheme.ACTION_SHINE : YuleUiTheme.ACTION_DISABLED_SHINE);
        int textColor = !enabled ? YuleUiTheme.ACTION_DISABLED_TEXT
            : hovered ? YuleUiTheme.ACTION_HOVER_TEXT : YuleUiTheme.ACTION_TEXT;
        String label = literalText != null ? literalText : StatCollector.translateToLocal(labelKey);
        YuleUiDraw.centered(font, label, x + width / 2, y + (height - 8) / 2, textColor);
    }
}
