package com.marrybye.thaumicyule.common.game;

import com.marrybye.thaumicyule.Config;

/** Gift rarity tiers determined by the number of holiday decorations around a mailbox. */
public enum YuleMailboxRarity {

    COMMON("common", 0xE8E2D0),
    RARE("rare", 0x59B7FF),
    EPIC("epic", 0xC27BFF),
    LEGENDARY("legendary", 0xFFC83D);

    private final String id;
    private final int color;

    YuleMailboxRarity(String id, int color) {
        this.id = id;
        this.color = color;
    }

    public String getId() {
        return id;
    }

    public int getColor() {
        return color;
    }

    public String getNameKey() {
        return "gui.thaumicyule.rarity." + id;
    }

    public static YuleMailboxRarity fromDecorations(int decorations) {
        if (decorations >= Config.mailboxLegendaryDecorations) {
            return LEGENDARY;
        }
        if (decorations >= Config.mailboxEpicDecorations) {
            return EPIC;
        }
        if (decorations >= Config.mailboxRareDecorations) {
            return RARE;
        }
        return COMMON;
    }

    public static YuleMailboxRarity byIndex(int index) {
        YuleMailboxRarity[] values = values();
        if (index < 0 || index >= values.length) {
            return COMMON;
        }
        return values[index];
    }
}
