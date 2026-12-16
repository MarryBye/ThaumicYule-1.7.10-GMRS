package com.marrybye.thaumicyule.client.ui;

/** Ready-made panel layout helpers that keep columns aligned and prevent horizontal overlap. */
public final class YuleUiLayout {

    private YuleUiLayout() {}

    public static Columns columns(int guiLeft, int panelWidth, int leftPadding, int rightPadding, int gap,
        int leftWidth) {
        int available = Math.max(0, panelWidth - leftPadding - rightPadding);
        int safeLeftWidth = Math.max(0, Math.min(leftWidth, Math.max(0, available - gap)));
        int leftX = guiLeft + leftPadding;
        int rightX = leftX + safeLeftWidth + gap;
        int rightWidth = Math.max(0, guiLeft + panelWidth - rightPadding - rightX);
        return new Columns(leftX, safeLeftWidth, rightX, rightWidth);
    }

    public static Columns columns(int guiLeft, int panelWidth, int padding, int gap, int leftWidth) {
        return columns(guiLeft, panelWidth, padding, padding, gap, leftWidth);
    }

    /** Absolute bounds of a two-column panel content area. Left and right columns never overlap. */
    public static final class Columns {

        public final int leftX;
        public final int leftWidth;
        public final int rightX;
        public final int rightWidth;

        Columns(int leftX, int leftWidth, int rightX, int rightWidth) {
            this.leftX = leftX;
            this.leftWidth = leftWidth;
            this.rightX = rightX;
            this.rightWidth = rightWidth;
        }
    }
}
