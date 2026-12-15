package com.marrybye.thaumicyule.common.game;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import com.marrybye.thaumicyule.common.item.ModItems;

/**
 * Tree treat progression and gift treat drops. Treats fill three independent bars (baking, sweets, toys); once all
 * three bars for the current tree level are full, the tree can be evolved by draining the listed essentia from nearby
 * warded jars through the tree screen. Treat tiers fill 1/2/4 points and the rare Winter Star fills every bar by 2.
 */
public final class YuleTreats {

    public static final int TIER_COUNT = 3;
    public static final int STAR_VALUE = 2;
    private static final int[] TIER_VALUES = { 1, 2, 4 };

    /** Per tree stage 0..7, for each treat type in {@link YuleTreatType} order. */
    private static final int[][] TREE_REQUIREMENTS = { { 6, 4, 4 }, { 10, 8, 6 }, { 16, 12, 10 }, { 24, 18, 14 },
        { 32, 24, 20 }, { 40, 30, 26 }, { 50, 38, 32 }, { 64, 48, 40 } };

    private YuleTreats() {}

    public static int getTierValue(int tierZeroBased) {
        if (tierZeroBased < 0 || tierZeroBased >= TIER_VALUES.length) {
            return TIER_VALUES[0];
        }
        return TIER_VALUES[tierZeroBased];
    }

    public static int getRequirement(int stage, YuleTreatType type) {
        if (stage < 0 || stage >= TREE_REQUIREMENTS.length) {
            return 0;
        }
        return TREE_REQUIREMENTS[stage][type.ordinal()];
    }

    public static int getMeta(YuleTreatType type, int tierZeroBased) {
        return type.ordinal() * TIER_COUNT + Math.max(0, Math.min(TIER_COUNT - 1, tierZeroBased));
    }

    public static YuleTreatType getType(int meta) {
        return YuleTreatType.byIndex(meta / TIER_COUNT);
    }

    public static int getTier(int meta) {
        return Math.max(0, Math.min(TIER_COUNT - 1, meta % TIER_COUNT));
    }

    /** Rolls the treats dropped alongside the normal reward when a gift is opened. */
    public static List<ItemStack> rollGiftTreats(Random rand, YuleMailboxRarity rarity, boolean extraTreat,
        boolean starLuck) {
        List<ItemStack> drops = new ArrayList<ItemStack>();
        int count = 1;
        if (rarity == YuleMailboxRarity.RARE) {
            count = 2;
        } else if (rarity == YuleMailboxRarity.EPIC) {
            count = 2;
        } else if (rarity == YuleMailboxRarity.LEGENDARY) {
            count = 3;
        }
        if (extraTreat) {
            count++;
        }
        for (int i = 0; i < count; i++) {
            YuleTreatType type = YuleTreatType.byIndex(rand.nextInt(YuleTreatType.values().length));
            int tier = pickTier(rand, rarity);
            drops.add(new ItemStack(ModItems.yuleTreat, 1, getMeta(type, tier)));
        }
        double starChance = 0.04D + rarity.ordinal() * 0.04D + (starLuck ? 0.10D : 0.0D);
        if (rand.nextDouble() < starChance) {
            drops.add(new ItemStack(ModItems.yuleStarTreat, 1));
        }
        return drops;
    }

    /** Gives one item stack to the player, dropping it at their feet when the inventory is full. */
    public static void giveToPlayer(EntityPlayer player, ItemStack stack) {
        if (player == null || stack == null || stack.stackSize <= 0) {
            return;
        }
        if (!player.inventory.addItemStackToInventory(stack)) {
            player.entityDropItem(stack, 0.5F);
        }
    }

    private static int pickTier(Random rand, YuleMailboxRarity rarity) {
        int roll = rand.nextInt(100);
        switch (rarity) {
            case LEGENDARY:
                return roll < 30 ? 1 : 2;
            case EPIC:
                return roll < 15 ? 0 : (roll < 65 ? 1 : 2);
            case RARE:
                return roll < 40 ? 0 : (roll < 85 ? 1 : 2);
            case COMMON:
            default:
                return roll < 85 ? 0 : 1;
        }
    }
}
