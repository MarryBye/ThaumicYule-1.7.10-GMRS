package com.marrybye.thaumicyule.common.network;

import com.marrybye.thaumicyule.ThaumicYule;

import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;

public final class ThaumicYuleNetwork {

    public static final SimpleNetworkWrapper INSTANCE = NetworkRegistry.INSTANCE.newSimpleChannel(ThaumicYule.MODID);

    private ThaumicYuleNetwork() {}

    public static void init() {
        INSTANCE.registerMessage(YuleActionServerHandler.class, YuleActionMessage.class, 0, Side.SERVER);
    }
}
