package com.marrybye.thaumicyule;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.configui.api.ConfigUiRegistry;
import com.marrybye.thaumicyule.client.YuleConfigProvider;
import com.marrybye.thaumicyule.client.render.RenderYuleDecor;
import com.marrybye.thaumicyule.client.render.RenderYuleMailbox;
import com.marrybye.thaumicyule.client.render.RenderYulePlanner;
import com.marrybye.thaumicyule.client.render.RenderYuleTable;
import com.marrybye.thaumicyule.client.render.RenderYuleTree;
import com.marrybye.thaumicyule.client.render.YuleBlockItemRenderer;
import com.marrybye.thaumicyule.client.render.YuleRegionRenderer;
import com.marrybye.thaumicyule.common.block.ModBlocks;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleDecor;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleMailbox;
import com.marrybye.thaumicyule.common.tile.TileEntityYulePlanner;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTable;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTree;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class ClientProxy extends CommonProxy {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        ConfigUiRegistry.register(new YuleConfigProvider());
    }

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityYuleTree.class, new RenderYuleTree());
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityYuleMailbox.class, new RenderYuleMailbox());
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityYulePlanner.class, new RenderYulePlanner());
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityYuleTable.class, new RenderYuleTable());
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityYuleDecor.class, new RenderYuleDecor());
        MinecraftForge.EVENT_BUS.register(new YuleRegionRenderer());

        YuleBlockItemRenderer blockRenderer = new YuleBlockItemRenderer();
        Block[] blockItems = { ModBlocks.yuleTree, ModBlocks.yuleMailbox, ModBlocks.yulePlanner, ModBlocks.yuleTable,
            ModBlocks.yuleGift, ModBlocks.yuleDecor, ModBlocks.yuleDecorFestive };
        for (Block block : blockItems) {
            MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(block), blockRenderer);
        }
    }
}
