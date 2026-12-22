package com.marrybye.thaumicyule;

import java.util.ArrayList;
import java.util.List;

import net.minecraftforge.common.MinecraftForge;

import com.marrybye.thaumicyule.common.ModRecipes;
import com.marrybye.thaumicyule.common.block.ModBlocks;
import com.marrybye.thaumicyule.common.command.CommandYule;
import com.marrybye.thaumicyule.common.game.YuleLoot;
import com.marrybye.thaumicyule.common.game.YulePlannerRegistry;
import com.marrybye.thaumicyule.common.handler.YuleGuiHandler;
import com.marrybye.thaumicyule.common.handler.YuleLogoutHandler;
import com.marrybye.thaumicyule.common.handler.YuleProtectionHandler;
import com.marrybye.thaumicyule.common.item.ModItems;
import com.marrybye.thaumicyule.common.network.ThaumicYuleNetwork;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.common.event.FMLServerStoppingEvent;
import cpw.mods.fml.common.network.NetworkRegistry;

public class CommonProxy {

    public void preInit(FMLPreInitializationEvent event) {
        Config.synchronizeConfiguration(event.getSuggestedConfigurationFile());
        ThaumicYule.debug(
            "Configuration loaded from {}",
            event.getSuggestedConfigurationFile()
                .getName());
        ThaumicYuleNetwork.init();
        ModBlocks.init();
        ModItems.init();
    }

    public void init(FMLInitializationEvent event) {
        NetworkRegistry.INSTANCE.registerGuiHandler(ThaumicYule.instance, new YuleGuiHandler());
        cpw.mods.fml.common.registry.EntityRegistry.registerModEntity(
            com.marrybye.thaumicyule.common.entity.EntityYuleSeat.class,
            "yule_seat",
            0,
            ThaumicYule.instance,
            64,
            1,
            false);
        ModRecipes.init();
        MinecraftForge.EVENT_BUS.register(new YuleProtectionHandler());
        MinecraftForge.EVENT_BUS.register(new YulePlannerRegistry());
        FMLCommonHandler.instance()
            .bus()
            .register(new YuleLogoutHandler());
    }

    public void postInit(FMLPostInitializationEvent event) {
        List<String> auditErrors = new ArrayList<String>();
        auditErrors.addAll(ModRecipes.audit());
        auditErrors.addAll(YuleLoot.auditPools());
        if (auditErrors.isEmpty()) {
            ThaumicYule.LOG.info("Content audit passed: recipes and loot pools cover every intended item.");
        } else {
            for (String error : auditErrors) {
                ThaumicYule.LOG.error("Content audit: {}", error);
            }
        }
    }

    /** Client-only hook for block-event visuals and music-box playback. */
    public void onYuleBlockEvent(net.minecraft.world.World world, int x, int y, int z, int eventId, int eventParam) {}

    public void serverStarting(FMLServerStartingEvent event) {
        event.registerServerCommand(new CommandYule());
    }

    public void serverStopping(FMLServerStoppingEvent event) {
        YuleLogoutHandler.returnAllStationItems();
    }
}
