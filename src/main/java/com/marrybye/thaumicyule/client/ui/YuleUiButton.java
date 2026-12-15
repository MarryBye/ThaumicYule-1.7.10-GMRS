package com.marrybye.thaumicyule.client.ui;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.util.StatCollector;

/** Shared crimson-and-gold button; screens keep a list of these and delegate drawing and hit tests to it. */
public final class YuleUiButton {

    private final int id;
    private final int x;
    private final int y;
    private final int width;
    private final int height;
    private final String labelKey;
    private String literalText;
    private boolean enabled = true;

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

    public boolean contains(int mouseX, int mouseY) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }

    public void draw(FontRenderer font, int mouseX, int mouseY) {
        boolean hovered = enabled && contains(mouseX, mouseY);
        int fill;
        int border;
        if (!enabled) {
            fill = 0xFF3A403C;
            border = 0xFF68736C;
        } else if (hovered) {
            fill = 0xFF9A3030;
            border = YuleUiTheme.GOLD_LIGHT;
        } else {
            fill = YuleUiTheme.RED;
            border = YuleUiTheme.GOLD;
        }
        YuleUiDraw.rect(x, y, x + width, y + height, border);
        YuleUiDraw.rect(x + 1, y + 1, x + width - 1, y + height - 1, fill);
        YuleUiDraw.rect(x + 2, y + 2, x + width - 2, y + 3, enabled ? 0x55FFE7B0 : 0x22888888);
        int textColor = enabled ? (hovered ? 0xFFFFF3D0 : YuleUiTheme.TEXT) : 0xFF9AA39D;
        String label = literalText != null ? literalText : StatCollector.translateToLocal(labelKey);
        YuleUiDraw.centered(font, label, x + width / 2, y + (height - 8) / 2, textColor);
    }
}
