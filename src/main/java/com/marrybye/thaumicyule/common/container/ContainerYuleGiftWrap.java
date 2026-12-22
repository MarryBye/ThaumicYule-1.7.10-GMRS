package com.marrybye.thaumicyule.common.container;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.marrybye.thaumicyule.common.block.ModBlocks;
import com.marrybye.thaumicyule.common.game.YuleAccess;
import com.marrybye.thaumicyule.common.game.YulePlayerGift;
import com.marrybye.thaumicyule.common.game.YuleSounds;

/**
 * Container for the Gift Wrapping Table screen: one station slot that accepts an item/stack (and later holds the
 * wrapped gift to take out) plus the player inventory. Wrapping consumes the fixed resources listed by
 * {@link YulePlayerGift} and replaces the slot contents with a wrapped-gift item storing the original stack.
 */
public class ContainerYuleGiftWrap extends Container {

    public static final int GUI_WIDTH = 300;
    public static final int GUI_HEIGHT = 246;
    public static final int STATION_SLOT_X = 70;
    public static final int STATION_SLOT_Y = 58;
    public static final int INV_X = 69;
    public static final int INV_Y = 155;
    public static final int INV_INSET_X = 64;
    public static final int INV_INSET_Y = 150;
    public static final int INV_INSET_W = 172;
    public static final int INV_INSET_H = 84;

    private final EntityPlayer player;
    private final int tileX;
    private final int tileY;
    private final int tileZ;
    private final InventoryBasic stationInventory;
    private final SlotStation stationSlot;

    public ContainerYuleGiftWrap(EntityPlayer player, int x, int y, int z) {
        this.player = player;
        this.tileX = x;
        this.tileY = y;
        this.tileZ = z;
        this.stationInventory = new InventoryBasic("Gift Wrapping Table", false, 1);
        this.stationSlot = new SlotStation(stationInventory, 0, STATION_SLOT_X, STATION_SLOT_Y);
        addSlotToContainer(stationSlot);
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlotToContainer(new Slot(player.inventory, col + row * 9 + 9, INV_X + col * 18, INV_Y + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlotToContainer(new Slot(player.inventory, col, INV_X + col * 18, INV_Y + 58));
        }
    }

    public int getTileX() {
        return tileX;
    }

    public int getTileY() {
        return tileY;
    }

    public int getTileZ() {
        return tileZ;
    }

    public boolean matchesStation(int x, int y, int z) {
        return tileX == x && tileY == y && tileZ == z;
    }

    public ItemStack getStationStack() {
        return stationInventory.getStackInSlot(0);
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        if (player == null || player.worldObj == null) {
            return false;
        }
        World world = player.worldObj;
        if (world.getBlock(tileX, tileY, tileZ) != ModBlocks.yuleDecorFestive) {
            return false;
        }
        if (world.getBlockMetadata(tileX, tileY, tileZ) != 14) {
            return false;
        }
        if (player.getDistanceSq(tileX + 0.5D, tileY + 0.5D, tileZ + 0.5D) > 64.0D) {
            return false;
        }
        return YuleAccess.canAccessAt(world, tileX + 0.5D, tileY + 0.5D, tileZ + 0.5D, player);
    }

    @Override
    public ItemStack slotClick(int slotId, int clickedButton, int mode, EntityPlayer player) {
        if (!canInteractWith(player)) {
            return null;
        }
        return super.slotClick(slotId, clickedButton, mode, player);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        if (!canInteractWith(player)) {
            return null;
        }
        Slot slot = index >= 0 && index < inventorySlots.size() ? (Slot) inventorySlots.get(index) : null;
        if (slot == null || !slot.getHasStack()) {
            return null;
        }
        ItemStack stack = slot.getStack();
        ItemStack copy = stack.copy();
        if (index == 0) {
            if (!mergeItemStack(stack, 1, inventorySlots.size(), true)) {
                return null;
            }
        } else {
            if (stationSlot.getHasStack() || !YulePlayerGift.canWrap(stack)) {
                return null;
            }
            stationSlot.putStack(stack.copy());
            slot.putStack(null);
            stationSlot.onSlotChanged();
            return copy;
        }
        if (stack.stackSize == 0) {
            slot.putStack(null);
        } else {
            slot.onSlotChanged();
        }
        return copy;
    }

    /** Returns the station stack; also called on logout and server stop because players are saved before closing. */
    @Override
    public void onContainerClosed(EntityPlayer player) {
        super.onContainerClosed(player);
        if (player == null || player.worldObj == null || player.worldObj.isRemote) {
            return;
        }
        ItemStack remaining = stationInventory.getStackInSlot(0);
        if (remaining != null) {
            stationInventory.setInventorySlotContents(0, null);
            if (player.getHealth() <= 0.0F
                || !player.inventory.addItemStackToInventory(remaining) && remaining.stackSize > 0) {
                player.entityDropItem(remaining, 0.5F);
            }
            player.inventory.markDirty();
        }
    }

    /** Server-only GUI action: validates materials, consumes them and replaces the slot stack with a wrapped gift. */
    public boolean wrapSelectedGift(World world, int x, int y, int z, EntityPlayer player) {
        if (player == null || !canInteractWith(player) || !matchesStation(x, y, z)) {
            return false;
        }
        ItemStack input = stationSlot.getStack();
        if (!YulePlayerGift.canWrap(input)) {
            return false;
        }
        if (!YulePlayerGift.hasAllResources(player)) {
            return false;
        }
        YulePlayerGift.consumeAllResources(player);
        ItemStack gift = YulePlayerGift.createGift(input.copy());
        if (gift == null) {
            return false;
        }
        stationInventory.setInventorySlotContents(0, gift);
        stationSlot.onSlotChanged();
        if (world != null) {
            YuleSounds.playAt(world, x + 0.5D, y + 0.5D, z + 0.5D, YuleSounds.WRAP_RUSTLE, 0.85F, 1.0F);
        }
        if (player instanceof EntityPlayerMP) {
            detectAndSendChanges();
        }
        return true;
    }

    private static final class SlotStation extends Slot {

        SlotStation(IInventory inventory, int index, int x, int y) {
            super(inventory, index, x, y);
        }

        @Override
        public boolean isItemValid(ItemStack stack) {
            return YulePlayerGift.canWrap(stack);
        }

        @Override
        public int getSlotStackLimit() {
            return 64;
        }
    }
}
