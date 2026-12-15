package com.marrybye.thaumicyule.common.game;

import java.util.Random;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

import com.marrybye.thaumicyule.common.block.ModBlocks;
import com.marrybye.thaumicyule.common.item.ModItems;

/** Weighted gift tables. Each tier is a plain array of equally likely stacks. */
public final class YuleLoot {

    private YuleLoot() {}

    public static ItemStack roll(Random rand, YuleMailboxRarity rarity) {
        switch (rarity) {
            case RARE:
                return pick(
                    rand,
                    new ItemStack(Items.gold_ingot, 2 + rand.nextInt(3)),
                    new ItemStack(Items.iron_ingot, 3 + rand.nextInt(4)),
                    new ItemStack(Items.glowstone_dust, 4 + rand.nextInt(5)),
                    new ItemStack(ModItems.frozenStar, 2 + rand.nextInt(2)),
                    new ItemStack(Items.experience_bottle, 5 + rand.nextInt(4)),
                    new ItemStack(ModItems.magicMandarin, 3 + rand.nextInt(3)),
                    new ItemStack(ModItems.yuleBauble, 1, 0),
                    new ItemStack(ModItems.yuleTinsel, 1, 0),
                    new ItemStack(ModItems.yulePaint, 1, 2),
                    new ItemStack(ModItems.yulePaint, 1, 3),
                    new ItemStack(ModItems.yulePaint, 1, 5),
                    new ItemStack(ModItems.yulePaint, 1, 6),
                    new ItemStack(ModItems.yulePaint, 1, 7));
            case EPIC:
                return pick(
                    rand,
                    new ItemStack(Items.diamond, 1 + rand.nextInt(2)),
                    new ItemStack(Items.emerald, 2 + rand.nextInt(3)),
                    new ItemStack(Items.ender_pearl, 2 + rand.nextInt(2)),
                    new ItemStack(ModItems.frozenStar, 4 + rand.nextInt(3)),
                    new ItemStack(Items.golden_apple, 1),
                    new ItemStack(Items.experience_bottle, 10 + rand.nextInt(7)),
                    new ItemStack(ModItems.yuleBauble, 1, 1 + rand.nextInt(2)),
                    new ItemStack(ModItems.yuleGarland, 1, rand.nextInt(2)),
                    new ItemStack(ModItems.yuleTinsel, 1, 1 + rand.nextInt(2)),
                    new ItemStack(ModItems.yulePaint, 1, 8),
                    new ItemStack(ModItems.yulePaint, 1, 10),
                    new ItemStack(ModItems.yulePaint, 1, 11));
            case LEGENDARY:
                return pick(
                    rand,
                    new ItemStack(Items.diamond, 4 + rand.nextInt(3)),
                    new ItemStack(Items.emerald, 4 + rand.nextInt(3)),
                    new ItemStack(Items.nether_star, 1),
                    new ItemStack(Items.golden_apple, 2 + rand.nextInt(2)),
                    new ItemStack(ModItems.frozenStar, 8 + rand.nextInt(5)),
                    new ItemStack(ModItems.magicMandarin, 8 + rand.nextInt(5)),
                    new ItemStack(ModItems.yuleBauble, 1, 3 + rand.nextInt(3)),
                    new ItemStack(ModItems.yuleGarland, 1, 2 + rand.nextInt(3)),
                    new ItemStack(ModItems.yuleTinsel, 1, 2 + rand.nextInt(3)),
                    new ItemStack(ModItems.yulePaint, 1, 9),
                    new ItemStack(ModItems.yulePaint, 1, 12),
                    new ItemStack(ModItems.yulePaint, 1, 13),
                    new ItemStack(ModItems.yulePaint, 1, 14),
                    new ItemStack(ModBlocks.yulePlanner, 1));
            case COMMON:
            default:
                return pick(
                    rand,
                    new ItemStack(Items.cookie, 4 + rand.nextInt(5)),
                    new ItemStack(Items.snowball, 6 + rand.nextInt(7)),
                    new ItemStack(ModItems.naughtyCoal, 1 + rand.nextInt(2)),
                    new ItemStack(ModItems.magicMandarin, 1 + rand.nextInt(2)),
                    new ItemStack(ModItems.frozenStar, 1),
                    new ItemStack(Items.apple, 2 + rand.nextInt(3)),
                    new ItemStack(ModItems.yulePaint, 1, 0),
                    new ItemStack(ModItems.yulePaint, 1, 1),
                    new ItemStack(ModItems.yulePaint, 1, 4));
        }
    }

    private static ItemStack pick(Random rand, ItemStack... choices) {
        return choices[rand.nextInt(choices.length)].copy();
    }
}
