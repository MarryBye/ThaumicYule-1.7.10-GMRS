package com.marrybye.thaumicyule;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.configui.api.ConfigUiRegistry;
import com.marrybye.thaumicyule.client.YuleConfigProvider;
import com.marrybye.thaumicyule.client.YuleGiftFinderClient;
import com.marrybye.thaumicyule.client.render.RenderYuleCrate;
import com.marrybye.thaumicyule.client.render.RenderYuleDecor;
import com.marrybye.thaumicyule.client.render.RenderYuleMailbox;
import com.marrybye.thaumicyule.client.render.RenderYulePlanner;
import com.marrybye.thaumicyule.client.render.RenderYuleTable;
import com.marrybye.thaumicyule.client.render.RenderYuleTree;
import com.marrybye.thaumicyule.client.render.RenderYuleWrappedGift;
import com.marrybye.thaumicyule.client.render.YuleBlockItemRenderer;
import com.marrybye.thaumicyule.client.render.YuleRegionRenderer;
import com.marrybye.thaumicyule.common.block.ModBlocks;
import com.marrybye.thaumicyule.common.item.ItemGiftFinder;
import com.marrybye.thaumicyule.common.item.ModItems;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleCrate;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleDecor;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleMailbox;
import com.marrybye.thaumicyule.common.tile.TileEntityYulePlanner;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTable;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTree;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleWrappedGift;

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
    public void onYuleBlockEvent(net.minecraft.world.World world, int x, int y, int z, int eventId, int eventParam) {
        if (eventId == com.marrybye.thaumicyule.common.game.YuleAnim.MUSIC_BOX) {
            com.marrybye.thaumicyule.client.audio.YuleSoundClient.playMusicBox(x, y, z, eventParam);
        } else if (eventId == com.marrybye.thaumicyule.common.game.YuleAnim.MUSIC_BOX_STOP) {
            com.marrybye.thaumicyule.client.audio.YuleSoundClient.stopAt(x, y, z);
        }
    }

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityYuleTree.class, new RenderYuleTree());
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityYuleMailbox.class, new RenderYuleMailbox());
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityYulePlanner.class, new RenderYulePlanner());
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityYuleTable.class, new RenderYuleTable());
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityYuleDecor.class, new RenderYuleDecor());
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityYuleCrate.class, new RenderYuleCrate());
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityYuleWrappedGift.class, new RenderYuleWrappedGift());
        cpw.mods.fml.client.registry.RenderingRegistry.registerEntityRenderingHandler(
            com.marrybye.thaumicyule.common.entity.EntityYuleSeat.class,
            new com.marrybye.thaumicyule.client.render.RenderYuleSeat());
        MinecraftForge.EVENT_BUS.register(new YuleRegionRenderer());
        cpw.mods.fml.common.FMLCommonHandler.instance()
            .bus()
            .register(new com.marrybye.thaumicyule.client.audio.YuleClientSoundTicker());

        YuleBlockItemRenderer blockRenderer = new YuleBlockItemRenderer();
        Block[] blockItems = { ModBlocks.yuleTree, ModBlocks.yuleMailbox, ModBlocks.yulePlanner, ModBlocks.yuleTable,
            ModBlocks.yuleGift, ModBlocks.yuleWrappedGift, ModBlocks.yuleDecor, ModBlocks.yuleDecorFestive,
            ModBlocks.yuleDecorCozy, ModBlocks.yuleDecorExtra, ModBlocks.yuleFurniture, ModBlocks.yuleCrate,
            ModBlocks.yuleKitchen, ModBlocks.yuleWallCabinet };
        for (Block block : blockItems) {
            MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(block), blockRenderer);
        }
        if (ModItems.giftFinder instanceof ItemGiftFinder) {
            ItemGiftFinder.setFrameProvider(new ItemGiftFinder.FrameProvider() {

                @Override
                public int getFrame(ItemStack stack) {
                    return YuleGiftFinderClient.getFrame(stack);
                }
            });
        }
    }
}
