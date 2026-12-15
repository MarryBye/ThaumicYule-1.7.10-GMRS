package com.marrybye.thaumicyule;

import net.minecraftforge.common.MinecraftForge;

import com.marrybye.thaumicyule.common.ModRecipes;
import com.marrybye.thaumicyule.common.block.ModBlocks;
import com.marrybye.thaumicyule.common.command.CommandYule;
import com.marrybye.thaumicyule.common.handler.YuleGuiHandler;
import com.marrybye.thaumicyule.common.item.ModItems;
import com.marrybye.thaumicyule.common.network.ThaumicYuleNetwork;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.common.network.NetworkRegistry;

public class CommonProxy {

    public void preInit(FMLPreInitializationEvent event) {
        Config.synchronizeConfiguration(event.getSuggestedConfigurationFile());
        ThaumicYuleNetwork.init();
        ModBlocks.init();
        ModItems.init();
    }

    public void init(FMLInitializationEvent event) {
        NetworkRegistry.INSTANCE.registerGuiHandler(ThaumicYule.instance, new YuleGuiHandler());
        ModRecipes.init();
        // Event bus hook kept for future gameplay handlers that are not tile-entity driven.
        MinecraftForge.EVENT_BUS.register(this);
    }

    public void postInit(FMLPostInitializationEvent event) {}

    public void serverStarting(FMLServerStartingEvent event) {
        event.registerServerCommand(new CommandYule());
    }
}
