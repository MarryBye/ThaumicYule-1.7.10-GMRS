package com.marrybye.thaumicyule.common.game;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import com.marrybye.thaumicyule.common.block.ModBlocks;

/**
 * Helpers for player-wrapped gifts made at the Gift Wrapping Table. A wrapped gift is a dedicated block item whose NBT
 * stores the wrapped stack; it is deliberately separate from region-spawned gifts ({@code yule_gift}) and the simple
 * decorative present blocks.
 */
public final class YulePlayerGift {

    private static final String TAG_WRAPPED = "WrappedItem";

    /** Fixed wrapping materials shown on the right side of the table screen (one of each per wrapped stack). */
    private static final ItemStack[] RESOURCES = { new ItemStack(Items.paper, 1, 0), new ItemStack(Items.string, 1, 0),
        new ItemStack(Items.gold_nugget, 1, 0) };
    private static final int[] COSTS = { 1, 1, 1 };

    private YulePlayerGift() {}

    public static int getResourceCount() {
        return RESOURCES.length;
    }

    public static ItemStack getResource(int index) {
        return index >= 0 && index < RESOURCES.length ? RESOURCES[index].copy() : null;
    }

    public static int getCost(int index) {
        return index >= 0 && index < COSTS.length ? COSTS[index] : 0;
    }

    public static boolean isWrappedGift(ItemStack stack) {
        if (stack == null || stack.getItem() == null || ModBlocks.yuleWrappedGift == null) {
            return false;
        }
        return stack.getItem() == Item.getItemFromBlock(ModBlocks.yuleWrappedGift);
    }

    /** Any non-empty normal item stack can be wrapped, except another wrapped gift (prevents nesting). */
    public static boolean canWrap(ItemStack stack) {
        return stack != null && stack.getItem() != null && stack.stackSize > 0 && !isWrappedGift(stack);
    }

    public static ItemStack createGift(ItemStack wrapped) {
        if (ModBlocks.yuleWrappedGift == null) {
            return null;
        }
        ItemStack gift = new ItemStack(ModBlocks.yuleWrappedGift, 1, 0);
        if (wrapped != null && wrapped.stackSize > 0) {
            setWrappedStack(gift, wrapped.copy());
        }
        return gift;
    }

    public static void setWrappedStack(ItemStack gift, ItemStack wrapped) {
        if (gift == null) {
            return;
        }
        NBTTagCompound root = gift.getTagCompound();
        if (root == null) {
            root = new NBTTagCompound();
            gift.setTagCompound(root);
        }
        if (wrapped == null || wrapped.stackSize <= 0) {
            root.removeTag(TAG_WRAPPED);
            return;
        }
        NBTTagCompound wrappedTag = new NBTTagCompound();
        wrapped.writeToNBT(wrappedTag);
        root.setTag(TAG_WRAPPED, wrappedTag);
    }

    public static ItemStack getWrappedStack(ItemStack gift) {
        if (!isWrappedGift(gift) || gift.getTagCompound() == null
            || !gift.getTagCompound()
                .hasKey(TAG_WRAPPED)) {
            return null;
        }
        return ItemStack.loadItemStackFromNBT(
            gift.getTagCompound()
                .getCompoundTag(TAG_WRAPPED));
    }

    private static boolean matchesResource(ItemStack stack, ItemStack resource) {
        return stack != null && resource != null
            && stack.getItem() == resource.getItem()
            && stack.getItemDamage() == resource.getItemDamage();
    }

    public static int countResource(InventoryPlayer inventory, int index) {
        if (inventory == null || index < 0 || index >= RESOURCES.length) {
            return 0;
        }
        ItemStack resource = RESOURCES[index];
        int total = 0;
        for (int i = 0; i < inventory.mainInventory.length; i++) {
            ItemStack stack = inventory.mainInventory[i];
            if (matchesResource(stack, resource)) {
                total += stack.stackSize;
            }
        }
        return total;
    }

    /** Creative players can wrap for free; the GUI still shows satisfied requirements. */
    public static int countForDisplay(EntityPlayer player, int index) {
        if (player == null) {
            return 0;
        }
        if (player.capabilities != null && player.capabilities.isCreativeMode) {
            return getCost(index);
        }
        return countResource(player.inventory, index);
    }

    public static boolean hasAllResources(EntityPlayer player) {
        if (player == null) {
            return false;
        }
        if (player.capabilities != null && player.capabilities.isCreativeMode) {
            return true;
        }
        for (int i = 0; i < RESOURCES.length; i++) {
            if (countResource(player.inventory, i) < COSTS[i]) {
                return false;
            }
        }
        return true;
    }

    public static void consumeAllResources(EntityPlayer player) {
        if (player == null || player.capabilities != null && player.capabilities.isCreativeMode) {
            return;
        }
        for (int i = 0; i < RESOURCES.length; i++) {
            consumeResource(player.inventory, RESOURCES[i], COSTS[i]);
        }
        player.inventory.markDirty();
    }

    private static void consumeResource(InventoryPlayer inventory, ItemStack resource, int amount) {
        int remaining = amount;
        for (int i = 0; i < inventory.mainInventory.length && remaining > 0; i++) {
            ItemStack stack = inventory.mainInventory[i];
            if (!matchesResource(stack, resource)) {
                continue;
            }
            int take = Math.min(remaining, stack.stackSize);
            stack.stackSize -= take;
            remaining -= take;
            if (stack.stackSize <= 0) {
                inventory.mainInventory[i] = null;
            }
        }
    }
}
