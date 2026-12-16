package com.marrybye.thaumicyule.common.game;

import net.minecraft.util.StatCollector;

/** Per-variant animation behaviours for hanging ornaments, garlands and unique glowing pieces. */
public enum YuleOrnamentAnimation {

    NONE("none"),
    STEADY("steady"),
    BLINK("blink"),
    CHASE("chase"),
    TWINKLE("twinkle"),
    WAVE("wave"),
    RAINBOW("rainbow"),
    SPARKLE("sparkle"),
    BOREALIS("borealis"),
    HEARTBEAT("heartbeat"),
    DISCO("disco"),
    SHIMMER("shimmer"),
    SPIN("spin"),
    PULSE("pulse"),
    BOB("bob");

    private final String id;

    YuleOrnamentAnimation(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    public String getNameKey() {
        return "ornament.thaumicyule.animation." + id;
    }

    public String getLocalizedName() {
        return StatCollector.translateToLocal(getNameKey());
    }

    public boolean isAnimated() {
        return this != NONE && this != STEADY;
    }
}
