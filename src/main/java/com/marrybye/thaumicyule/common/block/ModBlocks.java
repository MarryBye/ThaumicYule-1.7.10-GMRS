package com.marrybye.thaumicyule.common.block;

import net.minecraft.block.Block;

import com.marrybye.thaumicyule.common.tile.TileEntityYuleDecor;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleMailbox;
import com.marrybye.thaumicyule.common.tile.TileEntityYulePlanner;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTable;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTree;

import cpw.mods.fml.common.registry.GameRegistry;

public final class ModBlocks {

    public static Block yuleTree;
    public static Block yuleMailbox;
    public static Block yulePlanner;
    public static Block yuleTable;
    public static Block yuleGift;
    public static Block yuleDecor;
    public static Block yuleDecorFestive;

    private ModBlocks() {}

    public static void init() {
        yuleTree = new BlockYuleTree();
        GameRegistry.registerBlock(yuleTree, "yule_tree");
        yuleMailbox = new BlockYuleMailbox();
        GameRegistry.registerBlock(yuleMailbox, "yule_mailbox");
        yulePlanner = new BlockYulePlanner();
        GameRegistry.registerBlock(yulePlanner, "yule_planner");
        yuleTable = new BlockYuleTable();
        GameRegistry.registerBlock(yuleTable, "yule_table");
        yuleGift = new BlockYuleGift();
        GameRegistry.registerBlock(yuleGift, "yule_gift");
        yuleDecor = new BlockYuleDecor();
        GameRegistry.registerBlock(yuleDecor, ItemYuleDecor.class, "yule_decor");
        yuleDecorFestive = new BlockYuleDecorFestive();
        GameRegistry.registerBlock(yuleDecorFestive, ItemYuleDecor.class, "yule_decor_festive");

        GameRegistry.registerTileEntity(TileEntityYuleTree.class, "thaumicyule.yule_tree");
        GameRegistry.registerTileEntity(TileEntityYuleMailbox.class, "thaumicyule.yule_mailbox");
        GameRegistry.registerTileEntity(TileEntityYulePlanner.class, "thaumicyule.yule_planner");
        GameRegistry.registerTileEntity(TileEntityYuleTable.class, "thaumicyule.yule_table");
        GameRegistry.registerTileEntity(TileEntityYuleDecor.class, "thaumicyule.yule_decor");
    }

    public static boolean isYuleDecoration(Block block) {
        return block instanceof BlockYuleDecor;
    }
}
