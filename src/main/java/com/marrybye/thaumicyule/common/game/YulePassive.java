package com.marrybye.thaumicyule.common.game;

/** Passive upgrades unlocked by the holiday mood level of a planning-table region and toggled in its screen. */
public enum YulePassive {

    BOUNTY(0, 3, "bounty"),
    QUICK_MAIL(1, 4, "quick_mail"),
    FORTUNE(2, 5, "fortune"),
    TREAT_BASKET(3, 6, "treat_basket"),
    STAR_LUCK(4, 7, "star_luck"),
    FOCUS(5, 9, "focus");

    public static final int ALL_BITS = (1 << 6) - 1;

    private final int index;
    private final int unlockLevel;
    private final String id;

    YulePassive(int index, int unlockLevel, String id) {
        this.index = index;
        this.unlockLevel = unlockLevel;
        this.id = id;
    }

    public int getIndex() {
        return index;
    }

    public int getBit() {
        return 1 << index;
    }

    public int getUnlockLevel() {
        return unlockLevel;
    }

    public String getId() {
        return id;
    }

    public boolean isUnlocked(int moodLevel) {
        return moodLevel >= unlockLevel;
    }

    public String getNameKey() {
        return "gui.thaumicyule.passive." + id + ".name";
    }

    public String getDescriptionKey() {
        return "gui.thaumicyule.passive." + id + ".desc";
    }

    public static YulePassive byIndex(int index) {
        YulePassive[] values = values();
        if (index < 0 || index >= values.length) {
            return null;
        }
        return values[index];
    }
}
