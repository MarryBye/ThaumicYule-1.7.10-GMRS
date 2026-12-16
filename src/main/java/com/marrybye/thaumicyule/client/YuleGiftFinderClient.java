package com.marrybye.thaumicyule.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.marrybye.thaumicyule.common.block.ModBlocks;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleDecor;

/**
 * Client-side arrow resolver for Frost's Gift Finder: picks one of 32 compass needle frames pointing at the nearest
 * gift.
 */
public final class YuleGiftFinderClient {

    public static final int DIRECTION_FRAMES = 32;
    public static final int OFF_FRAME = DIRECTION_FRAMES;
    private static long lastScan;
    private static int cachedFrame = OFF_FRAME;

    private YuleGiftFinderClient() {}

    public static int getFrame(ItemStack stack) {
        Minecraft mc = Minecraft.getMinecraft();
        long now = System.currentTimeMillis();
        if (now - lastScan < 100L) {
            return cachedFrame;
        }
        lastScan = now;
        cachedFrame = resolveFrame(mc);
        return cachedFrame;
    }

    private static int resolveFrame(Minecraft mc) {
        if (mc == null || mc.thePlayer == null || mc.theWorld == null) {
            return OFF_FRAME;
        }
        EntityPlayer player = mc.thePlayer;
        World world = mc.theWorld;
        double bestDistSq = 64.0D * 64.0D;
        double bestDx = 0.0D;
        double bestDz = 0.0D;
        boolean found = false;
        List<Object> tiles;
        try {
            tiles = new ArrayList<Object>(world.loadedTileEntityList);
        } catch (RuntimeException e) {
            return OFF_FRAME;
        }
        for (int i = 0; i < tiles.size(); i++) {
            Object entry = tiles.get(i);
            if (!(entry instanceof TileEntityYuleDecor)) {
                continue;
            }
            TileEntity tile = (TileEntity) entry;
            if (tile.getWorldObj() != world) {
                continue;
            }
            int x = tile.xCoord;
            int y = tile.yCoord;
            int z = tile.zCoord;
            if (world.getBlock(x, y, z) != ModBlocks.yuleGift) {
                continue;
            }
            double dx = x + 0.5D - player.posX;
            double dy = y + 0.5D - player.posY;
            double dz = z + 0.5D - player.posZ;
            double distSq = dx * dx + dy * dy + dz * dz;
            if (distSq <= bestDistSq) {
                bestDistSq = distSq;
                bestDx = dx;
                bestDz = dz;
                found = true;
            }
        }
        if (!found) {
            return OFF_FRAME;
        }
        // World heading: 0 = north (-Z), 90 = east (+X), clockwise; player facing heading is yaw + 180.
        double targetDeg = Math.toDegrees(Math.atan2(bestDx, -bestDz));
        double facingDeg = player.rotationYaw + 180.0D;
        double relative = ((targetDeg - facingDeg) % 360.0D + 360.0D) % 360.0D;
        int frame = (int) Math.round(relative / 360.0D * DIRECTION_FRAMES) & (DIRECTION_FRAMES - 1);
        return frame;
    }
}
