package com.marrybye.thaumicyule.common.tile;

import net.minecraft.tileentity.TileEntity;

import com.marrybye.thaumicyule.common.game.YuleAccess;

/** Refuses automated extraction from inventories inside private regions; the answer is cached for a second. */
final class YuleExtractionGuard {

    private static final int CACHE_TICKS = 20;

    private boolean allowed;
    private long checkedAt = Long.MIN_VALUE;

    static int[] allSlots(int count) {
        int[] slots = new int[count];
        for (int i = 0; i < count; i++) {
            slots[i] = i;
        }
        return slots;
    }

    boolean canExtract(TileEntity tile) {
        if (tile.getWorldObj() == null) {
            return true;
        }
        long now = tile.getWorldObj()
            .getTotalWorldTime();
        if (checkedAt == Long.MIN_VALUE || now < checkedAt || now - checkedAt >= CACHE_TICKS) {
            checkedAt = now;
            allowed = !YuleAccess
                .isPrivateAt(tile.getWorldObj(), tile.xCoord + 0.5D, tile.yCoord + 0.5D, tile.zCoord + 0.5D);
        }
        return allowed;
    }
}
