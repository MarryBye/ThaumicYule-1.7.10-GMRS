package com.marrybye.thaumicyule.common.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;

/** Dedicated-server placeholder for the client-only sync packet. */
public class YuleSyncNoopHandler implements IMessageHandler<YuleSyncMessage, IMessage> {

    @Override
    public IMessage onMessage(YuleSyncMessage message, MessageContext ctx) {
        return null;
    }
}
