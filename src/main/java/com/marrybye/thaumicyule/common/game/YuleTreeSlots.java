package com.marrybye.thaumicyule.common.game;

/** Layout and unlock rules for the ten Thaum-Yolka decoration slots (3 bauble, 3 garland, 3 tinsel, 1 topper). */
public final class YuleTreeSlots {

    public static final int SLOTS_PER_CATEGORY = 3;
    public static final int TOPPER_SLOT = 9;
    public static final int TOTAL_SLOTS = 10;

    private YuleTreeSlots() {}

    public static int slotIndex(YuleHangingCategory category, int ordinalInCategory) {
        if (category == YuleHangingCategory.TOPPER) {
            return TOPPER_SLOT;
        }
        int index = Math.max(0, Math.min(SLOTS_PER_CATEGORY - 1, ordinalInCategory));
        return category.ordinal() * SLOTS_PER_CATEGORY + index;
    }

    public static YuleHangingCategory categoryForSlot(int slot) {
        if (slot == TOPPER_SLOT) {
            return YuleHangingCategory.TOPPER;
        }
        if (slot < 0 || slot >= TOPPER_SLOT) {
            return null;
        }
        return YuleHangingCategory.values()[slot / SLOTS_PER_CATEGORY];
    }

    public static int indexInCategory(int slot) {
        if (slot == TOPPER_SLOT) {
            return 0;
        }
        return Math.max(0, slot % SLOTS_PER_CATEGORY);
    }

    /** Slot 1 of each hanging category opens at tree level 1, slot 2 at level 2, slot 3 at level 3; topper at 1. */
    public static int unlockLevel(int slot) {
        return slot == TOPPER_SLOT ? 1 : indexInCategory(slot) + 1;
    }
}
