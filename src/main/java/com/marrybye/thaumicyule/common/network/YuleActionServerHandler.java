package com.marrybye.thaumicyule.common.network;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.marrybye.thaumicyule.common.tile.TileEntityYuleMailbox;
import com.marrybye.thaumicyule.common.tile.TileEntityYulePlanner;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTable;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTree;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;

/** Applies GUI actions on the server after validating distance and tile entity type. */
public class YuleActionServerHandler implements IMessageHandler<YuleActionMessage, IMessage> {

    @Override
    public IMessage onMessage(YuleActionMessage message, MessageContext ctx) {
        EntityPlayer player = ctx.getServerHandler().playerEntity;
        if (player == null) {
            return null;
        }
        World world = player.worldObj;
        int x = message.getX();
        int y = message.getY();
        int z = message.getZ();
        double dx = player.posX - (x + 0.5D);
        double dy = player.posY - (y + 0.5D);
        double dz = player.posZ - (z + 0.5D);
        if (dx * dx + dy * dy + dz * dz > 144.0D) {
            return null;
        }
        TileEntity tile = world.getTileEntity(x, y, z);
        switch (message.getAction()) {
            case YuleActions.TOGGLE_EFFECT:
                if (tile instanceof TileEntityYulePlanner) {
                    ((TileEntityYulePlanner) tile).toggleEffect(message.getValue());
                }
                break;
            case YuleActions.EFFECT_LEVEL_UP:
                if (tile instanceof TileEntityYulePlanner) {
                    ((TileEntityYulePlanner) tile).changeEffectLevel(message.getValue(), 1);
                }
                break;
            case YuleActions.EFFECT_LEVEL_DOWN:
                if (tile instanceof TileEntityYulePlanner) {
                    ((TileEntityYulePlanner) tile).changeEffectLevel(message.getValue(), -1);
                }
                break;
            case YuleActions.TOGGLE_PASSIVE:
                if (tile instanceof TileEntityYulePlanner) {
                    ((TileEntityYulePlanner) tile).togglePassive(message.getValue());
                }
                break;
            case YuleActions.TREE_EVOLVE:
                if (tile instanceof TileEntityYuleTree) {
                    ((TileEntityYuleTree) tile).requestEvolution(player);
                }
                break;
            case YuleActions.CLAIM_MAILBOX:
                if (tile instanceof TileEntityYuleMailbox) {
                    ((TileEntityYuleMailbox) tile).claimGift(player);
                }
                break;
            case YuleActions.TABLE_EAT:
                if (tile instanceof TileEntityYuleTable) {
                    ((TileEntityYuleTable) tile).eatServing(player);
                }
                break;
            case YuleActions.TABLE_CLEAR:
                if (tile instanceof TileEntityYuleTable) {
                    ((TileEntityYuleTable) tile).clearDishes(player);
                }
                break;
            default:
                break;
        }
        return null;
    }
}
