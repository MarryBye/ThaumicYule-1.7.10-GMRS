package com.marrybye.thaumicyule.common.tile;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;

/** Invisible marker tile for the five cells around the master 3x2 Holiday Planning Table board. */
public class TileEntityYulePlannerPart extends TileEntity {

    private boolean hasMaster;
    private int masterX;
    private int masterY;
    private int masterZ;

    public void setMaster(int x, int y, int z) {
        masterX = x;
        masterY = y;
        masterZ = z;
        hasMaster = true;
        markDirty();
    }

    public boolean hasMaster() {
        return hasMaster;
    }

    public int getMasterX() {
        return masterX;
    }

    public int getMasterY() {
        return masterY;
    }

    public int getMasterZ() {
        return masterZ;
    }

    @Override
    public boolean canUpdate() {
        return false;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        hasMaster = tag.getBoolean("HasPlannerMaster");
        masterX = tag.getInteger("PlannerMasterX");
        masterY = tag.getInteger("PlannerMasterY");
        masterZ = tag.getInteger("PlannerMasterZ");
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        if (hasMaster) {
            tag.setBoolean("HasPlannerMaster", true);
            tag.setInteger("PlannerMasterX", masterX);
            tag.setInteger("PlannerMasterY", masterY);
            tag.setInteger("PlannerMasterZ", masterZ);
        }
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
    }
}
