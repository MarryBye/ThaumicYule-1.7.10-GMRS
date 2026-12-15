package com.marrybye.thaumicyule.common.container;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import com.marrybye.thaumicyule.common.game.YuleHangingCategory;
import com.marrybye.thaumicyule.common.game.YuleHangingRegistry;
import com.marrybye.thaumicyule.common.game.YuleHangingVariant;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTree;

/** Container for the Thaum-Yolka screen: three hanging slots plus the player inventory. */
public class ContainerYuleTree extends Container {

    public static final int GUI_WIDTH = 320;
    public static final int GUI_HEIGHT = 280;
    public static final int ORNAMENT_SLOT_Y = 140;
    public static final int[] ORNAMENT_SLOT_X = { 179, 229, 279 };
    public static final int INV_X = 79;
    public static final int INV_Y = 195;

    private final TileEntityYuleTree tree;
    private final EntityPlayer player;

    public ContainerYuleTree(EntityPlayer player, TileEntityYuleTree tree) {
        this.player = player;
        this.tree = tree;
        for (int i = 0; i < YuleHangingCategory.values().length; i++) {
            addSlotToContainer(new OrnamentSlot(tree, i, ORNAMENT_SLOT_X[i], ORNAMENT_SLOT_Y));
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

    /** True when the tree level is too low for the first ornament tier of this category's slot. */
    public boolean isOrnamentSlotLocked(int slotIndex) {
        YuleHangingCategory[] categories = YuleHangingCategory.values();
        if (tree == null || slotIndex < 0 || slotIndex >= categories.length) {
            return true;
        }
        YuleHangingVariant first = YuleHangingRegistry.getVariants(categories[slotIndex])
            .get(0);
        return tree.getStage() < first.getTier();
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return tree != null && tree.isUseableByPlayer(player);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        Slot slot = index >= 0 && index < inventorySlots.size() ? inventorySlots.get(index) : null;
        if (slot == null || !slot.getHasStack()) {
            return null;
        }
        ItemStack stack = slot.getStack();
        ItemStack copy = stack.copy();
        if (index < YuleHangingCategory.values().length) {
            if (!mergeItemStack(stack, YuleHangingCategory.values().length, inventorySlots.size(), true)) {
                return null;
            }
        } else {
            boolean moved = false;
            for (int i = 0; i < YuleHangingCategory.values().length; i++) {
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
        private final YuleHangingCategory category;

        OrnamentSlot(TileEntityYuleTree tree, int index, int x, int y) {
            super(tree, index, x, y);
            this.tree = tree;
            this.category = YuleHangingCategory.values()[index];
        }

        @Override
        public boolean isItemValid(ItemStack stack) {
            YuleHangingVariant variant = YuleHangingRegistry.byItemStack(stack);
            if (variant == null || variant.getCategory() != category) {
                return false;
            }
            return tree.getStage() >= variant.getTier();
        }

        @Override
        public int getSlotStackLimit() {
            return 1;
        }
    }
}
