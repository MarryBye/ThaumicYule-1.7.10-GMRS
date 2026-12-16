package com.marrybye.thaumicyule.common.tile;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

import com.marrybye.thaumicyule.common.block.ModBlocks;
import com.marrybye.thaumicyule.common.game.YuleAnim;
import com.marrybye.thaumicyule.common.game.YuleParticles;
import com.marrybye.thaumicyule.common.game.YuleSounds;

/**
 * Player-wrapped gift tile. Stores the wrapped stack until the block is unwrapped, keeps it when the block is broken,
 * and drives the client-side lid-popping animation before the server removes the block.
 */
public class TileEntityYuleWrappedGift extends TileEntity {

    public static final int UNWRAP_TICKS = 24;

    private ItemStack wrapped;
    private boolean opened;
    /** Server-side countdown before the block is removed after the unwrap animation. */
    private int removeTicks = -1;
    /** Client-side unwrap animation state. */
    private boolean unwrapping;
    private int unwrapTicks;

    public ItemStack getWrappedStack() {
        return wrapped == null ? null : wrapped.copy();
    }

    public void setWrappedStack(ItemStack stack) {
        wrapped = stack == null || stack.stackSize <= 0 ? null : stack.copy();
        markDirty();
    }

    public boolean hasWrappedStack() {
        return wrapped != null && wrapped.stackSize > 0;
    }

    public boolean isOpened() {
        return opened;
    }

    /** Server-only: drops the wrapped stack as an item entity and starts the shared unwrap animation. */
    public void beginUnwrap(World world, int x, int y, int z) {
        if (world == null || world.isRemote || opened) {
            return;
        }
        opened = true;
        removeTicks = UNWRAP_TICKS;
        ItemStack loot = wrapped;
        wrapped = null;
        markDirty();
        if (loot != null && loot.stackSize > 0) {
            EntityItem entity = new EntityItem(world, x + 0.5D, y + 0.55D, z + 0.5D, loot);
            entity.motionX = (world.rand.nextDouble() - 0.5D) * 0.06D;
            entity.motionY = 0.18D;
            entity.motionZ = (world.rand.nextDouble() - 0.5D) * 0.06D;
            world.spawnEntityInWorld(entity);
        }
        world.addBlockEvent(x, y, z, ModBlocks.yuleWrappedGift, YuleAnim.GIFT_UNWRAP, 0);
        YuleSounds.playAt(world, x + 0.5D, y + 0.5D, z + 0.5D, YuleSounds.GIFT_OPEN, 0.95F, 1.0F);
        for (int i = 0; i < 10; i++) {
            double px = x + 0.5D + (world.rand.nextDouble() - 0.5D) * 0.7D;
            double py = y + 0.6D + world.rand.nextDouble() * 0.5D;
            double pz = z + 0.5D + (world.rand.nextDouble() - 0.5D) * 0.7D;
            YuleParticles.spawn(
                world,
                i % 2 == 0 ? "happyVillager" : "snowshovel",
                px,
                py,
                pz,
                (world.rand.nextDouble() - 0.5D) * 0.06D,
                0.05D + world.rand.nextDouble() * 0.04D,
                (world.rand.nextDouble() - 0.5D) * 0.06D);
        }
        world.markBlockForUpdate(x, y, z);
    }

    public void triggerUnwrap() {
        opened = true;
        unwrapping = true;
        unwrapTicks = UNWRAP_TICKS;
    }

    /** Normalised 0..1 client animation progress, or -1 when not unwrapping. */
    public float getUnwrapProgress(float partialTicks) {
        if (!unwrapping) {
            return -1.0F;
        }
        if (unwrapTicks <= 0) {
            return 1.0F;
        }
        float elapsed = UNWRAP_TICKS - unwrapTicks + partialTicks;
        return Math.max(0.0F, Math.min(1.0F, elapsed / (float) UNWRAP_TICKS));
    }

    @Override
    public boolean canUpdate() {
        return true;
    }

    @Override
    public void updateEntity() {
        if (worldObj == null) {
            return;
        }
        if (!worldObj.isRemote) {
            if (removeTicks > 0) {
                removeTicks--;
                if (removeTicks == 0) {
                    worldObj.setBlockToAir(xCoord, yCoord, zCoord);
                }
            }
            return;
        }
        if (unwrapping && unwrapTicks > 0) {
            unwrapTicks--;
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        wrapped = tag.hasKey("Wrapped") ? ItemStack.loadItemStackFromNBT(tag.getCompoundTag("Wrapped")) : null;
        opened = tag.getBoolean("Opened");
        if (worldObj != null && !worldObj.isRemote) {
            removeTicks = opened ? Math.max(1, tag.getInteger("RemoveTicks")) : -1;
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        if (wrapped != null && wrapped.stackSize > 0) {
            NBTTagCompound wrappedTag = new NBTTagCompound();
            wrapped.writeToNBT(wrappedTag);
            tag.setTag("Wrapped", wrappedTag);
        }
        if (opened) {
            tag.setBoolean("Opened", true);
            tag.setInteger("RemoveTicks", Math.max(0, removeTicks));
        }
    }

    @Override
    public AxisAlignedBB getRenderBoundingBox() {
        return AxisAlignedBB.getBoundingBox(xCoord - 1, yCoord - 1, zCoord - 1, xCoord + 2, yCoord + 3, zCoord + 2);
    }

    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound tag = new NBTTagCompound();
        writeToNBT(tag);
        return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 0, tag);
    }

    @Override
    public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity packet) {
        readFromNBT(packet.func_148857_g());
        if (worldObj != null && worldObj.isRemote) {
            worldObj
                .markBlockRangeForRenderUpdate(xCoord - 1, yCoord - 1, zCoord - 1, xCoord + 1, yCoord + 2, zCoord + 1);
        }
    }
}
