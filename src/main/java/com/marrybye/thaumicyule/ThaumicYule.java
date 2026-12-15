package com.marrybye.thaumicyule;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;

@Mod(
    modid = ThaumicYule.MODID,
    version = Tags.VERSION,
    name = ThaumicYule.NAME,
    guiFactory = "com.marrybye.thaumicyule.client.YuleConfigScreenFactory",
    acceptedMinecraftVersions = "[1.7.10]",
    dependencies = "required-after:gtnhlib@[0.12.17,);required-after:configui;required-after:Thaumcraft;required-after:unimixins")
public class ThaumicYule {

    public static final String MODID = "thaumicyule";
    public static final String NAME = "Thaumic Yule";
    public static final Logger LOG = LogManager.getLogger(MODID);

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
}
