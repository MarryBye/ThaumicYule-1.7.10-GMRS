package com.marrybye.thaumicyule.common.handler;

import java.util.Iterator;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.World;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.world.ExplosionEvent;

import com.marrybye.thaumicyule.common.game.YuleAccess;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTree;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** Keeps holiday blocks of a private region safe from players outside its access list and from explosions. */
public class YuleProtectionHandler {

    @SubscribeEvent
    public void onBlockBreak(BlockEvent.BreakEvent event) {
        EntityPlayer player = event.getPlayer();
        World world = event.world;
        if (player == null || world.isRemote || YuleAccess.canAccessBlock(world, event.x, event.y, event.z, player)) {
            return;
        }
        event.setCanceled(true);
        YuleAccess.sendDenied(player);
        // Resynchronise the protected tree in case the client predicted the break locally.
        TileEntity tile = world.getTileEntity(event.x, event.y, event.z);
        if (tile instanceof TileEntityYuleTree) {
            ((TileEntityYuleTree) tile).sync();
        }
    }

    @SubscribeEvent
    public void onExplosion(ExplosionEvent.Detonate event) {
        if (event.world.isRemote) {
            return;
        }
        Iterator<ChunkPosition> blocks = event.getAffectedBlocks()
            .iterator();
        while (blocks.hasNext()) {
            ChunkPosition pos = blocks.next();
            if (YuleAccess.isPrivateBlock(event.world, pos.chunkPosX, pos.chunkPosY, pos.chunkPosZ)) {
                blocks.remove();
            }
        }
    }
}
