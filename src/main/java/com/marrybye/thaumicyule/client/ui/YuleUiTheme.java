package com.marrybye.thaumicyule.client.ui;

/**
 * Shared Thaumic Yule stylesheet. Every screen and reusable UI component reads its colours, state tokens and layout
 * metrics from here, so changing a token updates the whole mod consistently.
 */
public final class YuleUiTheme {

    // Core palette
    public static final int GOLD = 0xFFD7B45A;
    public static final int GOLD_LIGHT = 0xFFFFE7B0;
    public static final int GOLD_STUD = 0xFFE6C36A;
    public static final int GOLD_LINE = 0x66D7B45A;
    public static final int TEXT = 0xFFF3EAD3;
    public static final int TEXT_HOVER = 0xFFFFF3D0;
    public static final int MUTED = 0xFFAEBFB5;
    public static final int CLOSE_HINT = 0xFF8FA79B;
    public static final int RED = 0xFF8E2626;
    public static final int RED_HOVER = 0xFF9A3030;
    public static final int RED_DARK = 0xFF682020;
    public static final int GREEN = 0xFF2D6A4F;
    public static final int PANEL = 0xFF163228;
    public static final int PANEL_INNER = 0xFF1E3F33;
    public static final int BAR_BG = 0xFF0E221B;
    public static final int BAR_FILL = 0xFF6FC59A;
    public static final int SUCCESS = 0xFF9BE3A8;
    public static final int WARM = 0xFFFFD86B;
    public static final int BORDER = 0xFF33594A;
    public static final int HOVER_BORDER = 0xFFE7C16B;
    public static final int HOVER_FILL = 0xFF284D3E;
    public static final int SELECTED_FILL = 0xFF4B2C20;
    public static final int JAR_READY = 0xFF9BD7FF;

    // Shared action button tokens (green normally, red on hover, grey when disabled)
    public static final int ACTION_FILL = GREEN;
    public static final int ACTION_BORDER = GOLD;
    public static final int ACTION_TEXT = TEXT;
    public static final int ACTION_HOVER_FILL = RED_HOVER;
    public static final int ACTION_HOVER_BORDER = GOLD_LIGHT;
    public static final int ACTION_HOVER_TEXT = TEXT_HOVER;
    public static final int ACTION_SHINE = 0x55FFE7B0;
    public static final int ACTION_DISABLED_FILL = 0xFF3A403C;
    public static final int ACTION_DISABLED_BORDER = 0xFF68736C;
    public static final int ACTION_DISABLED_TEXT = 0xFF9AA39D;
    public static final int ACTION_DISABLED_SHINE = 0x22888888;

    // Tab strip tokens
    public static final int TAB_FILL = PANEL_INNER;
    public static final int TAB_BORDER = BORDER;
    public static final int TAB_TEXT = TEXT;
    public static final int TAB_HOVER_FILL = ACTION_HOVER_FILL;
    public static final int TAB_HOVER_BORDER = ACTION_HOVER_BORDER;
    public static final int TAB_HOVER_TEXT = ACTION_HOVER_TEXT;
    public static final int TAB_SELECTED_FILL = RED;
    public static final int TAB_SELECTED_BORDER = GOLD;
    public static final int TAB_SELECTED_TEXT = GOLD_LIGHT;
    public static final int TAB_UNDERLINE = GOLD;

    // Selectable/toggle row tokens
    public static final int ROW_FILL = PANEL_INNER;
    public static final int ROW_BORDER = BORDER;
    public static final int ROW_HOVER_FILL = HOVER_FILL;
    public static final int ROW_HOVER_BORDER = HOVER_BORDER;
    public static final int ROW_SELECTED_FILL = SELECTED_FILL;
    public static final int ROW_SELECTED_BORDER = GOLD;
    public static final int ROW_SELECTED_ACCENT = GOLD;

    // Small icon/help button tokens
    public static final int ICON_BORDER = BORDER;
    public static final int ICON_FILL = PANEL_INNER;
    public static final int ICON_TEXT = TEXT;
    public static final int HELP_BORDER = GOLD;
    public static final int HELP_FILL = PANEL_INNER;
    public static final int HELP_TEXT = TEXT;

    // Surfaces and overlays
    public static final int SHADOW = 0x66000000;
    public static final int HEADER_SHADE = 0x55304E40;
    public static final int SNOW_COLOR_A = 0x77CFE8FF;
    public static final int SNOW_COLOR_B = 0x66FFFFFF;
    public static final int BAR_SHINE = 0x55FFFFFF;
    public static final int SLOT_BG = 0xFF10251D;
    public static final int SLOT_SHADOW = 0x66000000;
    public static final int LOCK_OVERLAY = 0x99000000;
    public static final int ICON_DISABLED_OVERLAY = 0x99505050;
    public static final int DISABLED_SWATCH = 0xFF555555;
    public static final int MAILBOX_SPARKLE = 0xFFFFFFFF;
    public static final int MAILBOX_SPARKLE_WARM = 0xFFFFE9A8;
    public static final int MAILBOX_SPARKLE_GLOW = 0x88FFE9A8;

    // Metrics shared by layouts and components
    public static final int HEADER_HEIGHT = 27;
    public static final int PANEL_WIDTH = 300;
    public static final int PANEL_HEIGHT = 236;
    public static final int PANEL_PADDING = 14;
    public static final int COLUMN_GAP = 8;
    public static final int SECTION_HELP_GAP = 14;
    public static final int SECTION_HELP_SIZE = 11;
    public static final int SLOT_SIZE = 16;
    public static final int SLOT_WELL_SIZE = 18;

    public static final int[] TREAT_BAR_COLORS = { 0xFFD9A45B, 0xFFD96F8C, 0xFF6FA8D9 };

    private YuleUiTheme() {}

    /** Converts a 0xRRGGBB colour into an opaque ARGB colour. */
    public static int opaque(int rgb) {
        return 0xFF000000 | (rgb & 0xFFFFFF);
    }
}
