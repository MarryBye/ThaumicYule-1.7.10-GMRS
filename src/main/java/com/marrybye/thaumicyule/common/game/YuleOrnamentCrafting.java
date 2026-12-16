package com.marrybye.thaumicyule.common.game;

import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

import com.marrybye.thaumicyule.common.item.ModItems;

/**
 * Ornament rarity upgrade crafting: any 4 hanging ornaments of the previous rarity plus one category/style resource
 * produce the matching ornament of the next rarity. Common level-1 ornaments use the basic material recipes; Uncommon
 * and Rare upgrades preserve the highest native level among the four consumed ornaments (so every level 1..8 is
 * craftable once the previous-rarity ornaments exist). Super Rare and Unique ornaments never have recipes.
 */
public final class YuleOrnamentCrafting {

    public static final int STYLES = 3;

    private YuleOrnamentCrafting() {}

    public static int metaFor(YuleRarity rarity, int level, int style) {
        int safeLevel = Math.max(1, Math.min(YuleHangingRegistry.LEVELS, level));
        int safeStyle = Math.max(0, Math.min(STYLES - 1, style));
        return ((safeLevel - 1) * YuleHangingRegistry.RARITIES + rarity.ordinal()) * STYLES + safeStyle;
    }

    /** Resource stack required to craft a specific category/style ornament upgrade (unique per category + style). */
    public static ItemStack resourceFor(YuleHangingCategory category, int style) {
        int safeStyle = ((style % STYLES) + STYLES) % STYLES;
        switch (category) {
            case BAUBLE:
                return safeStyle == 0 ? new ItemStack(Items.dye, 1, 1)
                    : safeStyle == 1 ? new ItemStack(Items.gold_ingot) : new ItemStack(Items.dye, 1, 4);
            case GARLAND:
                return safeStyle == 0 ? new ItemStack(Items.glowstone_dust)
                    : safeStyle == 1 ? new ItemStack(Items.blaze_powder) : new ItemStack(Items.redstone);
            case TINSEL:
                return safeStyle == 0 ? new ItemStack(Items.string)
                    : safeStyle == 1 ? new ItemStack(Items.feather) : new ItemStack(Items.quartz);
            case TOPPER:
                return safeStyle == 0 ? new ItemStack(ModItems.frozenStar)
                    : safeStyle == 1 ? new ItemStack(Items.emerald) : new ItemStack(Items.diamond);
            default:
                return new ItemStack(Items.gold_ingot);
        }
    }

    /** Sample ornament stack for NEI/audit displays and recipe verification. */
    public static ItemStack ornamentStack(YuleHangingCategory category, YuleRarity rarity, int level, int style) {
        return new ItemStack(YuleHangingRegistry.getItem(category), 1, metaFor(rarity, level, style));
    }

    /** Custom shapeless-style recipe accepting any 4 previous-rarity ornaments plus the category/style resource. */
    public static final class UpgradeRecipe implements IRecipe {

        private final YuleRarity previousRarity;
        private final YuleRarity targetRarity;
        private final YuleHangingCategory category;
        private final int style;
        private final ItemStack resource;

        public UpgradeRecipe(YuleRarity previousRarity, YuleRarity targetRarity, YuleHangingCategory category,
            int style) {
            this.previousRarity = previousRarity;
            this.targetRarity = targetRarity;
            this.category = category;
            this.style = ((style % STYLES) + STYLES) % STYLES;
            this.resource = resourceFor(category, this.style);
        }

        public YuleRarity getPreviousRarity() {
            return previousRarity;
        }

        public YuleRarity getTargetRarity() {
            return targetRarity;
        }

        public YuleHangingCategory getCategory() {
            return category;
        }

        public int getStyle() {
            return style;
        }

        public ItemStack getResource() {
            return resource.copy();
        }

        /** Result stack for a native ornament level, used by NEI and the startup audit. */
        public ItemStack createResult(int level) {
            return ornamentStack(category, targetRarity, level, style);
        }

        /** True when the supplied item exactly matches this recipe's single target resource. */
        public boolean isResource(ItemStack stack) {
            return stack != null && stack.getItem() == resource.getItem()
                && stack.getItemDamage() == resource.getItemDamage();
        }

        /** Returns the maximum ornament native level in a valid stack grid, or -1 when the grid does not match. */
        public int analyzeStacks(ItemStack[] stacks) {
            if (stacks == null) {
                return -1;
            }
            int resources = 0;
            int ornaments = 0;
            int maxLevel = 0;
            for (ItemStack stack : stacks) {
                if (stack == null) {
                    continue;
                }
                if (isResource(stack)) {
                    resources++;
                    if (resources > 1) {
                        return -1;
                    }
                    continue;
                }
                YuleHangingVariant variant = YuleHangingRegistry.byItemStack(stack);
                if (variant == null || variant.getRarity() != previousRarity) {
                    return -1;
                }
                ornaments++;
                if (ornaments > 4) {
                    return -1;
                }
                maxLevel = Math.max(maxLevel, variant.getLevel());
            }
            return resources == 1 && ornaments == 4 && maxLevel > 0 ? maxLevel : -1;
        }

        /** Crafting result for a raw stack grid; null when the grid does not match. Used by NEI and the audit. */
        public ItemStack getCraftingResultFor(ItemStack[] stacks) {
            int level = analyzeStacks(stacks);
            return level > 0 ? createResult(level) : null;
        }

        private ItemStack[] copyInventory(InventoryCrafting inv) {
            if (inv == null) {
                return null;
            }
            ItemStack[] stacks = new ItemStack[inv.getSizeInventory()];
            for (int i = 0; i < stacks.length; i++) {
                stacks[i] = inv.getStackInSlot(i);
            }
            return stacks;
        }

        @Override
        public boolean matches(InventoryCrafting inv, World world) {
            return analyzeStacks(copyInventory(inv)) > 0;
        }

        @Override
        public ItemStack getCraftingResult(InventoryCrafting inv) {
            return getCraftingResultFor(copyInventory(inv));
        }

        @Override
        public int getRecipeSize() {
            return 5;
        }

        @Override
        public ItemStack getRecipeOutput() {
            return createResult(1);
        }
    }
}
