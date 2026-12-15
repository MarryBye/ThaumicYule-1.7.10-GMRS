package com.marrybye.thaumicyule.common.network;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.marrybye.thaumicyule.common.game.YuleAccess;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleMailbox;
import com.marrybye.thaumicyule.common.tile.TileEntityYulePlanner;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTable;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTree;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;

/** Applies GUI actions on the server after validating distance, tile entity type and region access. */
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
                if (tile instanceof TileEntityYulePlanner
                    && YuleAccess.canAccessPlanner((TileEntityYulePlanner) tile, player)) {
                    ((TileEntityYulePlanner) tile).toggleEffect(message.getValue());
                } else if (tile instanceof TileEntityYulePlanner) {
                    YuleAccess.sendDenied(player);
                }
                break;
            case YuleActions.EFFECT_LEVEL_UP:
                if (tile instanceof TileEntityYulePlanner
                    && YuleAccess.canAccessPlanner((TileEntityYulePlanner) tile, player)) {
                    ((TileEntityYulePlanner) tile).changeEffectLevel(message.getValue(), 1);
                } else if (tile instanceof TileEntityYulePlanner) {
                    YuleAccess.sendDenied(player);
                }
                break;
            case YuleActions.EFFECT_LEVEL_DOWN:
                if (tile instanceof TileEntityYulePlanner
                    && YuleAccess.canAccessPlanner((TileEntityYulePlanner) tile, player)) {
                    ((TileEntityYulePlanner) tile).changeEffectLevel(message.getValue(), -1);
                } else if (tile instanceof TileEntityYulePlanner) {
                    YuleAccess.sendDenied(player);
                }
                break;
            case YuleActions.TOGGLE_PASSIVE:
                if (tile instanceof TileEntityYulePlanner
                    && YuleAccess.canAccessPlanner((TileEntityYulePlanner) tile, player)) {
                    ((TileEntityYulePlanner) tile).togglePassive(message.getValue());
                } else if (tile instanceof TileEntityYulePlanner) {
                    YuleAccess.sendDenied(player);
                }
                break;
            case YuleActions.TOGGLE_PRIVATE:
                if (tile instanceof TileEntityYulePlanner) {
                    TileEntityYulePlanner planner = (TileEntityYulePlanner) tile;
                    if (planner.canManageAccess(player)) {
                        planner.togglePrivateAccess(player);
                    } else {
                        YuleAccess.sendDenied(player);
                    }
                }
                break;
            case YuleActions.TOGGLE_ACCESS:
                if (tile instanceof TileEntityYulePlanner) {
                    TileEntityYulePlanner planner = (TileEntityYulePlanner) tile;
                    if (planner.canManageAccess(player)) {
                        planner.toggleAllowedPlayer(message.getText(), player);
                    } else {
                        YuleAccess.sendDenied(player);
                    }
                }
                break;
            case YuleActions.TREE_EVOLVE:
                if (tile instanceof TileEntityYuleTree) {
                    if (YuleAccess.canAccessTree(world, (TileEntityYuleTree) tile, player)) {
                        ((TileEntityYuleTree) tile).requestEvolution(player);
                    } else {
                        YuleAccess.sendDenied(player);
                    }
                }
                break;
            case YuleActions.CLAIM_MAILBOX:
                if (tile instanceof TileEntityYuleMailbox) {
                    if (YuleAccess.canAccessAt(world, x + 0.5D, y + 0.5D, z + 0.5D, player)) {
                        ((TileEntityYuleMailbox) tile).claimGift(player);
                    } else {
                        YuleAccess.sendDenied(player);
                    }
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
