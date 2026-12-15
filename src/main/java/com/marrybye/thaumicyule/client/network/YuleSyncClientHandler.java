package com.marrybye.thaumicyule.client.network;

import net.minecraft.client.Minecraft;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.marrybye.thaumicyule.common.network.YuleSyncMessage;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;

/** Applies snapshots on the client thread so open screens update immediately. */
public class YuleSyncClientHandler implements IMessageHandler<YuleSyncMessage, IMessage> {

    @Override
    public IMessage onMessage(final YuleSyncMessage message, MessageContext ctx) {
        Minecraft.getMinecraft()
            .func_152344_a(new Runnable() {

                @Override
                public void run() {
                    World world = Minecraft.getMinecraft().theWorld;
                    if (world == null || message.getTag() == null) {
                        return;
                    }
                    TileEntity tile = world.getTileEntity(message.getX(), message.getY(), message.getZ());
                    if (tile != null) {
                        tile.readFromNBT(message.getTag());
                        world.markBlockForUpdate(message.getX(), message.getY(), message.getZ());
                    }
                }
            });
        return null;
    }
}
