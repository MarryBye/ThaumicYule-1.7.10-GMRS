package com.marrybye.thaumicyule.common.container;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;

/**
 * Empty server-side container used only to let FML send the OpenGui packet for the mod's plain GuiScreen screens
 * (planning table, mailbox, holiday table, almanac). Without a non-null server container FMLNetworkHandler refuses
 * to open any GUI at all.
 *
 * <p>
 * Vanilla {@code NetHandlerPlayServer#processPlayerBlockPlacement} resolves the player's current hotbar slot from
 * {@code openContainer} after a block right-click activates. If the GUI opened during that activation, the server
 * container is this dummy; returning null there crashes the server, so it resolves inventory slots to matching
 * ContainerPlayer hotbar slot numbers (36..44) without adding dummy slots that would be synced to the client.
 * </p>
 */
public class ContainerYuleDummy extends Container {

    public ContainerYuleDummy() {}

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return true;
    }

    @Override
    public Slot getSlotFromInventory(IInventory inventory, int slotIndex) {
        Slot slot = new Slot(inventory, slotIndex, 0, 0);
        if (inventory instanceof InventoryPlayer) {
            slot.slotNumber = slotIndex < 9 ? slotIndex + 36 : slotIndex;
        }
        return slot;
    }
}
