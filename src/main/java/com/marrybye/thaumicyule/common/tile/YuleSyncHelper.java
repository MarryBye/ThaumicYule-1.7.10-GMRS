package com.marrybye.thaumicyule.common.tile;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** Marks a tile for saving and sends its description packet to every player watching the chunk. */
final class YuleSyncHelper {

    private YuleSyncHelper() {}

    static void sync(TileEntity tile) {
        World world = tile.getWorldObj();
        if (world == null || world.isRemote) {
            return;
        }
        world.markBlockForUpdate(tile.xCoord, tile.yCoord, tile.zCoord);
        tile.markDirty();
    }
}
