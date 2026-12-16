package com.marrybye.thaumicyule.common.block;

import net.minecraft.block.Block;

import com.marrybye.thaumicyule.common.tile.TileEntityYuleCrate;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleDecor;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleMailbox;
import com.marrybye.thaumicyule.common.tile.TileEntityYulePlanner;
import com.marrybye.thaumicyule.common.tile.TileEntityYulePlannerPart;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTable;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTree;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleWrappedGift;

import cpw.mods.fml.common.registry.GameRegistry;

public final class ModBlocks {

    public static Block yuleTree;
    public static Block yuleMailbox;
    public static Block yulePlanner;
    public static Block yuleTable;
    public static Block yuleGift;
    public static Block yuleWrappedGift;
    public static Block yuleDecor;
    public static Block yuleDecorFestive;
    public static Block yuleDecorCozy;
    public static Block yuleDecorExtra;
    public static Block yuleFurniture;
    public static Block yuleCrate;
    public static Block yuleKitchen;
    public static Block yuleWallCabinet;

    private ModBlocks() {}

    public static void init() {
        yuleTree = new BlockYuleTree();
        GameRegistry.registerBlock(yuleTree, "yule_tree");
        yuleMailbox = new BlockYuleMailbox();
        GameRegistry.registerBlock(yuleMailbox, "yule_mailbox");
        yulePlanner = new BlockYulePlanner();
        GameRegistry.registerBlock(yulePlanner, ItemYulePlanner.class, "yule_planner");
        yuleTable = new BlockYuleTable();
        GameRegistry.registerBlock(yuleTable, "yule_table");
        yuleGift = new BlockYuleGift();
        GameRegistry.registerBlock(yuleGift, "yule_gift");
        yuleWrappedGift = new BlockYuleWrappedGift();
        GameRegistry.registerBlock(yuleWrappedGift, ItemYuleWrappedGift.class, "yule_wrapped_gift");
        yuleDecor = new BlockYuleDecor();
        GameRegistry.registerBlock(yuleDecor, ItemYuleDecor.class, "yule_decor");
        yuleDecorFestive = new BlockYuleDecorFestive();
        GameRegistry.registerBlock(yuleDecorFestive, ItemYuleDecor.class, "yule_decor_festive");
        yuleDecorCozy = new BlockYuleDecorCozy();
        GameRegistry.registerBlock(yuleDecorCozy, ItemYuleDecor.class, "yule_decor_cozy");
        yuleDecorExtra = new BlockYuleDecorExtra();
        GameRegistry.registerBlock(yuleDecorExtra, ItemYuleDecor.class, "yule_decor_extra");
        yuleFurniture = new BlockYuleFurniture();
        GameRegistry.registerBlock(yuleFurniture, ItemYuleDecor.class, "yule_furniture");
        yuleCrate = new BlockYuleCrate();
        GameRegistry.registerBlock(yuleCrate, ItemYuleCrate.class, "yule_crate");
        yuleKitchen = new BlockYuleKitchen();
        GameRegistry.registerBlock(yuleKitchen, ItemYuleKitchen.class, "yule_kitchen");
        yuleWallCabinet = new BlockYuleWallCabinet();
        GameRegistry.registerBlock(yuleWallCabinet, ItemYuleWallCabinet.class, "yule_wall_cabinet");

        GameRegistry.registerTileEntity(TileEntityYuleTree.class, "thaumicyule.yule_tree");
        GameRegistry.registerTileEntity(TileEntityYuleMailbox.class, "thaumicyule.yule_mailbox");
        GameRegistry.registerTileEntity(TileEntityYulePlanner.class, "thaumicyule.yule_planner");
        GameRegistry.registerTileEntity(TileEntityYulePlannerPart.class, "thaumicyule.yule_planner_part");
        GameRegistry.registerTileEntity(TileEntityYuleTable.class, "thaumicyule.yule_table");
        GameRegistry.registerTileEntity(TileEntityYuleDecor.class, "thaumicyule.yule_decor");
        GameRegistry.registerTileEntity(TileEntityYuleCrate.class, "thaumicyule.yule_crate");
        GameRegistry.registerTileEntity(TileEntityYuleWrappedGift.class, "thaumicyule.yule_wrapped_gift");
    }

    public static boolean isYuleDecoration(Block block) {
        return block instanceof BlockYuleDecor || block == yuleCrate;
    }
}
