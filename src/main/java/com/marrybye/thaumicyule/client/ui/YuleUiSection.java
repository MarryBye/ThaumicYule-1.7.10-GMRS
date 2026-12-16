package com.marrybye.thaumicyule.client.ui;

import net.minecraft.client.gui.FontRenderer;

/**
 * Ready-made section heading with a gold underline and an optional right-aligned help badge. It is dumb visual chrome;
 * the screen checks {@link #isHelpHovered(int, int)} and supplies the tooltip lines and behaviour.
 */
public final class YuleUiSection {

    private final String title;
    private final int x;
    private final int y;
    private final int width;
    private final YuleUiIconButton help;

    public YuleUiSection(String title, int x, int y, int width, boolean withHelp) {
        this.title = title;
        this.x = x;
        this.y = y;
        this.width = width;
        this.help = withHelp ? YuleUiIconButton.help(x + width - YuleUiIconButton.SIZE, y - 1) : null;
    }

    public void draw(FontRenderer font, int mouseX, int mouseY) {
        int lineWidth = help != null ? Math.max(0, width - YuleUiTheme.SECTION_HELP_GAP) : width;
        YuleUiDraw.sectionHeader(font, title, x, y, lineWidth);
        if (help != null) {
            help.draw(font, mouseX, mouseY);
        }
    }

    public boolean isHelpHovered(int mouseX, int mouseY) {
        return help != null && help.isHovered(mouseX, mouseY);
    }
}
