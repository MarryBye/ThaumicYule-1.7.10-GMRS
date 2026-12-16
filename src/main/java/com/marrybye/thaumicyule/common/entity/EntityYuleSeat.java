package com.marrybye.thaumicyule.common.entity;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import com.marrybye.thaumicyule.common.block.ModBlocks;

/** Invisible seat entity used for wooden chairs, stools, benches and the holiday bed. */
public class EntityYuleSeat extends Entity {

    private int seatX;
    private int seatY;
    private int seatZ;
    private float seatTop;
    private int emptyTicks;

    public EntityYuleSeat(World world) {
        super(world);
        setSize(0.01F, 0.01F);
        noClip = true;
        preventEntitySpawning = true;
    }

    public EntityYuleSeat(World world, int x, int y, int z, double px, double py, double pz, float yaw, float seatTop) {
        this(world);
        this.seatX = x;
        this.seatY = y;
        this.seatZ = z;
        this.seatTop = seatTop;
        setLocationAndAngles(px, py, pz, yaw, 0.0F);
        rotationYaw = yaw;
        rotationPitch = 0.0F;
    }

    public int getSeatX() {
        return seatX;
    }

    public int getSeatY() {
        return seatY;
    }

    public int getSeatZ() {
        return seatZ;
    }

    @Override
    protected void entityInit() {}

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }

    @Override
    public boolean canBePushed() {
        return false;
    }

    @Override
    public double getMountedYOffset() {
        // YuleSeating places the seat entity so the rider's feet rest exactly on the seat surface.
        return 0.0D;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (worldObj == null || worldObj.isRemote) {
            return;
        }
        if (riddenByEntity != null) {
            emptyTicks = 0;
            if (riddenByEntity instanceof EntityPlayer && riddenByEntity.isSneaking()) {
                dismountRider();
                return;
            }
        } else if (++emptyTicks > 8) {
            setDead();
            return;
        }
        Block block = worldObj.getBlock(seatX, seatY, seatZ);
        if (!isSittableBlock(block)) {
            dismountRider();
        }
    }

    private boolean isSittableBlock(Block block) {
        return block == ModBlocks.yuleFurniture || block == ModBlocks.yuleDecorExtra;
    }

    @Override
    public void updateRidden() {
        super.updateRidden();
    }

    public void dismountRider() {
        if (riddenByEntity != null) {
            Entity rider = riddenByEntity;
            rider.mountEntity(null);
            if (rider instanceof EntityPlayer) {
                // Put the player's feet on top of the seat cell so they step off cleanly instead of clipping.
                rider.setPosition(seatX + 0.5D, seatY + 1.0D, seatZ + 0.5D);
                rider.motionX = 0.0D;
                rider.motionY = 0.0D;
                rider.motionZ = 0.0D;
            }
        }
        setDead();
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {
        setDead();
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {}
}
