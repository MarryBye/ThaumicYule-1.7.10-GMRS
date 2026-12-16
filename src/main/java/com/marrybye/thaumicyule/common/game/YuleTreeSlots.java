package com.marrybye.thaumicyule.common.game;

import net.minecraft.item.ItemStack;

/**
 * Layout and unlock rules for the fifteen Thaum-Yolka slots (3 bauble, 3 garland, 3 tinsel, 1 topper, plus cosmetic
 * foliage paint, stand, trunk paint, trunk garland and aura slots that never affect mood points).
 */
public final class YuleTreeSlots {

    public static final int SLOTS_PER_CATEGORY = 3;
    public static final int TOPPER_SLOT = 9;
    public static final int PAINT_SLOT = 10;
    public static final int STAND_SLOT = 11;
    public static final int TRUNK_PAINT_SLOT = 12;
    public static final int TRUNK_GARLAND_SLOT = 13;
    public static final int AURA_SLOT = 14;
    public static final int TOTAL_SLOTS = 15;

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
        if (slot < 0 || slot >= TOPPER_SLOT) {
            return 0;
        }
        return Math.max(0, slot % SLOTS_PER_CATEGORY);
    }

    /** Slot 1 of each hanging category opens at tree level 1, slot 2 at 2, slot 3 at 3; topper at 1, utilities at 0. */
    public static int unlockLevel(int slot) {
        if (slot >= PAINT_SLOT) {
            return 0;
        }
        return slot == TOPPER_SLOT ? 1 : indexInCategory(slot) + 1;
    }

    public static boolean isUtilitySlot(int slot) {
        return slot == PAINT_SLOT || slot == STAND_SLOT
            || slot == TRUNK_PAINT_SLOT
            || slot == TRUNK_GARLAND_SLOT
            || slot == AURA_SLOT;
    }

    public static String getLabelKey(int slot) {
        if (slot == PAINT_SLOT) {
            return "gui.thaumicyule.tree.slot.paint";
        }
        if (slot == STAND_SLOT) {
            return "gui.thaumicyule.tree.slot.stand";
        }
        if (slot == TRUNK_PAINT_SLOT) {
            return "gui.thaumicyule.tree.slot.trunk_paint";
        }
        if (slot == TRUNK_GARLAND_SLOT) {
            return "gui.thaumicyule.tree.slot.trunk_garland";
        }
        if (slot == AURA_SLOT) {
            return "gui.thaumicyule.tree.slot.aura";
        }
        YuleHangingCategory category = categoryForSlot(slot);
        return category == null ? "" : category.getLabelKey();
    }

    public static String getShortLabelKey(int slot) {
        if (slot == PAINT_SLOT) {
            return "gui.thaumicyule.tree.slot.paint.short";
        }
        if (slot == STAND_SLOT) {
            return "gui.thaumicyule.tree.slot.stand.short";
        }
        if (slot == TRUNK_PAINT_SLOT) {
            return "gui.thaumicyule.tree.slot.trunk_paint.short";
        }
        if (slot == TRUNK_GARLAND_SLOT) {
            return "gui.thaumicyule.tree.slot.trunk_garland.short";
        }
        if (slot == AURA_SLOT) {
            return "gui.thaumicyule.tree.slot.aura.short";
        }
        return getLabelKey(slot);
    }

    public static String getUtilityEmptyKey(int slot) {
        if (slot == PAINT_SLOT) {
            return "gui.thaumicyule.tree.paint.empty";
        }
        if (slot == STAND_SLOT) {
            return "gui.thaumicyule.tree.stand.empty";
        }
        if (slot == TRUNK_PAINT_SLOT) {
            return "gui.thaumicyule.tree.trunk_paint.empty";
        }
        if (slot == AURA_SLOT) {
            return "gui.thaumicyule.tree.aura.empty";
        }
        return "gui.thaumicyule.tree.trunk_garland.empty";
    }

    /** Shared item validation for both the container slot and the tile inventory. */
    public static boolean isValidForSlot(int stage, int slot, ItemStack stack) {
        if (slot < 0 || slot >= TOTAL_SLOTS || stage < unlockLevel(slot) || stack == null) {
            return false;
        }
        if (slot == PAINT_SLOT) {
            return YulePaintRegistry.byItemStack(stack) != null;
        }
        if (slot == STAND_SLOT) {
            return YuleStandRegistry.byItemStack(stack) != null;
        }
        if (slot == TRUNK_PAINT_SLOT) {
            return YuleTrunkPaintRegistry.byItemStack(stack) != null;
        }
        if (slot == TRUNK_GARLAND_SLOT) {
            YuleHangingVariant variant = YuleHangingRegistry.byItemStack(stack);
            if (variant == null) {
                return false;
            }
            YuleHangingCategory category = variant.getCategory();
            return (category == YuleHangingCategory.GARLAND || category == YuleHangingCategory.TINSEL)
                && stage >= variant.getTier();
        }
        if (slot == AURA_SLOT) {
            return YuleAuraRegistry.byItemStack(stack) != null;
        }
        YuleHangingCategory category = categoryForSlot(slot);
        YuleHangingVariant variant = YuleHangingRegistry.byItemStack(stack);
        if (category == null || variant == null || variant.getCategory() != category) {
            return false;
        }
        return stage >= variant.getTier();
    }
}
