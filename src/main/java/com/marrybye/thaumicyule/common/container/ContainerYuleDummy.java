package com.marrybye.thaumicyule.common.container;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;

/**
 * Empty server-side container used only to let FML send the OpenGui packet for the mod's plain GuiScreen screens
 * (planning table, mailbox, holiday table, almanac). Without a non-null server container FMLNetworkHandler refuses
 * to open any GUI at all.
 */
public class ContainerYuleDummy extends Container {

    public ContainerYuleDummy() {}

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return true;
    }
}
