package com.marrybye.thaumicyule.common.handler;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.event.world.BlockEvent;

import com.marrybye.thaumicyule.common.block.ModBlocks;
import com.marrybye.thaumicyule.common.game.YuleAccess;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTree;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** Blocks breaking holiday blocks inside a private region for players outside its access list. */
public class YuleProtectionHandler {

    @SubscribeEvent
    public void onBlockBreak(BlockEvent.BreakEvent event) {
        EntityPlayer player = event.getPlayer();
        if (player == null || player.worldObj == null || player.worldObj.isRemote) {
            return;
        }
        World world = event.world;
        int x = event.x;
        int y = event.y;
        int z = event.z;
        Block block = world.getBlock(x, y, z);
        boolean allowed = true;
        if (block == ModBlocks.yulePlanner) {
            com.marrybye.thaumicyule.common.tile.TileEntityYulePlanner planner = com.marrybye.thaumicyule.common.block.BlockYulePlanner
                .getMasterPlanner(world, x, y, z);
            if (planner != null) {
                allowed = YuleAccess.canAccessPlanner(planner, player);
            }
        } else if (block == ModBlocks.yuleTree) {
            TileEntity tile = world.getTileEntity(x, y, z);
            if (tile instanceof TileEntityYuleTree) {
                allowed = YuleAccess.canAccessTree(world, (TileEntityYuleTree) tile, player);
            }
        } else if (block == ModBlocks.yuleGift) {
            allowed = YuleAccess.canAccessGift(world, x, y, z, player);
        } else
            if (block == ModBlocks.yuleMailbox || block == ModBlocks.yuleTable || ModBlocks.isYuleDecoration(block)) {
                allowed = YuleAccess.canAccessAt(world, x + 0.5D, y + 0.5D, z + 0.5D, player);
            }
        if (!allowed) {
            event.setCanceled(true);
            YuleAccess.sendDenied(player);
            // Resynchronise the protected tree in case the client predicted the break locally.
            TileEntity blockedTile = world.getTileEntity(x, y, z);
            if (blockedTile instanceof TileEntityYuleTree && !world.isRemote) {
                ((TileEntityYuleTree) blockedTile).sync();
            }
        }
    }
}
