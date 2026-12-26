package com.marrybye.thaumicyule;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.common.event.FMLServerStoppingEvent;

@Mod(
    modid = ThaumicYule.MODID,
    version = Tags.VERSION,
    name = ThaumicYule.NAME,
    guiFactory = "com.marrybye.thaumicyule.client.YuleConfigScreenFactory",
    acceptedMinecraftVersions = "[1.7.10]",
    dependencies = "required-after:retromcrenewed@[1.3.2,);required-after:unimixins;required-after:Thaumcraft@[4.2.3.5,)")
public class ThaumicYule {

    public static final String MODID = "thaumicyule";
    public static final String NAME = "Thaumic Yule";
    public static final Logger LOG = LogManager.getLogger(MODID);

    /** Writes a diagnostic message only when the enableDebugLogging config option is on. */
    public static void debug(String message, Object... args) {
        if (Config.enableDebugLogging) {
            LOG.info("[debug] " + message, args);
        }
    }

    @Mod.Instance(MODID)
    public static ThaumicYule instance;

    @SidedProxy(
        clientSide = "com.marrybye.thaumicyule.ClientProxy",
        serverSide = "com.marrybye.thaumicyule.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        proxy.preInit(event);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init(event);
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        proxy.postInit(event);
    }

    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        proxy.serverStarting(event);
    }

    @Mod.EventHandler
    public void serverStopping(FMLServerStoppingEvent event) {
        proxy.serverStopping(event);
    }
}
