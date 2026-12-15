package com.marrybye.thaumicyule.client.audio;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** Advances active client music-box tracks on the FML client tick bus. */
public class YuleClientSoundTicker {

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            YuleSoundClient.tick();
        }
    }
}
