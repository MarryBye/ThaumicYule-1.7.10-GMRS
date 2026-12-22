package com.marrybye.thaumicyule.common;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.RecipeSorter;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;

import com.marrybye.thaumicyule.ThaumicYule;
import com.marrybye.thaumicyule.common.block.BlockYuleCrate;
import com.marrybye.thaumicyule.common.block.BlockYuleDecor;
import com.marrybye.thaumicyule.common.block.BlockYuleKitchen;
import com.marrybye.thaumicyule.common.block.BlockYuleWallCabinet;
import com.marrybye.thaumicyule.common.block.ModBlocks;
import com.marrybye.thaumicyule.common.game.YuleAuraRegistry;
import com.marrybye.thaumicyule.common.game.YuleHangingCategory;
import com.marrybye.thaumicyule.common.game.YuleHangingRegistry;
import com.marrybye.thaumicyule.common.game.YuleHangingVariant;
import com.marrybye.thaumicyule.common.game.YuleOrnamentCrafting;
import com.marrybye.thaumicyule.common.game.YulePaintRegistry;
import com.marrybye.thaumicyule.common.game.YuleRarity;
import com.marrybye.thaumicyule.common.game.YuleStandRegistry;
import com.marrybye.thaumicyule.common.game.YuleTrunkPaintRegistry;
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
        GameRegistry.addShapelessRecipe(new ItemStack(ModItems.frozenStar), Items.book, Items.snowball);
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
            "SWS",
            "S S",
            'P',
            darkOakPlanks,
            'S',
            Items.stick,
            'W',
            new ItemStack(Blocks.wool, 1, 14));

        // Decorative blocks.
        GameRegistry.addShapelessRecipe(
            decor(0, 1),
            new ItemStack(Blocks.leaves, 1, 0),
            new ItemStack(Items.dye, 1, 1),
            new ItemStack(Items.gold_nugget));
        GameRegistry.addShapelessRecipe(
            decor(1, 1),
            new ItemStack(Blocks.wool, 1, 0),
            new ItemStack(Items.dye, 1, 1),
            Items.string);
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
            Items.string,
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

        // Cozy decorations: fireplaces, colored stockings/presents, firewood, snow globe and candle cluster.
        ItemStack bricks = new ItemStack(Blocks.brick_block);
        ItemStack stoneBricks = new ItemStack(Blocks.stonebrick, 1, 0);
        ItemStack spruceLog = new ItemStack(Blocks.log, 1, 1);
        ItemStack woolWhite = new ItemStack(Blocks.wool, 1, 0);
        ItemStack[] woolColors = { new ItemStack(Blocks.wool, 1, 14), new ItemStack(Blocks.wool, 1, 13),
            new ItemStack(Blocks.wool, 1, 11), new ItemStack(Blocks.wool, 1, 4), new ItemStack(Blocks.wool, 1, 0) };
        ItemStack[] stockings = { cozy(2, 1), cozy(3, 1), cozy(4, 1), cozy(5, 1), cozy(6, 1) };
        GameRegistry.addShapedRecipe(cozy(0, 1), "B B", "BBB", "BLB", 'B', bricks, 'L', spruceLog);
        GameRegistry.addShapedRecipe(cozy(1, 1), "S S", "SSS", "SLS", 'S', stoneBricks, 'L', spruceLog);
        for (int i = 0; i < stockings.length; i++) {
            GameRegistry.addShapelessRecipe(stockings[i], woolColors[i], woolWhite, Items.string);
        }
        int[] presentDyes = { 1, 2, 4 };
        for (int i = 0; i < presentDyes.length; i++) {
            GameRegistry.addShapelessRecipe(
                cozy(7 + i, 1),
                Items.paper,
                new ItemStack(Items.dye, 1, presentDyes[i]),
                new ItemStack(Items.gold_nugget));
        }
        GameRegistry.addShapelessRecipe(cozy(10, 2), spruceLog, spruceLog);
        GameRegistry
            .addShapedRecipe(cozy(11, 1), " G ", "GSG", " D ", 'G', Blocks.glass, 'S', Items.snowball, 'D', oakPlanks);
        GameRegistry.addShapelessRecipe(
            cozy(12, 1),
            new ItemStack(ModBlocks.yuleDecor, 1, 2),
            new ItemStack(ModBlocks.yuleDecor, 1, 2),
            new ItemStack(Items.dye, 1, 1));

        // Extra connectable cozy decorations: fir branches, ribbons, bench, table, bed and cushions.
        GameRegistry.addShapedRecipe(
            extra(0, 2),
            " L ",
            "LSL",
            " L ",
            'L',
            new ItemStack(Blocks.leaves, 1, 1),
            'S',
            Items.stick);
        GameRegistry.addShapelessRecipe(extra(1, 2), new ItemStack(Blocks.wool, 1, 14), new ItemStack(Items.string));
        GameRegistry.addShapelessRecipe(extra(2, 2), new ItemStack(Blocks.wool, 1, 4), new ItemStack(Items.string));
        GameRegistry.addShapedRecipe(extra(3, 1), "PPP", "WWW", 'P', oakPlanks, 'W', new ItemStack(Blocks.wool, 1, 14));
        GameRegistry.addShapedRecipe(
            extra(4, 1),
            " W ",
            "PPP",
            "S S",
            'W',
            new ItemStack(Blocks.wool, 1, 14),
            'P',
            oakPlanks,
            'S',
            Items.stick);
        GameRegistry.addShapedRecipe(
            extra(5, 1),
            "WWW",
            "PPP",
            "S S",
            'W',
            new ItemStack(Blocks.wool, 1, 14),
            'P',
            oakPlanks,
            'S',
            Items.stick);
        GameRegistry.addShapelessRecipe(
            extra(6, 2),
            new ItemStack(Blocks.wool, 1, 14),
            new ItemStack(Blocks.wool, 1, 14),
            new ItemStack(Items.string));
        GameRegistry.addShapelessRecipe(
            extra(7, 2),
            new ItemStack(Blocks.wool, 1, 4),
            new ItemStack(Blocks.wool, 1, 4),
            new ItemStack(Items.string));
        GameRegistry.addShapedRecipe(
            extra(8, 1),
            "WWW",
            "PPP",
            "S S",
            'W',
            new ItemStack(Blocks.wool, 1, 13),
            'P',
            oakPlanks,
            'S',
            Items.stick);
        GameRegistry.addShapedRecipe(
            extra(9, 1),
            "WWW",
            "PPP",
            "S S",
            'W',
            new ItemStack(Blocks.wool, 1, 11),
            'P',
            oakPlanks,
            'S',
            Items.stick);

        // Wooden furniture: chairs, stools, connectable tables and storage crates in oak, spruce and dark oak.
        ItemStack[] furniturePlanks = { oakPlanks, sprucePlanks, darkOakPlanks };
        for (int wood = 0; wood < 3; wood++) {
            ItemStack planks = furniturePlanks[wood];
            GameRegistry.addShapedRecipe(furniture(wood, 1), "P P", "PPP", "S S", 'P', planks, 'S', Items.stick);
            GameRegistry.addShapedRecipe(furniture(3 + wood, 1), "PPP", "S S", 'P', planks, 'S', Items.stick);
            GameRegistry.addShapedRecipe(furniture(6 + wood, 1), "PPP", "S S", "S S", 'P', planks, 'S', Items.stick);
            GameRegistry.addShapedRecipe(furniture(9 + wood, 1), "P P", "PPP", " S ", 'P', planks, 'S', Items.stick);
            GameRegistry.addShapedRecipe(furniture(12 + wood, 1), "PPP", " S ", 'P', planks, 'S', Items.stick);
            GameRegistry
                .addShapedRecipe(crate(wood, 1), "PPP", "PCP", "PPP", 'P', planks, 'C', new ItemStack(Blocks.chest));
            // Full-block standing kitchen set: counter, drawers, doors, hybrid and sink.
            GameRegistry
                .addShapedRecipe(kitchen(wood, 1), "PPP", "PCP", "P P", 'P', planks, 'C', new ItemStack(Blocks.chest));
            GameRegistry.addShapedRecipe(
                kitchen(3 + wood, 1),
                "PPP",
                "PCP",
                " S ",
                'P',
                planks,
                'C',
                new ItemStack(Blocks.chest),
                'S',
                Items.stick);
            GameRegistry.addShapedRecipe(
                kitchen(6 + wood, 1),
                "PPP",
                "P P",
                "PCP",
                'P',
                planks,
                'C',
                new ItemStack(Blocks.chest));
            GameRegistry.addShapedRecipe(
                kitchen(9 + wood, 1),
                "PSP",
                "PCP",
                "PPP",
                'P',
                planks,
                'C',
                new ItemStack(Blocks.chest),
                'S',
                Items.stick);
            GameRegistry.addShapedRecipe(
                kitchen(12 + wood, 1),
                "I I",
                "PCP",
                "PPP",
                'P',
                planks,
                'C',
                new ItemStack(Blocks.chest),
                'I',
                Items.iron_ingot);
            // Hanging wall cabinets: drawers, doors and hybrid.
            GameRegistry
                .addShapedRecipe(wallCabinet(wood, 1), "PPP", "PCP", 'P', planks, 'C', new ItemStack(Blocks.chest));
            GameRegistry
                .addShapedRecipe(wallCabinet(3 + wood, 1), "P P", "PCP", 'P', planks, 'C', new ItemStack(Blocks.chest));
            GameRegistry.addShapedRecipe(
                wallCabinet(6 + wood, 1),
                "PSP",
                "PCP",
                'P',
                planks,
                'C',
                new ItemStack(Blocks.chest),
                'S',
                Items.stick);
        }

        // Festive dishes.
        GameRegistry.addShapelessRecipe(
            new ItemStack(ModItems.magicMandarin),
            Items.apple,
            new ItemStack(Items.dye, 1, 14),
            Items.gold_nugget);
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
        GameRegistry.addShapelessRecipe(
            new ItemStack(ModItems.yuleGoose),
            Items.cooked_chicken,
            Items.apple,
            Items.wheat,
            Items.carrot,
            Items.bowl);
        GameRegistry.addShapelessRecipe(
            new ItemStack(ModItems.glazedHam),
            Items.cooked_porkchop,
            Items.sugar,
            Items.gold_nugget,
            Items.apple,
            Items.bowl);
        GameRegistry.addShapedRecipe(
            new ItemStack(ModItems.starCookies, 2),
            " G ",
            "SWS",
            " E ",
            'G',
            Items.gold_nugget,
            'S',
            Items.sugar,
            'W',
            Items.wheat,
            'E',
            Items.egg);
        GameRegistry.addShapelessRecipe(
            new ItemStack(ModItems.snowberryPunch),
            Items.glass_bottle,
            Items.snowball,
            Items.apple,
            Items.sugar,
            Items.glowstone_dust);

        // Hangable ornaments: level 1 Common variants keep the basic colour recipes; Uncommon and Rare variants are
        // crafted by combining any four ornaments of the previous rarity with a category/style resource. Higher
        // Common levels, Super Rare, Unique and unique animated ornaments come from gift/mailbox loot and the kit.
        Item[] hangingItems = { ModItems.yuleBauble, ModItems.yuleGarland, ModItems.yuleTinsel };
        for (int category = 0; category < hangingItems.length; category++) {
            Item item = hangingItems[category];
            for (int style = 0; style < 3; style++) {
                ItemStack extra = style == 0 ? new ItemStack(Items.dye, 1, 1)
                    : style == 1 ? new ItemStack(Items.gold_nugget) : new ItemStack(Items.dye, 1, 4);
                if (category == 0) {
                    GameRegistry.addShapelessRecipe(hanging(item, style), new ItemStack(Blocks.glass), extra);
                } else if (category == 1) {
                    GameRegistry.addShapelessRecipe(
                        hanging(item, style),
                        Items.glowstone_dust,
                        Items.string,
                        style == 0 ? Items.redstone : extra);
                } else {
                    GameRegistry.addShapelessRecipe(hanging(item, style), Items.paper, Items.string, extra);
                }
            }
        }
        GameRegistry
            .addShapelessRecipe(hanging(ModItems.yuleTopper, 0), ModItems.frozenStar, new ItemStack(Items.dye, 1, 1));
        GameRegistry
            .addShapelessRecipe(hanging(ModItems.yuleTopper, 1), ModItems.frozenStar, new ItemStack(Items.gold_nugget));
        GameRegistry
            .addShapelessRecipe(hanging(ModItems.yuleTopper, 2), ModItems.frozenStar, new ItemStack(Items.dye, 1, 4));
        registerOrnamentUpgrades();

        // Tree stands: cosmetic stand-slot items up to Rare are crafted around the basic wooden stand. Super Rare
        // and Unique stands are found in gifts and mailbox letters instead.
        ItemStack woodenStand = new ItemStack(ModItems.yuleStand, 1, 0);
        GameRegistry.addShapedRecipe(woodenStand, "S S", "PPP", 'P', oakPlanks, 'S', Items.stick);
        GameRegistry.addShapelessRecipe(
            new ItemStack(ModItems.yuleStand, 1, 1),
            woodenStand,
            new ItemStack(Blocks.wool, 1, 0),
            new ItemStack(Items.gold_nugget));
        GameRegistry.addShapelessRecipe(
            new ItemStack(ModItems.yuleStand, 1, 2),
            woodenStand,
            new ItemStack(Blocks.wool, 1, 14),
            new ItemStack(Blocks.wool, 1, 14),
            new ItemStack(Blocks.wool, 1, 13),
            new ItemStack(Items.gold_nugget));
        GameRegistry.addShapelessRecipe(
            new ItemStack(ModItems.yuleStand, 1, 3),
            woodenStand,
            new ItemStack(Blocks.wool, 1, 13),
            new ItemStack(Blocks.wool, 1, 13),
            new ItemStack(Blocks.wool, 1, 14),
            new ItemStack(Items.gold_nugget));
        GameRegistry.addShapelessRecipe(
            new ItemStack(ModItems.yuleStand, 1, 4),
            woodenStand,
            new ItemStack(Items.gold_ingot),
            new ItemStack(Blocks.wool, 1, 14),
            new ItemStack(Blocks.wool, 1, 13));
        GameRegistry.addShapelessRecipe(
            new ItemStack(ModItems.yuleStand, 1, 5),
            woodenStand,
            Items.snowball,
            Items.snowball,
            Items.snowball,
            new ItemStack(Items.gold_nugget));
        GameRegistry.addShapelessRecipe(
            new ItemStack(ModItems.yuleStand, 1, 6),
            woodenStand,
            new ItemStack(Items.iron_ingot),
            new ItemStack(Blocks.wool, 1, 0));
        GameRegistry.addShapelessRecipe(
            new ItemStack(ModItems.yuleStand, 1, 7),
            woodenStand,
            new ItemStack(Items.dye, 1, 1),
            new ItemStack(Items.gold_nugget),
            new ItemStack(Blocks.wool, 1, 14));
        GameRegistry.addShapelessRecipe(
            new ItemStack(ModItems.yuleStand, 1, 8),
            woodenStand,
            new ItemStack(Items.emerald),
            new ItemStack(Items.gold_nugget),
            new ItemStack(Blocks.wool, 1, 13));

        // Foliage and trunk paints up to Rare are mixed from a glass bottle, a bowl, a dye and two ingredients;
        // Super Rare and Unique animated paints drop only from gifts and mailbox letters.
        registerPaintRecipes();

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
            " N ",
            "SCS",
            " R ",
            'N',
            Items.gold_nugget,
            'S',
            Items.snowball,
            'C',
            Items.compass,
            'R',
            Items.redstone);
    }

    private static ItemStack decor(int meta, int count) {
        return new ItemStack(ModBlocks.yuleDecor, count, meta);
    }

    private static ItemStack festive(int meta, int count) {
        return new ItemStack(ModBlocks.yuleDecorFestive, count, meta);
    }

    private static ItemStack cozy(int meta, int count) {
        return new ItemStack(ModBlocks.yuleDecorCozy, count, meta);
    }

    private static ItemStack extra(int meta, int count) {
        return new ItemStack(ModBlocks.yuleDecorExtra, count, meta);
    }

    private static ItemStack furniture(int meta, int count) {
        return new ItemStack(ModBlocks.yuleFurniture, count, meta);
    }

    private static ItemStack crate(int meta, int count) {
        return new ItemStack(ModBlocks.yuleCrate, count, meta);
    }

    private static ItemStack kitchen(int meta, int count) {
        return new ItemStack(ModBlocks.yuleKitchen, count, meta);
    }

    private static ItemStack wallCabinet(int meta, int count) {
        return new ItemStack(ModBlocks.yuleWallCabinet, count, meta);
    }

    private static ItemStack hanging(Item item, int meta) {
        return new ItemStack(item, 1, meta);
    }

    private static void registerOrnamentUpgrades() {
        RecipeSorter.register(
            "thaumicyule:ornament_upgrade",
            YuleOrnamentCrafting.UpgradeRecipe.class,
            RecipeSorter.Category.SHAPELESS,
            "after:minecraft:shapeless");
        for (YuleHangingCategory category : YuleHangingCategory.values()) {
            for (int style = 0; style < YuleOrnamentCrafting.STYLES; style++) {
                GameRegistry.addRecipe(
                    new YuleOrnamentCrafting.UpgradeRecipe(YuleRarity.COMMON, YuleRarity.UNCOMMON, category, style));
                GameRegistry.addRecipe(
                    new YuleOrnamentCrafting.UpgradeRecipe(YuleRarity.UNCOMMON, YuleRarity.RARE, category, style));
            }
        }
    }

    private static void registerPaintRecipes() {
        ItemStack[] extras = { new ItemStack(Items.snowball), new ItemStack(Items.glowstone_dust),
            new ItemStack(Items.redstone), new ItemStack(Items.string), new ItemStack(Items.paper),
            new ItemStack(Items.gold_nugget), new ItemStack(Items.gold_ingot), new ItemStack(Items.emerald),
            new ItemStack(Items.quartz), new ItemStack(Items.coal), new ItemStack(Items.feather),
            new ItemStack(Items.sugar), new ItemStack(Items.wheat), new ItemStack(Items.slime_ball),
            new ItemStack(Items.clay_ball), new ItemStack(Items.bone), new ItemStack(Items.stick),
            new ItemStack(Items.leather), new ItemStack(Items.ghast_tear), new ItemStack(Items.blaze_powder),
            new ItemStack(Items.gunpowder), new ItemStack(Items.ender_pearl), new ItemStack(Items.diamond),
            new ItemStack(Items.apple) };
        Set<String> used = new HashSet<String>();
        int salt = 0;
        for (YulePaintRegistry.Variant variant : YulePaintRegistry.getVariants()) {
            if (variant.getRarity()
                .ordinal() <= YuleRarity.RARE.ordinal()) {
                addPaintRecipe(
                    new ItemStack(ModItems.yulePaint, 1, variant.getMeta()),
                    variant.getMeta() % 16,
                    salt++,
                    extras,
                    used);
            }
        }
        for (YuleTrunkPaintRegistry.Variant variant : YuleTrunkPaintRegistry.getVariants()) {
            if (variant.getRarity()
                .ordinal() <= YuleRarity.RARE.ordinal()) {
                addPaintRecipe(
                    new ItemStack(ModItems.yuleTrunkPaint, 1, variant.getMeta()),
                    variant.getMeta() % 16,
                    salt++,
                    extras,
                    used);
            }
        }
    }

    private static void addPaintRecipe(ItemStack output, int dyeMeta, int salt, ItemStack[] extras, Set<String> used) {
        int count = extras.length;
        for (int attempt = 0; attempt < count * count; attempt++) {
            int first = mod(salt + attempt, count);
            int second = mod(salt * 3 + attempt * 2 + 1, count);
            if (first == second) {
                continue;
            }
            String key = paintRecipeKey(dyeMeta, extras[first], extras[second]);
            if (!used.add(key)) {
                continue;
            }
            GameRegistry.addShapelessRecipe(
                output,
                new ItemStack(Items.glass_bottle),
                new ItemStack(Items.bowl),
                new ItemStack(Items.dye, 1, dyeMeta),
                extras[first].copy(),
                extras[second].copy());
            return;
        }
    }

    private static int mod(int value, int modulus) {
        int result = value % modulus;
        return result < 0 ? result + modulus : result;
    }

    private static String paintRecipeKey(int dyeMeta, ItemStack first, ItemStack second) {
        String a = ingredientKey(first);
        String b = ingredientKey(second);
        if (a.compareTo(b) > 0) {
            String swap = a;
            a = b;
            b = swap;
        }
        return dyeMeta + "|" + a + "|" + b;
    }

    private static String ingredientKey(ItemStack stack) {
        return stack.getItem()
            .getUnlocalizedName() + "@"
            + stack.getItemDamage();
    }

    /**
     * Runtime audit: verifies expected recipes exist, upgrade recipes work at every level, forbidden items lack
     * crafts and no mod recipe shares its ingredients with a different recipe.
     */
    public static List<String> audit() {
        List<String> errors = new ArrayList<String>();
        List<IRecipe> recipes = new ArrayList<IRecipe>(
            CraftingManager.getInstance()
                .getRecipeList());
        expectCraftable(errors, recipes, "holiday almanac", new ItemStack(ModItems.frozenStar));
        expectCraftable(errors, recipes, "gift finder", new ItemStack(ModItems.giftFinder));
        expectCraftable(errors, recipes, "magic mandarin", new ItemStack(ModItems.magicMandarin));
        expectCraftable(errors, recipes, "tree", new ItemStack(ModBlocks.yuleTree));
        expectCraftable(errors, recipes, "mailbox", new ItemStack(ModBlocks.yuleMailbox));
        expectCraftable(errors, recipes, "planning table", new ItemStack(ModBlocks.yulePlanner));
        expectCraftable(errors, recipes, "2x2 table", new ItemStack(ModBlocks.yuleTable));

        BlockYuleDecor[] decorBlocks = { (BlockYuleDecor) ModBlocks.yuleDecor,
            (BlockYuleDecor) ModBlocks.yuleDecorFestive, (BlockYuleDecor) ModBlocks.yuleDecorCozy,
            (BlockYuleDecor) ModBlocks.yuleDecorExtra, (BlockYuleDecor) ModBlocks.yuleFurniture };
        for (BlockYuleDecor decor : decorBlocks) {
            for (int meta = 0; meta < decor.getVariantCount(); meta++) {
                expectCraftable(
                    errors,
                    recipes,
                    decor.getUnlocalizedName() + ":" + meta,
                    new ItemStack(decor, 1, meta));
            }
        }
        for (int meta = 0; meta < BlockYuleCrate.NAMES.length; meta++) {
            expectCraftable(errors, recipes, "yule_crate:" + meta, new ItemStack(ModBlocks.yuleCrate, 1, meta));
        }
        for (int meta = 0; meta < BlockYuleKitchen.NAMES.length; meta++) {
            expectCraftable(errors, recipes, "yule_kitchen:" + meta, new ItemStack(ModBlocks.yuleKitchen, 1, meta));
        }
        for (int meta = 0; meta < BlockYuleWallCabinet.NAMES.length; meta++) {
            expectCraftable(
                errors,
                recipes,
                "yule_wall_cabinet:" + meta,
                new ItemStack(ModBlocks.yuleWallCabinet, 1, meta));
        }
        Item[] dishes = { ModItems.mulledWine, ModItems.mageOlivier, ModItems.iceGingerbread, ModItems.yuleCake,
            ModItems.yuleGoose, ModItems.glazedHam, ModItems.starCookies, ModItems.snowberryPunch };
        for (Item dish : dishes) {
            expectCraftable(errors, recipes, "dish " + dish.getUnlocalizedName(), new ItemStack(dish));
        }

        // Ornament base recipes and custom rarity upgrade recipes.
        for (YuleHangingCategory category : YuleHangingCategory.values()) {
            for (int style = 0; style < YuleOrnamentCrafting.STYLES; style++) {
                expectCraftable(
                    errors,
                    recipes,
                    "common level-1 ornament " + category.getId() + " style " + style,
                    YuleOrnamentCrafting.ornamentStack(category, YuleRarity.COMMON, 1, style));
                expectCraftable(
                    errors,
                    recipes,
                    "uncommon upgrade " + category.getId() + " style " + style,
                    YuleOrnamentCrafting.ornamentStack(category, YuleRarity.UNCOMMON, 1, style));
                expectCraftable(
                    errors,
                    recipes,
                    "rare upgrade " + category.getId() + " style " + style,
                    YuleOrnamentCrafting.ornamentStack(category, YuleRarity.RARE, 1, style));
            }
        }
        List<YuleOrnamentCrafting.UpgradeRecipe> upgrades = new ArrayList<YuleOrnamentCrafting.UpgradeRecipe>();
        Set<String> upgradeKeys = new HashSet<String>();
        for (IRecipe recipe : recipes) {
            if (!(recipe instanceof YuleOrnamentCrafting.UpgradeRecipe)) {
                continue;
            }
            YuleOrnamentCrafting.UpgradeRecipe upgrade = (YuleOrnamentCrafting.UpgradeRecipe) recipe;
            upgrades.add(upgrade);
            String key = upgrade.getPreviousRarity() + ">"
                + upgrade.getTargetRarity()
                + ":"
                + upgrade.getCategory()
                + ":"
                + upgrade.getStyle();
            if (!upgradeKeys.add(key)) {
                errors.add("duplicate ornament upgrade recipe " + key);
            }
        }
        int expectedUpgrades = 2 * YuleHangingCategory.values().length * YuleOrnamentCrafting.STYLES;
        if (upgrades.size() != expectedUpgrades) {
            errors.add("expected " + expectedUpgrades + " ornament upgrade recipes but found " + upgrades.size());
        }
        Set<String> resources = new HashSet<String>();
        for (YuleHangingCategory category : YuleHangingCategory.values()) {
            for (int style = 0; style < YuleOrnamentCrafting.STYLES; style++) {
                String key = ingredientKey(YuleOrnamentCrafting.resourceFor(category, style));
                if (!resources.add(key)) {
                    errors.add("duplicate ornament upgrade resource " + key + " for " + category + " style " + style);
                }
            }
        }
        for (YuleOrnamentCrafting.UpgradeRecipe upgrade : upgrades) {
            for (int level = 1; level <= YuleHangingRegistry.LEVELS; level++) {
                ItemStack high = YuleOrnamentCrafting
                    .ornamentStack(upgrade.getCategory(), upgrade.getPreviousRarity(), level, 0);
                ItemStack low = YuleOrnamentCrafting
                    .ornamentStack(upgrade.getCategory(), upgrade.getPreviousRarity(), 1, 0);
                ItemStack[] grid = { high, low.copy(), low.copy(), low.copy(), upgrade.getResource() };
                ItemStack result = upgrade.getCraftingResultFor(grid);
                ItemStack expectedResult = upgrade.createResult(level);
                if (result == null || expectedResult == null || !sameStack(result, expectedResult)) {
                    errors.add(
                        "ornament upgrade failed for " + upgrade.getTargetRarity()
                            + " "
                            + upgrade.getCategory()
                            + " style "
                            + upgrade.getStyle()
                            + " level "
                            + level);
                }
                ItemStack[] noResource = { high, low.copy(), low.copy(), low.copy(), low.copy() };
                if (upgrade.getCraftingResultFor(noResource) != null) {
                    errors.add(
                        "ornament upgrade accepted 5 ornaments for " + upgrade
                            .getTargetRarity() + " " + upgrade.getCategory() + " style " + upgrade.getStyle());
                }
            }
        }

        // Paints and stands up to Rare must be craftable; Super Rare and Unique items must never have recipes.
        for (YulePaintRegistry.Variant variant : YulePaintRegistry.getVariants()) {
            ItemStack stack = new ItemStack(ModItems.yulePaint, 1, variant.getMeta());
            if (variant.getRarity()
                .ordinal() <= YuleRarity.RARE.ordinal()) {
                expectCraftable(errors, recipes, "foliage paint " + variant.getId(), stack);
            } else {
                expectNotCraftable(errors, recipes, "foliage paint " + variant.getId(), stack);
            }
        }
        for (YuleTrunkPaintRegistry.Variant variant : YuleTrunkPaintRegistry.getVariants()) {
            ItemStack stack = new ItemStack(ModItems.yuleTrunkPaint, 1, variant.getMeta());
            if (variant.getRarity()
                .ordinal() <= YuleRarity.RARE.ordinal()) {
                expectCraftable(errors, recipes, "trunk paint " + variant.getId(), stack);
            } else {
                expectNotCraftable(errors, recipes, "trunk paint " + variant.getId(), stack);
            }
        }
        for (YuleStandRegistry.Variant variant : YuleStandRegistry.getVariants()) {
            ItemStack stack = new ItemStack(ModItems.yuleStand, 1, variant.getMeta());
            if (variant.getRarity()
                .ordinal() <= YuleRarity.RARE.ordinal()) {
                expectCraftable(errors, recipes, "stand " + variant.getId(), stack);
            } else {
                expectNotCraftable(errors, recipes, "stand " + variant.getId(), stack);
            }
        }
        for (YuleAuraRegistry.Variant variant : YuleAuraRegistry.getVariants()) {
            expectNotCraftable(
                errors,
                recipes,
                "aura " + variant.getId(),
                new ItemStack(ModItems.yuleAura, 1, variant.getMeta()));
        }
        for (YuleHangingCategory category : YuleHangingCategory.values()) {
            for (YuleHangingVariant variant : YuleHangingRegistry.getVariants(category)) {
                if (variant.getRarity() == YuleRarity.SUPER_RARE || variant.getRarity() == YuleRarity.UNIQUE) {
                    expectNotCraftable(
                        errors,
                        recipes,
                        "ornament " + variant.getId(),
                        new ItemStack(YuleHangingRegistry.getItem(category), 1, variant.getMeta()));
                }
            }
        }
        expectNoSharedIngredients(errors, recipes);
        return errors;
    }

    /** Lays out every mod recipe in a grid and reports other recipes that accept exactly the same ingredients. */
    private static void expectNoSharedIngredients(List<String> errors, List<IRecipe> recipes) {
        for (IRecipe recipe : recipes) {
            InventoryCrafting grid = isModOutput(recipe.getRecipeOutput()) ? layOut(recipe) : null;
            if (grid == null) {
                continue;
            }
            for (IRecipe other : recipes) {
                if (other == recipe || !isPlainRecipe(other)) {
                    continue;
                }
                ItemStack output = other.getRecipeOutput();
                if (output != null && !sameStack(output, recipe.getRecipeOutput()) && other.matches(grid, null)) {
                    errors.add(
                        "recipe for " + ingredientKey(recipe.getRecipeOutput())
                            + " shares its ingredients with "
                            + ingredientKey(output));
                }
            }
        }
    }

    private static boolean isModOutput(ItemStack output) {
        if (output == null) {
            return false;
        }
        String name = Item.itemRegistry.getNameForObject(output.getItem());
        return name != null && name.startsWith(ThaumicYule.MODID + ":");
    }

    /** Standard recipe classes only: special recipes may need a real world to match. */
    private static boolean isPlainRecipe(IRecipe recipe) {
        Class<?> type = recipe.getClass();
        return type == ShapedRecipes.class || type == ShapelessRecipes.class
            || type == ShapedOreRecipe.class
            || type == ShapelessOreRecipe.class;
    }

    private static InventoryCrafting layOut(IRecipe recipe) {
        InventoryCrafting grid = new InventoryCrafting(new Container() {

            @Override
            public boolean canInteractWith(EntityPlayer player) {
                return true;
            }
        }, 3, 3);
        if (recipe instanceof ShapedRecipes) {
            ShapedRecipes shaped = (ShapedRecipes) recipe;
            for (int i = 0; i < shaped.recipeItems.length; i++) {
                int slot = i / shaped.recipeWidth * 3 + i % shaped.recipeWidth;
                grid.setInventorySlotContents(slot, sampleIngredient(shaped.recipeItems[i]));
            }
            return grid;
        }
        if (recipe instanceof ShapelessRecipes) {
            List<?> items = ((ShapelessRecipes) recipe).recipeItems;
            for (int i = 0; i < items.size(); i++) {
                grid.setInventorySlotContents(i, sampleIngredient((ItemStack) items.get(i)));
            }
            return grid;
        }
        return null;
    }

    private static ItemStack sampleIngredient(ItemStack ingredient) {
        if (ingredient == null) {
            return null;
        }
        int damage = ingredient.getItemDamage();
        return new ItemStack(ingredient.getItem(), 1, damage == OreDictionary.WILDCARD_VALUE ? 0 : damage);
    }

    private static void expectCraftable(List<String> errors, List<IRecipe> recipes, String label, ItemStack expected) {
        if (!hasRecipeOutput(recipes, expected)) {
            errors.add("missing recipe for " + label);
        }
    }

    private static void expectNotCraftable(List<String> errors, List<IRecipe> recipes, String label, ItemStack stack) {
        if (hasRecipeOutput(recipes, stack)) {
            errors.add("unexpected recipe for " + label);
        }
    }

    private static boolean hasRecipeOutput(List<IRecipe> recipes, ItemStack expected) {
        for (IRecipe recipe : recipes) {
            if (recipe == null) {
                continue;
            }
            ItemStack output = recipe.getRecipeOutput();
            if (output != null && sameStack(output, expected)) {
                return true;
            }
        }
        return false;
    }

    private static boolean sameStack(ItemStack first, ItemStack second) {
        return first != null && second != null
            && first.getItem() == second.getItem()
            && first.getItemDamage() == second.getItemDamage();
    }
}
