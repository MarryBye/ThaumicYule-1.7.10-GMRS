package com.marrybye.thaumicyule.common.handler;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;

import com.marrybye.thaumicyule.common.container.ContainerYuleGiftWrap;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;

/**
 * Vanilla saves a leaving player before closing the open container, so an item left in the Gift Wrapping Table has to
 * return to the inventory earlier than that.
 */
public class YuleLogoutHandler {

    @SubscribeEvent
    public void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        returnStationItem(event.player);
    }

    /** Server stop saves every player at once without the logout event. */
    public static void returnAllStationItems() {
        MinecraftServer server = MinecraftServer.getServer();
        if (server == null || server.getConfigurationManager() == null) {
            return;
        }
        for (Object player : server.getConfigurationManager().playerEntityList) {
            returnStationItem((EntityPlayer) player);
        }
    }

    private static void returnStationItem(EntityPlayer player) {
        if (player.openContainer instanceof ContainerYuleGiftWrap) {
            player.openContainer.onContainerClosed(player);
        }
    }
}
