package com.marrybye.thaumicyule.common.network;

import java.nio.charset.StandardCharsets;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import io.netty.buffer.ByteBuf;

/** Client-to-server interaction requested by a Yule GUI. */
public class YuleActionMessage implements IMessage {

    private int x;
    private int y;
    private int z;
    private int action;
    private int value;
    private String text = "";

    public YuleActionMessage() {}

    public YuleActionMessage(int x, int y, int z, int action, int value) {
        this(x, y, z, action, value, "");
    }

    public YuleActionMessage(int x, int y, int z, int action, int value, String text) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.action = action;
        this.value = value;
        this.text = text == null ? "" : text;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        x = buf.readInt();
        y = buf.readShort();
        z = buf.readInt();
        action = buf.readUnsignedByte();
        value = buf.readInt();
        int length = buf.readUnsignedShort();
        if (length <= 0 || length > 256) {
            text = "";
            return;
        }
        byte[] data = new byte[length];
        buf.readBytes(data);
        text = new String(data, StandardCharsets.UTF_8);
        if (text.length() > 64) {
            text = text.substring(0, 64);
        }
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(x);
        buf.writeShort(y);
        buf.writeInt(z);
        buf.writeByte(action);
        buf.writeInt(value);
        String valueText = text == null || text.length() > 64 ? "" : text;
        byte[] data = valueText.getBytes(StandardCharsets.UTF_8);
        if (data.length > 256) {
            data = new byte[0];
        }
        buf.writeShort(data.length);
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

    public int getAction() {
        return action;
    }

    public int getValue() {
        return value;
    }

    public String getText() {
        return text == null ? "" : text;
    }
}
