package com.marrybye.thaumicyule.common.game;

/** The three tree treat bars filled by festive goodies dropped from gifts. */
public enum YuleTreatType {

    BAKING("baking"),
    SWEETS("sweets"),
    TOYS("toys");

    private final String id;

    YuleTreatType(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    public String getNameKey() {
        return "tooltip.thaumicyule.treat.type." + id;
    }

    public static YuleTreatType byIndex(int index) {
        YuleTreatType[] values = values();
        if (index < 0 || index >= values.length) {
            return BAKING;
        }
        return values[index];
    }
}
