package com.marrybye.thaumicyule.common;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import com.marrybye.thaumicyule.common.block.ModBlocks;
import com.marrybye.thaumicyule.common.item.ModItems;

import cpw.mods.fml.common.registry.GameRegistry;

public final class ModRecipes {

    private ModRecipes() {}

    public static void init() {
        ItemStack oakPlanks = new ItemStack(Blocks.planks, 1, 0);
        ItemStack sprucePlanks = new ItemStack(Blocks.planks, 1, 1);
        ItemStack darkOakPlanks = new ItemStack(Blocks.planks, 1, 5);
        ItemStack spruceSapling = new ItemStack(Blocks.sapling, 1, 1);

        // Core objects.
        GameRegistry.addShapelessRecipe(
            new ItemStack(ModBlocks.yuleTree),
            spruceSapling,
            Items.snowball,
            Items.snowball,
            ModItems.frozenStar);
        GameRegistry.addShapedRecipe(
            new ItemStack(ModBlocks.yuleMailbox),
            " P ",
            "RAR",
            " P ",
            'P',
            sprucePlanks,
            'R',
            new ItemStack(Items.dye, 1, 1),
            'A',
            Items.paper);
        GameRegistry.addShapedRecipe(
            new ItemStack(ModBlocks.yuleTable),
            "PPP",
            "S S",
            "S S",
            'P',
            darkOakPlanks,
            'S',
            Items.stick);

        // Decorative blocks.
        GameRegistry.addShapelessRecipe(
            decor(0, 1),
            new ItemStack(Blocks.leaves, 1, 0),
            new ItemStack(Items.dye, 1, 1),
            new ItemStack(Items.gold_nugget));
        GameRegistry.addShapelessRecipe(decor(1, 1), new ItemStack(Blocks.wool, 1, 0), new ItemStack(Items.dye, 1, 1));
        GameRegistry.addShapelessRecipe(decor(2, 2), Items.string, Items.gold_nugget, Items.gold_nugget);
        GameRegistry.addShapelessRecipe(decor(3, 2), Items.sugar, Items.stick, new ItemStack(Items.dye, 1, 1));
        GameRegistry.addShapelessRecipe(decor(4, 1), Items.cookie, Items.cookie, Items.sugar, Items.wheat);
        GameRegistry.addShapelessRecipe(decor(5, 1), spruceSapling, decor(2, 1));
        GameRegistry.addShapedRecipe(decor(6, 1), "P P", "III", "P P", 'P', oakPlanks, 'I', Items.iron_ingot);
        GameRegistry.addShapelessRecipe(
            decor(7, 1),
            Items.snowball,
            Items.snowball,
            Items.snowball,
            Items.snowball,
            Items.coal,
            Items.carrot);
        GameRegistry.addShapelessRecipe(
            decor(8, 1),
            Items.paper,
            new ItemStack(Items.dye, 1, 1),
            new ItemStack(Items.gold_nugget));
        // Extra world decorations: mistletoe, gumdrops, tea kettle, lantern and mini spruce.
        GameRegistry.addShapelessRecipe(
            decor(9, 1),
            new ItemStack(Blocks.leaves, 1, 1),
            Items.string,
            new ItemStack(Items.dye, 1, 15));
        GameRegistry.addShapelessRecipe(decor(10, 2), Items.sugar, Items.slime_ball, new ItemStack(Items.dye, 1, 1));
        GameRegistry.addShapelessRecipe(decor(11, 2), Items.sugar, Items.slime_ball, new ItemStack(Items.dye, 1, 2));
        GameRegistry.addShapelessRecipe(decor(12, 2), Items.sugar, Items.slime_ball, new ItemStack(Items.dye, 1, 4));
        GameRegistry.addShapedRecipe(decor(13, 1), " I ", "IBI", " I ", 'I', Items.iron_ingot, 'B', Items.bowl);
        GameRegistry.addShapedRecipe(decor(14, 1), " G ", "GTG", " G ", 'G', Blocks.glass, 'T', Blocks.torch);
        GameRegistry.addShapelessRecipe(decor(15, 1), spruceSapling, Items.flower_pot, new ItemStack(Items.dye, 1, 1));

        // Festive world decorations: giant baubles, bells, nutcracker, elf, foods, gift station and music box.
        GameRegistry.addShapelessRecipe(
            festive(0, 1),
            new ItemStack(Blocks.glass),
            new ItemStack(Blocks.glass),
            new ItemStack(Blocks.glass),
            new ItemStack(Blocks.glass),
            new ItemStack(Items.dye, 1, 1));
        GameRegistry.addShapelessRecipe(
            festive(1, 1),
            new ItemStack(Blocks.glass),
            new ItemStack(Blocks.glass),
            new ItemStack(Blocks.glass),
            new ItemStack(Blocks.glass),
            new ItemStack(Items.dye, 1, 11),
            new ItemStack(Items.gold_nugget));
        GameRegistry.addShapelessRecipe(
            festive(2, 1),
            new ItemStack(Blocks.glass),
            new ItemStack(Blocks.glass),
            new ItemStack(Blocks.glass),
            new ItemStack(Blocks.glass),
            new ItemStack(Items.dye, 1, 4));
        GameRegistry.addShapelessRecipe(
            festive(3, 1),
            new ItemStack(Blocks.glass),
            new ItemStack(Blocks.glass),
            new ItemStack(Blocks.glass),
            new ItemStack(Blocks.glass),
            new ItemStack(Items.dye, 1, 2));
        GameRegistry.addShapelessRecipe(
            festive(4, 2),
            new ItemStack(Items.gold_nugget),
            new ItemStack(Items.gold_nugget),
            new ItemStack(Items.gold_nugget),
            new ItemStack(Items.gold_nugget),
            Items.string,
            new ItemStack(Items.dye, 1, 1));
        GameRegistry.addShapelessRecipe(
            festive(5, 2),
            new ItemStack(Items.gold_nugget),
            new ItemStack(Items.gold_nugget),
            new ItemStack(Items.gold_nugget),
            new ItemStack(Items.gold_nugget),
            Items.string,
            new ItemStack(Items.dye, 1, 11));
        GameRegistry.addShapelessRecipe(
            festive(6, 2),
            new ItemStack(Items.gold_nugget),
            new ItemStack(Items.gold_nugget),
            new ItemStack(Items.gold_nugget),
            new ItemStack(Items.gold_nugget),
            Items.string,
            new ItemStack(Items.dye, 1, 7));
        GameRegistry.addShapelessRecipe(
            festive(7, 2),
            new ItemStack(Items.gold_nugget),
            new ItemStack(Items.gold_nugget),
            new ItemStack(Items.gold_nugget),
            new ItemStack(Items.gold_nugget),
            Items.string,
            new ItemStack(Items.dye, 1, 2));
        GameRegistry.addShapedRecipe(
            festive(8, 1),
            " S ",
            "PGP",
            " S ",
            'S',
            Items.stick,
            'P',
            oakPlanks,
            'G',
            Items.gold_nugget);
        GameRegistry.addShapelessRecipe(
            festive(9, 1),
            new ItemStack(Blocks.wool, 1, 14),
            new ItemStack(Blocks.wool, 1, 0),
            new ItemStack(Items.dye, 1, 2),
            new ItemStack(Items.gold_nugget));
        GameRegistry.addShapelessRecipe(festive(10, 1), Items.milk_bucket, Items.cookie, new ItemStack(Items.cookie));
        GameRegistry.addShapelessRecipe(festive(11, 1), Items.cake, new ItemStack(Items.dye, 1, 3), Items.sugar);
        GameRegistry.addShapelessRecipe(
            festive(12, 1),
            Items.cooked_porkchop,
            new ItemStack(Items.cooked_porkchop),
            Items.bowl,
            Items.sugar);
        GameRegistry
            .addShapelessRecipe(festive(13, 1), Items.sugar, Items.wheat, Items.egg, new ItemStack(Items.dye, 1, 3));
        GameRegistry
            .addShapedRecipe(festive(14, 1), "PPP", "PCP", "S S", 'P', oakPlanks, 'C', Blocks.chest, 'S', Items.stick);
        GameRegistry.addShapedRecipe(festive(15, 1), " P ", "PBP", " P ", 'P', sprucePlanks, 'B', Blocks.noteblock);

        // Festive dishes.
        GameRegistry.addShapelessRecipe(
            new ItemStack(ModItems.mulledWine),
            Items.nether_wart,
            Items.sugar,
            Items.apple,
            Items.glass_bottle);
        GameRegistry.addShapelessRecipe(
            new ItemStack(ModItems.mageOlivier),
            Items.bowl,
            Items.baked_potato,
            Items.carrot,
            Items.egg);
        GameRegistry.addShapelessRecipe(
            new ItemStack(ModItems.iceGingerbread),
            new ItemStack(Items.dye, 1, 3),
            Items.snowball,
            Items.sugar,
            Items.wheat);
        GameRegistry.addShapelessRecipe(
            new ItemStack(ModItems.yuleCake),
            Items.cake,
            Items.sugar,
            Items.egg,
            ModItems.magicMandarin);

        // Hangable ornaments: five tiers per category, three colour variants per tier. Each next tier is crafted from
        // four copies of the same colour variant of the previous tier plus a new resource.
        Item[] hangingItems = { ModItems.yuleBauble, ModItems.yuleGarland, ModItems.yuleTinsel };
        ItemStack[] tierResources = { new ItemStack(Items.gold_ingot), new ItemStack(Items.diamond),
            new ItemStack(Items.emerald), new ItemStack(Blocks.diamond_block) };
        for (int category = 0; category < hangingItems.length; category++) {
            Item item = hangingItems[category];
            if (category == 0) {
                GameRegistry
                    .addShapelessRecipe(hanging(item, 0), new ItemStack(Blocks.glass), new ItemStack(Items.dye, 1, 1));
                GameRegistry.addShapelessRecipe(
                    hanging(item, 1),
                    new ItemStack(Blocks.glass),
                    new ItemStack(Items.gold_nugget));
                GameRegistry
                    .addShapelessRecipe(hanging(item, 2), new ItemStack(Blocks.glass), new ItemStack(Items.dye, 1, 4));
            } else if (category == 1) {
                GameRegistry.addShapelessRecipe(hanging(item, 0), Items.glowstone_dust, Items.string, Items.redstone);
                GameRegistry
                    .addShapelessRecipe(hanging(item, 1), Items.glowstone_dust, Items.string, Items.gold_nugget);
                GameRegistry.addShapelessRecipe(
                    hanging(item, 2),
                    Items.glowstone_dust,
                    Items.string,
                    new ItemStack(Items.dye, 1, 4));
            } else {
                GameRegistry
                    .addShapelessRecipe(hanging(item, 0), Items.paper, Items.string, new ItemStack(Items.dye, 1, 1));
                GameRegistry
                    .addShapelessRecipe(hanging(item, 1), Items.paper, Items.string, new ItemStack(Items.dye, 1, 11));
                GameRegistry
                    .addShapelessRecipe(hanging(item, 2), Items.paper, Items.string, new ItemStack(Items.dye, 1, 4));
            }
            for (int tier = 1; tier < 5; tier++) {
                ItemStack resource = tierResources[tier - 1];
                for (int col = 0; col < 3; col++) {
                    int previousMeta = (tier - 1) * 3 + col;
                    int meta = tier * 3 + col;
                    GameRegistry.addShapelessRecipe(
                        hanging(item, meta),
                        hanging(item, previousMeta),
                        hanging(item, previousMeta),
                        hanging(item, previousMeta),
                        hanging(item, previousMeta),
                        resource);
                }
            }
        }
        // Star toppers: five tiers, each next star upgrades the previous star with a new resource.
        GameRegistry
            .addShapelessRecipe(hanging(ModItems.yuleTopper, 0), ModItems.frozenStar, new ItemStack(Items.dye, 1, 1));
        for (int tier = 1; tier < 5; tier++) {
            GameRegistry.addShapelessRecipe(
                hanging(ModItems.yuleTopper, tier),
                hanging(ModItems.yuleTopper, tier - 1),
                tierResources[tier - 1]);
        }

        // Planning table and Frost's gift finder.
        GameRegistry.addShapedRecipe(
            new ItemStack(ModBlocks.yulePlanner),
            " P ",
            "PBP",
            " F ",
            'P',
            Items.paper,
            'B',
            Items.book,
            'F',
            Items.feather);
        GameRegistry.addShapedRecipe(
            new ItemStack(ModItems.giftFinder),
            " F ",
            "FCF",
            " F ",
            'F',
            ModItems.frozenStar,
            'C',
            Items.compass);
    }

    private static ItemStack decor(int meta, int count) {
        return new ItemStack(ModBlocks.yuleDecor, count, meta);
    }

    private static ItemStack festive(int meta, int count) {
        return new ItemStack(ModBlocks.yuleDecorFestive, count, meta);
    }

    private static ItemStack hanging(Item item, int meta) {
        return new ItemStack(item, 1, meta);
    }
}
