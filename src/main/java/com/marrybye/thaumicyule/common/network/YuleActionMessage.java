package com.marrybye.thaumicyule.common.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import io.netty.buffer.ByteBuf;

/** Client-to-server interaction requested by a Yule GUI. */
public class YuleActionMessage implements IMessage {

    private int x;
    private int y;
    private int z;
    private int action;
    private int value;

    public YuleActionMessage() {}

    public YuleActionMessage(int x, int y, int z, int action, int value) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.action = action;
        this.value = value;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        x = buf.readInt();
        y = buf.readShort();
        z = buf.readInt();
        action = buf.readUnsignedByte();
        value = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(x);
        buf.writeShort(y);
        buf.writeInt(z);
        buf.writeByte(action);
        buf.writeInt(value);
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

    public int getAction() {
        return action;
    }

    public int getValue() {
        return value;
    }
}
