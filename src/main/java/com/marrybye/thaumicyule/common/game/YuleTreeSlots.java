package com.marrybye.thaumicyule.common.game;

/**
 * Layout and unlock rules for the eleven Thaum-Yolka slots (3 bauble, 3 garland, 3 tinsel, 1 topper and 1 paint slot
 * that never affects mood points).
 */
public final class YuleTreeSlots {

    public static final int SLOTS_PER_CATEGORY = 3;
    public static final int TOPPER_SLOT = 9;
    public static final int PAINT_SLOT = 10;
    public static final int TOTAL_SLOTS = 11;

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
        if (slot == PAINT_SLOT || slot < 0 || slot >= TOPPER_SLOT) {
            return null;
        }
        return YuleHangingCategory.values()[slot / SLOTS_PER_CATEGORY];
    }

    public static int indexInCategory(int slot) {
        if (slot == TOPPER_SLOT || slot == PAINT_SLOT) {
            return 0;
        }
        return Math.max(0, slot % SLOTS_PER_CATEGORY);
    }

    /** Slot 1 of each hanging category opens at tree level 1, slot 2 at 2, slot 3 at 3; topper at 1, paint at 0. */
    public static int unlockLevel(int slot) {
        if (slot == PAINT_SLOT) {
            return 0;
        }
        return slot == TOPPER_SLOT ? 1 : indexInCategory(slot) + 1;
    }
}
