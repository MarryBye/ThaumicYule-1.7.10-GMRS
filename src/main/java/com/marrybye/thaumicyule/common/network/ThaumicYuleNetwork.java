package com.marrybye.thaumicyule.common.network;

import com.marrybye.thaumicyule.ThaumicYule;
import com.marrybye.thaumicyule.client.network.YuleSyncClientHandler;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;

public final class ThaumicYuleNetwork {

    public static final SimpleNetworkWrapper INSTANCE = NetworkRegistry.INSTANCE.newSimpleChannel(ThaumicYule.MODID);

    private ThaumicYuleNetwork() {}

    public static void init() {
        INSTANCE.registerMessage(YuleActionServerHandler.class, YuleActionMessage.class, 0, Side.SERVER);
        if (FMLCommonHandler.instance()
            .getSide()
            .isClient()) {
            INSTANCE.registerMessage(YuleSyncClientHandler.class, YuleSyncMessage.class, 1, Side.CLIENT);
        } else {
            INSTANCE.registerMessage(YuleSyncNoopHandler.class, YuleSyncMessage.class, 1, Side.CLIENT);
        }
    }
}
