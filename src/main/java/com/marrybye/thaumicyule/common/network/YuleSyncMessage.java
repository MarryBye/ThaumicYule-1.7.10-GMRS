package com.marrybye.thaumicyule.common.network;

import java.io.IOException;

import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTSizeTracker;
import net.minecraft.nbt.NBTTagCompound;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import io.netty.buffer.ByteBuf;

/** Server-to-client snapshot of one Yule tile entity. */
public class YuleSyncMessage implements IMessage {

    private int x;
    private int y;
    private int z;
    private NBTTagCompound tag;

    public YuleSyncMessage() {}

    public YuleSyncMessage(int x, int y, int z, NBTTagCompound tag) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.tag = tag;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        x = buf.readInt();
        y = buf.readShort();
        z = buf.readInt();
        int length = buf.readInt();
        if (length <= 0 || length > 2 * 1024 * 1024) {
            tag = new NBTTagCompound();
            return;
        }
        byte[] data = new byte[length];
        buf.readBytes(data);
        try {
            tag = CompressedStreamTools.func_152457_a(data, new NBTSizeTracker(2L * 1024L * 1024L));
        } catch (IOException e) {
            tag = new NBTTagCompound();
        }
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(x);
        buf.writeShort(y);
        buf.writeInt(z);
        byte[] data;
        try {
            data = CompressedStreamTools.compress(tag == null ? new NBTTagCompound() : tag);
        } catch (IOException e) {
            data = new byte[0];
        }
        buf.writeInt(data.length);
        buf.writeBytes(data);
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getZ() {
        return z;
    }

    public NBTTagCompound getTag() {
        return tag;
    }
}
