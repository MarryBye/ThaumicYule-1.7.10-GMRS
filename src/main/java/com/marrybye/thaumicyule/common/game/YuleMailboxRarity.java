package com.marrybye.thaumicyule.common.game;

import com.marrybye.thaumicyule.Config;

/** Gift rarity tiers determined directly by the Holiday Festival level covering the mailbox. */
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

    public static YuleMailboxRarity fromFestivalLevel(int festivalLevel) {
        if (festivalLevel >= Config.mailboxLegendaryFestivalLevel) {
            return LEGENDARY;
        }
        if (festivalLevel >= Config.mailboxEpicFestivalLevel) {
            return EPIC;
        }
        if (festivalLevel >= Config.mailboxRareFestivalLevel) {
            return RARE;
        }
        return COMMON;
    }

    public static int getThresholdLevel(YuleMailboxRarity rarity) {
        switch (rarity) {
            case RARE:
                return Config.mailboxRareFestivalLevel;
            case EPIC:
                return Config.mailboxEpicFestivalLevel;
            case LEGENDARY:
                return Config.mailboxLegendaryFestivalLevel;
            case COMMON:
            default:
                return 0;
        }
    }

    public static YuleMailboxRarity byIndex(int index) {
        YuleMailboxRarity[] values = values();
        if (index < 0 || index >= values.length) {
            return COMMON;
        }
        return values[index];
    }
}
