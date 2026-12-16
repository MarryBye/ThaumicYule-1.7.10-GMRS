package com.marrybye.thaumicyule.client.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.item.ItemStack;

/**
 * Dumb list-row button with an item icon, label and trailing value (used by the holiday table dish buttons). The
 * screen updates its visual state each frame and handles the click signal; the component never performs actions.
 */
public final class YuleUiListButton {

    private final int x;
    private final int y;
    private final int width;
    private final int height;
    private final ItemStack icon;
    private final String label;
    private String value = "";
    private boolean complete;
    private boolean enabled = true;

    public YuleUiListButton(int x, int y, int width, int height, ItemStack icon, String label) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.icon = icon;
        this.label = label;
    }

    public void setValue(String value) {
        this.value = value == null ? "" : value;
    }

    public void setComplete(boolean complete) {
        this.complete = complete;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean contains(int mouseX, int mouseY) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }

    public boolean isHovered(int mouseX, int mouseY) {
        return enabled && !complete && contains(mouseX, mouseY);
    }

    /** Signal used by screens: true on a primary click on an enabled, not yet completed row. */
    public boolean mouseClicked(int mouseX, int mouseY) {
        return isHovered(mouseX, mouseY);
    }

    public void draw(FontRenderer font, Minecraft mc, int mouseX, int mouseY) {
        boolean hovered = isHovered(mouseX, mouseY);
        int border;
        int fill;
        int textColor;
        int valueColor;
        if (!enabled) {
            border = YuleUiTheme.ACTION_DISABLED_BORDER;
            fill = YuleUiTheme.ACTION_DISABLED_FILL;
            textColor = YuleUiTheme.ACTION_DISABLED_TEXT;
            valueColor = YuleUiTheme.ACTION_DISABLED_TEXT;
        } else if (complete) {
            border = YuleUiTheme.ROW_SELECTED_BORDER;
            fill = YuleUiTheme.ROW_SELECTED_FILL;
            textColor = YuleUiTheme.GOLD_LIGHT;
            valueColor = YuleUiTheme.GREEN;
        } else if (hovered) {
            border = YuleUiTheme.ACTION_HOVER_BORDER;
            fill = YuleUiTheme.ACTION_HOVER_FILL;
            textColor = YuleUiTheme.ACTION_HOVER_TEXT;
            valueColor = YuleUiTheme.ACTION_HOVER_TEXT;
        } else {
            border = YuleUiTheme.ACTION_BORDER;
            fill = YuleUiTheme.ACTION_FILL;
            textColor = YuleUiTheme.ACTION_TEXT;
            valueColor = YuleUiTheme.GOLD_LIGHT;
        }
        YuleUiDraw.rect(x, y, x + width, y + height, border);
        YuleUiDraw.rect(x + 1, y + 1, x + width - 1, y + height - 1, fill);
        if (complete) {
            YuleUiDraw.rect(x + 1, y + 1, x + 4, y + height - 1, YuleUiTheme.ROW_SELECTED_ACCENT);
        } else if (enabled) {
            YuleUiDraw.rect(x + 2, y + 2, x + width - 2, y + 3, YuleUiTheme.ACTION_SHINE);
        }
        int iconY = y + (height - 16) / 2;
        YuleUiItem.drawItem(font, mc, icon, x + 3, iconY);
        if (!enabled) {
            YuleUiDraw.rect(x + 3, iconY, x + 19, iconY + 16, YuleUiTheme.ICON_DISABLED_OVERLAY);
        }
        int valueWidth = font.getStringWidth(value);
        int textY = y + (height - 8) / 2;
        int nameWidth = Math.max(12, width - 26 - valueWidth - 6);
        String name = font.trimStringToWidth(label, nameWidth);
        font.drawString(name, x + 21, textY, textColor);
        font.drawString(value, x + width - 5 - valueWidth, textY, valueColor);
    }
}
