package com.marrybye.thaumicyule.common.game;

import net.minecraft.util.StatCollector;

/** Rarity tiers shared by ornaments, paints and stands. */
public enum YuleRarity {

    COMMON("common", "\u00A7f", 10),
    UNCOMMON("uncommon", "\u00A7a", 15),
    RARE("rare", "\u00A7b", 25),
    SUPER_RARE("super_rare", "\u00A75", 40),
    UNIQUE("unique", "\u00A7d", 50);

    /** Extra mood points when an ornament is hung on a tree of its native level. */
    public static final int NATIVE_BONUS = 10;

    private final String id;
    private final String color;
    private final int basePoints;

    YuleRarity(String id, String color, int basePoints) {
        this.id = id;
        this.color = color;
        this.basePoints = basePoints;
    }

    public String getId() {
        return id;
    }

    public String getColor() {
        return color;
    }

    public int getBasePoints() {
        return basePoints;
    }

    public String getNameKey() {
        return "rarity.thaumicyule." + id;
    }

    public String getLocalizedName() {
        return StatCollector.translateToLocal(getNameKey());
    }

    public static YuleRarity byOrdinal(int ordinal) {
        YuleRarity[] values = values();
        if (ordinal < 0 || ordinal >= values.length) {
            return COMMON;
        }
        return values[ordinal];
    }
}
