package com.marrybye.thaumicyule.common.tile;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.marrybye.thaumicyule.common.network.ThaumicYuleNetwork;
import com.marrybye.thaumicyule.common.network.YuleSyncMessage;

import cpw.mods.fml.common.network.NetworkRegistry;

final class YuleSyncHelper {

    private YuleSyncHelper() {}

    static void sync(TileEntity tile) {
        World world = tile.getWorldObj();
        if (world == null || world.isRemote) {
            return;
        }
        NBTTagCompound tag = new NBTTagCompound();
        tile.writeToNBT(tag);
        ThaumicYuleNetwork.INSTANCE.sendToAllAround(
            new YuleSyncMessage(tile.xCoord, tile.yCoord, tile.zCoord, tag),
            new NetworkRegistry.TargetPoint(
                world.provider.dimensionId,
                tile.xCoord + 0.5D,
                tile.yCoord + 0.5D,
                tile.zCoord + 0.5D,
                96.0D));
        world.markBlockForUpdate(tile.xCoord, tile.yCoord, tile.zCoord);
        tile.markDirty();
    }
}
