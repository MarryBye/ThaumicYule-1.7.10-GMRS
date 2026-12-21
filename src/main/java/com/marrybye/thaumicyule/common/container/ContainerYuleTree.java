package com.marrybye.thaumicyule.common.container;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import com.marrybye.thaumicyule.common.game.YuleAccess;
import com.marrybye.thaumicyule.common.game.YuleTreeSlots;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTree;

/**
 * Container for the Thaum-Yolka screen: ten decoration slots (3 bauble, 3 garland, 3 tinsel, 1 topper), cosmetic
 * foliage paint, stand, trunk paint, trunk garland and aura slots, and the player inventory.
 */
public class ContainerYuleTree extends Container {

    public static final int GUI_WIDTH = 340;
    public static final int GUI_HEIGHT = 320;
    public static final int[] ORNAMENT_SLOT_X = { 220, 252, 284, 220, 252, 284, 220, 252, 284, 252, 18, 46, 74, 102,
        130 };
    public static final int[] ORNAMENT_SLOT_Y = { 128, 128, 128, 147, 147, 147, 166, 166, 166, 185, 187, 187, 187, 187,
        187 };
    public static final int INV_X = 89;
    public static final int INV_Y = 227;
    public static final int INV_INSET_X = 84;
    public static final int INV_INSET_Y = 222;
    public static final int INV_INSET_W = 172;
    public static final int INV_INSET_H = 84;

    private final TileEntityYuleTree tree;
    private final EntityPlayer player;

    public ContainerYuleTree(EntityPlayer player, TileEntityYuleTree tree) {
        this.player = player;
        this.tree = tree;
        for (int slot = 0; slot < YuleTreeSlots.TOTAL_SLOTS; slot++) {
            addSlotToContainer(new OrnamentSlot(tree, slot, ORNAMENT_SLOT_X[slot], ORNAMENT_SLOT_Y[slot]));
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlotToContainer(new Slot(player.inventory, col + row * 9 + 9, INV_X + col * 18, INV_Y + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlotToContainer(new Slot(player.inventory, col, INV_X + col * 18, INV_Y + 58));
        }
    }

    public TileEntityYuleTree getTree() {
        return tree;
    }

    public EntityPlayer getPlayer() {
        return player;
    }

    /** True when the tree level is below this slot's unlock level. */
    public boolean isOrnamentSlotLocked(int slotIndex) {
        if (tree == null || slotIndex < 0 || slotIndex >= YuleTreeSlots.TOTAL_SLOTS) {
            return true;
        }
        return tree.getStage() < YuleTreeSlots.unlockLevel(slotIndex);
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return tree != null && tree.isUseableByPlayer(player)
            && YuleAccess.canAccessTree(tree.getWorldObj(), tree, player);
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
        Slot slot = index >= 0 && index < inventorySlots.size() ? inventorySlots.get(index) : null;
        if (slot == null || !slot.getHasStack()) {
            return null;
        }
        ItemStack stack = slot.getStack();
        ItemStack copy = stack.copy();
        if (index < YuleTreeSlots.TOTAL_SLOTS) {
            if (!mergeItemStack(stack, YuleTreeSlots.TOTAL_SLOTS, inventorySlots.size(), true)) {
                return null;
            }
        } else {
            boolean moved = false;
            for (int i = 0; i < YuleTreeSlots.TOTAL_SLOTS; i++) {
                Slot ornamentSlot = inventorySlots.get(i);
                if (ornamentSlot.getHasStack() || !ornamentSlot.isItemValid(stack)) {
                    continue;
                }
                ItemStack one = stack.copy();
                one.stackSize = 1;
                ornamentSlot.putStack(one);
                stack.stackSize--;
                moved = true;
                break;
            }
            if (!moved) {
                return null;
            }
        }
        if (stack.stackSize == 0) {
            slot.putStack(null);
        } else {
            slot.onSlotChanged();
        }
        return copy;
    }

    private static final class OrnamentSlot extends Slot {

        private final TileEntityYuleTree tree;
        private final int slotIndex;

        OrnamentSlot(TileEntityYuleTree tree, int index, int x, int y) {
            super(tree, index, x, y);
            this.tree = tree;
            this.slotIndex = index;
        }

        @Override
        public boolean isItemValid(ItemStack stack) {
            return YuleTreeSlots.isValidForSlot(tree.getStage(), slotIndex, stack);
        }

        @Override
        public int getSlotStackLimit() {
            return 1;
        }
    }
}
