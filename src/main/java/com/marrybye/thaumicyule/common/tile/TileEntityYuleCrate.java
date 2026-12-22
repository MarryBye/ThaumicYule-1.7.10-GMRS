package com.marrybye.thaumicyule.common.tile;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.StatCollector;

import com.marrybye.thaumicyule.common.block.BlockYuleCrate;
import com.marrybye.thaumicyule.common.block.BlockYuleKitchen;
import com.marrybye.thaumicyule.common.block.BlockYuleWallCabinet;
import com.marrybye.thaumicyule.common.game.YuleAnim;

/**
 * Shared 27-slot storage tile for wooden crates, standing kitchen cabinets and hanging wall cabinets. It extends the
 * decoration tile so placement rotation/mount data and client sync work the same way; the open amount drives the
 * drawer/door opening animation while the screen is open.
 */
public class TileEntityYuleCrate extends TileEntityYuleDecor implements ISidedInventory {

    private static final int SLOT_COUNT = 27;
    private static final int[] ALL_SLOTS = YuleExtractionGuard.allSlots(SLOT_COUNT);

    private ItemStack[] contents = new ItemStack[SLOT_COUNT];
    private final YuleExtractionGuard extractionGuard = new YuleExtractionGuard();
    private boolean targetOpen;
    private float openAmount;
    private float prevOpenAmount;

    @Override
    public int getSizeInventory() {
        return contents.length;
    }

    @Override
    public ItemStack getStackInSlot(int index) {
        return index >= 0 && index < contents.length ? contents[index] : null;
    }

    @Override
    public ItemStack decrStackSize(int index, int count) {
        if (index < 0 || index >= contents.length || contents[index] == null) {
            return null;
        }
        ItemStack stack = contents[index];
        if (stack.stackSize <= count) {
            contents[index] = null;
            markDirty();
            return stack;
        }
        ItemStack split = stack.splitStack(count);
        if (stack.stackSize <= 0) {
            contents[index] = null;
        }
        markDirty();
        return split;
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int index) {
        if (index < 0 || index >= contents.length) {
            return null;
        }
        ItemStack stack = contents[index];
        contents[index] = null;
        return stack;
    }

    @Override
    public void setInventorySlotContents(int index, ItemStack stack) {
        if (index < 0 || index >= contents.length) {
            return;
        }
        contents[index] = stack;
        if (stack != null && stack.stackSize > getInventoryStackLimit()) {
            stack.stackSize = getInventoryStackLimit();
        }
        markDirty();
    }

    @Override
    public String getInventoryName() {
        Block block = worldObj == null ? null : worldObj.getBlock(xCoord, yCoord, zCoord);
        int meta = worldObj == null ? 0 : worldObj.getBlockMetadata(xCoord, yCoord, zCoord);
        if (block instanceof BlockYuleKitchen) {
            return StatCollector.translateToLocal(
                "tile.yule_kitchen." + Math.max(0, Math.min(BlockYuleKitchen.NAMES.length - 1, meta)) + ".name");
        }
        if (block instanceof BlockYuleWallCabinet) {
            return StatCollector.translateToLocal(
                "tile.yule_wall_cabinet." + Math.max(0, Math.min(BlockYuleWallCabinet.NAMES.length - 1, meta))
                    + ".name");
        }
        return StatCollector.translateToLocal("tile.yule_crate." + BlockYuleCrate.clampMeta(meta) + ".name");
    }

    @Override
    public boolean hasCustomInventoryName() {
        return false;
    }

    @Override
    public int getInventoryStackLimit() {
        return 64;
    }

    @Override
    public boolean isUseableByPlayer(EntityPlayer player) {
        return worldObj != null && worldObj.getTileEntity(xCoord, yCoord, zCoord) == this
            && player.getDistanceSq(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D) <= 64.0D;
    }

    @Override
    public void openInventory() {
        if (worldObj == null) {
            return;
        }
        if (worldObj.isRemote) {
            targetOpen = true;
        } else {
            Block block = worldObj.getBlock(xCoord, yCoord, zCoord);
            if (block != null) {
                worldObj.addBlockEvent(xCoord, yCoord, zCoord, block, YuleAnim.CABINET_OPEN, 1);
            }
        }
    }

    @Override
    public void closeInventory() {
        if (worldObj == null) {
            return;
        }
        if (worldObj.isRemote) {
            targetOpen = false;
        } else {
            Block block = worldObj.getBlock(xCoord, yCoord, zCoord);
            if (block != null) {
                worldObj.addBlockEvent(xCoord, yCoord, zCoord, block, YuleAnim.CABINET_OPEN, 0);
            }
        }
    }

    @Override
    public boolean isItemValidForSlot(int index, ItemStack stack) {
        return true;
    }

    @Override
    public void triggerAnimation(int type, int param) {
        if (type == YuleAnim.CABINET_OPEN) {
            targetOpen = param != 0;
            return;
        }
        super.triggerAnimation(type, param);
    }

    public float getOpenAmount(float partialTicks) {
        return prevOpenAmount + (openAmount - prevOpenAmount) * partialTicks;
    }

    @Override
    public boolean canUpdate() {
        return true;
    }

    @Override
    public void updateEntity() {
        if (worldObj == null || !worldObj.isRemote) {
            return;
        }
        prevOpenAmount = openAmount;
        float target = targetOpen ? 1.0F : 0.0F;
        openAmount += (target - openAmount) * 0.22F;
        if (Math.abs(target - openAmount) < 0.002F) {
            openAmount = target;
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        if (!tag.hasKey("Items")) {
            // Client sync packet: the contents only travel through the open storage screen.
            return;
        }
        NBTTagList list = tag.getTagList("Items", 10);
        contents = new ItemStack[SLOT_COUNT];
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound itemTag = list.getCompoundTagAt(i);
            int slot = itemTag.getByte("Slot") & 255;
            if (slot < contents.length) {
                contents[slot] = ItemStack.loadItemStackFromNBT(itemTag);
            }
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        NBTTagList list = new NBTTagList();
        for (int i = 0; i < contents.length; i++) {
            if (contents[i] == null) {
                continue;
            }
            NBTTagCompound itemTag = new NBTTagCompound();
            itemTag.setByte("Slot", (byte) i);
            contents[i].writeToNBT(itemTag);
            list.appendTag(itemTag);
        }
        tag.setTag("Items", list);
    }

    @Override
    protected void writeSyncData(NBTTagCompound tag) {
        super.writeSyncData(tag);
        tag.removeTag("Items");
    }

    @Override
    public int[] getAccessibleSlotsFromSide(int side) {
        return ALL_SLOTS;
    }

    @Override
    public boolean canInsertItem(int slot, ItemStack stack, int side) {
        return true;
    }

    /** Hoppers and pipes cannot empty storage in a private region: anyone could place one next to it. */
    @Override
    public boolean canExtractItem(int slot, ItemStack stack, int side) {
        return extractionGuard.canExtract(this);
    }

    @Override
    public AxisAlignedBB getRenderBoundingBox() {
        // Covers double-wide crates and doors/drawers that swing or slide out beyond the one-block cell.
        return AxisAlignedBB.getBoundingBox(xCoord - 1, yCoord, zCoord - 1, xCoord + 2, yCoord + 1, zCoord + 2);
    }
}
