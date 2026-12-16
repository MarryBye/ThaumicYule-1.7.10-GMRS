package com.marrybye.thaumicyule.common.game;

import com.marrybye.thaumicyule.Config;

/**
 * Reward rarity tiers used by both the mailbox and spawned gifts. A tier is unlocked by holiday mood level; once
 * unlocked it joins the weighted drop-chance roll instead of replacing lower tiers.
 */
public enum YuleMailboxRarity {

    COMMON(YuleRarity.COMMON, 0xE8E2D0),
    UNCOMMON(YuleRarity.UNCOMMON, 0x8CE08C),
    RARE(YuleRarity.RARE, 0x59B7FF),
    SUPER_RARE(YuleRarity.SUPER_RARE, 0xC27BFF),
    UNIQUE(YuleRarity.UNIQUE, 0xFFC83D);

    private final YuleRarity rarity;
    private final int color;

    YuleMailboxRarity(YuleRarity rarity, int color) {
        this.rarity = rarity;
        this.color = color;
    }

    public YuleRarity getRarity() {
        return rarity;
    }

    public String getId() {
        return rarity.getId();
    }

    public int getColor() {
        return color;
    }

    public String getNameKey() {
        return rarity.getNameKey();
    }

    public boolean isUnique() {
        return this == UNIQUE;
    }

    /** Holiday mood level at which this reward rarity unlocks. Common is always available. */
    public int getUnlockLevel() {
        switch (this) {
            case UNCOMMON:
                return Config.mailboxUncommonFestivalLevel;
            case RARE:
                return Config.mailboxRareFestivalLevel;
            case SUPER_RARE:
                return Config.mailboxSuperRareFestivalLevel;
            case UNIQUE:
                return Config.mailboxUniqueFestivalLevel;
            case COMMON:
            default:
                return 1;
        }
    }

    public boolean isUnlocked(int festivalLevel) {
        return this == COMMON || festivalLevel >= getUnlockLevel();
    }

    public static YuleMailboxRarity byIndex(int index) {
        YuleMailboxRarity[] values = values();
        if (index < 0 || index >= values.length) {
            return COMMON;
        }
        return values[index];
    }

    public static YuleMailboxRarity fromRarity(YuleRarity rarity) {
        if (rarity != null) {
            for (YuleMailboxRarity tier : values()) {
                if (tier.rarity == rarity) {
                    return tier;
                }
            }
        }
        return COMMON;
    }
}
